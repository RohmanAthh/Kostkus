<?php

namespace App\Http\Controllers\Web;

use App\Http\Controllers\Controller;
use App\Models\User;
use Illuminate\Http\RedirectResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Auth;
use Illuminate\Support\Facades\Hash;
use Illuminate\View\View;

class AdminWebController extends Controller
{
    public function demo(): View
    {
        abort_unless((bool) config('app.demo_enabled', false), 404);

        return view('demo');
    }

    public function demoEnter(Request $request, string $role): RedirectResponse
    {
        abort_unless((bool) config('app.demo_enabled', false), 404);

        $phone = $role === 'pengelola' ? '6281234567890' : '6285711112222';
        $user = User::query()->where('phone', $phone)->where('is_active', true)->first();

        if ($user === null) {
            return redirect()->route('login')->withErrors([
                'login' => 'Akun demo belum tersedia. Jalankan DemoSeeder terlebih dahulu.',
            ]);
        }

        if (Hash::needsRehash($user->password)) {
            $user->password = $validated['password'];
        }
        $user->last_login_at = now();
        $user->save();

        Auth::login($user, remember: true);
        $request->session()->regenerate();

        $tokenName = $user->isPengelola() ? 'web-admin' : 'web-penghuni';
        $token = $user->createToken($tokenName)->plainTextToken;
        $request->session()->put('web_api_token', $token);

        return $user->isPengelola()
            ? redirect()->route('admin.dashboard')
            : redirect()->route('penghuni.dashboard');
    }

    public function showLogin(): View|RedirectResponse
    {
        if (Auth::check()) {
            $user = Auth::user();
            if ($user?->isPengelola()) {
                return redirect()->route('admin.dashboard');
            }
            if ($user?->isPenghuni()) {
                return redirect()->route('penghuni.dashboard');
            }
        }

        return view('admin.login');
    }

    public function login(Request $request): RedirectResponse
    {
        $validated = $request->validate([
            'login' => ['required', 'string', 'max:120'],
            'password' => ['required', 'string'],
        ]);

        $loginInput = trim($validated['login']);
        $query = User::query();

        if (str_contains($loginInput, '@')) {
            $query->where('email', strtolower($loginInput));
        } else {
            $query->where('phone', User::normalizePhone($loginInput));
        }

        $user = $query->first();

        if ($user === null || ! Hash::check($validated['password'], $user->password)) {
            return back()->withInput(['login' => $loginInput])->withErrors([
                'login' => 'Nomor HP/email atau kata sandi salah.',
            ]);
        }

        if (! $user->is_active) {
            return back()->withInput(['login' => $loginInput])->withErrors([
                'login' => 'Akun Anda sudah tidak aktif.',
            ]);
        }

        if (Hash::needsRehash($user->password)) {
            $user->password = $validated['password'];
        }
        $user->last_login_at = now();
        $user->save();

        Auth::login($user, remember: true);
        $request->session()->regenerate();

        $tokenName = $user->isPengelola() ? 'web-admin' : 'web-penghuni';
        $token = $user->createToken($tokenName)->plainTextToken;
        $request->session()->put('web_api_token', $token);

        return $user->isPengelola()
            ? redirect()->route('admin.dashboard')
            : redirect()->route('penghuni.dashboard');
    }

    public function dashboard(Request $request): View|RedirectResponse
    {
        /** @var User|null $user */
        $user = $request->user();

        if ($user === null || ! $user->isPengelola() || ! $user->is_active) {
            Auth::logout();

            return redirect()->route('admin.login');
        }

        $token = $this->ensureToken($request, $user, 'web-admin');

        return view('admin.dashboard', [
            'user' => $user,
            'apiToken' => $token,
        ]);
    }

    public function penghuniDashboard(Request $request): View|RedirectResponse
    {
        /** @var User|null $user */
        $user = $request->user();

        if ($user === null || ! $user->isPenghuni() || ! $user->is_active) {
            Auth::logout();

            return redirect()->route('admin.login');
        }

        $token = $this->ensureToken($request, $user, 'web-penghuni');

        return view('penghuni.dashboard', [
            'user' => $user,
            'apiToken' => $token,
        ]);
    }

    public function logout(Request $request): RedirectResponse
    {
        /** @var User|null $user */
        $user = $request->user();
        if ($user !== null) {
            $user->tokens()->whereIn('name', ['web-admin', 'web-penghuni'])->delete();
        }

        Auth::logout();
        $request->session()->invalidate();
        $request->session()->regenerateToken();

        return redirect()->route('admin.login');
    }

    private function ensureToken(Request $request, User $user, string $name): string
    {
        $token = $request->session()->get('web_api_token');
        if (! is_string($token) || $token === '') {
            $token = $user->createToken($name)->plainTextToken;
            $request->session()->put('web_api_token', $token);
        }

        return $token;
    }
}
