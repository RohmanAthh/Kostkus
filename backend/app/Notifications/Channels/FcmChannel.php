<?php

namespace App\Notifications\Channels;

use Illuminate\Notifications\Notification;
use Illuminate\Support\Facades\Cache;
use Illuminate\Support\Facades\Http;
use Illuminate\Support\Facades\Log;

class FcmChannel
{
    public function send(object $notifiable, Notification $notification): void
    {
        $token = $notifiable->fcm_token ?? null;
        if (! is_string($token) || trim($token) === '') {
            return;
        }

        $credentials = $this->loadCredentials();
        if ($credentials === null) {
            return;
        }

        if (! method_exists($notification, 'toFcm')) {
            return;
        }

        /** @var array{title: string, body: string, category?: string, open_tab?: string, meta?: array<string, mixed>} $payload */
        $payload = $notification->toFcm($notifiable);

        $accessToken = $this->getAccessToken($credentials);
        if ($accessToken === null) {
            return;
        }

        $projectId = $credentials['project_id'];
        $endpoint = "https://fcm.googleapis.com/v1/projects/{$projectId}/messages:send";

        $dataMap = [
            'title' => (string) ($payload['title'] ?? ''),
            'body' => (string) ($payload['body'] ?? ''),
            'category' => (string) ($payload['category'] ?? 'general'),
            'open_tab' => (string) ($payload['open_tab'] ?? 'home'),
        ];

        $response = Http::withToken($accessToken)
            ->timeout(8)
            ->post($endpoint, [
                'message' => [
                    'token' => $token,
                    'notification' => [
                        'title' => $dataMap['title'],
                        'body' => $dataMap['body'],
                    ],
                    'data' => $dataMap,
                    'android' => [
                        'priority' => 'HIGH',
                        'notification' => [
                            'channel_id' => 'kostkus_billing_reminders_high',
                            'icon' => 'ic_stat_kostkus',
                            'color' => '#111524',
                            'sound' => 'default',
                        ],
                    ],
                ],
            ]);

        if ($response->failed()) {
            $body = $response->json();
            $errorCode = $body['error']['details'][0]['errorCode'] ?? ($body['error']['status'] ?? null);

            // Hapus token kadaluarsa/uninstalled agar tidak dikirim berulang
            if ($response->status() === 404 || $errorCode === 'UNREGISTERED') {
                if (method_exists($notifiable, 'forceFill') && method_exists($notifiable, 'save')) {
                    $notifiable->forceFill(['fcm_token' => null])->save();
                }

                return;
            }

            Log::warning('FCM push notification failed', [
                'status' => $response->status(),
                'body' => $response->body(),
            ]);
        }
    }

    /**
     * @return array{project_id: string, client_email: string, private_key: string}|null
     */
    private function loadCredentials(): ?array
    {
        $rawJson = config('services.fcm.credentials_json');
        $path = config('services.fcm.credentials');

        $decoded = null;

        if (is_string($rawJson) && trim($rawJson) !== '') {
            $decoded = json_decode($rawJson, true);
        } elseif (is_string($path) && trim($path) !== '') {
            $resolvedPath = str_starts_with($path, '/') || preg_match('/^[A-Za-z]:[\\\\\/]/', $path)
                ? $path
                : base_path($path);

            if (is_file($resolvedPath)) {
                $contents = file_get_contents($resolvedPath);
                if (is_string($contents)) {
                    $decoded = json_decode($contents, true);
                }
            }
        }

        if (! is_array($decoded)) {
            return null;
        }

        $projectId = (string) ($decoded['project_id'] ?? config('services.fcm.project_id', ''));
        $clientEmail = (string) ($decoded['client_email'] ?? '');
        $privateKey = (string) ($decoded['private_key'] ?? '');

        if ($projectId === '' || $clientEmail === '' || $privateKey === '') {
            return null;
        }

        return [
            'project_id' => $projectId,
            'client_email' => $clientEmail,
            'private_key' => $privateKey,
        ];
    }

    /**
     * @param  array{project_id: string, client_email: string, private_key: string}  $credentials
     */
    private function getAccessToken(array $credentials): ?string
    {
        $cacheKey = 'fcm_oauth_token_'.md5($credentials['project_id'].'|'.$credentials['client_email']);

        return Cache::remember($cacheKey, now()->addMinutes(50), function () use ($credentials): ?string {
            $now = time();
            $header = $this->base64UrlEncode((string) json_encode(['alg' => 'RS256', 'typ' => 'JWT']));
            $claims = $this->base64UrlEncode((string) json_encode([
                'iss' => $credentials['client_email'],
                'scope' => 'https://www.googleapis.com/auth/firebase.messaging',
                'aud' => 'https://oauth2.googleapis.com/token',
                'iat' => $now,
                'exp' => $now + 3600,
            ]));

            $unsigned = "{$header}.{$claims}";
            $signature = '';
            $signed = openssl_sign($unsigned, $signature, $credentials['private_key'], OPENSSL_ALGO_SHA256);

            if (! $signed) {
                Log::warning('FCM failed to sign OAuth2 JWT.');

                return null;
            }

            $jwt = $unsigned.'.'.$this->base64UrlEncode($signature);

            $resp = Http::asForm()
                ->timeout(8)
                ->post('https://oauth2.googleapis.com/token', [
                    'grant_type' => 'urn:ietf:params:oauth:grant-type:jwt-bearer',
                    'assertion' => $jwt,
                ]);

            if ($resp->failed()) {
                Log::warning('FCM OAuth2 token exchange failed', ['body' => $resp->body()]);

                return null;
            }

            return $resp->json('access_token');
        });
    }

    private function base64UrlEncode(string $data): string
    {
        return rtrim(strtr(base64_encode($data), '+/', '-_'), '=');
    }
}
