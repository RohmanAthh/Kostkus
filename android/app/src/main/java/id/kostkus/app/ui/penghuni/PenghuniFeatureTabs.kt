package id.kostkus.app.ui.penghuni

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.compose.material.icons.outlined.NotificationsActive
import id.kostkus.app.ui.components.rememberPhotoSourceLauncher
import id.kostkus.app.util.rememberPermissionFlow
import id.kostkus.app.worker.BillingReminderScheduler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import id.kostkus.app.AppContainer
import id.kostkus.app.data.model.CctvRequestDto
import id.kostkus.app.data.model.ComplaintDto
import id.kostkus.app.data.model.CreateCctvRequest
import id.kostkus.app.data.model.PackageDto
import id.kostkus.app.data.model.PaymentDto
import id.kostkus.app.data.model.ReceiptDto
import id.kostkus.app.data.remote.ApiErrorParser
import id.kostkus.app.ui.components.AnimatedMessageBanner
import id.kostkus.app.ui.components.AvatarBadge
import id.kostkus.app.ui.components.CardHeaderWithBadge
import id.kostkus.app.ui.components.ConnectionErrorStateView
import id.kostkus.app.ui.components.DigitalReceiptSheet
import id.kostkus.app.ui.components.EmptyStateView
import id.kostkus.app.ui.components.FilterPillRow
import id.kostkus.app.ui.components.ImagePreviewDialog
import id.kostkus.app.ui.components.KostkusBottomSheet
import id.kostkus.app.ui.components.KostkusCleanField
import id.kostkus.app.ui.components.KostkusDateField
import id.kostkus.app.ui.components.KostkusTimeField
import id.kostkus.app.ui.components.KostkusPullToRefreshBox
import id.kostkus.app.ui.components.KostkusSkeletonList
import id.kostkus.app.ui.components.PrimaryNavyButton
import id.kostkus.app.ui.components.SecondaryOutlineButton
import id.kostkus.app.ui.components.SegmentedPillSwitch
import id.kostkus.app.ui.components.SelectablePill
import id.kostkus.app.ui.components.SlideToConfirmButton
import id.kostkus.app.ui.components.StatusTimelineStepper
import id.kostkus.app.ui.components.WhiteSurfaceCard
import id.kostkus.app.ui.theme.HairlineDivider
import id.kostkus.app.ui.theme.HairlineSubtle
import id.kostkus.app.ui.theme.InkNavy900
import id.kostkus.app.ui.theme.KostkusMotion
import id.kostkus.app.ui.theme.KostkusRadii
import id.kostkus.app.ui.theme.KostkusSpace
import id.kostkus.app.ui.theme.MutedInk
import id.kostkus.app.ui.theme.SlateNavy700
import id.kostkus.app.ui.theme.StatusDangerBg
import id.kostkus.app.ui.theme.StatusDangerFg
import id.kostkus.app.ui.theme.SurfaceMuted
import id.kostkus.app.ui.theme.SurfacePure
import id.kostkus.app.ui.theme.rememberReduceMotion
import id.kostkus.app.util.Formatters
import id.kostkus.app.util.ImageCompressor
import id.kostkus.app.util.toPlainTextBody
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.ChronoUnit

@Composable
fun PenghuniPaymentsTab(
    container: AppContainer,
    cache: PenghuniSessionCache,
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var selectedStatus by rememberSaveable { mutableStateOf<String?>(null) }
    val statusKey = selectedStatus ?: "__ALL__"
    val cachedPayments = cache.paymentsByStatus[statusKey]
    val payments = cachedPayments.orEmpty()

    var selectedPayment by remember { mutableStateOf<PaymentDto?>(null) }
    var receipt by remember { mutableStateOf<ReceiptDto?>(null) }
    var previewImageUrl by remember { mutableStateOf<String?>(null) }
    var currentPage by remember(statusKey) { mutableIntStateOf(1) }
    var hasMorePages by remember(statusKey) { mutableStateOf(false) }
    var loadingMore by remember { mutableStateOf(false) }
    var isLoading by remember(statusKey) { mutableStateOf(cachedPayments == null) }
    var isRefreshing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun loadPayments(manualRefresh: Boolean = false, nextPage: Int = 1) {
        val append = nextPage > 1
        if (append) {
            loadingMore = true
        } else if (manualRefresh && cache.paymentsByStatus.containsKey(statusKey)) {
            isRefreshing = true
        } else if (!cache.paymentsByStatus.containsKey(statusKey)) {
            isLoading = true
        }
        errorMessage = null
        scope.launch {
            runCatching { container.api.getPayments(status = selectedStatus, page = nextPage) }
                .onSuccess { resp ->
                    val merged = if (append) {
                        (cache.paymentsByStatus[statusKey].orEmpty() + resp.data).distinctBy { it.id }
                    } else {
                        resp.data
                    }
                    cache.paymentsByStatus[statusKey] = merged
                    currentPage = resp.meta?.currentPage ?: nextPage
                    hasMorePages = resp.meta != null && resp.meta.currentPage < resp.meta.lastPage
                }
                .onFailure { errorMessage = ApiErrorParser.extractMessage(it) }
            isLoading = false
            isRefreshing = false
            loadingMore = false
        }
    }

    LaunchedEffect(statusKey) {
        if (!cache.paymentsByStatus.containsKey(statusKey)) {
            loadPayments()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        FilterPillRow(
            options = listOf(
                null to "Semua",
                "belum_dibayar" to "Belum Bayar",
                "menunggu_verifikasi" to "Menunggu",
                "ditolak" to "Ditolak",
                "lunas" to "Lunas",
            ),
            selectedKey = selectedStatus,
            onSelect = { selectedStatus = it },
        )

        Box(Modifier.padding(horizontal = KostkusSpace.screenHorizontal)) {
            AnimatedMessageBanner(
                message = errorMessage,
                onDismiss = { errorMessage = null },
            )
        }

        if (isLoading && payments.isEmpty()) {
            KostkusSkeletonList(cardCount = 3)
        } else {
            KostkusPullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = { loadPayments(manualRefresh = true) },
            ) {
                if (payments.isEmpty()) {
                    if (!errorMessage.isNullOrBlank()) {
                        ConnectionErrorStateView(
                            errorMessage = errorMessage.orEmpty(),
                            onRetry = { loadPayments() },
                        )
                    } else {
                        EmptyStateView("Belum Ada Tagihan", "Tagihan sewa bulanan Anda akan tampil di sini.")
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = KostkusSpace.screenHorizontal,
                            end = KostkusSpace.screenHorizontal,
                            top = KostkusSpace.xs,
                            bottom = KostkusSpace.xl,
                        ),
                        verticalArrangement = Arrangement.spacedBy(KostkusSpace.md),
                    ) {
                        items(payments, key = { it.id }) { item ->
                            val stepIndex = when (item.status) {
                                "lunas", "ditolak" -> 2
                                "menunggu_verifikasi" -> 1
                                else -> 0
                            }
                            WhiteSurfaceCard(
                                modifier = Modifier.animateItem(),
                                onClick = {
                                    scope.launch {
                                        runCatching { container.api.getPaymentDetail(item.id).data }
                                            .onSuccess { detail -> selectedPayment = detail ?: item }
                                            .onFailure { selectedPayment = item }
                                    }
                                },
                            ) {
                                CardHeaderWithBadge(
                                    title = Formatters.monthYear(item.billingMonth, item.billingYear),
                                    subtitle = "Jatuh tempo ${item.dueDate ?: "-"}",
                                    status = item.status,
                                    isOverdue = item.isOverdue,
                                    leading = {
                                        AvatarBadge(text = "%02d/%02d".format(item.billingMonth, item.billingYear % 100))
                                    },
                                )
                                StatusTimelineStepper(
                                    steps = listOf(
                                        "Terbit",
                                        "Verifikasi",
                                        if (item.status == "ditolak") "Ditolak" else "Lunas",
                                    ),
                                    activeIndex = stepIndex,
                                    isErrorState = item.status == "ditolak" || item.isOverdue,
                                )
                                HorizontalDivider(color = HairlineDivider)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column {
                                        Text("Total Tagihan", style = MaterialTheme.typography.labelMedium, color = MutedInk)
                                        Text(Formatters.rupiah(item.total), style = MaterialTheme.typography.titleLarge, color = InkNavy900)
                                    }
                                    Text(
                                        text = if (item.status == "lunas") "Kwitansi Digital" else "Rincian & Bayar",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SlateNavy700,
                                    )
                                }
                            }
                        }
                        if (hasMorePages) {
                            item {
                                SecondaryOutlineButton(
                                    text = if (loadingMore) "Memuat..." else "Muat Lebih Banyak",
                                    enabled = !loadingMore,
                                    onClick = { loadPayments(nextPage = currentPage + 1) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedPayment?.let { payment ->
        var note by remember { mutableStateOf("") }
        var pickedUri by remember { mutableStateOf<Uri?>(null) }
        var uploading by remember { mutableStateOf(false) }
        var uploadError by remember { mutableStateOf<String?>(null) }
        var pendingDelaySeconds by remember { mutableStateOf<Long?>(null) }
        var reminderStatus by remember { mutableStateOf<String?>(null) }

        val notificationPermissionFlow = rememberPermissionFlow(
            permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                arrayOf(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                emptyArray()
            },
            rationaleTitle = "Izin Notifikasi Pengingat",
            rationaleMessage = "Kostkus menggunakan notifikasi untuk mengingatkan jatuh tempo sewa kamar H-1 pukul 08:00 WIB.",
            settingsMessage = "Izin notifikasi ditolak permanen. Aktifkan di Pengaturan jika ingin menerima pengingat jatuh tempo.",
            onGranted = {
                if (!BillingReminderScheduler.areNotificationsEnabled(context)) {
                    reminderStatus = "Notifikasi dimatikan di Pengaturan HP. Aktifkan notifikasi Kostkus terlebih dahulu."
                    return@rememberPermissionFlow
                }
                val delay = pendingDelaySeconds ?: 5L
                val title = "Pengingat Tagihan ${payment.invoiceNumber ?: "Kostkus"}"
                val msg = "Tagihan ${Formatters.monthYear(payment.billingMonth, payment.billingYear)} sebesar ${Formatters.rupiah(payment.total)} jatuh tempo ${payment.dueDate?.take(10) ?: "-"}."
                BillingReminderScheduler.scheduleReminder(
                    context = context,
                    paymentId = payment.id,
                    title = title,
                    message = msg,
                    delaySeconds = delay,
                )
                reminderStatus = if (delay <= 5L) {
                    "Uji notifikasi dijadwalkan (muncul dalam 5 detik)."
                } else {
                    "Pengingat H-1 pukul 08:00 WIB aktif."
                }
            },
            onDenied = {
                reminderStatus = "Izin notifikasi ditolak. Aplikasi tetap berfungsi normal."
            },
        )

        val picker = rememberPhotoSourceLauncher("Pilih Foto Bukti Transfer") { uri ->
            pickedUri = uri
        }

        KostkusBottomSheet(
            title = payment.invoiceNumber ?: "Rincian Tagihan",
            subtitle = "Periode ${Formatters.monthYear(payment.billingMonth, payment.billingYear)}",
            onDismiss = { if (!uploading) selectedPayment = null },
        ) {
            Surface(
                color = SurfaceMuted,
                shape = KostkusRadii.cell,
                border = BorderStroke(KostkusSpace.hairline, HairlineSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(KostkusSpace.lg),
                    verticalArrangement = Arrangement.spacedBy(KostkusSpace.sm),
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Sewa Kamar Pokok", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                        Text(Formatters.rupiah(payment.amount), style = MaterialTheme.typography.titleMedium, color = InkNavy900)
                    }
                    if (payment.lateFee > 0) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Denda Keterlambatan (10%)", style = MaterialTheme.typography.bodyMedium, color = StatusDangerFg)
                            Text(Formatters.rupiah(payment.lateFee), style = MaterialTheme.typography.titleMedium, color = StatusDangerFg)
                        }
                    }
                    HorizontalDivider(color = HairlineDivider)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Pembayaran", style = MaterialTheme.typography.titleMedium, color = InkNavy900)
                        Text(Formatters.rupiah(payment.total), style = MaterialTheme.typography.titleLarge, color = InkNavy900)
                    }
                }
            }

            val proofs = payment.proofs.orEmpty()
            if (proofs.isNotEmpty()) {
                Text("Riwayat Bukti Transfer", style = MaterialTheme.typography.titleMedium, color = InkNavy900)
                proofs.forEach { pf ->
                    Surface(
                        color = if (pf.status == "ditolak") StatusDangerBg else SurfaceMuted,
                        shape = KostkusRadii.cell,
                        border = BorderStroke(KostkusSpace.hairline, HairlineSubtle),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(KostkusSpace.md),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Status: ${Formatters.readableStatus(pf.status)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (pf.status == "ditolak") StatusDangerFg else InkNavy900,
                                )
                                if (!pf.rejectionReason.isNullOrBlank()) {
                                    Text(
                                        text = "Alasan: ${pf.rejectionReason}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = StatusDangerFg,
                                    )
                                }
                            }
                            if (!pf.imageUrl.isNullOrBlank()) {
                                TextButton(
                                    onClick = { previewImageUrl = pf.imageUrl },
                                    modifier = Modifier.heightIn(min = KostkusSpace.touchMin),
                                ) {
                                    Text("Lihat Bukti", color = InkNavy900)
                                }
                            }
                        }
                    }
                }
            }

            AnimatedMessageBanner(message = uploadError, onDismiss = { uploadError = null })

            if (payment.status in listOf("belum_dibayar", "ditolak")) {
                val banks = cache.dashboard?.settings?.bankAccounts.orEmpty()
                if (banks.isNotEmpty()) {
                    Text("Rekening Tujuan Transfer", style = MaterialTheme.typography.titleMedium, color = InkNavy900)
                    banks.forEach { bank ->
                        Surface(
                            color = SurfaceMuted,
                            shape = KostkusRadii.cell,
                            border = BorderStroke(KostkusSpace.hairline, HairlineSubtle),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = KostkusSpace.md, vertical = KostkusSpace.sm),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${bank.bank} · ${bank.number}", style = MaterialTheme.typography.titleMedium, color = InkNavy900)
                                    Text("a.n. ${bank.holder}", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                                }
                                TextButton(
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        cm?.setPrimaryClip(ClipData.newPlainText("Rekening ${bank.bank}", bank.number))
                                        Toast.makeText(context, "Nomor rekening disalin", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.heightIn(min = KostkusSpace.touchMin),
                                ) {
                                    Text("Salin", color = SlateNavy700)
                                }
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(KostkusSpace.sm),
                ) {
                    SecondaryOutlineButton(
                        text = "Ingatkan H-1",
                        leadingIcon = Icons.Outlined.NotificationsActive,
                        onClick = {
                            pendingDelaySeconds = BillingReminderScheduler.calculateHMinus1DelaySeconds(payment.dueDate)
                            notificationPermissionFlow.request()
                        },
                        modifier = Modifier.weight(1f),
                    )
                    SecondaryOutlineButton(
                        text = "Uji Notif (5 dtk)",
                        onClick = {
                            pendingDelaySeconds = 5L
                            notificationPermissionFlow.request()
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
                reminderStatus?.let { statusText ->
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedInk,
                    )
                }
                SecondaryOutlineButton(
                    text = if (pickedUri != null) "Ganti Foto Bukti (Terpilih)" else "Pilih Foto Bukti Transfer",
                    leadingIcon = Icons.Outlined.UploadFile,
                    onClick = { picker.openSourcePicker() },
                )
                KostkusCleanField(
                    value = note,
                    onValueChange = { note = it },
                    label = "Catatan Transfer (Opsional)",
                    placeholder = "Contoh: Transfer BCA a.n. Andi",
                )
                SlideToConfirmButton(
                    text = "Geser untuk Kirim Bukti",
                    enabled = pickedUri != null,
                    loading = uploading,
                    onConfirm = {
                        val uri = pickedUri ?: return@SlideToConfirmButton
                        uploading = true
                        uploadError = null
                        scope.launch {
                            runCatching {
                                val part = ImageCompressor.uriToMultipart(context, uri, "image")
                                val noteBody = note.takeIf { it.isNotBlank() }?.toPlainTextBody()
                                container.api.uploadPaymentProof(payment.id, part, noteBody)
                            }.onSuccess {
                                BillingReminderScheduler.cancelReminder(context, payment.id)
                                selectedPayment = null
                                cache.paymentsByStatus.clear()
                                cache.dashboard = null
                                loadPayments()
                            }.onFailure { err ->
                                uploadError = ApiErrorParser.extractMessage(err)
                            }
                            uploading = false
                        }
                    },
                )
            }

            if (payment.status == "lunas") {
                PrimaryNavyButton(
                    text = "Buka Kwitansi Digital",
                    leadingIcon = Icons.AutoMirrored.Outlined.ReceiptLong,
                    onClick = {
                        scope.launch {
                            runCatching { container.api.getPaymentReceipt(payment.id).data }
                                .onSuccess {
                                    selectedPayment = null
                                    receipt = it
                                }
                                .onFailure { uploadError = ApiErrorParser.extractMessage(it) }
                        }
                    },
                )
            }
        }
    }

    receipt?.let { rc ->
        DigitalReceiptSheet(
            receipt = rc,
            onDismiss = { receipt = null },
        )
    }

    previewImageUrl?.let { url ->
        ImagePreviewDialog("Foto Bukti Pembayaran", url) { previewImageUrl = null }
    }
}

@Composable
fun PenghuniComplaintsTab(
    container: AppContainer,
    cache: PenghuniSessionCache,
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val complaints = cache.complaints.orEmpty()
    var isLoading by remember { mutableStateOf(cache.complaints == null) }
    var isRefreshing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showCreateSheet by remember { mutableStateOf(false) }
    var previewUrl by remember { mutableStateOf<String?>(null) }

    fun loadComplaints(manualRefresh: Boolean = false) {
        if (manualRefresh && cache.complaints != null) {
            isRefreshing = true
        } else if (cache.complaints == null) {
            isLoading = true
        }
        errorMessage = null
        scope.launch {
            runCatching { container.api.getComplaints().data }
                .onSuccess { cache.complaints = it }
                .onFailure { errorMessage = ApiErrorParser.extractMessage(it) }
            isLoading = false
            isRefreshing = false
        }
    }

    LaunchedEffect(Unit) {
        if (cache.complaints == null) {
            loadComplaints()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (isLoading && complaints.isEmpty()) {
            KostkusSkeletonList(cardCount = 3)
        } else {
            KostkusPullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = { loadComplaints(manualRefresh = true) },
            ) {
                if (complaints.isEmpty()) {
                    if (!errorMessage.isNullOrBlank()) {
                        ConnectionErrorStateView(
                            errorMessage = errorMessage.orEmpty(),
                            onRetry = { loadComplaints() },
                        )
                    } else {
                        EmptyStateView(
                            title = "Belum Ada Laporan Kendala",
                            subtitle = "Laporkan kendala AC, air, listrik, atau furnitur kamar lewat tombol di kanan bawah.",
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = KostkusSpace.screenHorizontal,
                            end = KostkusSpace.screenHorizontal,
                            top = KostkusSpace.sm,
                            bottom = KostkusSpace.fabBottomClearance,
                        ),
                        verticalArrangement = Arrangement.spacedBy(KostkusSpace.md),
                    ) {
                        if (!errorMessage.isNullOrBlank()) {
                            item {
                                AnimatedMessageBanner(message = errorMessage, onDismiss = { errorMessage = null })
                            }
                        }
                        items(complaints, key = { it.id }) { item ->
                            val stepIdx = when (item.status) {
                                "selesai", "dibatalkan" -> 2
                                "dijadwalkan", "dikerjakan" -> 1
                                else -> 0
                            }
                            WhiteSurfaceCard(modifier = Modifier.animateItem()) {
                                CardHeaderWithBadge(
                                    title = item.title,
                                    subtitle = "Kategori ${Formatters.readableStatus(item.category)}",
                                    status = item.status,
                                )
                                StatusTimelineStepper(
                                    steps = listOf(
                                        "Dilaporkan",
                                        "Dijadwalkan",
                                        if (item.status == "dibatalkan") "Dibatalkan" else "Selesai",
                                    ),
                                    activeIndex = stepIdx,
                                    isErrorState = item.status == "dibatalkan",
                                )
                                Text(item.description, style = MaterialTheme.typography.bodyMedium, color = InkNavy900)

                        if (!item.scheduledAt.isNullOrBlank() || !item.technicianNotes.isNullOrBlank()) {
                            Surface(
                                color = SurfaceMuted,
                                contentColor = InkNavy900,
                                shape = KostkusRadii.cell,
                                border = BorderStroke(KostkusSpace.hairline, HairlineSubtle),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(KostkusSpace.md),
                                    verticalArrangement = Arrangement.spacedBy(KostkusSpace.xs),
                                ) {
                                    if (!item.scheduledAt.isNullOrBlank()) {
                                        Text(
                                            text = "Jadwal Teknisi: ${item.scheduledAt}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = InkNavy900,
                                        )
                                    }
                                    if (!item.technicianNotes.isNullOrBlank()) {
                                        Text(
                                            text = item.technicianNotes,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MutedInk,
                                        )
                                    }
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(KostkusSpace.sm)) {
                            if (!item.photoUrl.isNullOrBlank()) {
                                TextButton(
                                    onClick = { previewUrl = item.photoUrl },
                                    modifier = Modifier.heightIn(min = KostkusSpace.touchMin),
                                ) {
                                    Text("Foto Awal", color = SlateNavy700)
                                }
                            }
                            if (!item.resolutionPhotoUrl.isNullOrBlank()) {
                                TextButton(
                                    onClick = { previewUrl = item.resolutionPhotoUrl },
                                    modifier = Modifier.heightIn(min = KostkusSpace.touchMin),
                                ) {
                                    Text("Foto Hasil", color = SlateNavy700)
                                }
                            }
                            Spacer(Modifier.weight(1f))
                            if (item.status == "dilaporkan") {
                                TextButton(
                                    onClick = {
                                        scope.launch {
                                            runCatching { container.api.cancelComplaint(item.id) }
                                                .onSuccess {
                                                    cache.dashboard = null
                                                    loadComplaints(manualRefresh = true)
                                                }
                                                .onFailure { errorMessage = ApiErrorParser.extractMessage(it) }
                                        }
                                    },
                                    modifier = Modifier.heightIn(min = KostkusSpace.touchMin),
                                ) {
                                    Text("Batalkan", color = StatusDangerFg)
                                }
                            }
                                }
                            }
                        }
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { showCreateSheet = true },
            shape = KostkusRadii.pill,
            containerColor = InkNavy900,
            contentColor = SurfacePure,
            icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
            text = { Text("Lapor Kendala", style = MaterialTheme.typography.labelLarge) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(KostkusSpace.screenHorizontal),
        )
    }

    if (showCreateSheet) {
        val categories = listOf("ac", "air", "listrik", "furnitur", "kebersihan", "lainnya")
        var category by remember { mutableStateOf("ac") }
        var title by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var photoUri by remember { mutableStateOf<Uri?>(null) }
        var submitting by remember { mutableStateOf(false) }
        var sheetError by remember { mutableStateOf<String?>(null) }
        var fieldErrors by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

        val picker = rememberPhotoSourceLauncher("Lampirkan Foto Kondisi") { uri ->
            photoUri = uri
        }

        KostkusBottomSheet(
            title = "Buat Laporan Kendala",
            subtitle = "Pilih kategori dan jelaskan kondisi fasilitas kamar",
            onDismiss = { if (!submitting) showCreateSheet = false },
        ) {
            AnimatedMessageBanner(message = sheetError, onDismiss = { sheetError = null })

            Text("Kategori Kendala", style = MaterialTheme.typography.labelMedium, color = MutedInk)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(KostkusSpace.sm),
            ) {
                categories.forEach { cat ->
                    SelectablePill(
                        label = Formatters.readableStatus(cat),
                        selected = category == cat,
                        onClick = { category = cat },
                    )
                }
            }

            KostkusCleanField(
                value = title,
                onValueChange = {
                    title = it
                    fieldErrors = fieldErrors - "title"
                },
                label = "Judul Kendala",
                placeholder = "Contoh: AC kurang dingin",
                errorText = fieldErrors["title"],
            )
            KostkusCleanField(
                value = description,
                onValueChange = {
                    description = it
                    fieldErrors = fieldErrors - "description"
                },
                label = "Keterangan Detail",
                placeholder = "Jelaskan keluhan fasilitas kamar",
                singleLine = false,
                minLines = 3,
                errorText = fieldErrors["description"],
            )
            SecondaryOutlineButton(
                text = if (photoUri != null) "Foto Kondisi Terlampir" else "Lampirkan Foto Kondisi (Opsional)",
                leadingIcon = Icons.Outlined.Image,
                onClick = { picker.openSourcePicker() },
            )
            SlideToConfirmButton(
                text = "Geser untuk Kirim Laporan",
                enabled = title.isNotBlank() && description.isNotBlank(),
                loading = submitting,
                onConfirm = {
                    submitting = true
                    sheetError = null
                    fieldErrors = emptyMap()
                    scope.launch {
                        runCatching {
                            val photoPart = photoUri?.let { ImageCompressor.uriToMultipart(context, it, "photo") }
                            container.api.createComplaint(
                                category = category.toPlainTextBody(),
                                title = title.trim().toPlainTextBody(),
                                description = description.trim().toPlainTextBody(),
                                photo = photoPart,
                            )
                        }.onSuccess {
                            showCreateSheet = false
                            cache.dashboard = null
                            loadComplaints(manualRefresh = true)
                        }.onFailure { err ->
                            val info = ApiErrorParser.classify(err)
                            sheetError = info.message
                            fieldErrors = info.fieldErrors
                        }
                        submitting = false
                    }
                },
            )
        }
    }

    previewUrl?.let { url ->
        ImagePreviewDialog("Dokumentasi Kendala", url) { previewUrl = null }
    }
}

@Composable
fun PenghuniServicesTab(
    container: AppContainer,
    cache: PenghuniSessionCache,
    initialSection: Int = 0,
) {
    val reduceMotion = rememberReduceMotion()
    var section by rememberSaveable(initialSection) { mutableIntStateOf(initialSection) }

    Column(modifier = Modifier.fillMaxSize()) {
        SegmentedPillSwitch(
            options = listOf("Paket Titipan", "Rekaman CCTV"),
            selectedIndex = section,
            onSelect = { section = it },
        )

        AnimatedContent(
            targetState = section,
            transitionSpec = {
                KostkusMotion.directionalTabTransform(
                    forward = targetState >= initialState,
                    reduceMotion = reduceMotion,
                )
            },
            label = "penghuniServicesSubSwap",
            modifier = Modifier.fillMaxSize(),
        ) { sec ->
            if (sec == 0) {
                PenghuniPackagesSection(container = container, cache = cache)
            } else {
                PenghuniCctvSection(container = container, cache = cache)
            }
        }
    }
}

@Composable
fun NavySegmentedSwitch(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    SegmentedPillSwitch(
        options = options,
        selectedIndex = selectedIndex,
        onSelect = onSelect,
    )
}

@Composable
private fun PenghuniPackagesSection(
    container: AppContainer,
    cache: PenghuniSessionCache,
) {
    val scope = rememberCoroutineScope()
    val packages = cache.packages.orEmpty()
    var isLoading by remember { mutableStateOf(cache.packages == null) }
    var isRefreshing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var previewUrl by remember { mutableStateOf<String?>(null) }

    fun reload(manualRefresh: Boolean = false) {
        if (manualRefresh && cache.packages != null) {
            isRefreshing = true
        } else if (cache.packages == null) {
            isLoading = true
        }
        errorMessage = null
        scope.launch {
            runCatching { container.api.getPackages().data }
                .onSuccess { cache.packages = it }
                .onFailure { errorMessage = ApiErrorParser.extractMessage(it) }
            isLoading = false
            isRefreshing = false
        }
    }

    LaunchedEffect(Unit) {
        if (cache.packages == null) {
            reload()
        }
    }

    if (isLoading && packages.isEmpty()) {
        KostkusSkeletonList(cardCount = 3)
        return
    }

    KostkusPullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { reload(manualRefresh = true) },
    ) {
        if (packages.isEmpty()) {
            if (!errorMessage.isNullOrBlank()) {
                ConnectionErrorStateView(
                    errorMessage = errorMessage.orEmpty(),
                    onRetry = { reload() },
                )
            } else {
                EmptyStateView("Belum Ada Paket", "Paket kiriman kurir untuk kamar Anda akan tampil di sini.")
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = KostkusSpace.screenHorizontal,
                    end = KostkusSpace.screenHorizontal,
                    top = KostkusSpace.xs,
                    bottom = KostkusSpace.xl,
                ),
                verticalArrangement = Arrangement.spacedBy(KostkusSpace.md),
            ) {
                items(packages, key = { it.id }) { pkg ->
                    WhiteSurfaceCard(modifier = Modifier.animateItem()) {
                        CardHeaderWithBadge(
                            title = pkg.courierName,
                            subtitle = pkg.trackingNumber?.let { "Resi $it" } ?: "Tanpa nomor resi",
                            status = pkg.status,
                            leading = { AvatarBadge(pkg.courierName) },
                        )
                        Text(
                            text = "Diterima pos jaga: ${pkg.receivedAt ?: "-"}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedInk,
                        )
                        if (!pkg.photoUrl.isNullOrBlank()) {
                            SecondaryOutlineButton(
                                text = "Lihat Foto Paket",
                                onClick = { previewUrl = pkg.photoUrl },
                            )
                        }
                    }
                }
            }
        }
    }

    previewUrl?.let { url ->
        ImagePreviewDialog("Foto Paket Tiba", url) { previewUrl = null }
    }
}

@Composable
private fun PenghuniCctvSection(
    container: AppContainer,
    cache: PenghuniSessionCache,
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val requests = cache.cctvRequests.orEmpty()
    var isLoading by remember { mutableStateOf(cache.cctvRequests == null) }
    var isRefreshing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showRequestSheet by remember { mutableStateOf(false) }

    fun reload(manualRefresh: Boolean = false) {
        if (manualRefresh && cache.cctvRequests != null) {
            isRefreshing = true
        } else if (cache.cctvRequests == null) {
            isLoading = true
        }
        errorMessage = null
        scope.launch {
            runCatching { container.api.getCctvRequests().data }
                .onSuccess { cache.cctvRequests = it }
                .onFailure { errorMessage = ApiErrorParser.extractMessage(it) }
            isLoading = false
            isRefreshing = false
        }
    }

    LaunchedEffect(Unit) {
        if (cache.cctvRequests == null) {
            reload()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (isLoading && requests.isEmpty()) {
            KostkusSkeletonList(cardCount = 3)
        } else {
            KostkusPullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = { reload(manualRefresh = true) },
            ) {
                if (requests.isEmpty()) {
                    if (!errorMessage.isNullOrBlank()) {
                        ConnectionErrorStateView(
                            errorMessage = errorMessage.orEmpty(),
                            onRetry = { reload() },
                        )
                    } else {
                        EmptyStateView(
                            title = "Belum Ada Permintaan CCTV",
                            subtitle = "Ajukan pengecekan rekaman kamera koridor atau parkiran maksimal durasi 60 menit.",
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = KostkusSpace.screenHorizontal,
                            end = KostkusSpace.screenHorizontal,
                            top = KostkusSpace.xs,
                            bottom = KostkusSpace.fabBottomClearance,
                        ),
                        verticalArrangement = Arrangement.spacedBy(KostkusSpace.md),
                    ) {
                        items(requests, key = { it.id }) { item ->
                            val stepIdx = when (item.status) {
                                "disetujui", "ditolak" -> 2
                                "diproses" -> 1
                                else -> 0
                            }
                            WhiteSurfaceCard(modifier = Modifier.animateItem()) {
                                CardHeaderWithBadge(
                                    title = item.cameraArea,
                                    subtitle = "${item.incidentDate ?: "-"}, ${item.timeRangeStart} sampai ${item.timeRangeEnd}",
                                    status = item.status,
                                )
                                StatusTimelineStepper(
                                    steps = listOf(
                                        "Diajukan",
                                        "Ditinjau",
                                        if (item.status == "ditolak") "Ditolak" else "Disetujui",
                                    ),
                                    activeIndex = stepIdx,
                                    isErrorState = item.status == "ditolak",
                                )
                                Text(item.reason, style = MaterialTheme.typography.bodyMedium, color = InkNavy900)
                                if (!item.adminNotes.isNullOrBlank()) {
                                    Surface(
                                        color = SurfaceMuted,
                                        shape = KostkusRadii.cell,
                                        border = BorderStroke(KostkusSpace.hairline, HairlineSubtle),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = "Catatan Pengelola: ${item.adminNotes}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MutedInk,
                                            modifier = Modifier.padding(KostkusSpace.md),
                                        )
                                    }
                                }
                                if (!item.footageUrl.isNullOrBlank()) {
                                    PrimaryNavyButton(
                                        text = "Buka Tautan Rekaman CCTV",
                                        leadingIcon = Icons.AutoMirrored.Outlined.OpenInNew,
                                        onClick = {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.footageUrl)))
                                        },
                                    )
                                } else if (item.isFootageExpired) {
                                    Text(
                                        text = "Masa berlaku tautan rekaman sudah berakhir.",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = StatusDangerFg,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { showRequestSheet = true },
            shape = KostkusRadii.pill,
            containerColor = InkNavy900,
            contentColor = SurfacePure,
            icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
            text = { Text("Ajukan CCTV", style = MaterialTheme.typography.labelLarge) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(KostkusSpace.screenHorizontal),
        )
    }

    if (showRequestSheet) {
        var date by remember { mutableStateOf(LocalDate.now().toString()) }
        var startTime by remember { mutableStateOf("10:00") }
        var endTime by remember { mutableStateOf("10:30") }
        var area by remember { mutableStateOf("") }
        var reason by remember { mutableStateOf("") }
        var submitting by remember { mutableStateOf(false) }
        var errText by remember { mutableStateOf<String?>(null) }
        var fieldErrors by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

        KostkusBottomSheet(
            title = "Permintaan Rekaman CCTV",
            subtitle = "Rentang waktu pengecekan maksimal 60 menit",
            onDismiss = { if (!submitting) showRequestSheet = false },
        ) {
            AnimatedMessageBanner(message = errText, onDismiss = { errText = null })

            KostkusDateField(
                value = date,
                onValueChange = { date = it },
                label = "Tanggal Kejadian",
            )
            Row(horizontalArrangement = Arrangement.spacedBy(KostkusSpace.md)) {
                KostkusTimeField(
                    value = startTime,
                    onValueChange = { startTime = it },
                    label = "Jam Mulai",
                    modifier = Modifier.weight(1f),
                )
                KostkusTimeField(
                    value = endTime,
                    onValueChange = { endTime = it },
                    label = "Jam Selesai",
                    modifier = Modifier.weight(1f),
                )
            }
            val cctvRangeError = remember(startTime, endTime) {
                runCatching {
                    val s = LocalTime.parse(startTime.trim())
                    val e = LocalTime.parse(endTime.trim())
                    val mins = ChronoUnit.MINUTES.between(s, e)
                    when {
                        mins <= 0 -> "Jam selesai harus lebih besar dari jam mulai."
                        mins > 60 -> "Durasi rekaman CCTV maksimal 60 menit."
                        else -> null
                    }
                }.getOrDefault("Format jam harus JJ:MM (contoh 10:30).")
            }
            (fieldErrors["time_range_end"] ?: cctvRangeError)?.let { rangeMsg ->
                Text(text = rangeMsg, style = MaterialTheme.typography.labelSmall, color = StatusDangerFg)
            }
            KostkusCleanField(
                value = area,
                onValueChange = {
                    area = it
                    fieldErrors = fieldErrors - "camera_area"
                },
                label = "Area Kamera",
                placeholder = "Contoh: Parkiran Motor Lantai 1",
                errorText = fieldErrors["camera_area"],
            )
            KostkusCleanField(
                value = reason,
                onValueChange = {
                    reason = it
                    fieldErrors = fieldErrors - "reason"
                },
                label = "Kronologi Singkat",
                placeholder = "Jelaskan keperluan pengecekan rekaman",
                singleLine = false,
                minLines = 3,
                errorText = fieldErrors["reason"],
            )
            SlideToConfirmButton(
                text = "Geser untuk Kirim Permohonan",
                enabled = area.isNotBlank() && reason.isNotBlank() && cctvRangeError == null,
                loading = submitting,
                onConfirm = {
                    submitting = true
                    errText = null
                    fieldErrors = emptyMap()
                    scope.launch {
                        runCatching {
                            container.api.createCctvRequest(
                                CreateCctvRequest(
                                    incidentDate = date.trim(),
                                    timeRangeStart = startTime.trim(),
                                    timeRangeEnd = endTime.trim(),
                                    cameraArea = area.trim(),
                                    reason = reason.trim(),
                                )
                            )
                        }.onSuccess {
                            showRequestSheet = false
                            reload(manualRefresh = true)
                        }.onFailure { err ->
                            val info = ApiErrorParser.classify(err)
                            errText = info.message
                            fieldErrors = info.fieldErrors
                        }
                        submitting = false
                    }
                },
            )
        }
    }
}
