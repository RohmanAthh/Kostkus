<?php

namespace App\Notifications;

use App\Notifications\Channels\FcmChannel;
use Illuminate\Bus\Queueable;
use Illuminate\Notifications\Notification;

class KostkusNotification extends Notification
{
    use Queueable;

    /**
     * @param  array<string, mixed>  $meta
     */
    public function __construct(
        public string $title,
        public string $body,
        public string $category,
        public array $meta = [],
    ) {}

    /**
     * @return array<int, string>
     */
    public function via(object $notifiable): array
    {
        return ['database', FcmChannel::class];
    }

    /**
     * @return array{title: string, body: string, category: string, open_tab: string, meta: array<string, mixed>}
     */
    public function toFcm(object $notifiable): array
    {
        $openTab = match (true) {
            str_starts_with($this->category, 'payment_') || $this->category === 'billing_reminder' => 'payments',
            str_starts_with($this->category, 'complaint_') => 'complaints',
            str_starts_with($this->category, 'package_') || str_starts_with($this->category, 'cctv_') => 'services',
            default => 'home',
        };

        return [
            'title' => $this->title,
            'body' => $this->body,
            'category' => $this->category,
            'open_tab' => $openTab,
            'meta' => $this->meta,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function toDatabase(object $notifiable): array
    {
        return [
            'title' => $this->title,
            'body' => $this->body,
            'category' => $this->category,
            'meta' => $this->meta,
        ];
    }
}
