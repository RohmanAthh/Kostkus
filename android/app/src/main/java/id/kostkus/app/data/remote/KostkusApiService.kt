package id.kostkus.app.data.remote

import id.kostkus.app.data.model.ApiResponse
import id.kostkus.app.data.model.AnnouncementDto
import id.kostkus.app.data.model.CreateAnnouncementRequest
import id.kostkus.app.data.model.CreateExpenseRequest
import id.kostkus.app.data.model.CreateInventoryLogRequest
import id.kostkus.app.data.model.CreateLeaseRequest
import id.kostkus.app.data.model.CreateLeaseResultDto
import id.kostkus.app.data.model.ExpenseDto
import id.kostkus.app.data.model.InventoryLogDto
import okhttp3.ResponseBody
import retrofit2.http.Streaming
import id.kostkus.app.data.model.CctvRequestDto
import id.kostkus.app.data.model.ChangePasswordRequest
import id.kostkus.app.data.model.CheckoutRequest
import id.kostkus.app.data.model.ComplaintDto
import id.kostkus.app.data.model.CreateCctvRequest
import id.kostkus.app.data.model.FinancialReportDto
import id.kostkus.app.data.model.GenerateInvoicesRequest
import id.kostkus.app.data.model.LeaseDto
import id.kostkus.app.data.model.LoginData
import id.kostkus.app.data.model.LoginRequest
import id.kostkus.app.data.model.MeDto
import id.kostkus.app.data.model.MoveRoomRequest
import id.kostkus.app.data.model.NotificationItemDto
import id.kostkus.app.data.model.OnboardResidentResultDto
import id.kostkus.app.data.model.PackageDto
import id.kostkus.app.data.model.PaginatedResponse
import id.kostkus.app.data.model.PaymentDto
import id.kostkus.app.data.model.PaymentProofDto
import id.kostkus.app.data.model.PaymentSummaryDto
import id.kostkus.app.data.model.PengelolaDashboardDto
import id.kostkus.app.data.model.PenghuniDashboardDto
import id.kostkus.app.data.model.PickupPackageRequest
import id.kostkus.app.data.model.ProcessCctvRequest
import id.kostkus.app.data.model.ReceiptDto
import id.kostkus.app.data.model.ResetPasswordRequest
import id.kostkus.app.data.model.ResetPasswordResultDto
import id.kostkus.app.data.model.ResidentDto
import id.kostkus.app.data.model.RoomDto
import id.kostkus.app.data.model.RoomInventoryDto
import id.kostkus.app.data.model.ScheduleComplaintRequest
import id.kostkus.app.data.model.SettingsDto
import id.kostkus.app.data.model.SignedUrlDto
import id.kostkus.app.data.model.UpdateResidentRequest
import id.kostkus.app.data.model.UpsertInventoryRequest
import id.kostkus.app.data.model.UpsertRoomRequest
import id.kostkus.app.data.model.VerifyPaymentRequest
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.PartMap
import retrofit2.http.Path
import retrofit2.http.Query

interface KostkusApiService {

    // Autentikasi & Profil
    @POST("login")
    suspend fun login(@Body body: LoginRequest): ApiResponse<LoginData>

    @POST("logout")
    suspend fun logout(): ApiResponse<Unit>

    @GET("me")
    suspend fun me(): ApiResponse<MeDto>

    @PATCH("me/password")
    suspend fun changePassword(@Body body: ChangePasswordRequest): ApiResponse<Map<String, Boolean>>

    @PATCH("me/fcm-token")
    suspend fun updateFcmToken(@Body body: Map<String, String>): ApiResponse<Unit>

    // Dashboard & Pengaturan
    @GET("dashboard")
    suspend fun pengelolaDashboard(): ApiResponse<PengelolaDashboardDto>

    @GET("dashboard")
    suspend fun penghuniDashboard(): ApiResponse<PenghuniDashboardDto>

    @GET("settings")
    suspend fun getSettings(): ApiResponse<SettingsDto>

    @PATCH("settings")
    suspend fun updateSettings(@Body body: Map<String, @JvmSuppressWildcards Any>): ApiResponse<SettingsDto>

    // Notifikasi
    @GET("notifications")
    suspend fun getNotifications(
        @Query("unread") unread: Boolean? = null,
        @Query("page") page: Int = 1,
    ): PaginatedResponse<NotificationItemDto>

    @PATCH("notifications/{id}/read")
    suspend fun markNotificationRead(@Path("id") id: String): ApiResponse<Map<String, String?>>

    @PATCH("notifications/read-all")
    suspend fun markAllNotificationsRead(): ApiResponse<Unit>

    // Kamar (@Query filter + @Path detail)
    @GET("rooms")
    suspend fun getRooms(
        @Query("status") status: String? = null,
        @Query("floor") floor: Int? = null,
        @Query("search") search: String? = null,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 50,
    ): PaginatedResponse<RoomDto>

    @POST("rooms")
    suspend fun createRoom(@Body body: UpsertRoomRequest): ApiResponse<RoomDto>

    @GET("rooms/{id}")
    suspend fun getRoomDetail(@Path("id") roomId: Long): ApiResponse<RoomDto>

    @PATCH("rooms/{id}")
    suspend fun updateRoom(
        @Path("id") roomId: Long,
        @Body body: UpsertRoomRequest,
    ): ApiResponse<RoomDto>

    @DELETE("rooms/{id}")
    suspend fun deleteRoom(@Path("id") roomId: Long): ApiResponse<Unit>

    @GET("rooms/{id}/leases")
    suspend fun getRoomLeases(@Path("id") roomId: Long): PaginatedResponse<LeaseDto>

    @GET("rooms/{id}/complaints")
    suspend fun getRoomComplaints(@Path("id") roomId: Long): PaginatedResponse<ComplaintDto>

    // Penghuni & Kontrak
    @GET("residents")
    suspend fun getResidents(
        @Query("is_active") isActive: Boolean? = null,
        @Query("search") search: String? = null,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 50,
    ): PaginatedResponse<ResidentDto>

    @Multipart
    @POST("residents")
    suspend fun onboardResident(
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part ktpImage: MultipartBody.Part? = null,
    ): ApiResponse<OnboardResidentResultDto>

    @GET("residents/{id}")
    suspend fun getResidentDetail(@Path("id") residentId: Long): ApiResponse<ResidentDto>

    @PATCH("residents/{id}")
    suspend fun updateResident(
        @Path("id") residentId: Long,
        @Body body: UpdateResidentRequest,
    ): ApiResponse<ResidentDto>

    @Multipart
    @POST("residents/{id}/ktp")
    suspend fun uploadResidentKtp(
        @Path("id") residentId: Long,
        @Part ktpImage: MultipartBody.Part,
    ): ApiResponse<SignedUrlDto>

    @GET("residents/{id}/ktp")
    suspend fun getResidentKtpSignedUrl(@Path("id") residentId: Long): ApiResponse<SignedUrlDto>

    @POST("residents/{id}/reset-password")
    suspend fun resetResidentPassword(
        @Path("id") residentId: Long,
        @Body body: ResetPasswordRequest = ResetPasswordRequest(),
    ): ApiResponse<ResetPasswordResultDto>

    @GET("residents/{id}/leases")
    suspend fun getResidentLeases(@Path("id") residentId: Long): PaginatedResponse<LeaseDto>

    @POST("leases")
    suspend fun createLease(@Body body: CreateLeaseRequest): ApiResponse<CreateLeaseResultDto>

    @GET("leases/{id}")
    suspend fun getLeaseDetail(@Path("id") leaseId: Long): ApiResponse<LeaseDto>

    @POST("leases/{id}/move")
    suspend fun moveLease(
        @Path("id") leaseId: Long,
        @Body body: MoveRoomRequest,
    ): ApiResponse<LeaseDto>

    @POST("leases/{id}/checkout")
    suspend fun checkoutLease(
        @Path("id") leaseId: Long,
        @Body body: CheckoutRequest,
    ): ApiResponse<LeaseDto>

    // Keuangan & Pembayaran
    @GET("payments")
    suspend fun getPayments(
        @Query("month") month: Int? = null,
        @Query("year") year: Int? = null,
        @Query("status") status: String? = null,
        @Query("overdue") overdue: Boolean? = null,
        @Query("room_id") roomId: Long? = null,
        @Query("page") page: Int = 1,
        @Query("search") search: String? = null,
    ): PaginatedResponse<PaymentDto>

    // Pengumuman
    @GET("announcements")
    suspend fun getAnnouncements(@Query("page") page: Int = 1): PaginatedResponse<AnnouncementDto>

    @POST("announcements")
    suspend fun createAnnouncement(@Body body: CreateAnnouncementRequest): ApiResponse<AnnouncementDto>

    @DELETE("announcements/{id}")
    suspend fun deleteAnnouncement(@Path("id") id: Long): ApiResponse<Unit>

    // Pengeluaran & ekspor
    @GET("expenses")
    suspend fun getExpenses(
        @Query("month") month: Int,
        @Query("year") year: Int,
        @Query("per_page") perPage: Int = 50,
    ): PaginatedResponse<ExpenseDto>

    @POST("expenses")
    suspend fun createExpense(@Body body: CreateExpenseRequest): ApiResponse<ExpenseDto>

    @Multipart
    @POST("expenses")
    suspend fun createExpenseMultipart(
        @Part("category") category: RequestBody,
        @Part("amount") amount: RequestBody,
        @Part("spent_at") spentAt: RequestBody,
        @Part("description") description: RequestBody,
        @Part receipt: MultipartBody.Part? = null,
    ): ApiResponse<ExpenseDto>

    @Streaming
    @GET("reports/financial/export")
    suspend fun exportFinancialReport(
        @Query("month") month: Int,
        @Query("year") year: Int,
    ): ResponseBody

    @GET("payments/{id}")
    suspend fun getPaymentDetail(@Path("id") paymentId: Long): ApiResponse<PaymentDto>

    @GET("payments/summary")
    suspend fun getPaymentSummary(
        @Query("month") month: Int,
        @Query("year") year: Int,
    ): ApiResponse<PaymentSummaryDto>

    @POST("payments/generate")
    suspend fun generateMonthlyInvoices(@Body body: GenerateInvoicesRequest): ApiResponse<Map<String, String>>

    @Multipart
    @POST("payments/{id}/proofs")
    suspend fun uploadPaymentProof(
        @Path("id") paymentId: Long,
        @Part image: MultipartBody.Part,
        @Part("note") note: RequestBody? = null,
    ): ApiResponse<PaymentProofDto>

    @POST("payments/{id}/verify")
    suspend fun verifyPayment(
        @Path("id") paymentId: Long,
        @Body body: VerifyPaymentRequest,
    ): ApiResponse<PaymentDto>

    @POST("payments/{id}/cash")
    suspend fun recordCashPayment(
        @Path("id") paymentId: Long,
        @Body body: Map<String, String> = emptyMap(),
    ): ApiResponse<PaymentDto>

    @PATCH("payments/{id}/waive-late-fee")
    suspend fun waiveLateFee(@Path("id") paymentId: Long): ApiResponse<PaymentDto>

    @GET("payments/{id}/receipt")
    suspend fun getPaymentReceipt(@Path("id") paymentId: Long): ApiResponse<ReceiptDto>

    // Kendala Kamar
    @GET("complaints")
    suspend fun getComplaints(
        @Query("status") status: String? = null,
        @Query("category") category: String? = null,
        @Query("room_id") roomId: Long? = null,
        @Query("page") page: Int = 1,
    ): PaginatedResponse<ComplaintDto>

    @Multipart
    @POST("complaints")
    suspend fun createComplaint(
        @Part("category") category: RequestBody,
        @Part("title") title: RequestBody,
        @Part("description") description: RequestBody,
        @Part photo: MultipartBody.Part? = null,
    ): ApiResponse<ComplaintDto>

    @PATCH("complaints/{id}/schedule")
    suspend fun scheduleComplaint(
        @Path("id") complaintId: Long,
        @Body body: ScheduleComplaintRequest,
    ): ApiResponse<ComplaintDto>

    @PATCH("complaints/{id}/start")
    suspend fun startComplaint(@Path("id") complaintId: Long): ApiResponse<ComplaintDto>

    @Multipart
    @POST("complaints/{id}/resolve")
    suspend fun resolveComplaint(
        @Path("id") complaintId: Long,
        @Part("technician_notes") technicianNotes: RequestBody? = null,
        @Part resolutionPhoto: MultipartBody.Part? = null,
    ): ApiResponse<ComplaintDto>

    @PATCH("complaints/{id}/cancel")
    suspend fun cancelComplaint(@Path("id") complaintId: Long): ApiResponse<ComplaintDto>

    // Paket
    @GET("packages")
    suspend fun getPackages(
        @Query("status") status: String? = null,
        @Query("page") page: Int = 1,
    ): PaginatedResponse<PackageDto>

    @Multipart
    @POST("packages")
    suspend fun createPackage(
        @Part("user_id") userId: RequestBody,
        @Part("courier_name") courierName: RequestBody,
        @Part("tracking_number") trackingNumber: RequestBody? = null,
        @Part("notes") notes: RequestBody? = null,
        @Part photo: MultipartBody.Part? = null,
    ): ApiResponse<PackageDto>

    @PATCH("packages/{id}/pickup")
    suspend fun pickupPackage(
        @Path("id") packageId: Long,
        @Body body: PickupPackageRequest,
    ): ApiResponse<PackageDto>

    // Inventaris Kamar
    @GET("rooms/{id}/inventories")
    suspend fun getRoomInventories(@Path("id") roomId: Long): ApiResponse<List<RoomInventoryDto>>

    @POST("rooms/{id}/inventories")
    suspend fun createRoomInventory(
        @Path("id") roomId: Long,
        @Body body: UpsertInventoryRequest,
    ): ApiResponse<RoomInventoryDto>

    @PATCH("inventories/{id}")
    suspend fun updateInventory(
        @Path("id") inventoryId: Long,
        @Body body: UpsertInventoryRequest,
    ): ApiResponse<RoomInventoryDto>

    @DELETE("inventories/{id}")
    suspend fun deleteInventory(@Path("id") inventoryId: Long): ApiResponse<Unit>

    @GET("inventories/{id}/logs")
    suspend fun getInventoryLogs(@Path("id") inventoryId: Long): ApiResponse<RoomInventoryDto>

    @POST("inventories/{id}/logs")
    suspend fun createInventoryLog(
        @Path("id") inventoryId: Long,
        @Body body: CreateInventoryLogRequest,
    ): ApiResponse<InventoryLogDto>

    // CCTV
    @GET("cctv-requests")
    suspend fun getCctvRequests(
        @Query("status") status: String? = null,
        @Query("page") page: Int = 1,
    ): PaginatedResponse<CctvRequestDto>

    @POST("cctv-requests")
    suspend fun createCctvRequest(@Body body: CreateCctvRequest): ApiResponse<CctvRequestDto>

    @PATCH("cctv-requests/{id}/process")
    suspend fun processCctvRequest(
        @Path("id") requestId: Long,
        @Body body: ProcessCctvRequest,
    ): ApiResponse<CctvRequestDto>

    // Laporan Keuangan
    @GET("reports/financial")
    suspend fun getFinancialReport(
        @Query("month") month: Int,
        @Query("year") year: Int,
    ): ApiResponse<FinancialReportDto>
}
