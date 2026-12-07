package id.kostkus.app.data.model

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T?,
)

data class PaginatedResponse<T>(
    val success: Boolean,
    val message: String,
    val data: List<T>,
    val meta: PaginationMeta?,
)

data class PaginationMeta(
    @SerializedName("current_page") val currentPage: Int,
    @SerializedName("per_page") val perPage: Int,
    val total: Int,
    @SerializedName("last_page") val lastPage: Int,
)

data class ApiErrorBody(
    val success: Boolean = false,
    val message: String? = null,
    val code: String? = null,
    val errors: Map<String, List<String>>? = null,
)

// Auth
data class LoginRequest(
    val login: String,
    val password: String,
    @SerializedName("device_name") val deviceName: String = "android",
)

data class LoginData(
    val token: String,
    val role: String,
    @SerializedName("must_change_password") val mustChangePassword: Boolean,
    val user: MeDto,
)

data class ChangePasswordRequest(
    @SerializedName("current_password") val currentPassword: String,
    val password: String,
    @SerializedName("password_confirmation") val passwordConfirmation: String,
)

data class MeDto(
    val id: Long,
    val name: String,
    val phone: String,
    val email: String?,
    val role: String,
    @SerializedName("is_active") val isActive: Boolean,
    @SerializedName("must_change_password") val mustChangePassword: Boolean,
    val profile: ResidentProfileDto?,
    @SerializedName("active_lease") val activeLease: ActiveLeaseBriefDto?,
)

data class ActiveLeaseBriefDto(
    val id: Long,
    @SerializedName("start_date") val startDate: String?,
    @SerializedName("monthly_price") val monthlyPrice: Long,
    @SerializedName("billing_day") val billingDay: Int,
    @SerializedName("deposit_amount") val depositAmount: Long? = null,
    val room: RoomShortDto?,
)

data class RoomShortDto(
    val id: Long,
    @SerializedName("room_number") val roomNumber: String,
    val floor: Int? = null,
    val type: String? = null,
    val facilities: String? = null,
)

data class UserShortDto(
    val id: Long,
    val name: String,
    val phone: String? = null,
)

// Dashboard
data class PengelolaDashboardDto(
    @SerializedName("kost_name") val kostName: String? = null,
    val rooms: RoomSummaryCountsDto,
    @SerializedName("room_list") val roomList: List<RoomDto>? = null,
    @SerializedName("payment_summary") val paymentSummary: PaymentSummaryDto? = null,
    val announcements: List<AnnouncementDto>? = null,
    val finance: FinanceDashboardDto,
    val queues: QueueCountsDto,
)

data class RoomSummaryCountsDto(
    val total: Int,
    val terisi: Int,
    val tersedia: Int,
    val perbaikan: Int,
)

data class FinanceDashboardDto(
    @SerializedName("pending_verification_count") val pendingVerificationCount: Int,
    @SerializedName("overdue_count") val overdueCount: Int,
    @SerializedName("due_soon_payments") val dueSoonPayments: List<PaymentDto>,
)

data class QueueCountsDto(
    @SerializedName("active_complaints_count") val activeComplaintsCount: Int,
    @SerializedName("pending_cctv_requests_count") val pendingCctvRequestsCount: Int,
    @SerializedName("uncollected_packages_count") val uncollectedPackagesCount: Int,
)

data class PenghuniDashboardDto(
    val settings: SettingsDto? = null,
    val announcements: List<AnnouncementDto>? = null,
    @SerializedName("active_lease") val activeLease: ActiveLeaseBriefDto?,
    @SerializedName("current_payment") val currentPayment: PaymentDto?,
    val counts: PenghuniCountsDto,
)

data class PenghuniCountsDto(
    @SerializedName("uncollected_packages") val uncollectedPackages: Int,
    @SerializedName("active_complaints") val activeComplaints: Int,
    @SerializedName("unread_notifications") val unreadNotifications: Int,
)

// Settings
data class BankAccountDto(
    val bank: String,
    val number: String,
    val holder: String,
)

data class SettingsDto(
    @SerializedName("kost_name") val kostName: String,
    @SerializedName("kost_address") val kostAddress: String,
    @SerializedName("kost_latitude") val kostLatitude: Double? = null,
    @SerializedName("kost_longitude") val kostLongitude: Double? = null,
    @SerializedName("bank_accounts") val bankAccounts: List<BankAccountDto>,
    @SerializedName("billing_day") val billingDay: Int,
    @SerializedName("late_fee_percent") val lateFeePercent: Int,
    @SerializedName("deposit_amount") val depositAmount: Long? = null,
    @SerializedName("invoice_lead_days") val invoiceLeadDays: Int? = null,
    @SerializedName("ktp_retention_months") val ktpRetentionMonths: Int? = null,
)

// Rooms
data class RoomDto(
    val id: Long,
    @SerializedName("room_number") val roomNumber: String,
    val floor: Int,
    val type: String,
    @SerializedName("monthly_price") val monthlyPrice: Long,
    val facilities: String?,
    val status: String,
    @SerializedName("active_lease") val activeLease: RoomActiveLeaseDto?,
)

data class RoomActiveLeaseDto(
    val id: Long,
    @SerializedName("start_date") val startDate: String?,
    @SerializedName("monthly_price") val monthlyPrice: Long,
    @SerializedName("billing_day") val billingDay: Int,
    val resident: UserShortDto?,
)

data class UpsertRoomRequest(
    @SerializedName("room_number") val roomNumber: String,
    val floor: Int,
    val type: String,
    @SerializedName("monthly_price") val monthlyPrice: Long,
    val facilities: String?,
    val status: String? = null,
)

// Residents & Leases
data class ResidentProfileDto(
    @SerializedName("ktp_number") val ktpNumber: String? = null,
    @SerializedName("has_ktp_image") val hasKtpImage: Boolean = false,
    @SerializedName("emergency_contact_name") val emergencyContactName: String? = null,
    @SerializedName("emergency_contact_phone") val emergencyContactPhone: String? = null,
    val notes: String? = null,
)

data class ResidentDto(
    val id: Long,
    val name: String,
    val phone: String,
    val email: String?,
    @SerializedName("is_active") val isActive: Boolean,
    @SerializedName("must_change_password") val mustChangePassword: Boolean,
    val profile: ResidentProfileDto?,
    @SerializedName("active_lease") val activeLease: LeaseDto?,
)

data class OnboardResidentResultDto(
    val resident: ResidentDto,
    @SerializedName("initial_password") val initialPassword: String,
    @SerializedName("first_payment") val firstPayment: PaymentDto,
)

data class SignedUrlDto(
    val url: String,
    @SerializedName("expires_in_minutes") val expiresInMinutes: Int,
)

data class ResetPasswordRequest(
    @SerializedName("must_change_password") val mustChangePassword: Boolean = true,
)

data class ResetPasswordResultDto(
    @SerializedName("temporary_password") val temporaryPassword: String,
    @SerializedName("must_change_password") val mustChangePassword: Boolean = true,
)

data class LeaseDto(
    val id: Long,
    @SerializedName("user_id") val userId: Long,
    @SerializedName("room_id") val roomId: Long,
    @SerializedName("start_date") val startDate: String?,
    @SerializedName("end_date") val endDate: String?,
    @SerializedName("monthly_price") val monthlyPrice: Long,
    @SerializedName("billing_day") val billingDay: Int,
    @SerializedName("deposit_amount") val depositAmount: Long,
    @SerializedName("deposit_returned_amount") val depositReturnedAmount: Long?,
    @SerializedName("deposit_deduction_notes") val depositDeductionNotes: String?,
    val status: String,
    val notes: String?,
    val room: RoomShortDto?,
    val resident: UserShortDto?,
)

data class MoveRoomRequest(
    @SerializedName("new_room_id") val newRoomId: Long,
    @SerializedName("move_date") val moveDate: String,
    @SerializedName("monthly_price") val monthlyPrice: Long? = null,
)

data class CheckoutRequest(
    @SerializedName("end_date") val endDate: String,
    @SerializedName("deposit_returned_amount") val depositReturnedAmount: Long,
    @SerializedName("deposit_deduction_notes") val depositDeductionNotes: String? = null,
    val force: Boolean = false,
)

data class UpdateResidentRequest(
    val name: String,
    val phone: String,
    val email: String? = null,
    @SerializedName("ktp_number") val ktpNumber: String? = null,
    @SerializedName("emergency_contact_name") val emergencyContactName: String? = null,
    @SerializedName("emergency_contact_phone") val emergencyContactPhone: String? = null,
    val notes: String? = null,
)

data class CreateLeaseRequest(
    @SerializedName("user_id") val userId: Long,
    @SerializedName("room_id") val roomId: Long,
    @SerializedName("start_date") val startDate: String,
    @SerializedName("monthly_price") val monthlyPrice: Long? = null,
    @SerializedName("deposit_paid") val depositPaid: Boolean = true,
    val notes: String? = null,
)

data class CreateLeaseResultDto(
    val lease: LeaseDto,
    @SerializedName("first_payment") val firstPayment: PaymentDto,
)

// Payments
data class PaymentDto(
    val id: Long,
    @SerializedName("lease_id") val leaseId: Long,
    @SerializedName("user_id") val userId: Long,
    @SerializedName("room_id") val roomId: Long,
    @SerializedName("invoice_number") val invoiceNumber: String?,
    @SerializedName("billing_month") val billingMonth: Int,
    @SerializedName("billing_year") val billingYear: Int,
    val amount: Long,
    @SerializedName("late_fee") val lateFee: Long,
    val total: Long,
    @SerializedName("due_date") val dueDate: String?,
    @SerializedName("is_overdue") val isOverdue: Boolean,
    @SerializedName("payment_method") val paymentMethod: String?,
    @SerializedName("paid_at") val paidAt: String?,
    val status: String,
    val notes: String?,
    val room: RoomShortDto?,
    val resident: UserShortDto?,
    val proofs: List<PaymentProofDto>? = null,
)

data class PaymentProofDto(
    val id: Long,
    @SerializedName("payment_id") val paymentId: Long,
    @SerializedName("image_url") val imageUrl: String?,
    val note: String?,
    val status: String,
    @SerializedName("rejection_reason") val rejectionReason: String?,
    @SerializedName("created_at") val createdAt: String?,
)

data class VerifyPaymentRequest(
    val action: String,
    @SerializedName("rejection_reason") val rejectionReason: String? = null,
)

data class GenerateInvoicesRequest(
    val month: Int,
    val year: Int,
)

data class PaymentSummaryDto(
    val month: Int,
    val year: Int,
    @SerializedName("total_billed") val totalBilled: Long,
    @SerializedName("total_paid") val totalPaid: Long,
    @SerializedName("total_unpaid") val totalUnpaid: Long,
    @SerializedName("total_late_fees") val totalLateFees: Long,
    val counts: Map<String, Int>,
)

data class ReceiptDto(
    @SerializedName("kost_name") val kostName: String,
    @SerializedName("kost_address") val kostAddress: String,
    @SerializedName("invoice_number") val invoiceNumber: String?,
    @SerializedName("resident_name") val residentName: String?,
    @SerializedName("room_number") val roomNumber: String?,
    val period: String,
    val amount: Long,
    @SerializedName("late_fee") val lateFee: Long,
    val total: Long,
    @SerializedName("payment_method") val paymentMethod: String?,
    @SerializedName("paid_at") val paidAt: String?,
    @SerializedName("verified_by") val verifiedBy: String?,
)

// Complaints
data class ComplaintDto(
    val id: Long,
    @SerializedName("user_id") val userId: Long,
    @SerializedName("room_id") val roomId: Long,
    val category: String,
    val title: String,
    val description: String,
    @SerializedName("photo_url") val photoUrl: String?,
    val status: String,
    @SerializedName("scheduled_at") val scheduledAt: String?,
    @SerializedName("technician_notes") val technicianNotes: String?,
    @SerializedName("resolution_photo_url") val resolutionPhotoUrl: String?,
    @SerializedName("resolved_at") val resolvedAt: String?,
    val room: RoomShortDto?,
    val resident: UserShortDto?,
    @SerializedName("created_at") val createdAt: String?,
)

data class ScheduleComplaintRequest(
    @SerializedName("scheduled_at") val scheduledAt: String,
    @SerializedName("technician_notes") val technicianNotes: String? = null,
)

// Notifications
data class NotificationItemDto(
    val id: String,
    val data: NotificationPayloadDto,
    @SerializedName("read_at") val readAt: String?,
    @SerializedName("created_at") val createdAt: String?,
)

data class NotificationPayloadDto(
    val title: String?,
    val body: String?,
    val category: String?,
)

// Packages
data class PackageDto(
    val id: Long,
    @SerializedName("user_id") val userId: Long,
    @SerializedName("room_id") val roomId: Long,
    @SerializedName("courier_name") val courierName: String,
    @SerializedName("tracking_number") val trackingNumber: String?,
    @SerializedName("photo_url") val photoUrl: String?,
    val notes: String?,
    val status: String,
    @SerializedName("received_at") val receivedAt: String?,
    @SerializedName("picked_up_at") val pickedUpAt: String?,
    @SerializedName("picked_up_by_name") val pickedUpByName: String?,
    val room: RoomShortDto?,
    val resident: UserShortDto?,
)

data class PickupPackageRequest(
    @SerializedName("picked_up_by_name") val pickedUpByName: String? = null,
)

// Inventories
data class InventoryLogDto(
    val id: Long,
    @SerializedName("complaint_id") val complaintId: Long? = null,
    val action: String,
    val description: String,
    val cost: Long = 0,
    @SerializedName("created_at") val createdAt: String? = null,
)

data class RoomInventoryDto(
    val id: Long,
    @SerializedName("room_id") val roomId: Long,
    @SerializedName("item_name") val itemName: String,
    @SerializedName("brand_or_code") val brandOrCode: String?,
    val quantity: Int,
    val condition: String,
    @SerializedName("last_checked_at") val lastCheckedAt: String?,
    val notes: String?,
    val logs: List<InventoryLogDto>? = null,
)

data class UpsertInventoryRequest(
    @SerializedName("item_name") val itemName: String,
    @SerializedName("brand_or_code") val brandOrCode: String? = null,
    val quantity: Int = 1,
    val condition: String = "baik",
    val notes: String? = null,
)

data class CreateInventoryLogRequest(
    val action: String,
    val description: String,
    val cost: Long = 0,
    val condition: String? = null,
    @SerializedName("complaint_id") val complaintId: Long? = null,
    @SerializedName("record_expense") val recordExpense: Boolean = true,
)

// CCTV
data class CctvRequestDto(
    val id: Long,
    @SerializedName("user_id") val userId: Long,
    @SerializedName("room_id") val roomId: Long,
    @SerializedName("incident_date") val incidentDate: String?,
    @SerializedName("time_range_start") val timeRangeStart: String,
    @SerializedName("time_range_end") val timeRangeEnd: String,
    @SerializedName("camera_area") val cameraArea: String,
    val reason: String,
    val status: String,
    @SerializedName("footage_url") val footageUrl: String?,
    @SerializedName("footage_expires_at") val footageExpiresAt: String?,
    @SerializedName("is_footage_expired") val isFootageExpired: Boolean,
    @SerializedName("admin_notes") val adminNotes: String?,
    val room: RoomShortDto?,
    val resident: UserShortDto?,
    @SerializedName("created_at") val createdAt: String?,
)

data class CreateCctvRequest(
    @SerializedName("incident_date") val incidentDate: String,
    @SerializedName("time_range_start") val timeRangeStart: String,
    @SerializedName("time_range_end") val timeRangeEnd: String,
    @SerializedName("camera_area") val cameraArea: String,
    val reason: String,
)

data class ProcessCctvRequest(
    val action: String,
    @SerializedName("footage_url") val footageUrl: String? = null,
    @SerializedName("footage_expires_at") val footageExpiresAt: String? = null,
    @SerializedName("admin_notes") val adminNotes: String? = null,
)

// Finance & Expenses
data class FinancialReportDto(
    val month: Int,
    val year: Int,
    @SerializedName("total_income") val totalIncome: Long,
    @SerializedName("total_expenses") val totalExpenses: Long,
    @SerializedName("net_income") val netIncome: Long,
    @SerializedName("expenses_by_category") val expensesByCategory: Map<String, Long>,
)

// Announcements
data class AnnouncementDto(
    val id: Long,
    val title: String,
    val body: String,
    @SerializedName("created_at") val createdAt: String?,
)

data class CreateAnnouncementRequest(
    val title: String,
    val body: String,
)

// Expenses
data class ExpenseDto(
    val id: Long,
    val category: String,
    val amount: Long,
    @SerializedName("spent_at") val spentAt: String?,
    val description: String,
    @SerializedName("receipt_url") val receiptUrl: String? = null,
)

data class CreateExpenseRequest(
    val category: String,
    val amount: Long,
    @SerializedName("spent_at") val spentAt: String,
    val description: String,
)
