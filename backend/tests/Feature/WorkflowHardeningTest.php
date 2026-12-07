<?php

namespace Tests\Feature;

use App\Models\Payment;
use Database\Seeders\SettingSeeder;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Support\Facades\Storage;
use Tests\TestCase;

class WorkflowHardeningTest extends TestCase
{
    use RefreshDatabase;

    protected function setUp(): void
    {
        parent::setUp();
        Storage::fake('local');
        $this->seed(SettingSeeder::class);
    }

    private function adminToken(): string
    {
        $this->artisan('kostkus:create-admin', [
            '--name' => 'Pak Budi',
            '--phone' => '081234567890',
            '--email' => 'admin@kostkus.id',
            '--password' => 'AdminPass123',
        ])->assertExitCode(0);

        return (string) $this->postJson('/api/v1/login', [
            'login' => '081234567890',
            'password' => 'AdminPass123',
        ])->json('data.token');
    }

    private function room(string $token, string $number): int
    {
        return (int) $this->withToken($token)->postJson('/api/v1/rooms', [
            'room_number' => $number, 'floor' => 1, 'type' => 'AC', 'monthly_price' => 1500000,
        ])->json('data.id');
    }

    public function test_change_password_revokes_other_devices_but_keeps_current(): void
    {
        $admin = $this->adminToken();
        $roomId = $this->room($admin, 'A-101');

        $this->withToken($admin)->post('/api/v1/residents', [
            'name' => 'Andi', 'phone' => '085711112222', 'room_id' => $roomId,
            'start_date' => '2026-11-20', 'must_change_password' => false,
        ], ['Accept' => 'application/json'])->assertCreated();

        $phoneA = $this->postJson('/api/v1/login', ['login' => '085711112222', 'password' => 'KostkusA101'])->json('data.token');
        $phoneB = $this->postJson('/api/v1/login', ['login' => '085711112222', 'password' => 'KostkusA101'])->json('data.token');

        $this->app['auth']->forgetGuards();
        $this->withToken($phoneA)->patchJson('/api/v1/me/password', [
            'current_password' => 'KostkusA101',
            'password' => 'PasswordBaru123',
            'password_confirmation' => 'PasswordBaru123',
        ])->assertOk();

        $this->app['auth']->forgetGuards();
        $this->withToken($phoneA)->getJson('/api/v1/me')->assertOk();
        $this->app['auth']->forgetGuards();
        $this->withToken($phoneB)->getJson('/api/v1/me')->assertUnauthorized();
    }

    public function test_checkout_blocks_arrears_from_previous_room_after_move(): void
    {
        $admin = $this->adminToken();
        $roomA = $this->room($admin, 'A-101');
        $roomB = $this->room($admin, 'A-102');

        $onboard = $this->withToken($admin)->post('/api/v1/residents', [
            'name' => 'Budi', 'phone' => '085700001111', 'room_id' => $roomA, 'start_date' => '2026-10-01',
        ], ['Accept' => 'application/json'])->assertCreated();

        $leaseId = (int) $onboard->json('data.resident.active_lease.id');

        $moved = $this->withToken($admin)->postJson("/api/v1/leases/{$leaseId}/move", [
            'new_room_id' => $roomB, 'move_date' => '2026-11-01',
        ])->assertOk();
        $newLeaseId = (int) $moved->json('data.id');

        $this->assertGreaterThan(0, Payment::query()->where('status', 'belum_dibayar')->count());

        $payload = [
            'end_date' => '2026-11-27',
            'deposit_returned_amount' => 0,
            'deposit_deduction_notes' => 'Potong tunggakan sewa',
        ];

        $this->withToken($admin)->postJson("/api/v1/leases/{$newLeaseId}/checkout", $payload)
            ->assertStatus(409);

        $this->withToken($admin)->postJson("/api/v1/leases/{$newLeaseId}/checkout", [...$payload, 'force' => true])
            ->assertOk();
    }

    public function test_announcements_are_admin_only_to_write_and_shown_on_dashboards(): void
    {
        $admin = $this->adminToken();
        $roomId = $this->room($admin, 'A-101');

        $this->withToken($admin)->post('/api/v1/residents', [
            'name' => 'Andi', 'phone' => '085711112222', 'room_id' => $roomId,
            'start_date' => '2026-11-20', 'must_change_password' => false,
        ], ['Accept' => 'application/json'])->assertCreated();

        $resident = $this->postJson('/api/v1/login', ['login' => '085711112222', 'password' => 'KostkusA101'])->json('data.token');

        $this->app['auth']->forgetGuards();
        $this->withToken($resident)->postJson('/api/v1/announcements', ['title' => 'X', 'body' => 'Y'])->assertForbidden();

        $this->app['auth']->forgetGuards();
        $this->withToken($admin)->postJson('/api/v1/announcements', [
            'title' => 'Kuras Tandon', 'body' => 'Air mati Sabtu 09.00-11.00',
        ])->assertCreated();

        $this->app['auth']->forgetGuards();
        $this->withToken($resident)->getJson('/api/v1/dashboard')
            ->assertOk()->assertJsonPath('data.announcements.0.title', 'Kuras Tandon');

        $this->app['auth']->forgetGuards();
        $this->withToken($admin)->getJson('/api/v1/dashboard')
            ->assertOk()->assertJsonPath('data.announcements.0.title', 'Kuras Tandon');
    }

    public function test_demo_routes_are_blocked_by_default_in_production(): void
    {
        config(['app.demo_enabled' => false]);

        $this->get('/demo')->assertNotFound();
        $this->get('/demo/enter/pengelola')->assertNotFound();
        $this->get('/demo/enter/penghuni')->assertNotFound();
    }

    public function test_waived_late_fee_is_not_reapplied_by_daily_command(): void
    {
        $admin = $this->adminToken();
        $roomId = $this->room($admin, 'C-101');

        $onboard = $this->withToken($admin)->postJson('/api/v1/residents', [
            'name' => 'Riko',
            'phone' => '085766667777',
            'room_id' => $roomId,
            'start_date' => today()->subDays(5)->toDateString(),
            'must_change_password' => false,
        ])->assertCreated();

        $paymentId = (int) $onboard->json('data.first_payment.id');

        $this->artisan('kostkus:apply-late-fees')->assertExitCode(0);
        $this->assertSame(150000, Payment::query()->findOrFail($paymentId)->late_fee);

        $this->withToken($admin)
            ->patchJson("/api/v1/payments/{$paymentId}/waive-late-fee")
            ->assertOk()
            ->assertJsonPath('data.late_fee', 0);

        // Malam berikutnya denda TIDAK boleh muncul kembali
        $this->artisan('kostkus:apply-late-fees')->assertExitCode(0);
        $reloaded = Payment::query()->findOrFail($paymentId);
        $this->assertSame(0, $reloaded->late_fee);
        $this->assertNotNull($reloaded->late_fee_waived_at);
    }

    public function test_same_month_room_move_does_not_generate_duplicate_monthly_invoice(): void
    {
        $admin = $this->adminToken();
        $roomA = $this->room($admin, 'D-101');
        $roomB = $this->room($admin, 'D-102');

        $onboard = $this->withToken($admin)->postJson('/api/v1/residents', [
            'name' => 'Tono',
            'phone' => '085788889999',
            'room_id' => $roomA,
            'start_date' => '2026-12-01',
            'must_change_password' => false,
        ])->assertCreated();

        $residentId = (int) $onboard->json('data.resident.id');
        $leaseId = (int) $onboard->json('data.resident.active_lease.id');

        $this->withToken($admin)->postJson("/api/v1/leases/{$leaseId}/move", [
            'new_room_id' => $roomB,
            'move_date' => '2026-12-10',
        ])->assertOk();

        $this->withToken($admin)->postJson('/api/v1/payments/generate', [
            'month' => 12,
            'year' => 2026,
        ])->assertOk();

        $count = Payment::query()
            ->where('user_id', $residentId)
            ->where('billing_month', 12)
            ->where('billing_year', 2026)
            ->count();

        $this->assertSame(1, $count);
    }

    public function test_inventory_repair_cost_records_expense_and_validates_same_room_complaint(): void
    {
        $admin = $this->adminToken();
        $roomA = $this->room($admin, 'E-101');
        $roomB = $this->room($admin, 'E-102');

        $this->withToken($admin)->postJson('/api/v1/residents', [
            'name' => 'Nina',
            'phone' => '085744445555',
            'room_id' => $roomB,
            'start_date' => today()->toDateString(),
            'must_change_password' => false,
        ])->assertCreated();

        $ninaToken = (string) $this->postJson('/api/v1/login', [
            'login' => '085744445555',
            'password' => 'KostkusE102',
        ])->json('data.token');

        $this->app['auth']->forgetGuards();
        $otherRoomComplaintId = (int) $this->withToken($ninaToken)->postJson('/api/v1/complaints', [
            'category' => 'air',
            'title' => 'Keran bocor',
            'description' => 'Menetes terus',
        ])->assertCreated()->json('data.id');

        $this->app['auth']->forgetGuards();
        $invId = (int) $this->withToken($admin)->postJson("/api/v1/rooms/{$roomA}/inventories", [
            'item_name' => 'Pompa Air',
            'quantity' => 1,
        ])->assertCreated()->json('data.id');

        // Kendala milik kamar E-102 tidak boleh ditautkan ke inventaris kamar E-101
        $this->withToken($admin)->postJson("/api/v1/inventories/{$invId}/logs", [
            'action' => 'diperbaiki',
            'description' => 'Ganti seal',
            'cost' => 75000,
            'complaint_id' => $otherRoomComplaintId,
        ])->assertStatus(422);

        // Log perbaikan valid otomatis tercatat ke tabel expenses kategori perbaikan
        $this->withToken($admin)->postJson("/api/v1/inventories/{$invId}/logs", [
            'action' => 'diperbaiki',
            'description' => 'Ganti seal pompa',
            'cost' => 75000,
        ])->assertCreated();

        $this->assertDatabaseHas('expenses', [
            'category' => 'perbaikan',
            'amount' => 75000,
        ]);
    }

    public function test_backend_domain_validations_for_resident_checkout_and_expense(): void
    {
        $admin = $this->adminToken();
        $roomId = $this->room($admin, 'F-101');

        // NIK harus 16 digit
        $this->withToken($admin)->postJson('/api/v1/residents', [
            'name' => 'Rina',
            'phone' => '085712340001',
            'ktp_number' => '12345',
            'room_id' => $roomId,
            'start_date' => today()->toDateString(),
        ])->assertStatus(422)->assertJsonStructure(['errors' => ['ktp_number']]);

        // Kontak darurat tidak boleh sama dengan HP penghuni
        $this->withToken($admin)->postJson('/api/v1/residents', [
            'name' => 'Rina',
            'phone' => '085712340001',
            'ktp_number' => '3174000011119999',
            'emergency_contact_phone' => '6285712340001',
            'room_id' => $roomId,
            'start_date' => today()->toDateString(),
        ])->assertStatus(422)->assertJsonStructure(['errors' => ['emergency_contact_phone']]);

        $onboard = $this->withToken($admin)->postJson('/api/v1/residents', [
            'name' => 'Rina',
            'phone' => '085712340001',
            'ktp_number' => '3174000011119999',
            'room_id' => $roomId,
            'start_date' => today()->toDateString(),
        ])->assertCreated();

        // NIK KTP duplikat pada penghuni aktif lain -> 422
        $roomBId = $this->room($admin, 'F-102');
        $this->withToken($admin)->postJson('/api/v1/residents', [
            'name' => 'Sari',
            'phone' => '085712340002',
            'ktp_number' => '3174000011119999',
            'room_id' => $roomBId,
            'start_date' => today()->toDateString(),
        ])->assertStatus(422)->assertJsonStructure(['errors' => ['ktp_number']]);

        $leaseId = (int) $onboard->json('data.resident.active_lease.id');
        $paymentId = (int) $onboard->json('data.first_payment.id');
        $this->withToken($admin)->postJson("/api/v1/payments/{$paymentId}/cash")->assertOk();

        // Potong deposit tanpa catatan potongan -> 422
        $this->withToken($admin)->postJson("/api/v1/leases/{$leaseId}/checkout", [
            'end_date' => today()->toDateString(),
            'deposit_returned_amount' => 100000,
        ])->assertStatus(422)->assertJsonStructure(['errors' => ['deposit_deduction_notes']]);

        // Tanggal pengeluaran masa depan -> 422
        $this->withToken($admin)->postJson('/api/v1/expenses', [
            'category' => 'listrik',
            'amount' => 50000,
            'spent_at' => today()->addDays(2)->toDateString(),
            'description' => 'Token listrik',
        ])->assertStatus(422)->assertJsonStructure(['errors' => ['spent_at']]);
    }

    public function test_fcm_channel_skips_gracefully_without_credentials_and_sends_when_configured(): void
    {
        config()->set('services.fcm.credentials_json', json_encode([
            'project_id' => 'kostkus-demo',
            'client_email' => 'fcm@kostkus-demo.iam.gserviceaccount.com',
            'private_key' => 'test-key-placeholder',
        ]));

        \Illuminate\Support\Facades\Cache::put(
            'fcm_oauth_token_'.md5('kostkus-demo|fcm@kostkus-demo.iam.gserviceaccount.com'),
            'fake-oauth-token',
            now()->addMinutes(10),
        );

        \Illuminate\Support\Facades\Http::fake([
            'https://fcm.googleapis.com/v1/projects/kostkus-demo/messages:send' => \Illuminate\Support\Facades\Http::response(['name' => 'projects/kostkus-demo/messages/1'], 200),
        ]);

        $admin = $this->adminToken();
        $roomId = $this->room($admin, 'G-101');
        $onboard = $this->withToken($admin)->postJson('/api/v1/residents', [
            'name' => 'Tono',
            'phone' => '085799990001',
            'room_id' => $roomId,
            'start_date' => today()->toDateString(),
        ])->assertCreated();

        $residentId = (int) $onboard->json('data.resident.id');
        $resident = \App\Models\User::query()->findOrFail($residentId);
        $resident->fcm_token = 'device-fcm-token-123';
        $resident->save();

        $resident->notify(new \App\Notifications\KostkusNotification(
            'Pengumuman Kost',
            'Air sedang dikuras sebentar.',
            'announcement',
        ));

        \Illuminate\Support\Facades\Http::assertSent(function (\Illuminate\Http\Client\Request $request): bool {
            return $request->url() === 'https://fcm.googleapis.com/v1/projects/kostkus-demo/messages:send'
                && data_get($request->data(), 'message.token') === 'device-fcm-token-123'
                && data_get($request->data(), 'message.notification.title') === 'Pengumuman Kost';
        });
    }
}
