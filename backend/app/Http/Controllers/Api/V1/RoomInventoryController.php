<?php

namespace App\Http\Controllers\Api\V1;

use App\Http\Controllers\Controller;
use App\Http\Resources\RoomInventoryResource;
use App\Models\Complaint;
use App\Models\Expense;
use App\Models\InventoryLog;
use App\Models\Room;
use App\Models\RoomInventory;
use App\Models\User;
use App\Support\ApiResponse;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;

class RoomInventoryController extends Controller
{
    public function index(Request $request, Room $room): JsonResponse
    {
        /** @var User $user */
        $user = $request->user();

        if ($user->isPenghuni() && $user->activeLease?->room_id !== $room->id) {
            abort(404);
        }

        $items = $room->inventories()->orderBy('item_name')->get();

        return ApiResponse::success(RoomInventoryResource::collection($items)->resolve());
    }

    public function store(Request $request, Room $room): JsonResponse
    {
        $validated = $request->validate([
            'item_name' => ['required', 'string', 'max:100'],
            'brand_or_code' => ['nullable', 'string', 'max:80'],
            'quantity' => ['sometimes', 'integer', 'min:1'],
            'condition' => ['sometimes', 'in:baik,perlu_servis,rusak'],
            'last_checked_at' => ['nullable', 'date'],
            'notes' => ['nullable', 'string'],
        ]);

        $inventory = DB::transaction(function () use ($room, $validated, $request): RoomInventory {
            $item = RoomInventory::query()->create([
                'room_id' => $room->id,
                'item_name' => $validated['item_name'],
                'brand_or_code' => $validated['brand_or_code'] ?? null,
                'quantity' => $validated['quantity'] ?? 1,
                'condition' => $validated['condition'] ?? 'baik',
                'last_checked_at' => $validated['last_checked_at'] ?? today()->toDateString(),
                'notes' => $validated['notes'] ?? null,
            ]);

            InventoryLog::query()->create([
                'room_inventory_id' => $item->id,
                'action' => 'ditambahkan',
                'description' => 'Inventaris awal ditambahkan.',
                'cost' => 0,
                'performed_by' => $request->user()?->id,
                'created_at' => now(),
            ]);

            return $item;
        });

        return ApiResponse::success((new RoomInventoryResource($inventory))->resolve(), 'Inventaris kamar ditambahkan.', 201);
    }

    public function update(Request $request, RoomInventory $inventory): JsonResponse
    {
        $validated = $request->validate([
            'item_name' => ['sometimes', 'string', 'max:100'],
            'brand_or_code' => ['nullable', 'string', 'max:80'],
            'quantity' => ['sometimes', 'integer', 'min:1'],
            'condition' => ['sometimes', 'in:baik,perlu_servis,rusak'],
            'last_checked_at' => ['nullable', 'date'],
            'notes' => ['nullable', 'string'],
        ]);

        $inventory->fill($validated)->save();

        return ApiResponse::success((new RoomInventoryResource($inventory))->resolve(), 'Inventaris diperbarui.');
    }

    public function destroy(Request $request, RoomInventory $inventory): JsonResponse
    {
        DB::transaction(function () use ($inventory, $request): void {
            InventoryLog::query()->create([
                'room_inventory_id' => $inventory->id,
                'action' => 'dihapus',
                'description' => 'Inventaris dihapus dari daftar kamar.',
                'cost' => 0,
                'performed_by' => $request->user()?->id,
                'created_at' => now(),
            ]);

            $inventory->delete();
        });

        return ApiResponse::success(null, 'Inventaris dihapus.');
    }

    public function logs(RoomInventory $inventory): JsonResponse
    {
        $inventory->load('logs');

        return ApiResponse::success((new RoomInventoryResource($inventory))->resolve());
    }

    public function storeLog(Request $request, RoomInventory $inventory): JsonResponse
    {
        $validated = $request->validate([
            'action' => ['required', 'in:ditambahkan,diperbaiki,diganti,dihapus'],
            'description' => ['required', 'string'],
            'cost' => ['sometimes', 'integer', 'min:0'],
            'complaint_id' => ['nullable', 'integer', 'exists:complaints,id'],
            'condition' => ['sometimes', 'in:baik,perlu_servis,rusak'],
            'record_expense' => ['sometimes', 'boolean'],
        ]);

        if (! empty($validated['complaint_id'])) {
            $sameRoom = Complaint::query()
                ->whereKey($validated['complaint_id'])
                ->where('room_id', $inventory->room_id)
                ->exists();

            if (! $sameRoom) {
                return ApiResponse::error('Data tidak valid.', 'VALIDATION_ERROR', 422, [
                    'complaint_id' => ['Laporan kendala tidak berasal dari kamar yang sama.'],
                ]);
            }
        }

        $recordExpense = $request->boolean('record_expense', true);

        $log = DB::transaction(function () use ($inventory, $validated, $request, $recordExpense): InventoryLog {
            if (isset($validated['condition'])) {
                $inventory->condition = $validated['condition'];
                $inventory->last_checked_at = today();
                $inventory->save();
            }

            $cost = (int) ($validated['cost'] ?? 0);

            if ($cost > 0 && $recordExpense) {
                $inventory->loadMissing('room');
                $roomLabel = $inventory->room?->room_number ?? (string) $inventory->room_id;
                Expense::query()->create([
                    'category' => 'perbaikan',
                    'amount' => $cost,
                    'spent_at' => today()->toDateString(),
                    'description' => mb_strimwidth("Inventaris Kamar {$roomLabel} ({$inventory->item_name}): {$validated['description']}", 0, 255, '...'),
                    'created_by' => $request->user()?->id,
                ]);
            }

            return InventoryLog::query()->create([
                'room_inventory_id' => $inventory->id,
                'complaint_id' => $validated['complaint_id'] ?? null,
                'action' => $validated['action'],
                'description' => $validated['description'],
                'cost' => $cost,
                'performed_by' => $request->user()?->id,
                'created_at' => now(),
            ]);
        });

        return ApiResponse::success([
            'id' => $log->id,
            'action' => $log->action,
            'description' => $log->description,
            'cost' => $log->cost,
            'created_at' => $log->created_at?->toIso8601String(),
        ], 'Log inventaris dicatat.', 201);
    }
}
