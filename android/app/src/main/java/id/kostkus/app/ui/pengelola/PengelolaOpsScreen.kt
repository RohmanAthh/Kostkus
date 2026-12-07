package id.kostkus.app.ui.pengelola

import android.net.Uri
import id.kostkus.app.ui.components.rememberPhotoSourceLauncher
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import id.kostkus.app.data.model.PackageDto
import id.kostkus.app.data.model.PickupPackageRequest
import id.kostkus.app.data.model.ProcessCctvRequest
import id.kostkus.app.data.model.ResidentDto
import id.kostkus.app.data.model.ScheduleComplaintRequest
import id.kostkus.app.data.remote.ApiErrorParser
import id.kostkus.app.ui.components.AnimatedMessageBanner
import id.kostkus.app.ui.components.AvatarBadge
import id.kostkus.app.ui.components.CardHeaderWithBadge
import id.kostkus.app.ui.components.ConnectionErrorStateView
import id.kostkus.app.ui.components.EmptyStateView
import id.kostkus.app.ui.components.FilterPillRow
import id.kostkus.app.ui.components.ImagePreviewDialog
import id.kostkus.app.ui.components.KostkusBottomSheet
import id.kostkus.app.ui.components.KostkusCleanField
import id.kostkus.app.ui.components.KostkusDateTimeField
import id.kostkus.app.ui.components.KostkusPullToRefreshBox
import id.kostkus.app.ui.components.KostkusSearchField
import id.kostkus.app.ui.components.KostkusSkeletonList
import id.kostkus.app.ui.components.SecondaryOutlineButton
import id.kostkus.app.ui.components.SegmentedPillSwitch
import id.kostkus.app.ui.components.SelectablePill
import id.kostkus.app.ui.components.SlideToConfirmButton
import id.kostkus.app.ui.components.StatusTimelineStepper
import id.kostkus.app.ui.components.SwipeToWhatsAppBox
import id.kostkus.app.ui.components.WhiteSurfaceCard
import id.kostkus.app.ui.theme.InkNavy900
import id.kostkus.app.ui.theme.KostkusMotion
import id.kostkus.app.ui.theme.KostkusRadii
import id.kostkus.app.ui.theme.KostkusSpace
import id.kostkus.app.ui.theme.MutedInk
import id.kostkus.app.ui.theme.SlateNavy700
import id.kostkus.app.ui.theme.SurfacePure
import id.kostkus.app.ui.theme.rememberReduceMotion
import id.kostkus.app.util.Formatters
import id.kostkus.app.util.ImageCompressor
import id.kostkus.app.util.WhatsAppHelper
import id.kostkus.app.util.toPlainTextBody
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun PengelolaOpsTab(
    container: AppContainer,
    cache: PengelolaSessionCache,
    initialSection: Int = 0,
) {
    val reduceMotion = rememberReduceMotion()
    var section by rememberSaveable(initialSection) { mutableIntStateOf(initialSection) }

    Column(modifier = Modifier.fillMaxSize()) {
        SegmentedPillSwitch(
            options = listOf("Kendala", "Paket", "CCTV"),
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
            label = "pengelolaOpsSubSwap",
            modifier = Modifier.fillMaxSize(),
        ) { sec ->
            when (sec) {
                0 -> AdminComplaintsSection(container = container, cache = cache)
                1 -> AdminPackagesSection(container = container, cache = cache)
                else -> AdminCctvSection(container = container, cache = cache)
            }
        }
    }
}

@Composable
private fun AdminComplaintsSection(
    container: AppContainer,
    cache: PengelolaSessionCache,
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val complaints = cache.complaints.orEmpty()
    var statusFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val filteredComplaints = remember(complaints, statusFilter, searchQuery) {
        val byStatus = when (statusFilter) {
            "aktif" -> complaints.filter { it.status !in setOf("selesai", "dibatalkan") }
            "selesai" -> complaints.filter { it.status in setOf("selesai", "dibatalkan") }
            else -> complaints
        }
        val q = searchQuery.trim()
        if (q.isEmpty()) byStatus else byStatus.filter {
            it.title.contains(q, ignoreCase = true) ||
                it.description.contains(q, ignoreCase = true) ||
                (it.room?.roomNumber?.contains(q, ignoreCase = true) == true) ||
                (it.resident?.name?.contains(q, ignoreCase = true) == true)
        }
    }
    var selected by remember { mutableStateOf<ComplaintDto?>(null) }
    var previewUrl by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(cache.complaints == null) }
    var isRefreshing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun reload(manualRefresh: Boolean = false) {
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
            reload()
        }
    }

    if (isLoading && complaints.isEmpty()) {
        KostkusSkeletonList(cardCount = 3)
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        FilterPillRow(
            options = listOf(null to "Semua", "aktif" to "Aktif", "selesai" to "Selesai"),
            selectedKey = statusFilter,
            onSelect = { statusFilter = it },
        )
        KostkusSearchField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = "Cari kendala, kamar, atau penghuni",
        )
        KostkusPullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { reload(manualRefresh = true) },
        ) {
            if (filteredComplaints.isEmpty()) {
                if (!errorMessage.isNullOrBlank()) {
                    ConnectionErrorStateView(
                        errorMessage = errorMessage.orEmpty(),
                        onRetry = { reload() },
                    )
                } else {
                    EmptyStateView("Tidak Ada Kendala", "Seluruh kamar dalam kondisi baik tanpa antrean laporan.")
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
                    items(filteredComplaints, key = { it.id }) { item ->
                    val stepIdx = when (item.status) {
                        "selesai", "dibatalkan" -> 2
                        "dijadwalkan", "dikerjakan" -> 1
                        else -> 0
                    }
                    SwipeToWhatsAppBox(
                        modifier = Modifier.animateItem(),
                        enabled = !item.resident?.phone.isNullOrBlank(),
                        onTriggerWhatsApp = {
                            WhatsAppHelper.openChat(
                                context = context,
                                phone = item.resident?.phone,
                                message = "Halo ${item.resident?.name ?: ""} (Kamar ${item.room?.roomNumber ?: "-"}), menindaklanjuti laporan kendala \"${item.title}\" di Kostkus.",
                            )
                        },
                    ) {
                        WhiteSurfaceCard(
                            onClick = { selected = item },
                        ) {
                            CardHeaderWithBadge(
                                title = item.title,
                                subtitle = "Kamar ${item.room?.roomNumber ?: "-"}, ${item.resident?.name ?: "-"} (${Formatters.readableStatus(item.category)})",
                                status = item.status,
                                leading = { AvatarBadge(item.room?.roomNumber ?: "?", isNavySolid = item.status == "dilaporkan") },
                            )
                            StatusTimelineStepper(
                                steps = listOf(
                                    "Dilaporkan",
                                    if (item.status == "dikerjakan") "Dikerjakan" else "Dijadwalkan",
                                    if (item.status == "dibatalkan") "Dibatalkan" else "Selesai",
                                ),
                                activeIndex = stepIdx,
                                isErrorState = item.status == "dibatalkan",
                            )
                            Text(item.description, style = MaterialTheme.typography.bodyMedium, color = InkNavy900)
                            if (!item.photoUrl.isNullOrBlank()) {
                                TextButton(
                                    onClick = { previewUrl = item.photoUrl },
                                    modifier = Modifier.heightIn(min = KostkusSpace.touchMin),
                                ) {
                                    Text("Lihat Foto Kendala", color = SlateNavy700)
                                }
                            }
                        }
                    }
                    }
                }
            }
        }
    }

    selected?.let { comp ->
        val defaultSchedule = remember {
            LocalDateTime.now().plusDays(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
        }
        var scheduledAt by remember { mutableStateOf(comp.scheduledAt ?: defaultSchedule) }
        var notes by remember { mutableStateOf(comp.technicianNotes ?: "") }
        var resolutionUri by remember { mutableStateOf<Uri?>(null) }
        var err by remember { mutableStateOf<String?>(null) }

        val picker = rememberPhotoSourceLauncher("Foto Penyelesaian Kendala") { uri ->
            resolutionUri = uri
        }

        KostkusBottomSheet(
            title = "Kendala Kamar ${comp.room?.roomNumber ?: "-"}",
            subtitle = comp.title,
            onDismiss = { selected = null },
        ) {
            AnimatedMessageBanner(message = err, onDismiss = { err = null })

            Text(comp.description, style = MaterialTheme.typography.bodyLarge, color = InkNavy900)

            if (comp.status !in listOf("selesai", "dibatalkan")) {
                KostkusDateTimeField(
                    value = scheduledAt,
                    onValueChange = { scheduledAt = it },
                    label = "Jadwal Perbaikan",
                )
                KostkusCleanField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = "Catatan Teknisi atau Tindakan",
                    singleLine = false,
                    minLines = 2,
                )
                SecondaryOutlineButton(
                    text = "Simpan Jadwal Perbaikan",
                    onClick = {
                        scope.launch {
                            runCatching {
                                container.api.scheduleComplaint(
                                    comp.id,
                                    ScheduleComplaintRequest(scheduledAt.trim(), notes.trim().ifEmpty { null })
                                )
                            }.onSuccess {
                                selected = null
                                reload()
                            }.onFailure { err = ApiErrorParser.extractMessage(it) }
                        }
                    },
                )
                if (comp.status != "dikerjakan") {
                    SecondaryOutlineButton(
                        text = "Tandai Sedang Dikerjakan",
                        onClick = {
                            scope.launch {
                                runCatching { container.api.startComplaint(comp.id) }
                                    .onSuccess {
                                        selected = null
                                        reload()
                                    }
                                    .onFailure { err = ApiErrorParser.extractMessage(it) }
                            }
                        },
                    )
                }
                SecondaryOutlineButton(
                    text = if (resolutionUri != null) "Foto Hasil Perbaikan Terlampir" else "Lampirkan Foto Hasil Perbaikan (Opsional)",
                    leadingIcon = Icons.Outlined.Image,
                    onClick = { picker.openSourcePicker() },
                )
                SlideToConfirmButton(
                    text = "Geser untuk Tandai Selesai",
                    onConfirm = {
                        scope.launch {
                            runCatching {
                                val photoPart = resolutionUri?.let {
                                    ImageCompressor.uriToMultipart(context, it, "resolution_photo")
                                }
                                container.api.resolveComplaint(
                                    complaintId = comp.id,
                                    technicianNotes = notes.trim().takeIf { it.isNotEmpty() }?.toPlainTextBody(),
                                    resolutionPhoto = photoPart,
                                )
                            }.onSuccess {
                                selected = null
                                reload()
                            }.onFailure { err = ApiErrorParser.extractMessage(it) }
                        }
                    },
                )
            }
        }
    }

    previewUrl?.let { url ->
        ImagePreviewDialog("Foto Kendala Kamar", url) { previewUrl = null }
    }
}

@Composable
private fun AdminPackagesSection(
    container: AppContainer,
    cache: PengelolaSessionCache,
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val packages = cache.packages.orEmpty()
    var statusFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val filteredPackages = remember(packages, statusFilter, searchQuery) {
        val byStatus = when (statusFilter) {
            "aktif" -> packages.filter { it.status == "menunggu_diambil" }
            "selesai" -> packages.filter { it.status == "sudah_diambil" }
            else -> packages
        }
        val q = searchQuery.trim()
        if (q.isEmpty()) byStatus else byStatus.filter {
            it.courierName.contains(q, ignoreCase = true) ||
                (it.trackingNumber?.contains(q, ignoreCase = true) == true) ||
                (it.room?.roomNumber?.contains(q, ignoreCase = true) == true) ||
                (it.resident?.name?.contains(q, ignoreCase = true) == true)
        }
    }
    val activeResidents = cache.opsActiveResidents.orEmpty()
    var showAddSheet by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(cache.packages == null) }
    var isRefreshing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun reload(manualRefresh: Boolean = false) {
        if (manualRefresh && cache.packages != null) {
            isRefreshing = true
        } else if (cache.packages == null) {
            isLoading = true
        }
        errorMessage = null
        scope.launch {
            runCatching {
                coroutineScope {
                    val pkgsDeferred = async { container.api.getPackages().data }
                    val resDeferred = async {
                        if (!manualRefresh && cache.opsActiveResidents != null) {
                            cache.opsActiveResidents!!
                        } else {
                            container.api.getResidents(isActive = true).data
                        }
                    }
                    pkgsDeferred.await() to resDeferred.await()
                }
            }.onSuccess { (pkgs, res) ->
                cache.packages = pkgs
                cache.opsActiveResidents = res
            }.onFailure {
                errorMessage = ApiErrorParser.extractMessage(it)
            }
            isLoading = false
            isRefreshing = false
        }
    }

    LaunchedEffect(Unit) {
        if (cache.packages == null) {
            reload()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        FilterPillRow(
            options = listOf(null to "Semua", "aktif" to "Menunggu", "selesai" to "Diambil"),
            selectedKey = statusFilter,
            onSelect = { statusFilter = it },
        )
        KostkusSearchField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = "Cari kurir, resi, kamar, atau penghuni",
        )
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (isLoading && packages.isEmpty()) {
                KostkusSkeletonList(cardCount = 3)
            } else {
                KostkusPullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = { reload(manualRefresh = true) },
                ) {
                    if (filteredPackages.isEmpty()) {
                        if (!errorMessage.isNullOrBlank()) {
                            ConnectionErrorStateView(
                                errorMessage = errorMessage.orEmpty(),
                                onRetry = { reload() },
                            )
                        } else {
                            EmptyStateView("Belum Ada Paket Masuk", "Catat kiriman paket penghuni melalui tombol di kanan bawah.")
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
                            items(filteredPackages, key = { it.id }) { pkg ->
                            val waMsg = "Halo ${pkg.resident?.name ?: ""} (Kamar ${pkg.room?.roomNumber ?: "-"}), paket ${pkg.courierName}${if (!pkg.trackingNumber.isNullOrBlank()) " (${pkg.trackingNumber})" else ""} sudah tiba di pos jaga Kostkus. Silakan diambil."
                            SwipeToWhatsAppBox(
                                modifier = Modifier.animateItem(),
                                actionLabel = "Info WA",
                                enabled = !pkg.resident?.phone.isNullOrBlank(),
                                onTriggerWhatsApp = {
                                    WhatsAppHelper.openChat(context, pkg.resident?.phone, waMsg)
                                },
                            ) {
                                WhiteSurfaceCard {
                                    CardHeaderWithBadge(
                                        title = "${pkg.resident?.name ?: "-"}, Kamar ${pkg.room?.roomNumber ?: "-"}",
                                        subtitle = if (!pkg.trackingNumber.isNullOrBlank()) {
                                            "${pkg.courierName} (${pkg.trackingNumber})"
                                        } else {
                                            pkg.courierName
                                        },
                                        status = pkg.status,
                                        leading = { AvatarBadge(pkg.room?.roomNumber ?: "?", isNavySolid = pkg.status == "menunggu_diambil") },
                                    )
                                    if (pkg.status == "menunggu_diambil") {
                                        if (!pkg.resident?.phone.isNullOrBlank()) {
                                            SecondaryOutlineButton(
                                                text = "Kabari Penghuni via WhatsApp",
                                                leadingIcon = Icons.AutoMirrored.Outlined.Chat,
                                                onClick = {
                                                    WhatsAppHelper.openChat(context, pkg.resident?.phone, waMsg)
                                                },
                                            )
                                        }
                                        SlideToConfirmButton(
                                            text = "Geser untuk Konfirmasi Diambil",
                                            onConfirm = {
                                                scope.launch {
                                                    runCatching {
                                                        container.api.pickupPackage(
                                                            pkg.id,
                                                            PickupPackageRequest(pickedUpByName = pkg.resident?.name)
                                                        )
                                                    }.onSuccess { reload(manualRefresh = true) }
                                                }
                                            },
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
            onClick = { showAddSheet = true },
            shape = KostkusRadii.pill,
            containerColor = InkNavy900,
            contentColor = SurfacePure,
            icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
            text = { Text("Catat Paket", style = MaterialTheme.typography.labelLarge) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(KostkusSpace.screenHorizontal),
        )
        }
    }

    if (showAddSheet) {
        var selectedResidentId by remember { mutableStateOf(activeResidents.firstOrNull()?.id) }
        var courier by remember { mutableStateOf("JNE") }
        var tracking by remember { mutableStateOf("") }
        var photoUri by remember { mutableStateOf<Uri?>(null) }
        var saving by remember { mutableStateOf(false) }

        val picker = rememberPhotoSourceLauncher("Foto Paket Masuk") { uri ->
            photoUri = uri
        }

        KostkusBottomSheet(
            title = "Catat Paket Masuk",
            subtitle = "Pemberitahuan otomatis dikirim ke akun penghuni",
            onDismiss = { if (!saving) showAddSheet = false },
        ) {
            if (activeResidents.isEmpty()) {
                AnimatedMessageBanner(message = "Belum ada penghuni aktif yang dapat dipilih.")
            } else {
                Text("Pilih Kamar Penerima", style = MaterialTheme.typography.labelMedium, color = MutedInk)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(KostkusSpace.sm),
                ) {
                    activeResidents.forEach { res ->
                        SelectablePill(
                            label = "${res.activeLease?.room?.roomNumber ?: "-"} (${res.name})",
                            selected = selectedResidentId == res.id,
                            onClick = { selectedResidentId = res.id },
                        )
                    }
                }
            }
            KostkusCleanField(value = courier, onValueChange = { courier = it }, label = "Nama Kurir atau Ekspedisi")
            KostkusCleanField(value = tracking, onValueChange = { tracking = it }, label = "Nomor Resi (Opsional)")
            SecondaryOutlineButton(
                text = if (photoUri != null) "Foto Paket Siap Diunggah" else "Lampirkan Foto Paket (Opsional)",
                leadingIcon = Icons.Outlined.Image,
                onClick = { picker.openSourcePicker() },
            )
            SlideToConfirmButton(
                text = "Geser untuk Simpan Paket",
                enabled = selectedResidentId != null && courier.isNotBlank(),
                loading = saving,
                onConfirm = {
                    val userId = selectedResidentId ?: return@SlideToConfirmButton
                    saving = true
                    scope.launch {
                        runCatching {
                            val photoPart = photoUri?.let { ImageCompressor.uriToMultipart(context, it, "photo") }
                            container.api.createPackage(
                                userId = userId.toString().toPlainTextBody(),
                                courierName = courier.trim().toPlainTextBody(),
                                trackingNumber = tracking.trim().takeIf { it.isNotEmpty() }?.toPlainTextBody(),
                                photo = photoPart,
                            )
                        }.onSuccess {
                            showAddSheet = false
                            reload()
                        }
                        saving = false
                    }
                },
            )
        }
    }
}

@Composable
private fun AdminCctvSection(
    container: AppContainer,
    cache: PengelolaSessionCache,
) {
    val scope = rememberCoroutineScope()
    val requests = cache.cctvRequests.orEmpty()
    var statusFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val filteredRequests = remember(requests, statusFilter, searchQuery) {
        val byStatus = when (statusFilter) {
            "aktif" -> requests.filter { it.status in setOf("diajukan", "diproses") }
            "selesai" -> requests.filter { it.status in setOf("disetujui", "ditolak") }
            else -> requests
        }
        val q = searchQuery.trim()
        if (q.isEmpty()) byStatus else byStatus.filter {
            it.cameraArea.contains(q, ignoreCase = true) ||
                it.reason.contains(q, ignoreCase = true) ||
                (it.room?.roomNumber?.contains(q, ignoreCase = true) == true) ||
                (it.resident?.name?.contains(q, ignoreCase = true) == true)
        }
    }
    var selected by remember { mutableStateOf<CctvRequestDto?>(null) }
    var isLoading by remember { mutableStateOf(cache.cctvRequests == null) }
    var isRefreshing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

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

    if (isLoading && requests.isEmpty()) {
        KostkusSkeletonList(cardCount = 3)
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        FilterPillRow(
            options = listOf(null to "Semua", "aktif" to "Menunggu", "selesai" to "Selesai"),
            selectedKey = statusFilter,
            onSelect = { statusFilter = it },
        )
        KostkusSearchField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = "Cari area kamera, kamar, atau penghuni",
        )
        KostkusPullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { reload(manualRefresh = true) },
        ) {
            if (filteredRequests.isEmpty()) {
                if (!errorMessage.isNullOrBlank()) {
                    ConnectionErrorStateView(
                        errorMessage = errorMessage.orEmpty(),
                        onRetry = { reload() },
                    )
                } else {
                    EmptyStateView("Tidak Ada Permintaan CCTV", "Permintaan pengecekan rekaman kamera dari penghuni akan tampil di sini.")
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
                    items(filteredRequests, key = { it.id }) { item ->
                    val stepIdx = when (item.status) {
                        "disetujui", "ditolak" -> 2
                        "diproses" -> 1
                        else -> 0
                    }
                    WhiteSurfaceCard(
                        modifier = Modifier.animateItem(),
                        onClick = { selected = item },
                    ) {
                        CardHeaderWithBadge(
                            title = "${item.cameraArea}, Kamar ${item.room?.roomNumber ?: "-"}",
                            subtitle = "${item.incidentDate ?: "-"} (${item.timeRangeStart} sampai ${item.timeRangeEnd}), ${item.resident?.name ?: "-"}",
                            status = item.status,
                            leading = { AvatarBadge(item.room?.roomNumber ?: "?", isNavySolid = item.status == "diajukan") },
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
                    }
                    }
                }
            }
        }
    }

    selected?.let { req ->
        val defaultExpiry = remember {
            LocalDateTime.now().plusHours(24).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
        }
        var footageUrl by remember { mutableStateOf(req.footageUrl ?: "") }
        var expiresAt by remember { mutableStateOf(defaultExpiry) }
        var adminNotes by remember { mutableStateOf(req.adminNotes ?: "") }
        var err by remember { mutableStateOf<String?>(null) }

        KostkusBottomSheet(
            title = "Permintaan CCTV",
            subtitle = "${req.resident?.name ?: "-"} (Kamar ${req.room?.roomNumber ?: "-"})",
            onDismiss = { selected = null },
        ) {
            AnimatedMessageBanner(message = err, onDismiss = { err = null })

            Text("Kronologi: ${req.reason}", style = MaterialTheme.typography.bodyLarge, color = InkNavy900)
            KostkusCleanField(
                value = footageUrl,
                onValueChange = { footageUrl = it },
                label = "Tautan Rekaman (Cloud / Drive)",
                placeholder = "https://...",
            )
            KostkusDateTimeField(
                value = expiresAt,
                onValueChange = { expiresAt = it },
                label = "Batas Waktu Akses Rekaman",
            )
            KostkusCleanField(
                value = adminNotes,
                onValueChange = { adminNotes = it },
                label = "Catatan Pengelola atau Alasan Penolakan",
                singleLine = false,
                minLines = 2,
            )
            SlideToConfirmButton(
                text = "Geser untuk Bagikan Rekaman",
                enabled = footageUrl.isNotBlank(),
                onConfirm = {
                    scope.launch {
                        runCatching {
                            container.api.processCctvRequest(
                                req.id,
                                ProcessCctvRequest(
                                    action = "approve",
                                    footageUrl = footageUrl.trim(),
                                    footageExpiresAt = expiresAt.trim(),
                                    adminNotes = adminNotes.trim().ifEmpty { null },
                                )
                            )
                        }.onSuccess {
                            selected = null
                            reload()
                        }.onFailure { err = ApiErrorParser.extractMessage(it) }
                    }
                },
            )
            SecondaryOutlineButton(
                text = "Tolak Permintaan",
                isDanger = true,
                enabled = adminNotes.isNotBlank(),
                onClick = {
                    scope.launch {
                        runCatching {
                            container.api.processCctvRequest(
                                req.id,
                                ProcessCctvRequest(
                                    action = "reject",
                                    adminNotes = adminNotes.trim(),
                                )
                            )
                        }.onSuccess {
                            selected = null
                            reload()
                        }.onFailure { err = ApiErrorParser.extractMessage(it) }
                    }
                },
            )
        }
    }
}
