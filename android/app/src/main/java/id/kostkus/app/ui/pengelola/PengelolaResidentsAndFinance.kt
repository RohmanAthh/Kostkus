package id.kostkus.app.ui.pengelola

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.widget.Toast
import id.kostkus.app.ui.components.rememberPhotoSourceLauncher
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import id.kostkus.app.AppContainer
import id.kostkus.app.data.model.CheckoutRequest
import id.kostkus.app.data.model.CreateLeaseRequest
import id.kostkus.app.data.model.GenerateInvoicesRequest
import id.kostkus.app.data.model.LeaseDto
import id.kostkus.app.data.model.MoveRoomRequest
import id.kostkus.app.data.model.PaymentDto
import id.kostkus.app.data.model.PaymentSummaryDto
import id.kostkus.app.data.model.ReceiptDto
import id.kostkus.app.data.model.ResetPasswordRequest
import id.kostkus.app.data.model.ResidentDto
import id.kostkus.app.data.model.RoomDto
import id.kostkus.app.data.model.UpdateResidentRequest
import id.kostkus.app.data.model.VerifyPaymentRequest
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
import id.kostkus.app.ui.components.KostkusSearchField
import id.kostkus.app.ui.components.KostkusPullToRefreshBox
import id.kostkus.app.ui.components.KostkusRupiahField
import id.kostkus.app.ui.components.KostkusSkeletonList
import id.kostkus.app.ui.components.LoadingBox
import id.kostkus.app.ui.components.NavyHeroCard
import id.kostkus.app.ui.components.PrimaryNavyButton
import id.kostkus.app.ui.components.SecondaryOutlineButton
import id.kostkus.app.ui.components.SegmentedPillSwitch
import id.kostkus.app.ui.components.SelectablePill
import id.kostkus.app.ui.components.SlideToConfirmButton
import id.kostkus.app.ui.components.StatusBadge
import id.kostkus.app.ui.components.StatusTimelineStepper
import id.kostkus.app.ui.components.SwipeToWhatsAppBox
import id.kostkus.app.ui.components.WhiteSurfaceCard
import id.kostkus.app.ui.theme.HairlineDivider
import id.kostkus.app.ui.theme.HairlineSubtle
import id.kostkus.app.ui.theme.InkNavy900
import id.kostkus.app.ui.theme.KostkusMotion
import id.kostkus.app.ui.theme.KostkusRadii
import id.kostkus.app.ui.theme.KostkusSpace
import id.kostkus.app.ui.theme.MutedInk
import id.kostkus.app.ui.theme.SlateNavy700
import id.kostkus.app.ui.theme.StatusDangerFg
import id.kostkus.app.ui.theme.SurfaceMuted
import id.kostkus.app.ui.theme.SurfacePure
import id.kostkus.app.ui.theme.WhiteOnNavyMuted
import id.kostkus.app.ui.theme.WhiteOnNavyRule
import id.kostkus.app.ui.theme.rememberReduceMotion
import id.kostkus.app.util.Formatters
import id.kostkus.app.util.ImageCompressor
import id.kostkus.app.util.WhatsAppHelper
import id.kostkus.app.util.toPlainTextBody
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun PengelolaResidentsTab(
    container: AppContainer,
    cache: PengelolaSessionCache,
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val reduceMotion = rememberReduceMotion()

    var segmentIndex by rememberSaveable { mutableIntStateOf(0) }
    var residentQuery by rememberSaveable { mutableStateOf("") }
    val activeOnly = segmentIndex == 0

    val cachedResidents = cache.residentsByActive[activeOnly]
    val availableRooms = cache.availableRooms.orEmpty()

    var selectedResident by remember { mutableStateOf<ResidentDto?>(null) }
    var showOnboardSheet by remember { mutableStateOf(false) }
    var generatedCredentialNote by remember { mutableStateOf<Pair<String?, String>?>(null) }
    var ktpPreviewUrl by remember { mutableStateOf<String?>(null) }
    var currentPage by remember(activeOnly) { mutableIntStateOf(1) }
    var hasMorePages by remember(activeOnly) { mutableStateOf(false) }
    var loadingMore by remember { mutableStateOf(false) }
    var isLoading by remember(activeOnly) { mutableStateOf(cachedResidents == null) }
    var isRefreshing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun reload(manualRefresh: Boolean = false, nextPage: Int = 1) {
        val append = nextPage > 1
        if (append) {
            loadingMore = true
        } else if (manualRefresh && cache.residentsByActive.containsKey(activeOnly)) {
            isRefreshing = true
        } else if (!cache.residentsByActive.containsKey(activeOnly)) {
            isLoading = true
        }
        errorMessage = null
        scope.launch {
            runCatching {
                coroutineScope {
                    val listDeferred = async { container.api.getResidents(isActive = activeOnly, page = nextPage) }
                    val roomsDeferred = async {
                        if (!manualRefresh && cache.availableRooms != null) {
                            cache.availableRooms!!
                        } else {
                            container.api.getRooms(status = "tersedia").data
                        }
                    }
                    listDeferred.await() to roomsDeferred.await()
                }
            }.onSuccess { (resp, rooms) ->
                val merged = if (append) {
                    (cache.residentsByActive[activeOnly].orEmpty() + resp.data).distinctBy { it.id }
                } else {
                    resp.data
                }
                cache.residentsByActive[activeOnly] = merged
                cache.availableRooms = rooms
                currentPage = resp.meta?.currentPage ?: nextPage
                hasMorePages = resp.meta != null && resp.meta.currentPage < resp.meta.lastPage
            }.onFailure { err ->
                errorMessage = ApiErrorParser.extractMessage(err)
            }
            isLoading = false
            isRefreshing = false
            loadingMore = false
        }
    }

    LaunchedEffect(activeOnly) {
        if (!cache.residentsByActive.containsKey(activeOnly) || cache.availableRooms == null) {
            reload()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            SegmentedPillSwitch(
                options = listOf("Penghuni Aktif", "Riwayat Checkout"),
                selectedIndex = segmentIndex,
                onSelect = { segmentIndex = it },
            )

            KostkusSearchField(
                value = residentQuery,
                onValueChange = { residentQuery = it },
                placeholder = "Cari nama, nomor HP, atau kamar",
            )

            Box(Modifier.padding(horizontal = KostkusSpace.screenHorizontal)) {
                AnimatedMessageBanner(message = errorMessage, onDismiss = { errorMessage = null })
            }

            AnimatedContent(
                targetState = activeOnly,
                transitionSpec = {
                    KostkusMotion.directionalTabTransform(
                        forward = !targetState,
                        reduceMotion = reduceMotion,
                    )
                },
                label = "residentsSubSwap",
                modifier = Modifier.fillMaxSize(),
            ) { isActiveMode ->
                val modeList = cache.residentsByActive[isActiveMode]
                if (isLoading && modeList == null) {
                    KostkusSkeletonList(cardCount = 3)
                } else {
                    KostkusPullToRefreshBox(
                        isRefreshing = isRefreshing,
                        onRefresh = { reload(manualRefresh = true) },
                    ) {
                        val shown = modeList.orEmpty().let { all ->
                            val q = residentQuery.trim()
                            if (q.isEmpty()) all else all.filter {
                                it.name.contains(q, ignoreCase = true) ||
                                    it.phone.contains(q) ||
                                    (it.activeLease?.room?.roomNumber?.contains(q, ignoreCase = true) == true)
                            }
                        }
                        if (shown.isEmpty()) {
                            if (!errorMessage.isNullOrBlank() && residentQuery.isBlank()) {
                                ConnectionErrorStateView(
                                    errorMessage = errorMessage.orEmpty(),
                                    onRetry = { reload() },
                                )
                            } else {
                                EmptyStateView(
                                    title = when {
                                        residentQuery.isNotBlank() -> "Tidak Ada Hasil"
                                        isActiveMode -> "Belum Ada Penghuni Aktif"
                                        else -> "Belum Ada Riwayat Checkout"
                                    },
                                    subtitle = if (residentQuery.isNotBlank()) {
                                        "Tidak ada penghuni yang cocok dengan \"${residentQuery.trim()}\"."
                                    } else {
                                        "Gunakan tombol di kanan bawah untuk mendaftarkan penghuni beserta kontrak kamar."
                                    },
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
                                items(shown, key = { it.id }) { res ->
                                val roomNo = res.activeLease?.room?.roomNumber
                                SwipeToWhatsAppBox(
                                    modifier = Modifier.animateItem(),
                                    enabled = res.phone.isNotBlank(),
                                    onTriggerWhatsApp = {
                                        WhatsAppHelper.openChat(
                                            context = context,
                                            phone = res.phone,
                                            message = "Halo ${res.name}${if (!roomNo.isNullOrBlank()) " (Kamar $roomNo)" else ""}, berikut informasi dari pengelola Kostkus.",
                                        )
                                    },
                                ) {
                                    WhiteSurfaceCard(
                                        onClick = { selectedResident = res },
                                    ) {
                                        CardHeaderWithBadge(
                                            title = res.name,
                                            subtitle = "WhatsApp ${res.phone} (geser kanan untuk chat)",
                                            status = if (res.isActive) "aktif" else "selesai",
                                            leading = { AvatarBadge(res.name, isNavySolid = res.isActive) },
                                        )
                                        res.activeLease?.let { activeLease ->
                                            if (!roomNo.isNullOrBlank()) {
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
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                    ) {
                                                        Text("Kamar $roomNo", style = MaterialTheme.typography.labelLarge, color = InkNavy900)
                                                        Text(
                                                            "${Formatters.rupiah(activeLease.monthlyPrice)} / bln",
                                                            style = MaterialTheme.typography.labelLarge,
                                                            color = SlateNavy700,
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            if (hasMorePages) {
                                item {
                                    SecondaryOutlineButton(
                                        text = if (loadingMore) "Memuat..." else "Muat Lebih Banyak",
                                        enabled = !loadingMore,
                                        onClick = { reload(nextPage = currentPage + 1) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        }

        ExtendedFloatingActionButton(
            onClick = { showOnboardSheet = true },
            shape = KostkusRadii.pill,
            containerColor = InkNavy900,
            contentColor = SurfacePure,
            icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
            text = { Text("Penghuni Baru", style = MaterialTheme.typography.labelLarge) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(KostkusSpace.screenHorizontal),
        )
    }

    if (showOnboardSheet) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var ktpNumber by remember { mutableStateOf("") }
        var selectedRoomId by remember { mutableStateOf(availableRooms.firstOrNull()?.id) }
        var startDate by remember { mutableStateOf(LocalDate.now().toString()) }
        var mustChangePassword by remember { mutableStateOf(true) }
        var ktpUri by remember { mutableStateOf<Uri?>(null) }
        var saving by remember { mutableStateOf(false) }
        var err by remember { mutableStateOf<String?>(null) }
        var fieldErrors by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

        val selectedRoomObj = availableRooms.firstOrNull { it.id == selectedRoomId }
        val previewPassword = Formatters.defaultPasswordPreview(selectedRoomObj?.roomNumber)

        val ktpPicker = rememberPhotoSourceLauncher("Foto KTP Penghuni") { uri ->
            ktpUri = uri
        }

        KostkusBottomSheet(
            title = "Registrasi Penghuni & Kontrak",
            subtitle = "Membuat akun, kontrak aktif, deposit, dan tagihan pertama",
            onDismiss = { if (!saving) showOnboardSheet = false },
        ) {
            AnimatedMessageBanner(message = err, onDismiss = { err = null })

            if (availableRooms.isEmpty()) {
                AnimatedMessageBanner(
                    message = "Tidak ada kamar berstatus Tersedia. Tambahkan unit kamar terlebih dahulu di tab Kamar.",
                )
            } else {
                Text("Pilih Kamar Tersedia", style = MaterialTheme.typography.labelMedium, color = MutedInk)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(KostkusSpace.sm),
                ) {
                    availableRooms.forEach { rm ->
                        SelectablePill(
                            label = "${rm.roomNumber} (${Formatters.rupiah(rm.monthlyPrice)})",
                            selected = selectedRoomId == rm.id,
                            onClick = { selectedRoomId = rm.id },
                        )
                    }
                }
            }

            val cleanPhoneDigits = phone.filter(Char::isDigit)
            val phoneLocalError = if (phone.isNotBlank() && !Regex("^(08|628)\\d{8,12}$").matches(cleanPhoneDigits)) {
                "Gunakan format 08... atau 628... (10-14 digit)"
            } else {
                null
            }
            val ktpLocalError = if (ktpNumber.isNotBlank() && ktpNumber.length != 16) {
                "NIK KTP harus 16 digit angka"
            } else {
                null
            }
            KostkusCleanField(
                value = name,
                onValueChange = {
                    name = it
                    fieldErrors = fieldErrors - "name"
                },
                label = "Nama Lengkap Penghuni",
                errorText = fieldErrors["name"],
            )
            KostkusCleanField(
                value = phone,
                onValueChange = {
                    phone = it
                    fieldErrors = fieldErrors - "phone"
                },
                label = "Nomor WhatsApp",
                placeholder = "0812xxxxxxxx",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                errorText = fieldErrors["phone"] ?: phoneLocalError,
            )
            KostkusCleanField(
                value = ktpNumber,
                onValueChange = {
                    ktpNumber = it.filter(Char::isDigit).take(16)
                    fieldErrors = fieldErrors - "ktp_number"
                },
                label = "NIK KTP (16 Digit, Terenkripsi)",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                errorText = fieldErrors["ktp_number"] ?: ktpLocalError,
            )
            KostkusDateField(value = startDate, onValueChange = { startDate = it }, label = "Tanggal Mulai Sewa")

            // Deterministic Room Password Preview + Force-Change Toggle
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Kata Sandi Awal Otomatis", style = MaterialTheme.typography.labelMedium, color = MutedInk)
                        Text(previewPassword, style = MaterialTheme.typography.titleMedium, color = InkNavy900)
                    }
                    HorizontalDivider(color = HairlineDivider)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Wajib ganti sandi saat login pertama",
                                style = MaterialTheme.typography.labelLarge,
                                color = InkNavy900,
                            )
                            Text(
                                text = if (mustChangePassword) {
                                    "Penghuni diminta membuat sandi baru"
                                } else {
                                    "Penghuni langsung memakai $previewPassword"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedInk,
                            )
                        }
                        Switch(
                            checked = mustChangePassword,
                            onCheckedChange = { mustChangePassword = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = SurfacePure,
                                checkedTrackColor = InkNavy900,
                                uncheckedThumbColor = InkNavy900,
                                uncheckedTrackColor = SurfacePure,
                                uncheckedBorderColor = HairlineSubtle,
                            ),
                        )
                    }
                }
            }

            SecondaryOutlineButton(
                text = if (ktpUri != null) "Foto KTP Siap Diunggah" else "Lampirkan Foto KTP (Penyimpanan Privat)",
                leadingIcon = Icons.Outlined.Badge,
                onClick = { ktpPicker.openSourcePicker() },
            )
            SlideToConfirmButton(
                text = "Geser untuk Aktifkan Kontrak",
                enabled = selectedRoomId != null && name.isNotBlank() && phone.isNotBlank() && phoneLocalError == null && ktpLocalError == null,
                loading = saving,
                onConfirm = {
                    val roomId = selectedRoomId ?: return@SlideToConfirmButton
                    saving = true
                    err = null
                    fieldErrors = emptyMap()
                    scope.launch {
                        runCatching {
                            val parts = buildMap {
                                put("name", name.trim().toPlainTextBody())
                                put("phone", phone.trim().toPlainTextBody())
                                put("room_id", roomId.toString().toPlainTextBody())
                                put("start_date", startDate.trim().toPlainTextBody())
                                put("deposit_paid", "1".toPlainTextBody())
                                put("must_change_password", (if (mustChangePassword) "1" else "0").toPlainTextBody())
                                if (ktpNumber.isNotBlank()) {
                                    put("ktp_number", ktpNumber.trim().toPlainTextBody())
                                }
                            }
                            val ktpPart = ktpUri?.let { ImageCompressor.uriToMultipart(context, it, "ktp_image") }
                            container.api.onboardResident(parts, ktpPart).data
                        }.onSuccess { result ->
                            showOnboardSheet = false
                            cache.invalidateRoomsAndDashboard()
                            cache.residentsByActive.clear()
                            cache.paymentsByStatus.clear()
                            cache.financeSummary = null
                            reload()
                            if (result != null) {
                                val noteSuffix = if (result.resident.mustChangePassword) {
                                    "\n(Diminta mengganti sandi saat login pertama)"
                                } else {
                                    ""
                                }
                                generatedCredentialNote = result.resident.phone to (
                                    "Halo ${result.resident.name}, akun Kostkus Anda sudah aktif:\n" +
                                        "Nomor Login: ${result.resident.phone}\n" +
                                        "Kata Sandi: ${result.initialPassword}$noteSuffix"
                                )
                            }
                        }.onFailure { e ->
                            val info = ApiErrorParser.classify(e)
                            err = info.message
                            fieldErrors = info.fieldErrors
                        }
                        saving = false
                    }
                },
            )
        }
    }

    selectedResident?.let { res ->
        val lease = res.activeLease
        val isCurrentlyLeased = lease != null && res.isActive
        val actionTabs = remember(res.id, isCurrentlyLeased) {
            if (isCurrentlyLeased) {
                listOf("Akun & KTP", "Edit Profil", "Pindah Kamar", "Checkout", "Riwayat")
            } else {
                listOf("Akun & KTP", "Kontrak Baru", "Edit Profil", "Riwayat")
            }
        }
        var actionTabKey by remember(res.id) { mutableStateOf("Akun & KTP") }
        var resetMustChange by remember(res.id) { mutableStateOf(true) }
        var depositRefund by remember(res.id) { mutableStateOf((lease?.depositAmount ?: 150000L).toString()) }
        var deductionNote by remember(res.id) { mutableStateOf("") }
        var forceCheckout by remember(res.id) { mutableStateOf(false) }
        var targetMoveRoomId by remember(res.id, availableRooms) { mutableStateOf(availableRooms.firstOrNull()?.id) }
        var actionError by remember(res.id) { mutableStateOf<String?>(null) }
        var actionFieldErrors by remember(res.id) { mutableStateOf<Map<String, String>>(emptyMap()) }

        var hasKtpDoc by remember(res.id) { mutableStateOf(res.profile?.hasKtpImage == true) }
        var uploadingKtp by remember(res.id) { mutableStateOf(false) }
        val updateKtpPicker = rememberPhotoSourceLauncher("Foto KTP Penghuni") { uri ->
            uploadingKtp = true
            actionError = null
            scope.launch {
                runCatching {
                    val part = ImageCompressor.uriToMultipart(context, uri, "ktp_image")
                        ?: error("Gagal memproses foto KTP.")
                    container.api.uploadResidentKtp(res.id, part).data
                }.onSuccess { signed ->
                    hasKtpDoc = true
                    cache.residentsByActive.clear()
                    reload()
                    if (!signed?.url.isNullOrBlank()) {
                        ktpPreviewUrl = signed?.url
                    }
                    Toast.makeText(context, "Foto KTP berhasil diperbarui.", Toast.LENGTH_SHORT).show()
                }.onFailure {
                    actionError = ApiErrorParser.extractMessage(it)
                }
                uploadingKtp = false
            }
        }

        var editName by remember(res.id) { mutableStateOf(res.name) }
        var editPhone by remember(res.id) { mutableStateOf(res.phone) }
        var editEmail by remember(res.id) { mutableStateOf(res.email.orEmpty()) }
        var editKtpNumber by remember(res.id) { mutableStateOf(res.profile?.ktpNumber.orEmpty()) }
        var editEmergencyName by remember(res.id) { mutableStateOf(res.profile?.emergencyContactName.orEmpty()) }
        var editEmergencyPhone by remember(res.id) { mutableStateOf(res.profile?.emergencyContactPhone.orEmpty()) }
        var editNotes by remember(res.id) { mutableStateOf(res.profile?.notes.orEmpty()) }
        var savingProfile by remember(res.id) { mutableStateOf(false) }

        var newLeaseRoomId by remember(res.id, availableRooms) { mutableStateOf(availableRooms.firstOrNull()?.id) }
        var newLeaseStartDate by remember(res.id) { mutableStateOf(LocalDate.now().toString()) }
        var newLeaseNotes by remember(res.id) { mutableStateOf("") }
        var creatingLease by remember(res.id) { mutableStateOf(false) }

        var leaseHistory by remember(res.id) { mutableStateOf<List<LeaseDto>?>(null) }
        var loadingHistory by remember(res.id) { mutableStateOf(false) }

        KostkusBottomSheet(
            title = res.name,
            subtitle = "WhatsApp ${res.phone}",
            onDismiss = { selectedResident = null },
        ) {
            AnimatedMessageBanner(message = actionError, onDismiss = { actionError = null })

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(KostkusSpace.sm),
            ) {
                actionTabs.forEach { label ->
                    SelectablePill(
                        label = label,
                        selected = actionTabKey == label,
                        onClick = { actionTabKey = label },
                    )
                }
            }

            when (actionTabKey) {
                "Akun & KTP" -> {
                    lease?.let {
                        Surface(
                            color = SurfaceMuted,
                            shape = KostkusRadii.cell,
                            border = BorderStroke(KostkusSpace.hairline, HairlineSubtle),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(Modifier.padding(KostkusSpace.lg), verticalArrangement = Arrangement.spacedBy(KostkusSpace.xs)) {
                                Text("Kontrak Aktif Kamar ${it.room?.roomNumber ?: "-"}", style = MaterialTheme.typography.titleMedium, color = InkNavy900)
                                Text("Mulai ${it.startDate ?: "-"}, Deposit ${Formatters.rupiah(it.depositAmount)}", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                            }
                        }
                    }
                    if (hasKtpDoc) {
                        SecondaryOutlineButton(
                            text = "Lihat Dokumen KTP",
                            leadingIcon = Icons.Outlined.Badge,
                            onClick = {
                                scope.launch {
                                    runCatching { container.api.getResidentKtpSignedUrl(res.id).data?.url }
                                        .onSuccess { url -> ktpPreviewUrl = url }
                                        .onFailure { actionError = ApiErrorParser.extractMessage(it) }
                                }
                            },
                        )
                    }
                    SecondaryOutlineButton(
                        text = when {
                            uploadingKtp -> "Mengunggah Foto KTP..."
                            hasKtpDoc -> "Ganti Foto KTP"
                            else -> "Unggah Foto KTP"
                        },
                        leadingIcon = Icons.Outlined.Badge,
                        enabled = !uploadingKtp,
                        onClick = { updateKtpPicker.openSourcePicker() },
                    )
                    SecondaryOutlineButton(
                        text = "Hubungi Penghuni via WhatsApp",
                        leadingIcon = Icons.AutoMirrored.Outlined.Chat,
                        onClick = {
                            WhatsAppHelper.openChat(
                                context = context,
                                phone = res.phone,
                                message = "Halo ${res.name}, berikut informasi dari pengelola Kostkus.",
                            )
                        },
                    )
                    val resetPreview = Formatters.defaultPasswordPreview(lease?.room?.roomNumber)
                    Surface(
                        color = SurfaceMuted,
                        shape = KostkusRadii.cell,
                        border = BorderStroke(KostkusSpace.hairline, HairlineSubtle),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = KostkusSpace.lg, vertical = KostkusSpace.sm),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Sandi Reset: $resetPreview", style = MaterialTheme.typography.labelLarge, color = InkNavy900)
                                Text("Wajib ganti sandi saat login", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                            }
                            Switch(
                                checked = resetMustChange,
                                onCheckedChange = { resetMustChange = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = SurfacePure,
                                    checkedTrackColor = InkNavy900,
                                    uncheckedThumbColor = InkNavy900,
                                    uncheckedTrackColor = SurfacePure,
                                    uncheckedBorderColor = HairlineSubtle,
                                ),
                            )
                        }
                    }
                    SecondaryOutlineButton(
                        text = "Atur Ulang Kata Sandi ke $resetPreview",
                        onClick = {
                            scope.launch {
                                runCatching {
                                    container.api.resetResidentPassword(
                                        res.id,
                                        ResetPasswordRequest(mustChangePassword = resetMustChange),
                                    ).data
                                }.onSuccess { data ->
                                    selectedResident = null
                                    val tempPass = data?.temporaryPassword ?: resetPreview
                                    val suffix = if (data?.mustChangePassword != false) "\n(Diminta mengganti sandi saat login)" else ""
                                    generatedCredentialNote = res.phone to (
                                        "Halo ${res.name}, kata sandi akun Kostkus Anda telah diatur ulang:\n" +
                                            "Nomor Login: ${res.phone}\n" +
                                            "Kata Sandi: $tempPass$suffix"
                                    )
                                }.onFailure { actionError = ApiErrorParser.extractMessage(it) }
                            }
                        },
                    )
                }

                "Edit Profil" -> {
                    LaunchedEffect(res.id) {
                        runCatching { container.api.getResidentDetail(res.id).data }
                            .onSuccess { detail ->
                                if (detail != null) {
                                    editName = detail.name
                                    editPhone = detail.phone
                                    editEmail = detail.email.orEmpty()
                                    editKtpNumber = detail.profile?.ktpNumber.orEmpty()
                                    editEmergencyName = detail.profile?.emergencyContactName.orEmpty()
                                    editEmergencyPhone = detail.profile?.emergencyContactPhone.orEmpty()
                                    editNotes = detail.profile?.notes.orEmpty()
                                }
                            }
                    }
                    val editPhoneDigits = editPhone.filter(Char::isDigit)
                    val editPhoneLocalErr = if (editPhone.isNotBlank() && !Regex("^(08|628)\\d{8,12}$").matches(editPhoneDigits)) {
                        "Gunakan format 08... atau 628... (10-14 digit)"
                    } else {
                        null
                    }
                    val editKtpLocalErr = if (editKtpNumber.isNotBlank() && editKtpNumber.length != 16) {
                        "NIK KTP harus 16 digit angka"
                    } else {
                        null
                    }
                    KostkusCleanField(
                        value = editName,
                        onValueChange = {
                            editName = it
                            actionFieldErrors = actionFieldErrors - "name"
                        },
                        label = "Nama Lengkap",
                        errorText = actionFieldErrors["name"],
                    )
                    KostkusCleanField(
                        value = editPhone,
                        onValueChange = {
                            editPhone = it
                            actionFieldErrors = actionFieldErrors - "phone"
                        },
                        label = "Nomor WhatsApp",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        errorText = actionFieldErrors["phone"] ?: editPhoneLocalErr,
                    )
                    KostkusCleanField(
                        value = editEmail,
                        onValueChange = {
                            editEmail = it
                            actionFieldErrors = actionFieldErrors - "email"
                        },
                        label = "Email (Opsional)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        errorText = actionFieldErrors["email"],
                    )
                    KostkusCleanField(
                        value = editKtpNumber,
                        onValueChange = {
                            editKtpNumber = it.filter(Char::isDigit).take(16)
                            actionFieldErrors = actionFieldErrors - "ktp_number"
                        },
                        label = "NIK KTP (16 Digit, Opsional)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        errorText = actionFieldErrors["ktp_number"] ?: editKtpLocalErr,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(KostkusSpace.sm)) {
                        KostkusCleanField(
                            value = editEmergencyName,
                            onValueChange = { editEmergencyName = it },
                            label = "Kontak Darurat",
                            modifier = Modifier.weight(1f),
                        )
                        KostkusCleanField(
                            value = editEmergencyPhone,
                            onValueChange = {
                                editEmergencyPhone = it
                                actionFieldErrors = actionFieldErrors - "emergency_contact_phone"
                            },
                            label = "HP Darurat",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            errorText = actionFieldErrors["emergency_contact_phone"],
                            modifier = Modifier.weight(1f),
                        )
                    }
                    KostkusCleanField(
                        value = editNotes,
                        onValueChange = { editNotes = it },
                        label = "Catatan Pengelola (Opsional)",
                        singleLine = false,
                        minLines = 2,
                    )
                    SlideToConfirmButton(
                        text = "Geser untuk Simpan Profil",
                        enabled = editName.isNotBlank() && editPhone.isNotBlank() && editPhoneLocalErr == null && editKtpLocalErr == null,
                        loading = savingProfile,
                        onConfirm = {
                            savingProfile = true
                            actionError = null
                            actionFieldErrors = emptyMap()
                            scope.launch {
                                runCatching {
                                    container.api.updateResident(
                                        res.id,
                                        UpdateResidentRequest(
                                            name = editName.trim(),
                                            phone = editPhone.trim(),
                                            email = editEmail.trim().ifEmpty { null },
                                            ktpNumber = editKtpNumber.trim().ifEmpty { null },
                                            emergencyContactName = editEmergencyName.trim().ifEmpty { null },
                                            emergencyContactPhone = editEmergencyPhone.trim().ifEmpty { null },
                                            notes = editNotes.trim().ifEmpty { null },
                                        ),
                                    ).data
                                }.onSuccess { updated ->
                                    cache.residentsByActive.clear()
                                    reload()
                                    selectedResident = updated
                                    Toast.makeText(context, "Profil penghuni diperbarui.", Toast.LENGTH_SHORT).show()
                                }.onFailure { err ->
                                    val info = ApiErrorParser.classify(err)
                                    actionError = info.message
                                    actionFieldErrors = info.fieldErrors
                                }
                                savingProfile = false
                            }
                        },
                    )
                }

                "Kontrak Baru" -> {
                    if (availableRooms.isEmpty()) {
                        Text("Belum ada unit kamar berstatus Tersedia untuk kontrak baru.", color = MutedInk)
                    } else {
                        Text("Pilih Kamar Tersedia", style = MaterialTheme.typography.labelMedium, color = MutedInk)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(KostkusSpace.sm),
                        ) {
                            availableRooms.forEach { rm ->
                                SelectablePill(
                                    label = "${rm.roomNumber} (${Formatters.rupiah(rm.monthlyPrice)})",
                                    selected = newLeaseRoomId == rm.id,
                                    onClick = { newLeaseRoomId = rm.id },
                                )
                            }
                        }
                        KostkusDateField(
                            value = newLeaseStartDate,
                            onValueChange = { newLeaseStartDate = it },
                            label = "Tanggal Mulai Kontrak",
                        )
                        KostkusCleanField(
                            value = newLeaseNotes,
                            onValueChange = { newLeaseNotes = it },
                            label = "Catatan Kontrak (Opsional)",
                        )
                        SlideToConfirmButton(
                            text = "Geser untuk Aktifkan Kembali",
                            enabled = newLeaseRoomId != null,
                            loading = creatingLease,
                            onConfirm = {
                                val roomId = newLeaseRoomId ?: return@SlideToConfirmButton
                                creatingLease = true
                                actionError = null
                                scope.launch {
                                    runCatching {
                                        container.api.createLease(
                                            CreateLeaseRequest(
                                                userId = res.id,
                                                roomId = roomId,
                                                startDate = newLeaseStartDate.trim(),
                                                depositPaid = true,
                                                notes = newLeaseNotes.trim().ifEmpty { null },
                                            ),
                                        )
                                    }.onSuccess {
                                        selectedResident = null
                                        cache.invalidateRoomsAndDashboard()
                                        cache.residentsByActive.clear()
                                        cache.paymentsByStatus.clear()
                                        cache.financeSummary = null
                                        reload()
                                        Toast.makeText(context, "Kontrak baru diaktifkan.", Toast.LENGTH_SHORT).show()
                                    }.onFailure {
                                        actionError = ApiErrorParser.extractMessage(it)
                                    }
                                    creatingLease = false
                                }
                            },
                        )
                    }
                }

                "Pindah Kamar" -> {
                    if (lease != null) {
                        if (availableRooms.isEmpty()) {
                            Text("Belum ada unit kamar kosong yang tersedia untuk pindah kamar.", color = MutedInk)
                        } else {
                            Text("Pilih Kamar Tujuan", style = MaterialTheme.typography.labelMedium, color = MutedInk)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(KostkusSpace.sm),
                            ) {
                                availableRooms.forEach { rm ->
                                    SelectablePill(
                                        label = "${rm.roomNumber} (${Formatters.rupiah(rm.monthlyPrice)})",
                                        selected = targetMoveRoomId == rm.id,
                                        onClick = { targetMoveRoomId = rm.id },
                                    )
                                }
                            }
                            SlideToConfirmButton(
                                text = "Geser untuk Pindah Kamar",
                                enabled = targetMoveRoomId != null,
                                onConfirm = {
                                    val newRoomId = targetMoveRoomId ?: return@SlideToConfirmButton
                                    scope.launch {
                                        runCatching {
                                            container.api.moveLease(
                                                lease.id,
                                                MoveRoomRequest(newRoomId = newRoomId, moveDate = LocalDate.now().toString())
                                            )
                                        }.onSuccess {
                                            selectedResident = null
                                            cache.invalidateRoomsAndDashboard()
                                            cache.residentsByActive.clear()
                                            reload()
                                        }.onFailure { e ->
                                        val info = ApiErrorParser.classify(e)
                                        actionError = info.message
                                        actionFieldErrors = info.fieldErrors
                                    }
                                    }
                                },
                            )
                        }
                    }
                }

                "Checkout" -> {
                    if (lease != null) {
                        Text(
                            text = "Deposit tercatat ${Formatters.rupiah(lease.depositAmount)}. Masukkan nominal pengembalian deposit setelah pemeriksaan kamar:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedInk,
                        )
                        val refundLong = depositRefund.toLongOrNull() ?: 0L
                        val exceedsDeposit = refundLong > lease.depositAmount
                        val needsDeductionNote = refundLong < lease.depositAmount && !forceCheckout
                        val checkoutValid = !exceedsDeposit && (!needsDeductionNote || deductionNote.isNotBlank())
                        KostkusRupiahField(
                            value = depositRefund,
                            onValueChange = {
                                depositRefund = it
                                actionFieldErrors = actionFieldErrors - "deposit_returned_amount"
                            },
                            label = "Deposit Dikembalikan (Rp)",
                            errorText = actionFieldErrors["deposit_returned_amount"]
                                ?: if (exceedsDeposit) "Melebihi deposit tercatat (${Formatters.rupiah(lease.depositAmount)})" else null,
                        )
                        KostkusCleanField(
                            value = deductionNote,
                            onValueChange = {
                                deductionNote = it
                                actionFieldErrors = actionFieldErrors - "deposit_deduction_notes"
                            },
                            label = if (needsDeductionNote) {
                                "Catatan Potongan Kerusakan (Wajib diisi)"
                            } else {
                                "Catatan Potongan Kerusakan (Opsional)"
                            },
                            errorText = actionFieldErrors["deposit_deduction_notes"],
                        )
                        Surface(
                            color = SurfaceMuted,
                            shape = KostkusRadii.cell,
                            border = BorderStroke(KostkusSpace.hairline, HairlineSubtle),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = KostkusSpace.lg, vertical = KostkusSpace.sm),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Checkout paksa (ada tunggakan)", style = MaterialTheme.typography.labelLarge, color = InkNavy900)
                                    Text(
                                        "Aktifkan hanya jika penghuni keluar tanpa melunasi sewa. Tunggakan tetap tercatat.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MutedInk,
                                    )
                                }
                                Switch(
                                    checked = forceCheckout,
                                    onCheckedChange = { forceCheckout = it },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = SurfacePure,
                                        checkedTrackColor = StatusDangerFg,
                                        uncheckedThumbColor = InkNavy900,
                                        uncheckedTrackColor = SurfacePure,
                                        uncheckedBorderColor = HairlineSubtle,
                                    ),
                                )
                            }
                        }
                        SlideToConfirmButton(
                            text = "Geser untuk Checkout",
                            enabled = checkoutValid,
                            onConfirm = {
                                scope.launch {
                                    runCatching {
                                        container.api.checkoutLease(
                                            lease.id,
                                            CheckoutRequest(
                                                endDate = LocalDate.now().toString(),
                                                depositReturnedAmount = depositRefund.toLongOrNull() ?: 0L,
                                                depositDeductionNotes = deductionNote.trim().ifEmpty { null },
                                                force = forceCheckout,
                                            )
                                        )
                                    }.onSuccess {
                                        selectedResident = null
                                        cache.invalidateRoomsAndDashboard()
                                        cache.residentsByActive.clear()
                                        cache.paymentsByStatus.clear()
                                        cache.financeSummary = null
                                        reload()
                                    }.onFailure { e ->
                                        val info = ApiErrorParser.classify(e)
                                        actionError = info.message
                                        actionFieldErrors = info.fieldErrors
                                    }
                                }
                            },
                        )
                    }
                }

                "Riwayat" -> {
                    LaunchedEffect(res.id) {
                        if (leaseHistory == null) {
                            loadingHistory = true
                            runCatching { container.api.getResidentLeases(res.id).data }
                                .onSuccess { leaseHistory = it }
                                .onFailure { actionError = ApiErrorParser.extractMessage(it) }
                            loadingHistory = false
                        }
                    }
                    when {
                        loadingHistory -> LoadingBox(Modifier.height(96.dp))
                        leaseHistory.isNullOrEmpty() -> Text(
                            text = "Belum ada riwayat kontrak sewa tercatat.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedInk,
                        )
                        else -> leaseHistory.orEmpty().forEach { item ->
                            Surface(
                                color = SurfaceMuted,
                                shape = KostkusRadii.cell,
                                border = BorderStroke(KostkusSpace.hairline, HairlineSubtle),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(KostkusSpace.lg),
                                    verticalArrangement = Arrangement.spacedBy(KostkusSpace.xs),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "Kamar ${item.room?.roomNumber ?: item.roomId}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = InkNavy900,
                                        )
                                        StatusBadge(item.status)
                                    }
                                    Text(
                                        text = "${item.startDate ?: "-"} s/d ${item.endDate ?: "Sekarang"}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MutedInk,
                                    )
                                    Text(
                                        text = "${Formatters.rupiah(item.monthlyPrice)} / bulan",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SlateNavy700,
                                    )
                                    if (!item.depositDeductionNotes.isNullOrBlank()) {
                                        Text(
                                            text = "Potongan deposit: ${item.depositDeductionNotes}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MutedInk,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    generatedCredentialNote?.let { (targetPhone, info) ->
        KostkusBottomSheet(
            title = "Kredensial Login Penghuni",
            subtitle = "Kirimkan langsung melalui WhatsApp atau salin teks",
            onDismiss = { generatedCredentialNote = null },
        ) {
            Surface(
                color = SurfaceMuted,
                shape = KostkusRadii.cell,
                border = BorderStroke(KostkusSpace.hairline, HairlineSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = info,
                    style = MaterialTheme.typography.bodyLarge,
                    color = InkNavy900,
                    modifier = Modifier.padding(KostkusSpace.lg),
                )
            }
            if (!targetPhone.isNullOrBlank()) {
                PrimaryNavyButton(
                    text = "Kirim Kredensial ke WhatsApp",
                    leadingIcon = Icons.AutoMirrored.Outlined.Chat,
                    onClick = {
                        WhatsAppHelper.openChat(context, targetPhone, info)
                        generatedCredentialNote = null
                    },
                )
            }
            SecondaryOutlineButton(
                text = "Salin Teks Kredensial",
                leadingIcon = Icons.Outlined.ContentCopy,
                onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Kredensial Kostkus", info))
                    Toast.makeText(context, "Kredensial disalin", Toast.LENGTH_SHORT).show()
                    generatedCredentialNote = null
                },
            )
        }
    }

    ktpPreviewUrl?.let { url ->
        ImagePreviewDialog("Dokumen KTP Penghuni", url) { ktpPreviewUrl = null }
    }
}

@Composable
fun PengelolaFinanceTab(
    container: AppContainer,
    cache: PengelolaSessionCache,
) {
    var section by rememberSaveable { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        SegmentedPillSwitch(
            options = listOf("Tagihan", "Pengeluaran & Laba"),
            selectedIndex = section,
            onSelect = { section = it },
        )
        if (section == 0) {
            PengelolaBillsSection(container = container, cache = cache)
        } else {
            PengelolaExpensesSection(container = container)
        }
    }
}

@Composable
private fun PengelolaBillsSection(
    container: AppContainer,
    cache: PengelolaSessionCache,
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val today = remember { LocalDate.now() }
    val thisMonth = remember { YearMonth.now() }
    var period by rememberSaveable { mutableStateOf(thisMonth.toString()) }
    val ym = YearMonth.parse(period)

    var statusFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var billQuery by rememberSaveable { mutableStateOf("") }
    val filterKey = "${ym.year}-${ym.monthValue}|" + (statusFilter ?: "__ALL__") + "|" + billQuery.trim()
    val summary = if (ym == thisMonth) cache.financeSummary else null
    val cachedPayments = cache.paymentsByStatus[filterKey]
    val payments = cachedPayments.orEmpty()

    var periodSummary by remember(ym) { mutableStateOf<PaymentSummaryDto?>(summary) }
    var selectedPayment by remember { mutableStateOf<PaymentDto?>(null) }
    var activeReceipt by remember { mutableStateOf<ReceiptDto?>(null) }
    var previewProofUrl by remember { mutableStateOf<String?>(null) }
    var currentPage by remember(filterKey) { mutableIntStateOf(1) }
    var hasMorePages by remember(filterKey) { mutableStateOf(false) }
    var loadingMore by remember { mutableStateOf(false) }
    var isLoading by remember(filterKey) { mutableStateOf(periodSummary == null && cachedPayments == null) }
    var isRefreshing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun reload(manualRefresh: Boolean = false, nextPage: Int = 1) {
        val append = nextPage > 1
        if (append) {
            loadingMore = true
        } else if (manualRefresh && (periodSummary != null || cache.paymentsByStatus.containsKey(filterKey))) {
            isRefreshing = true
        } else if (!cache.paymentsByStatus.containsKey(filterKey)) {
            isLoading = true
        }
        errorMessage = null
        scope.launch {
            runCatching {
                coroutineScope {
                    val sumDeferred = async {
                        if (append && periodSummary != null) {
                            periodSummary
                        } else {
                            container.api.getPaymentSummary(ym.monthValue, ym.year).data
                        }
                    }
                    val listDeferred = async {
                        container.api.getPayments(
                            month = ym.monthValue,
                            year = ym.year,
                            status = statusFilter,
                            search = billQuery.trim().ifEmpty { null },
                            page = nextPage,
                        )
                    }
                    sumDeferred.await() to listDeferred.await()
                }
            }.onSuccess { (sum, resp) ->
                periodSummary = sum
                if (ym == thisMonth) {
                    cache.financeSummary = sum
                    cache.dashboardSummary = sum
                }
                val merged = if (append) {
                    (cache.paymentsByStatus[filterKey].orEmpty() + resp.data).distinctBy { it.id }
                } else {
                    resp.data
                }
                cache.paymentsByStatus[filterKey] = merged
                currentPage = resp.meta?.currentPage ?: nextPage
                hasMorePages = resp.meta != null && resp.meta.currentPage < resp.meta.lastPage
            }.onFailure { err ->
                errorMessage = ApiErrorParser.extractMessage(err)
            }
            isLoading = false
            isRefreshing = false
            loadingMore = false
        }
    }

    LaunchedEffect(filterKey) {
        if (billQuery.isNotBlank()) delay(350)
        if (!cache.paymentsByStatus.containsKey(filterKey) || periodSummary == null) {
            reload()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = KostkusSpace.screenHorizontal),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(onClick = { period = ym.minusMonths(1).toString() }) {
                Icon(Icons.Outlined.ChevronLeft, contentDescription = "Bulan sebelumnya", tint = InkNavy900)
            }
            Text(
                text = Formatters.monthYear(ym.monthValue, ym.year),
                style = MaterialTheme.typography.titleMedium,
                color = InkNavy900,
            )
            IconButton(
                onClick = { period = ym.plusMonths(1).toString() },
                enabled = ym.isBefore(thisMonth),
            ) {
                Icon(
                    Icons.Outlined.ChevronRight,
                    contentDescription = "Bulan berikutnya",
                    tint = if (ym.isBefore(thisMonth)) InkNavy900 else MutedInk,
                )
            }
        }
        FilterPillRow(
            options = listOf(
                null to "Semua",
                "menunggu_verifikasi" to "Perlu Verifikasi",
                "belum_dibayar" to "Belum Bayar",
                "ditolak" to "Ditolak",
                "lunas" to "Lunas",
            ),
            selectedKey = statusFilter,
            onSelect = { statusFilter = it },
        )

        KostkusSearchField(
            value = billQuery,
            onValueChange = { billQuery = it },
            placeholder = "Cari nama penghuni, kamar, atau nomor invoice",
        )

        Box(Modifier.padding(horizontal = KostkusSpace.screenHorizontal)) {
            AnimatedMessageBanner(message = errorMessage, onDismiss = { errorMessage = null })
        }

        if (isLoading && periodSummary == null && payments.isEmpty()) {
            KostkusSkeletonList(cardCount = 2, showHeroStage = true)
        } else if (periodSummary == null && payments.isEmpty() && !errorMessage.isNullOrBlank()) {
            ConnectionErrorStateView(
                errorMessage = errorMessage.orEmpty(),
                onRetry = { reload() },
            )
        } else {
            KostkusPullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = { reload(manualRefresh = true) },
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = KostkusSpace.screenHorizontal,
                        end = KostkusSpace.screenHorizontal,
                        top = KostkusSpace.xs,
                        bottom = KostkusSpace.xl,
                    ),
                    verticalArrangement = Arrangement.spacedBy(KostkusSpace.md),
                ) {
                    periodSummary?.let { sum ->
                        item {
                            NavyHeroCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Pemasukan ${Formatters.monthYear(sum.month, sum.year)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = WhiteOnNavyMuted,
                                    )
                                    Box(
                                        modifier = Modifier
                                            .heightIn(min = KostkusSpace.touchMin)
                                            .semantics { role = Role.Button }
                                            .clickable {
                                                scope.launch {
                                                    runCatching {
                                                        container.api.generateMonthlyInvoices(
                                                            GenerateInvoicesRequest(today.monthValue, today.year)
                                                        )
                                                    }.onSuccess { reload(manualRefresh = true) }
                                                        .onFailure { errorMessage = ApiErrorParser.extractMessage(it) }
                                                }
                                            },
                                        contentAlignment = Alignment.CenterEnd,
                                    ) {
                                        Text(
                                            text = "Terbitkan Tagihan",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = SurfacePure,
                                            textDecoration = TextDecoration.Underline,
                                        )
                                    }
                                }
                                Text(
                                    text = Formatters.rupiah(sum.totalPaid),
                                    style = MaterialTheme.typography.displayMedium,
                                    color = SurfacePure,
                                )
                                HorizontalDivider(color = WhiteOnNavyRule)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column {
                                        Text("Total Ditagihkan", style = MaterialTheme.typography.labelMedium, color = WhiteOnNavyMuted)
                                        Text(Formatters.rupiah(sum.totalBilled), style = MaterialTheme.typography.titleMedium, color = SurfacePure)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Belum Terbayar", style = MaterialTheme.typography.labelMedium, color = WhiteOnNavyMuted)
                                        Text(Formatters.rupiah(sum.totalUnpaid), style = MaterialTheme.typography.titleMedium, color = SurfacePure)
                                    }
                                }
                            }
                        }
                    }

                    if (payments.isEmpty()) {
                        item {
                            EmptyStateView("Tidak Ada Tagihan", "Belum ada data tagihan untuk filter yang dipilih.")
                        }
                    } else {
                        items(payments, key = { it.id }) { pay ->
                            val stepIdx = when (pay.status) {
                                "lunas", "ditolak" -> 2
                                "menunggu_verifikasi" -> 1
                                else -> 0
                            }
                            val periodLabel = Formatters.monthYear(pay.billingMonth, pay.billingYear)
                            SwipeToWhatsAppBox(
                                modifier = Modifier.animateItem(),
                                actionLabel = if (pay.status == "lunas") "Kirim WA" else "Ingatkan",
                                enabled = !pay.resident?.phone.isNullOrBlank(),
                                onTriggerWhatsApp = {
                                    val invNo = pay.invoiceNumber?.let { " ($it)" }.orEmpty()
                                    val lateNote = if (pay.lateFee > 0) " termasuk denda ${Formatters.rupiah(pay.lateFee)}" else ""
                                    val msg = if (pay.status == "lunas") {
                                        "Halo ${pay.resident?.name ?: ""}, pembayaran sewa Kamar ${pay.room?.roomNumber ?: "-"}$invNo periode $periodLabel sebesar ${Formatters.rupiah(pay.total)} telah diterima (Lunas). Terima kasih."
                                    } else {
                                        "Halo ${pay.resident?.name ?: ""}, pengingat tagihan sewa Kamar ${pay.room?.roomNumber ?: "-"}$invNo periode $periodLabel sebesar ${Formatters.rupiah(pay.total)}$lateNote (jatuh tempo ${pay.dueDate ?: "-"}). Terima kasih."
                                    }
                                    WhatsAppHelper.openChat(context, pay.resident?.phone, msg)
                                },
                            ) {
                                WhiteSurfaceCard(
                                    onClick = {
                                        scope.launch {
                                            runCatching { container.api.getPaymentDetail(pay.id).data }
                                                .onSuccess { detail -> selectedPayment = detail ?: pay }
                                                .onFailure { selectedPayment = pay }
                                        }
                                    },
                                ) {
                                    CardHeaderWithBadge(
                                        title = "${pay.resident?.name ?: "-"}, Kamar ${pay.room?.roomNumber ?: "-"}",
                                        subtitle = "$periodLabel, jatuh tempo ${pay.dueDate ?: "-"}",
                                        status = pay.status,
                                        isOverdue = pay.isOverdue,
                                        leading = { AvatarBadge(pay.room?.roomNumber ?: "?", isNavySolid = pay.status == "menunggu_verifikasi") },
                                    )
                                    StatusTimelineStepper(
                                        steps = listOf(
                                            "Terbit",
                                            "Verifikasi",
                                            if (pay.status == "ditolak") "Ditolak" else "Lunas",
                                        ),
                                        activeIndex = stepIdx,
                                        isErrorState = pay.status == "ditolak" || pay.isOverdue,
                                    )
                                    HorizontalDivider(color = HairlineDivider)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(Formatters.rupiah(pay.total), style = MaterialTheme.typography.titleLarge, color = InkNavy900)
                                        Text(
                                            text = if (pay.status == "lunas") "Kwitansi" else "Periksa",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = SlateNavy700,
                                        )
                                    }
                                }
                            }
                        }
                        if (hasMorePages) {
                            item {
                                SecondaryOutlineButton(
                                    text = if (loadingMore) "Memuat..." else "Muat Lebih Banyak",
                                    enabled = !loadingMore,
                                    onClick = { reload(nextPage = currentPage + 1) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedPayment?.let { pay ->
        var rejectReason by remember { mutableStateOf("") }
        var actionErr by remember { mutableStateOf<String?>(null) }

        KostkusBottomSheet(
            title = "Tagihan Kamar ${pay.room?.roomNumber ?: "-"}",
            subtitle = "${pay.resident?.name ?: "-"} (${pay.invoiceNumber ?: "-"})",
            onDismiss = { selectedPayment = null },
        ) {
            AnimatedMessageBanner(message = actionErr, onDismiss = { actionErr = null })

            Surface(
                color = SurfaceMuted,
                shape = KostkusRadii.cell,
                border = BorderStroke(KostkusSpace.hairline, HairlineSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(KostkusSpace.lg), verticalArrangement = Arrangement.spacedBy(KostkusSpace.sm)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Sewa Pokok", color = MutedInk)
                        Text(Formatters.rupiah(pay.amount), fontWeight = FontWeight.SemiBold, color = InkNavy900)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Denda Keterlambatan", color = MutedInk)
                        Text(
                            Formatters.rupiah(pay.lateFee),
                            fontWeight = FontWeight.SemiBold,
                            color = if (pay.lateFee > 0) StatusDangerFg else InkNavy900,
                        )
                    }
                    HorizontalDivider(color = HairlineDivider)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Tagihan", fontWeight = FontWeight.SemiBold, color = InkNavy900)
                        Text(Formatters.rupiah(pay.total), style = MaterialTheme.typography.titleLarge, color = InkNavy900)
                    }
                }
            }

            val latestProof = pay.proofs?.firstOrNull()
            if (latestProof != null && !latestProof.imageUrl.isNullOrBlank()) {
                SecondaryOutlineButton(
                    text = "Lihat Foto Bukti Transfer",
                    onClick = { previewProofUrl = latestProof.imageUrl },
                )
            }

            if (pay.status == "menunggu_verifikasi") {
                SlideToConfirmButton(
                    text = "Geser untuk Setujui Lunas",
                    onConfirm = {
                        scope.launch {
                            runCatching {
                                container.api.verifyPayment(pay.id, VerifyPaymentRequest(action = "approve"))
                            }.onSuccess {
                                selectedPayment = null
                                cache.paymentsByStatus.clear()
                                cache.dashboard = null
                                reload(manualRefresh = true)
                            }.onFailure { actionErr = ApiErrorParser.extractMessage(it) }
                        }
                    },
                )

                HorizontalDivider(color = HairlineDivider)
                KostkusCleanField(
                    value = rejectReason,
                    onValueChange = { rejectReason = it },
                    label = "Alasan Penolakan Bukti",
                    placeholder = "Contoh: Foto bukti buram atau nominal kurang",
                )
                SecondaryOutlineButton(
                    text = "Tolak Bukti Pembayaran",
                    isDanger = true,
                    enabled = rejectReason.isNotBlank(),
                    onClick = {
                        scope.launch {
                            runCatching {
                                container.api.verifyPayment(
                                    pay.id,
                                    VerifyPaymentRequest(action = "reject", rejectionReason = rejectReason.trim())
                                )
                            }.onSuccess {
                                selectedPayment = null
                                cache.paymentsByStatus.clear()
                                cache.dashboard = null
                                reload(manualRefresh = true)
                            }.onFailure { actionErr = ApiErrorParser.extractMessage(it) }
                        }
                    },
                )
            }

            if (pay.status == "lunas") {
                PrimaryNavyButton(
                    text = "Buka & Bagikan Kwitansi Digital",
                    leadingIcon = Icons.AutoMirrored.Outlined.ReceiptLong,
                    onClick = {
                        scope.launch {
                            runCatching { container.api.getPaymentReceipt(pay.id).data }
                                .onSuccess { rc ->
                                    selectedPayment = null
                                    activeReceipt = rc
                                }
                                .onFailure { actionErr = ApiErrorParser.extractMessage(it) }
                        }
                    },
                )
            }

            if (!pay.resident?.phone.isNullOrBlank()) {
                SecondaryOutlineButton(
                    text = if (pay.status == "lunas") "Kirim Pesan WhatsApp" else "Kirim Pengingat via WhatsApp",
                    leadingIcon = Icons.AutoMirrored.Outlined.Chat,
                    onClick = {
                        val periodLabel = Formatters.monthYear(pay.billingMonth, pay.billingYear)
                        val msg = if (pay.status == "lunas") {
                            "Halo ${pay.resident?.name ?: ""}, pembayaran sewa Kamar ${pay.room?.roomNumber ?: "-"} periode $periodLabel sebesar ${Formatters.rupiah(pay.total)} telah diterima (Lunas)."
                        } else {
                            "Halo ${pay.resident?.name ?: ""}, pengingat tagihan sewa Kamar ${pay.room?.roomNumber ?: "-"} periode $periodLabel sebesar ${Formatters.rupiah(pay.total)} (jatuh tempo ${pay.dueDate ?: "-"})."
                        }
                        WhatsAppHelper.openChat(context, pay.resident?.phone, msg)
                    },
                )
            }

            if (pay.status != "lunas") {
                SecondaryOutlineButton(
                    text = "Catat Pembayaran Lunas Tunai",
                    onClick = {
                        scope.launch {
                            runCatching { container.api.recordCashPayment(pay.id) }
                                .onSuccess {
                                    selectedPayment = null
                                    reload(manualRefresh = true)
                                }
                                .onFailure { actionErr = ApiErrorParser.extractMessage(it) }
                        }
                    },
                )

                if (pay.lateFee > 0) {
                    TextButton(
                        onClick = {
                            scope.launch {
                                runCatching { container.api.waiveLateFee(pay.id) }
                                    .onSuccess {
                                        selectedPayment = null
                                        reload(manualRefresh = true)
                                    }
                                    .onFailure { actionErr = ApiErrorParser.extractMessage(it) }
                            }
                        },
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .heightIn(min = KostkusSpace.touchMin),
                    ) {
                        Text("Hapus Denda Keterlambatan", color = StatusDangerFg)
                    }
                }
            }
        }
    }

    activeReceipt?.let { rc ->
        DigitalReceiptSheet(
            receipt = rc,
            onDismiss = { activeReceipt = null },
        )
    }

    previewProofUrl?.let { url ->
        ImagePreviewDialog("Bukti Transfer Penghuni", url) { previewProofUrl = null }
    }
}
