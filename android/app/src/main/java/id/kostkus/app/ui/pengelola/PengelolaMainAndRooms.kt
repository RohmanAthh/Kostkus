package id.kostkus.app.ui.pengelola

import android.Manifest
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.ui.platform.LocalContext
import id.kostkus.app.util.LocationHelper
import id.kostkus.app.util.rememberPermissionFlow

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.BuildCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.BuildCircle
import androidx.compose.material.icons.outlined.Chair
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.kostkus.app.AppContainer
import id.kostkus.app.data.model.BankAccountDto
import id.kostkus.app.data.model.CctvRequestDto
import id.kostkus.app.data.model.ComplaintDto
import id.kostkus.app.data.model.CreateInventoryLogRequest
import id.kostkus.app.data.model.InventoryLogDto
import id.kostkus.app.data.model.LeaseDto
import id.kostkus.app.data.model.PackageDto
import id.kostkus.app.data.model.PaymentDto
import id.kostkus.app.data.model.PaymentSummaryDto
import id.kostkus.app.data.model.PengelolaDashboardDto
import id.kostkus.app.data.model.ResidentDto
import id.kostkus.app.data.model.RoomDto
import id.kostkus.app.data.model.RoomInventoryDto
import id.kostkus.app.data.model.SettingsDto
import id.kostkus.app.data.model.UpsertInventoryRequest
import id.kostkus.app.data.model.UpsertRoomRequest
import id.kostkus.app.data.remote.ApiErrorParser
import id.kostkus.app.ui.components.AnimatedMessageBanner
import id.kostkus.app.ui.components.AvatarBadge
import id.kostkus.app.ui.components.CardHeaderWithBadge
import id.kostkus.app.ui.components.CircleHeaderAction
import id.kostkus.app.ui.components.ConnectionErrorStateView
import id.kostkus.app.ui.components.EmptyStateView
import id.kostkus.app.ui.components.FilterPillRow
import id.kostkus.app.ui.components.GroupedActionRow
import id.kostkus.app.ui.components.KostkusBottomBar
import id.kostkus.app.ui.components.KostkusBottomSheet
import id.kostkus.app.ui.components.KostkusCleanField
import id.kostkus.app.ui.components.KostkusConfirmDialog
import id.kostkus.app.ui.components.KostkusPullToRefreshBox
import id.kostkus.app.ui.components.KostkusRupiahField
import id.kostkus.app.ui.components.KostkusSkeletonList
import id.kostkus.app.ui.components.SecondaryOutlineButton
import id.kostkus.app.ui.components.KostkusTopBar
import id.kostkus.app.ui.components.LoadingBox
import id.kostkus.app.ui.components.NavTabItem
import id.kostkus.app.ui.components.NavyHeroCard
import id.kostkus.app.ui.components.OfflineConnectivityBanner
import id.kostkus.app.ui.components.KostkusSearchField
import id.kostkus.app.ui.components.ProfileBottomSheet
import id.kostkus.app.ui.components.PrimaryNavyButton
import id.kostkus.app.ui.components.SegmentedPillSwitch
import id.kostkus.app.ui.components.SelectablePill
import id.kostkus.app.ui.components.ShuttlePillButton
import id.kostkus.app.ui.components.SlideToConfirmButton
import id.kostkus.app.ui.components.StatusBadge
import id.kostkus.app.ui.components.WhiteSurfaceCard
import id.kostkus.app.ui.penghuni.NotificationsBottomSheet
import id.kostkus.app.ui.theme.CanvasAlabaster
import id.kostkus.app.ui.theme.HairlineDivider
import id.kostkus.app.ui.theme.HairlineSubtle
import id.kostkus.app.ui.theme.InkNavy900
import id.kostkus.app.ui.theme.KostkusMotion
import id.kostkus.app.ui.theme.KostkusRadii
import id.kostkus.app.ui.theme.KostkusSpace
import id.kostkus.app.ui.theme.MutedInk
import id.kostkus.app.ui.theme.SlateNavy700
import id.kostkus.app.ui.theme.StaggerItem
import id.kostkus.app.ui.theme.StatusDangerFg
import id.kostkus.app.ui.theme.SurfaceMuted
import id.kostkus.app.ui.theme.SurfacePure
import id.kostkus.app.ui.theme.VacantDashStroke
import id.kostkus.app.ui.theme.WhiteOnNavyMuted
import id.kostkus.app.ui.theme.rememberReduceMotion
import id.kostkus.app.util.Formatters
import kotlinx.coroutines.launch
import java.time.LocalDate

class PengelolaSessionCache {
    var dashboard by mutableStateOf<PengelolaDashboardDto?>(null)
    var dashboardSummary by mutableStateOf<PaymentSummaryDto?>(null)
    var dashboardRooms by mutableStateOf<List<RoomDto>?>(null)
    var dashboardStaggerDone by mutableStateOf(false)

    val roomsByStatus = mutableStateMapOf<String, List<RoomDto>>()
    val residentsByActive = mutableStateMapOf<Boolean, List<ResidentDto>>()
    var availableRooms by mutableStateOf<List<RoomDto>?>(null)

    var financeSummary by mutableStateOf<PaymentSummaryDto?>(null)
    val paymentsByStatus = mutableStateMapOf<String, List<PaymentDto>>()

    var complaints by mutableStateOf<List<ComplaintDto>?>(null)
    var packages by mutableStateOf<List<PackageDto>?>(null)
    var opsActiveResidents by mutableStateOf<List<ResidentDto>?>(null)
    var cctvRequests by mutableStateOf<List<CctvRequestDto>?>(null)

    fun invalidateRoomsAndDashboard() {
        dashboard = null
        dashboardRooms = null
        roomsByStatus.clear()
        availableRooms = null
    }
}

@Composable
fun PengelolaMainScreen(container: AppContainer, userName: String) {
    val scope = rememberCoroutineScope()
    val reduceMotion = rememberReduceMotion()
    val stateHolder = rememberSaveableStateHolder()
    val cache = remember { PengelolaSessionCache() }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var opsInitialSection by rememberSaveable { mutableIntStateOf(0) }
    var kostTitle by rememberSaveable { mutableStateOf("Kostkus Pusat") }
    var showNotifications by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showProfile by remember { mutableStateOf(false) }
    var hasResumedOnce by remember { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (hasResumedOnce) {
                    scope.launch {
                        runCatching { container.api.pengelolaDashboard().data }
                            .onSuccess { dash ->
                                if (dash != null) {
                                    cache.dashboard = dash
                                }
                            }
                    }
                } else {
                    hasResumedOnce = true
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val tabs = remember {
        listOf(
            NavTabItem("Ringkasan", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
            NavTabItem("Kamar", Icons.Filled.Apartment, Icons.Outlined.Apartment),
            NavTabItem("Penghuni", Icons.Filled.Groups, Icons.Outlined.Groups),
            NavTabItem("Kas", Icons.Filled.Payments, Icons.Outlined.Payments),
            NavTabItem("Layanan", Icons.Filled.BuildCircle, Icons.Outlined.BuildCircle),
        )
    }

    val (title, subtitle) = when (selectedTab) {
        0 -> kostTitle to "Pengelola ($userName)"
        1 -> "Manajemen Kamar" to kostTitle
        2 -> "Penghuni & Kontrak" to kostTitle
        3 -> "Keuangan & Verifikasi" to kostTitle
        else -> "Operasional Harian" to kostTitle
    }

    Scaffold(
        containerColor = CanvasAlabaster,
        topBar = {
            Box(Modifier.statusBarsPadding()) {
                KostkusTopBar(
                    title = title,
                    subtitle = subtitle,
                    actions = {
                        CircleHeaderAction(
                            icon = Icons.Outlined.Notifications,
                            contentDesc = "Pemberitahuan",
                            onClick = { showNotifications = true },
                        )
                        CircleHeaderAction(
                            icon = Icons.Outlined.Settings,
                            contentDesc = "Pengaturan Kost",
                            onClick = { showSettings = true },
                        )
                        CircleHeaderAction(
                            icon = Icons.Outlined.Person,
                            contentDesc = "Profil dan keamanan akun",
                            onClick = { showProfile = true },
                        )
                    },
                )
            }
        },
        bottomBar = {
            KostkusBottomBar(
                tabs = tabs,
                selectedIndex = selectedTab,
                onSelect = { selectedTab = it },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            OfflineConnectivityBanner()
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    KostkusMotion.directionalTabTransform(
                        forward = targetState >= initialState,
                        reduceMotion = reduceMotion,
                    )
                },
                label = "pengelolaTabSwap",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) { tab ->
                stateHolder.SaveableStateProvider("pengelola_tab_$tab") {
                    when (tab) {
                        0 -> PengelolaDashboardTab(
                            container = container,
                            cache = cache,
                            onKostNameLoaded = { kostTitle = it },
                            onJumpTab = { targetTab, opsSec ->
                                opsInitialSection = opsSec
                                selectedTab = targetTab
                            },
                        )
                        1 -> PengelolaRoomsTab(
                            container = container,
                            cache = cache,
                        )
                        2 -> PengelolaResidentsTab(
                            container = container,
                            cache = cache,
                        )
                        3 -> PengelolaFinanceTab(
                            container = container,
                            cache = cache,
                        )
                        else -> PengelolaOpsTab(
                            container = container,
                            cache = cache,
                            initialSection = opsInitialSection,
                        )
                    }
                }
            }
        }
    }

    if (showNotifications) {
        NotificationsBottomSheet(
            container = container,
            onDismiss = { showNotifications = false },
            onMarkedAllRead = {},
        )
    }

    if (showSettings) {
        KostSettingsBottomSheet(
            container = container,
            onDismiss = { showSettings = false },
        )
    }

    if (showProfile) {
        ProfileBottomSheet(container = container, onDismiss = { showProfile = false })
    }
}

@Composable
private fun PengelolaDashboardTab(
    container: AppContainer,
    cache: PengelolaSessionCache,
    onKostNameLoaded: (String) -> Unit,
    onJumpTab: (Int, Int) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val today = remember { LocalDate.now() }

    val data = cache.dashboard
    val summary = cache.dashboardSummary
    val roomList = cache.dashboardRooms.orEmpty()
    var showVacantOnly by rememberSaveable { mutableStateOf(false) }
    var showAnnouncementManager by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(data == null) }
    var isRefreshing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val skipStagger = remember { cache.dashboardStaggerDone }

    fun reload(manualRefresh: Boolean = false) {
        if (manualRefresh && cache.dashboard != null) {
            isRefreshing = true
        } else if (cache.dashboard == null) {
            isLoading = true
        }
        errorMessage = null
        scope.launch {
            runCatching {
                container.api.pengelolaDashboard().data
            }.onSuccess { dash ->
                cache.dashboard = dash
                if (dash?.paymentSummary != null) {
                    cache.dashboardSummary = dash.paymentSummary
                    cache.financeSummary = dash.paymentSummary
                }
                if (dash?.roomList != null) {
                    cache.dashboardRooms = dash.roomList
                    cache.roomsByStatus["__ALL__"] = dash.roomList
                    cache.availableRooms = dash.roomList.filter { it.status == "tersedia" }
                }
                cache.dashboardStaggerDone = true
                dash?.kostName?.takeIf { it.isNotBlank() }?.let(onKostNameLoaded)
            }.onFailure { err ->
                errorMessage = ApiErrorParser.extractMessage(err)
            }
            isLoading = false
            isRefreshing = false
        }
    }

    LaunchedEffect(Unit) {
        if (cache.dashboard == null) {
            reload()
        }
    }

    if (isLoading && data == null) {
        KostkusSkeletonList(cardCount = 2, showHeroStage = true)
        return
    }
    if (data == null && !errorMessage.isNullOrBlank()) {
        ConnectionErrorStateView(
            errorMessage = errorMessage.orEmpty(),
            onRetry = { reload() },
        )
        return
    }

    val roomsSummary = data?.rooms
    val totalRooms = roomsSummary?.total ?: roomList.size
    val occupiedRooms = roomsSummary?.terisi ?: roomList.count { it.status == "terisi" }
    val vacantCount = roomsSummary?.tersedia ?: roomList.count { it.status == "tersedia" }
    val pendingVerification = data?.finance?.pendingVerificationCount ?: 0
    val overdueCount = data?.finance?.overdueCount ?: 0

    val filteredMatrix = remember(roomList, showVacantOnly) {
        if (showVacantOnly) roomList.filter { it.status == "tersedia" } else roomList
    }

    KostkusPullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { reload(manualRefresh = true) },
    ) {
    LazyColumn(
        contentPadding = PaddingValues(
            start = KostkusSpace.screenHorizontal,
            end = KostkusSpace.screenHorizontal,
            top = KostkusSpace.sm,
            bottom = KostkusSpace.xl,
        ),
        verticalArrangement = Arrangement.spacedBy(KostkusSpace.sectionGap),
    ) {
        if (!errorMessage.isNullOrBlank()) {
            item {
                AnimatedMessageBanner(message = errorMessage, onDismiss = { errorMessage = null })
            }
        }

        // Occupancy KPI strip right above stage
        item {
            StaggerItem(index = 0, alreadyPlayed = skipStagger) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Okupansi Kamar",
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedInk,
                    )
                    Text(
                        text = "$occupiedRooms / $totalRooms kamar terisi",
                        style = MaterialTheme.typography.labelLarge,
                        color = InkNavy900,
                    )
                }
            }
        }

        // Standalone Deep Navy Revenue & Verification Stage (1:1 with validated preview)
        item {
            StaggerItem(index = 1, alreadyPlayed = skipStagger) {
                NavyHeroCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Penerimaan ${Formatters.monthYear(today.monthValue, today.year)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = WhiteOnNavyMuted,
                        )
                        Text(
                            text = "Target ${Formatters.rupiah(summary?.totalBilled ?: 0L)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = WhiteOnNavyMuted,
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(KostkusSpace.xs)) {
                        Text(
                            text = Formatters.rupiah(summary?.totalPaid ?: 0L),
                            style = MaterialTheme.typography.displayMedium,
                            color = SurfacePure,
                        )
                        Text(
                            text = if (pendingVerification > 0) {
                                "$pendingVerification bukti transfer menunggu verifikasi"
                            } else {
                                "Tidak ada antrean bukti transfer"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = WhiteOnNavyMuted,
                        )
                    }

                    ShuttlePillButton(
                        text = if (pendingVerification > 0) {
                            "Periksa Bukti Transfer ($pendingVerification)"
                        } else {
                            "Kelola Tagihan Sewa"
                        },
                        inverseOnNavy = true,
                        onClick = { onJumpTab(3, 0) },
                    )
                }
            }
        }

        // Interactive Room Matrix Card (with Allowed Pattern: dashed border on vacant rooms)
        if (roomList.isNotEmpty()) {
            item {
                StaggerItem(index = 2, alreadyPlayed = skipStagger) {
                    WhiteSurfaceCard(
                        contentPadding = PaddingValues(14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Daftar Kamar",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkNavy900,
                            )
                            Surface(
                                color = SurfaceMuted,
                                shape = KostkusRadii.pill,
                            ) {
                                Row(
                                    modifier = Modifier.padding(KostkusSpace.xxs),
                                    horizontalArrangement = Arrangement.spacedBy(KostkusSpace.xxs),
                                ) {
                                    MatrixFilterChip(
                                        label = "Semua",
                                        active = !showVacantOnly,
                                        onClick = { showVacantOnly = false },
                                    )
                                    MatrixFilterChip(
                                        label = "Kosong ($vacantCount)",
                                        active = showVacantOnly,
                                        onClick = { showVacantOnly = true },
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(KostkusSpace.xs))

                        val rows = filteredMatrix.chunked(3)
                        if (rows.isEmpty()) {
                            Text(
                                text = "Seluruh kamar sedang terisi.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedInk,
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(KostkusSpace.sm)) {
                                rows.forEach { rowRooms ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(KostkusSpace.sm),
                                    ) {
                                        rowRooms.forEach { rm ->
                                            RoomMatrixTile(
                                                room = rm,
                                                modifier = Modifier.weight(1f),
                                                onClick = { onJumpTab(1, 0) },
                                            )
                                        }
                                        repeat(3 - rowRooms.size) {
                                            Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Grouped Operational Queue Card
        item {
            StaggerItem(index = 3, alreadyPlayed = skipStagger) {
                WhiteSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                    if (overdueCount > 0) {
                        GroupedActionRow(
                            icon = Icons.Outlined.WarningAmber,
                            title = "Tagihan Lewat Jatuh Tempo",
                            subtitle = "Perlu tindak lanjut pembayaran",
                            trailingText = overdueCount.toString(),
                            onClick = { onJumpTab(3, 0) },
                        )
                        HorizontalDivider(color = HairlineDivider)
                    }
                    GroupedActionRow(
                        icon = Icons.Outlined.Build,
                        title = "Kendala Kamar Aktif",
                        subtitle = "Jadwalkan perbaikan fasilitas",
                        trailingText = (data?.queues?.activeComplaintsCount ?: 0).toString(),
                        onClick = { onJumpTab(4, 0) },
                    )
                    HorizontalDivider(color = HairlineDivider)
                    GroupedActionRow(
                        icon = Icons.Outlined.Inventory2,
                        title = "Paket di Pos Jaga",
                        subtitle = "Kiriman belum diambil penghuni",
                        trailingText = (data?.queues?.uncollectedPackagesCount ?: 0).toString(),
                        onClick = { onJumpTab(4, 1) },
                    )
                    HorizontalDivider(color = HairlineDivider)
                    GroupedActionRow(
                        icon = Icons.Outlined.Videocam,
                        title = "Permintaan Cek CCTV",
                        subtitle = "Tinjau permohonan akses rekaman",
                        trailingText = (data?.queues?.pendingCctvRequestsCount ?: 0).toString(),
                        onClick = { onJumpTab(4, 2) },
                    )
                    HorizontalDivider(color = HairlineDivider)
                    GroupedActionRow(
                        icon = Icons.Outlined.Campaign,
                        title = "Pengumuman Kost",
                        subtitle = "Kirim info ke seluruh penghuni aktif",
                        trailingText = data?.announcements?.size?.takeIf { it > 0 }?.toString(),
                        onClick = { showAnnouncementManager = true },
                    )
                    HorizontalDivider(color = HairlineDivider)
                    GroupedActionRow(
                        icon = Icons.Outlined.Refresh,
                        title = "Segarkan Ringkasan",
                        subtitle = "Tarik layar ke bawah atau ketuk di sini",
                        onClick = { reload(manualRefresh = true) },
                    )
                }
            }
        }
    }
    }

    if (showAnnouncementManager) {
        AnnouncementManagerSheet(
            container = container,
            onDismiss = { showAnnouncementManager = false },
            onChanged = { reload(manualRefresh = true) },
        )
    }
}

@Composable
private fun MatrixFilterChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .heightIn(min = 36.dp)
            .clip(KostkusRadii.pill)
            .background(if (active) InkNavy900 else SurfaceMuted)
            .semantics { role = Role.Tab }
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
            color = if (active) SurfacePure else MutedInk,
            maxLines = 1,
        )
    }
}

@Composable
private fun RoomMatrixTile(
    room: RoomDto,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val isVacant = room.status == "tersedia"
    val occupantOrState = when (room.status) {
        "tersedia" -> "Kosong"
        "perbaikan" -> "Perbaikan"
        else -> room.activeLease?.resident?.name
            ?.split(" ")
            ?.firstOrNull()
            ?.takeIf { it.isNotBlank() }
            ?: "Terisi"
    }

    val radiusPx = 14.dp
    Box(
        modifier = modifier
            .heightIn(min = 58.dp)
            .clip(KostkusRadii.cell)
            .background(if (isVacant) SurfaceMuted else SurfacePure)
            .then(
                if (isVacant) {
                    Modifier.drawBehind {
                        val strokeWidth = 1.dp.toPx()
                        val corner = radiusPx.toPx()
                        drawRoundRect(
                            color = VacantDashStroke,
                            cornerRadius = CornerRadius(corner, corner),
                            style = Stroke(
                                width = strokeWidth,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f),
                            ),
                        )
                    }
                } else {
                    Modifier.drawBehind {
                        val strokeWidth = 1.dp.toPx()
                        val corner = radiusPx.toPx()
                        drawRoundRect(
                            color = HairlineSubtle,
                            cornerRadius = CornerRadius(corner, corner),
                            style = Stroke(width = strokeWidth),
                        )
                    }
                }
            )
            .semantics { role = Role.Button }
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(KostkusSpace.xxs)) {
            Text(
                text = room.roomNumber,
                style = MaterialTheme.typography.labelLarge,
                color = InkNavy900,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = occupantOrState,
                style = MaterialTheme.typography.labelMedium,
                color = if (isVacant) SlateNavy700 else MutedInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun PengelolaRoomsTab(
    container: AppContainer,
    cache: PengelolaSessionCache,
) {
    val scope = rememberCoroutineScope()
    var statusFilter by rememberSaveable { mutableStateOf<String?>(null) }
    val filterKey = statusFilter ?: "__ALL__"
    val cachedRooms = cache.roomsByStatus[filterKey]
    val rooms = cachedRooms.orEmpty()
    var query by rememberSaveable { mutableStateOf("") }
    val shownRooms = remember(rooms, query) {
        val q = query.trim()
        if (q.isEmpty()) rooms else rooms.filter {
            it.roomNumber.contains(q, ignoreCase = true) ||
                it.type.contains(q, ignoreCase = true) ||
                (it.activeLease?.resident?.name?.contains(q, ignoreCase = true) == true)
        }
    }

    var isLoading by remember(filterKey) { mutableStateOf(cachedRooms == null) }
    var isRefreshing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var editingRoom by remember { mutableStateOf<RoomDto?>(null) }
    var showCreateRoom by remember { mutableStateOf(false) }
    var inventoryRoom by remember { mutableStateOf<RoomDto?>(null) }
    var historyRoom by remember { mutableStateOf<RoomDto?>(null) }
    var pendingDeleteRoom by remember { mutableStateOf<RoomDto?>(null) }

    fun loadRooms(manualRefresh: Boolean = false) {
        if (manualRefresh && cache.roomsByStatus.containsKey(filterKey)) {
            isRefreshing = true
        } else if (!cache.roomsByStatus.containsKey(filterKey)) {
            isLoading = true
        }
        errorMessage = null
        scope.launch {
            runCatching { container.api.getRooms(status = statusFilter).data }
                .onSuccess { cache.roomsByStatus[filterKey] = it }
                .onFailure { errorMessage = ApiErrorParser.extractMessage(it) }
            isLoading = false
            isRefreshing = false
        }
    }

    LaunchedEffect(filterKey) {
        if (!cache.roomsByStatus.containsKey(filterKey)) {
            loadRooms()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            FilterPillRow(
                options = listOf(
                    null to "Semua",
                    "tersedia" to "Tersedia",
                    "terisi" to "Terisi",
                    "perbaikan" to "Perbaikan",
                ),
                selectedKey = statusFilter,
                onSelect = { statusFilter = it },
            )

            KostkusSearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = "Cari nomor kamar, tipe, atau penghuni",
            )

            Box(Modifier.padding(horizontal = KostkusSpace.screenHorizontal)) {
                AnimatedMessageBanner(message = errorMessage, onDismiss = { errorMessage = null })
            }

            if (isLoading && rooms.isEmpty()) {
                KostkusSkeletonList(cardCount = 3)
            } else {
                KostkusPullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = { loadRooms(manualRefresh = true) },
                ) {
                    if (shownRooms.isEmpty()) {
                        if (!errorMessage.isNullOrBlank() && query.isBlank()) {
                            ConnectionErrorStateView(
                                errorMessage = errorMessage.orEmpty(),
                                onRetry = { loadRooms() },
                            )
                        } else if (query.isNotBlank()) {
                            EmptyStateView("Tidak Ada Hasil", "Tidak ada kamar yang cocok dengan \"${query.trim()}\".")
                        } else {
                            EmptyStateView("Belum Ada Data Kamar", "Tambahkan unit kamar baru menggunakan tombol di kanan bawah.")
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
                    items(shownRooms, key = { it.id }) { room ->
                        WhiteSurfaceCard(modifier = Modifier.animateItem()) {
                            CardHeaderWithBadge(
                                title = "Kamar ${room.roomNumber}",
                                subtitle = "Lantai ${room.floor}, Tipe ${room.type}",
                                status = room.status,
                                leading = { AvatarBadge(room.roomNumber, isNavySolid = room.status == "terisi") },
                            )

                            Text(
                                text = "${Formatters.rupiah(room.monthlyPrice)} / bulan",
                                style = MaterialTheme.typography.titleLarge,
                                color = InkNavy900,
                            )

                            if (!room.facilities.isNullOrBlank()) {
                                Text(
                                    text = room.facilities,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedInk,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            room.activeLease?.resident?.name?.takeIf { it.isNotBlank() }?.let { residentName ->
                                Surface(
                                    color = SurfaceMuted,
                                    shape = KostkusRadii.cell,
                                    border = BorderStroke(KostkusSpace.hairline, HairlineSubtle),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = "Dihuni oleh $residentName",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = InkNavy900,
                                        modifier = Modifier.padding(horizontal = KostkusSpace.md, vertical = KostkusSpace.sm),
                                    )
                                }
                            }

                            HorizontalDivider(color = HairlineDivider)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(KostkusSpace.xs),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                TextButton(
                                    onClick = { inventoryRoom = room },
                                    modifier = Modifier.heightIn(min = KostkusSpace.touchMin),
                                ) {
                                    Icon(Icons.Outlined.Chair, contentDescription = null, tint = SlateNavy700, modifier = Modifier.size(KostkusSpace.iconMd))
                                    Spacer(Modifier.width(KostkusSpace.xs))
                                    Text("Inventaris", color = InkNavy900)
                                }
                                TextButton(
                                    onClick = { historyRoom = room },
                                    modifier = Modifier.heightIn(min = KostkusSpace.touchMin),
                                ) {
                                    Icon(Icons.Outlined.History, contentDescription = null, tint = SlateNavy700, modifier = Modifier.size(KostkusSpace.iconMd))
                                    Spacer(Modifier.width(KostkusSpace.xs))
                                    Text("Riwayat", color = InkNavy900)
                                }
                                TextButton(
                                    onClick = { editingRoom = room },
                                    modifier = Modifier.heightIn(min = KostkusSpace.touchMin),
                                ) {
                                    Icon(Icons.Outlined.Edit, contentDescription = null, tint = SlateNavy700, modifier = Modifier.size(KostkusSpace.iconMd))
                                    Spacer(Modifier.width(KostkusSpace.xs))
                                    Text("Ubah", color = InkNavy900)
                                }
                                if (room.status != "terisi") {
                                    IconButton(
                                        onClick = { pendingDeleteRoom = room },
                                        modifier = Modifier.size(KostkusSpace.touchMin),
                                    ) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Hapus kamar", tint = StatusDangerFg)
                                    }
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
            onClick = { showCreateRoom = true },
            shape = KostkusRadii.pill,
            containerColor = InkNavy900,
            contentColor = SurfacePure,
            icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
            text = { Text("Tambah Kamar", style = MaterialTheme.typography.labelLarge) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(KostkusSpace.screenHorizontal),
        )
    }

    if (showCreateRoom || editingRoom != null) {
        val existing = editingRoom
        var roomNumber by remember { mutableStateOf(existing?.roomNumber ?: "") }
        var floor by remember { mutableStateOf((existing?.floor ?: 1).toString()) }
        var type by remember { mutableStateOf(existing?.type ?: "AC") }
        var price by remember { mutableStateOf((existing?.monthlyPrice ?: 1500000L).toString()) }
        var facilities by remember { mutableStateOf(existing?.facilities ?: "AC, Kasur, Lemari, KM Dalam") }
        var status by remember { mutableStateOf(existing?.status?.takeIf { it != "terisi" } ?: "tersedia") }
        var saving by remember { mutableStateOf(false) }
        var err by remember { mutableStateOf<String?>(null) }

        KostkusBottomSheet(
            title = if (existing == null) "Tambah Unit Kamar" else "Ubah Kamar ${existing.roomNumber}",
            subtitle = "Spesifikasi, lantai, dan harga sewa bulanan",
            onDismiss = {
                if (!saving) {
                    showCreateRoom = false
                    editingRoom = null
                }
            },
        ) {
            AnimatedMessageBanner(message = err, onDismiss = { err = null })

            KostkusCleanField(
                value = roomNumber,
                onValueChange = { roomNumber = it },
                label = "Nomor Kamar",
                placeholder = "Contoh: A-101",
            )
            Row(horizontalArrangement = Arrangement.spacedBy(KostkusSpace.md)) {
                KostkusCleanField(
                    value = floor,
                    onValueChange = { floor = it.filter(Char::isDigit) },
                    label = "Lantai",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                )
                KostkusCleanField(
                    value = type,
                    onValueChange = { type = it },
                    label = "Tipe Kamar",
                    modifier = Modifier.weight(1.5f),
                )
            }
            KostkusRupiahField(
                value = price,
                onValueChange = { price = it },
                label = "Harga Sewa Bulanan (Rp)",
            )
            KostkusCleanField(
                value = facilities,
                onValueChange = { facilities = it },
                label = "Daftar Fasilitas",
                singleLine = false,
                minLines = 2,
            )
            if (existing?.status != "terisi") {
                Text("Status Operasional", style = MaterialTheme.typography.labelMedium, color = MutedInk)
                Row(horizontalArrangement = Arrangement.spacedBy(KostkusSpace.sm)) {
                    listOf("tersedia", "perbaikan").forEach { st ->
                        SelectablePill(
                            label = Formatters.readableStatus(st),
                            selected = status == st,
                            onClick = { status = st },
                        )
                    }
                }
            }

            SlideToConfirmButton(
                text = if (existing == null) "Geser untuk Simpan Kamar" else "Geser untuk Simpan Perubahan",
                enabled = roomNumber.isNotBlank(),
                loading = saving,
                onConfirm = {
                    saving = true
                    err = null
                    scope.launch {
                        val req = UpsertRoomRequest(
                            roomNumber = roomNumber.trim(),
                            floor = floor.toIntOrNull() ?: 1,
                            type = type.trim().ifEmpty { "Standar" },
                            monthlyPrice = price.toLongOrNull() ?: 0L,
                            facilities = facilities.trim(),
                            status = if (existing?.status == "terisi") null else status,
                        )
                        runCatching {
                            if (existing == null) container.api.createRoom(req)
                            else container.api.updateRoom(existing.id, req)
                        }.onSuccess {
                            showCreateRoom = false
                            editingRoom = null
                            cache.invalidateRoomsAndDashboard()
                            loadRooms()
                        }.onFailure { e ->
                            err = ApiErrorParser.extractMessage(e)
                        }
                        saving = false
                    }
                },
            )
        }
    }

    inventoryRoom?.let { room ->
        RoomInventoryBottomSheet(
            container = container,
            room = room,
            onDismiss = { inventoryRoom = null },
        )
    }

    historyRoom?.let { room ->
        RoomHistoryBottomSheet(
            container = container,
            room = room,
            onDismiss = { historyRoom = null },
        )
    }

    pendingDeleteRoom?.let { target ->
        KostkusConfirmDialog(
            title = "Hapus Kamar ${target.roomNumber}?",
            message = "Data unit kamar ini akan dihapus dari daftar kamar.",
            onDismiss = { pendingDeleteRoom = null },
            onConfirm = {
                pendingDeleteRoom = null
                scope.launch {
                    runCatching { container.api.deleteRoom(target.id) }
                        .onSuccess {
                            cache.invalidateRoomsAndDashboard()
                            loadRooms()
                        }
                        .onFailure { errorMessage = ApiErrorParser.extractMessage(it) }
                }
            },
        )
    }
}

@Composable
private fun RoomHistoryBottomSheet(
    container: AppContainer,
    room: RoomDto,
    onDismiss: () -> Unit,
) {
    var tabIndex by remember { mutableIntStateOf(0) }
    var leases by remember(room.id) { mutableStateOf<List<LeaseDto>?>(null) }
    var complaints by remember(room.id) { mutableStateOf<List<ComplaintDto>?>(null) }
    var isLoading by remember(room.id) { mutableStateOf(true) }
    var errorMessage by remember(room.id) { mutableStateOf<String?>(null) }

    LaunchedEffect(room.id) {
        isLoading = true
        errorMessage = null
        runCatching {
            val roomLeases = container.api.getRoomLeases(room.id).data
            val roomComplaints = container.api.getRoomComplaints(room.id).data
            roomLeases to roomComplaints
        }.onSuccess { (ls, cs) ->
            leases = ls
            complaints = cs
        }.onFailure {
            errorMessage = ApiErrorParser.extractMessage(it)
        }
        isLoading = false
    }

    KostkusBottomSheet(
        title = "Riwayat Kamar ${room.roomNumber}",
        subtitle = "Catatan kontrak sewa dan laporan kendala unit",
        onDismiss = onDismiss,
    ) {
        AnimatedMessageBanner(message = errorMessage, onDismiss = { errorMessage = null })

        SegmentedPillSwitch(
            options = listOf("Kontrak Sewa", "Laporan Kendala"),
            selectedIndex = tabIndex,
            onSelect = { tabIndex = it },
        )

        if (isLoading) {
            LoadingBox(Modifier.height(100.dp))
        } else if (tabIndex == 0) {
            val list = leases.orEmpty()
            if (list.isEmpty()) {
                Text("Belum ada riwayat kontrak pada kamar ini.", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
            } else {
                list.forEach { lease ->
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
                                    text = lease.resident?.name ?: "Penghuni #${lease.userId}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkNavy900,
                                )
                                StatusBadge(lease.status)
                            }
                            Text(
                                text = "${lease.startDate ?: "-"} s/d ${lease.endDate ?: "Sekarang"}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedInk,
                            )
                            Text(
                                text = "${Formatters.rupiah(lease.monthlyPrice)} / bulan",
                                style = MaterialTheme.typography.labelLarge,
                                color = SlateNavy700,
                            )
                        }
                    }
                }
            }
        } else {
            val list = complaints.orEmpty()
            if (list.isEmpty()) {
                Text("Belum ada riwayat kendala pada kamar ini.", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
            } else {
                list.forEach { comp ->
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
                                    text = comp.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkNavy900,
                                    modifier = Modifier.weight(1f),
                                )
                                StatusBadge(comp.status)
                            }
                            Text(
                                text = "${Formatters.readableStatus(comp.category)} - ${comp.resident?.name ?: "Penghuni"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = SlateNavy700,
                            )
                            Text(
                                text = comp.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedInk,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoomInventoryBottomSheet(
    container: AppContainer,
    room: RoomDto,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var items by remember { mutableStateOf<List<RoomInventoryDto>>(emptyList()) }
    var selectedItem by remember { mutableStateOf<RoomInventoryDto?>(null) }
    var pendingDeleteInv by remember { mutableStateOf<RoomInventoryDto?>(null) }
    var roomComplaints by remember(room.id) { mutableStateOf<List<ComplaintDto>>(emptyList()) }
    var itemName by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }
    var condition by remember { mutableStateOf("baik") }
    var isLoading by remember { mutableStateOf(true) }
    var sheetError by remember { mutableStateOf<String?>(null) }

    fun reload() {
        isLoading = true
        scope.launch {
            runCatching { container.api.getRoomInventories(room.id).data.orEmpty() }
                .onSuccess { list ->
                    items = list
                    selectedItem?.let { current ->
                        selectedItem = list.firstOrNull { it.id == current.id }
                    }
                }
                .onFailure { sheetError = ApiErrorParser.extractMessage(it) }
            isLoading = false
        }
    }

    LaunchedEffect(room.id) {
        reload()
        runCatching {
            container.api.getRoomComplaints(room.id).data.orEmpty()
                .filter { it.status !in setOf("selesai", "dibatalkan") }
        }.onSuccess { roomComplaints = it }
    }

    KostkusBottomSheet(
        title = selectedItem?.let { "Detail Aset: ${it.itemName}" } ?: "Inventaris Kamar ${room.roomNumber}",
        subtitle = selectedItem?.let { "Ubah spesifikasi, catat perbaikan, atau lihat riwayat log" }
            ?: "Ketuk aset untuk kelola kondisi dan riwayat servis",
        onDismiss = onDismiss,
    ) {
        AnimatedMessageBanner(message = sheetError, onDismiss = { sheetError = null })

        val activeItem = selectedItem
        if (activeItem != null) {
            var detailTab by remember(activeItem.id) { mutableIntStateOf(0) }
            var editName by remember(activeItem.id) { mutableStateOf(activeItem.itemName) }
            var editBrand by remember(activeItem.id) { mutableStateOf(activeItem.brandOrCode.orEmpty()) }
            var editQty by remember(activeItem.id) { mutableStateOf(activeItem.quantity.toString()) }
            var editCondition by remember(activeItem.id) { mutableStateOf(activeItem.condition) }
            var editNotes by remember(activeItem.id) { mutableStateOf(activeItem.notes.orEmpty()) }
            var savingEdit by remember(activeItem.id) { mutableStateOf(false) }

            var logAction by remember(activeItem.id) { mutableStateOf("diperbaiki") }
            var logDesc by remember(activeItem.id) { mutableStateOf("") }
            var logCost by remember(activeItem.id) { mutableStateOf("") }
            var logCondition by remember(activeItem.id) { mutableStateOf("baik") }
            var linkedComplaintId by remember(activeItem.id) { mutableStateOf<Long?>(null) }
            var savingLog by remember(activeItem.id) { mutableStateOf(false) }

            var logs by remember(activeItem.id) { mutableStateOf<List<InventoryLogDto>?>(null) }
            var loadingLogs by remember(activeItem.id) { mutableStateOf(false) }
            var logReloadTick by remember(activeItem.id) { mutableIntStateOf(0) }

            TextButton(
                onClick = { selectedItem = null },
                contentPadding = PaddingValues(0.dp),
            ) {
                Text("Kembali ke Daftar Aset", color = SlateNavy700, fontWeight = FontWeight.SemiBold)
            }

            SegmentedPillSwitch(
                options = listOf("Ubah Aset", "Catat Servis", "Riwayat Log"),
                selectedIndex = detailTab,
                onSelect = { detailTab = it },
            )

            when (detailTab) {
                0 -> {
                    KostkusCleanField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = "Nama Barang",
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(KostkusSpace.sm)) {
                        KostkusCleanField(
                            value = editBrand,
                            onValueChange = { editBrand = it },
                            label = "Merk / Kode",
                            modifier = Modifier.weight(1.6f),
                        )
                        KostkusCleanField(
                            value = editQty,
                            onValueChange = { editQty = it.filter(Char::isDigit) },
                            label = "Jumlah",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Text("Kondisi Saat Ini", style = MaterialTheme.typography.labelMedium, color = MutedInk)
                    Row(horizontalArrangement = Arrangement.spacedBy(KostkusSpace.sm)) {
                        listOf("baik", "perlu_servis", "rusak").forEach { cond ->
                            SelectablePill(
                                label = Formatters.readableStatus(cond),
                                selected = editCondition == cond,
                                onClick = { editCondition = cond },
                            )
                        }
                    }
                    KostkusCleanField(
                        value = editNotes,
                        onValueChange = { editNotes = it },
                        label = "Catatan Aset (Opsional)",
                    )
                    SlideToConfirmButton(
                        text = "Geser untuk Simpan Perubahan",
                        enabled = editName.isNotBlank(),
                        loading = savingEdit,
                        onConfirm = {
                            savingEdit = true
                            sheetError = null
                            scope.launch {
                                runCatching {
                                    container.api.updateInventory(
                                        activeItem.id,
                                        UpsertInventoryRequest(
                                            itemName = editName.trim(),
                                            brandOrCode = editBrand.trim().ifEmpty { null },
                                            quantity = (editQty.toIntOrNull() ?: 1).coerceAtLeast(1),
                                            condition = editCondition,
                                            notes = editNotes.trim().ifEmpty { null },
                                        ),
                                    ).data
                                }.onSuccess { updated ->
                                    if (updated != null) selectedItem = updated
                                    reload()
                                }.onFailure {
                                    sheetError = ApiErrorParser.extractMessage(it)
                                }
                                savingEdit = false
                            }
                        },
                    )
                }

                1 -> {
                    Text("Jenis Tindakan", style = MaterialTheme.typography.labelMedium, color = MutedInk)
                    Row(horizontalArrangement = Arrangement.spacedBy(KostkusSpace.sm)) {
                        listOf("diperbaiki" to "Diperbaiki", "diganti" to "Diganti Baru").forEach { (key, label) ->
                            SelectablePill(
                                label = label,
                                selected = logAction == key,
                                onClick = { logAction = key },
                            )
                        }
                    }
                    KostkusCleanField(
                        value = logDesc,
                        onValueChange = { logDesc = it },
                        label = "Rincian Servis / Penggantian",
                        placeholder = "Contoh: Cuci AC dan tambah freon R32",
                        singleLine = false,
                        minLines = 2,
                    )
                    KostkusRupiahField(
                        value = logCost,
                        onValueChange = { logCost = it },
                        label = "Biaya Perbaikan (Rp, Opsional)",
                        placeholder = "Otomatis masuk ke pengeluaran jika > 0",
                    )
                    Text("Kondisi Setelah Tindakan", style = MaterialTheme.typography.labelMedium, color = MutedInk)
                    Row(horizontalArrangement = Arrangement.spacedBy(KostkusSpace.sm)) {
                        listOf("baik", "perlu_servis", "rusak").forEach { cond ->
                            SelectablePill(
                                label = Formatters.readableStatus(cond),
                                selected = logCondition == cond,
                                onClick = { logCondition = cond },
                            )
                        }
                    }
                    if (roomComplaints.isNotEmpty()) {
                        Text("Tautkan ke Kendala Kamar (Opsional)", style = MaterialTheme.typography.labelMedium, color = MutedInk)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(KostkusSpace.sm),
                        ) {
                            SelectablePill(
                                label = "Tanpa Tautan",
                                selected = linkedComplaintId == null,
                                onClick = { linkedComplaintId = null },
                            )
                            roomComplaints.forEach { comp ->
                                SelectablePill(
                                    label = comp.title.take(22),
                                    selected = linkedComplaintId == comp.id,
                                    onClick = { linkedComplaintId = comp.id },
                                )
                            }
                        }
                    }
                    SlideToConfirmButton(
                        text = "Geser untuk Catat Log Servis",
                        enabled = logDesc.isNotBlank(),
                        loading = savingLog,
                        onConfirm = {
                            savingLog = true
                            sheetError = null
                            scope.launch {
                                runCatching {
                                    container.api.createInventoryLog(
                                        activeItem.id,
                                        CreateInventoryLogRequest(
                                            action = logAction,
                                            description = logDesc.trim(),
                                            cost = logCost.toLongOrNull() ?: 0L,
                                            condition = logCondition,
                                            complaintId = linkedComplaintId,
                                            recordExpense = true,
                                        ),
                                    )
                                }.onSuccess {
                                    logDesc = ""
                                    logCost = ""
                                    linkedComplaintId = null
                                    reload()
                                    logReloadTick += 1
                                    detailTab = 2
                                }.onFailure {
                                    sheetError = ApiErrorParser.extractMessage(it)
                                }
                                savingLog = false
                            }
                        },
                    )
                }

                else -> {
                    LaunchedEffect(activeItem.id, logReloadTick) {
                        loadingLogs = true
                        runCatching { container.api.getInventoryLogs(activeItem.id).data?.logs.orEmpty() }
                            .onSuccess { logs = it }
                            .onFailure { sheetError = ApiErrorParser.extractMessage(it) }
                        loadingLogs = false
                    }
                    when {
                        loadingLogs -> LoadingBox(Modifier.height(96.dp))
                        logs.isNullOrEmpty() -> Text(
                            text = "Belum ada log servis tercatat untuk aset ini.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedInk,
                        )
                        else -> logs.orEmpty().forEach { log ->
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
                                            text = Formatters.readableStatus(log.action),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = InkNavy900,
                                        )
                                        if (log.cost > 0) {
                                            Text(
                                                text = Formatters.rupiah(log.cost),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = SlateNavy700,
                                            )
                                        }
                                    }
                                    Text(log.description, style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                                    if (!log.createdAt.isNullOrBlank()) {
                                        Text(
                                            text = Formatters.shortDateTime(log.createdAt),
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
        } else {
            if (isLoading) {
                LoadingBox(Modifier.height(100.dp))
            } else if (items.isEmpty()) {
                Text("Belum ada barang tercatat di kamar ini.", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
            } else {
                items.forEach { inv ->
                    Surface(
                        color = SurfaceMuted,
                        shape = KostkusRadii.cell,
                        border = BorderStroke(KostkusSpace.hairline, HairlineSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(KostkusRadii.cell)
                            .clickable { selectedItem = inv },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(KostkusSpace.sm),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${inv.itemName} (${inv.quantity}x)", style = MaterialTheme.typography.titleMedium, color = InkNavy900)
                                if (!inv.brandOrCode.isNullOrBlank()) {
                                    Text(inv.brandOrCode, style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                                }
                            }
                            StatusBadge(inv.condition)
                            IconButton(
                                onClick = { pendingDeleteInv = inv },
                                modifier = Modifier.size(KostkusSpace.touchMin),
                            ) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Hapus barang", tint = StatusDangerFg)
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = HairlineDivider)
            Text("Tambah Aset Baru", style = MaterialTheme.typography.titleMedium, color = InkNavy900)
            KostkusCleanField(
                value = itemName,
                onValueChange = { itemName = it },
                label = "Nama Barang",
                placeholder = "Contoh: AC Daikin 1/2 PK",
            )
            KostkusCleanField(
                value = brand,
                onValueChange = { brand = it },
                label = "Merk atau Kode Seri (Opsional)",
            )
            Row(horizontalArrangement = Arrangement.spacedBy(KostkusSpace.sm)) {
                listOf("baik", "perlu_servis", "rusak").forEach { cond ->
                    SelectablePill(
                        label = Formatters.readableStatus(cond),
                        selected = condition == cond,
                        onClick = { condition = cond },
                    )
                }
            }
            SlideToConfirmButton(
                text = "Geser untuk Tambah Aset",
                enabled = itemName.isNotBlank(),
                onConfirm = {
                    sheetError = null
                    scope.launch {
                        runCatching {
                            container.api.createRoomInventory(
                                room.id,
                                UpsertInventoryRequest(
                                    itemName = itemName.trim(),
                                    brandOrCode = brand.trim().ifEmpty { null },
                                    condition = condition,
                                )
                            )
                        }.onSuccess {
                            itemName = ""
                            brand = ""
                            reload()
                        }.onFailure {
                            sheetError = ApiErrorParser.extractMessage(it)
                        }
                    }
                },
            )
        }
    }

    pendingDeleteInv?.let { target ->
        KostkusConfirmDialog(
            title = "Hapus Aset ${target.itemName}?",
            message = "Barang ini akan dihapus dari daftar inventaris kamar ${room.roomNumber}.",
            onDismiss = { pendingDeleteInv = null },
            onConfirm = {
                pendingDeleteInv = null
                scope.launch {
                    runCatching { container.api.deleteInventory(target.id) }
                        .onSuccess { reload() }
                        .onFailure { sheetError = ApiErrorParser.extractMessage(it) }
                }
            },
        )
    }
}

@Composable
private fun KostSettingsBottomSheet(
    container: AppContainer,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var settings by remember { mutableStateOf<SettingsDto?>(null) }
    var kostName by remember { mutableStateOf("") }
    var kostAddress by remember { mutableStateOf("") }
    var kostLat by remember { mutableStateOf<Double?>(null) }
    var kostLng by remember { mutableStateOf<Double?>(null) }
    var locating by remember { mutableStateOf(false) }
    var locationStatus by remember { mutableStateOf<String?>(null) }
    var bankAccounts by remember { mutableStateOf(listOf(BankAccountDto("BCA", "", ""))) }
    var billingDay by remember { mutableStateOf("5") }
    var lateFeePercent by remember { mutableStateOf("10") }
    var depositAmount by remember { mutableStateOf("150000") }
    var saving by remember { mutableStateOf(false) }

    val locationPermissionFlow = rememberPermissionFlow(
        permissions = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ),
        rationaleTitle = "Izin Lokasi Kost",
        rationaleMessage = "Kostkus membutuhkan akses lokasi perangkat untuk mengisi titik koordinat GPS kost secara akurat.",
        settingsMessage = "Izin lokasi ditolak permanen. Buka Pengaturan untuk mengizinkan lokasi, atau isi alamat kost secara manual.",
        acceptAnyGranted = true,
        onGranted = {
            locating = true
            locationStatus = null
            scope.launch {
                val coords = LocationHelper.fetchCurrentCoordinates(context)
                locating = false
                if (coords != null) {
                    kostLat = coords.first
                    kostLng = coords.second
                    locationStatus = "Koordinat GPS terambil: %.5f, %.5f".format(coords.first, coords.second)
                } else {
                    locationStatus = "GPS tidak merespons. Pastikan layanan lokasi aktif."
                }
            }
        },
        onDenied = {
            locationStatus = "Izin lokasi ditolak. Alamat kost tetap dapat diisi manual."
        },
    )

    LaunchedEffect(Unit) {
        runCatching { container.api.getSettings().data }.onSuccess { cfg ->
            settings = cfg
            if (cfg != null) {
                kostName = cfg.kostName
                kostAddress = cfg.kostAddress
                kostLat = cfg.kostLatitude
                kostLng = cfg.kostLongitude
                if (cfg.bankAccounts.isNotEmpty()) {
                    bankAccounts = cfg.bankAccounts
                }
                billingDay = cfg.billingDay.toString()
                lateFeePercent = cfg.lateFeePercent.toString()
                depositAmount = (cfg.depositAmount ?: 150000L).toString()
            }
        }
    }

    KostkusBottomSheet(
        title = "Pengaturan Kost",
        subtitle = "Rekening tujuan, tanggal jatuh tempo, denda, dan deposit",
        onDismiss = onDismiss,
    ) {
        if (settings == null) {
            LoadingBox(Modifier.height(140.dp))
        } else {
            KostkusCleanField(value = kostName, onValueChange = { kostName = it }, label = "Nama Kost")
            KostkusCleanField(value = kostAddress, onValueChange = { kostAddress = it }, label = "Alamat Kost")
            Row(horizontalArrangement = Arrangement.spacedBy(KostkusSpace.sm)) {
                SecondaryOutlineButton(
                    text = if (locating) "Mengambil GPS..." else "Ambil Titik Lokasi GPS",
                    leadingIcon = Icons.Outlined.MyLocation,
                    onClick = { if (!locating) locationPermissionFlow.request() },
                    modifier = Modifier.weight(1f),
                )
                if (kostLat != null && kostLng != null) {
                    SecondaryOutlineButton(
                        text = "Cek Maps",
                        leadingIcon = Icons.Outlined.LocationOn,
                        onClick = {
                            LocationHelper.openInMaps(
                                context = context,
                                latitude = kostLat!!,
                                longitude = kostLng!!,
                                label = kostName,
                            )
                        },
                    )
                }
            }
            val coordPreview = locationStatus ?: if (kostLat != null && kostLng != null) {
                "Titik tersimpan: %.5f, %.5f".format(kostLat, kostLng)
            } else {
                null
            }
            coordPreview?.let {
                Text(text = it, style = MaterialTheme.typography.bodyMedium, color = MutedInk)
            }
            Text("Rekening Tujuan Transfer", style = MaterialTheme.typography.labelMedium, color = MutedInk)
            bankAccounts.forEachIndexed { idx, acc ->
                Surface(
                    color = SurfaceMuted,
                    shape = KostkusRadii.cell,
                    border = BorderStroke(KostkusSpace.hairline, HairlineSubtle),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(KostkusSpace.md),
                        verticalArrangement = Arrangement.spacedBy(KostkusSpace.sm),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Rekening #${idx + 1}", style = MaterialTheme.typography.labelLarge, color = InkNavy900)
                            if (bankAccounts.size > 1) {
                                TextButton(
                                    onClick = { bankAccounts = bankAccounts.filterIndexed { i, _ -> i != idx } },
                                    contentPadding = PaddingValues(0.dp),
                                ) {
                                    Text("Hapus", color = StatusDangerFg)
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(KostkusSpace.md)) {
                            KostkusCleanField(
                                value = acc.bank,
                                onValueChange = { v ->
                                    bankAccounts = bankAccounts.mapIndexed { i, item -> if (i == idx) item.copy(bank = v) else item }
                                },
                                label = "Bank",
                                modifier = Modifier.weight(1f),
                            )
                            KostkusCleanField(
                                value = acc.number,
                                onValueChange = { v ->
                                    bankAccounts = bankAccounts.mapIndexed { i, item -> if (i == idx) item.copy(number = v) else item }
                                },
                                label = "Nomor Rekening",
                                modifier = Modifier.weight(1.5f),
                            )
                        }
                        KostkusCleanField(
                            value = acc.holder,
                            onValueChange = { v ->
                                bankAccounts = bankAccounts.mapIndexed { i, item -> if (i == idx) item.copy(holder = v) else item }
                            },
                            label = "Atas Nama Rekening",
                        )
                    }
                }
            }
            SecondaryOutlineButton(
                text = "Tambah Rekening Bank",
                leadingIcon = Icons.Outlined.Add,
                onClick = { bankAccounts = bankAccounts + BankAccountDto("BRI", "", "") },
            )
            Row(horizontalArrangement = Arrangement.spacedBy(KostkusSpace.md)) {
                KostkusCleanField(
                    value = billingDay,
                    onValueChange = { billingDay = it.filter(Char::isDigit) },
                    label = "Tanggal Tagih (1-28)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                )
                KostkusCleanField(
                    value = lateFeePercent,
                    onValueChange = { lateFeePercent = it.filter(Char::isDigit) },
                    label = "Denda (%)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                )
            }
            KostkusRupiahField(
                value = depositAmount,
                onValueChange = { depositAmount = it },
                label = "Deposit Kontrak (Rp)",
            )
            SlideToConfirmButton(
                text = "Geser untuk Simpan Pengaturan",
                loading = saving,
                onConfirm = {
                    saving = true
                    scope.launch {
                        val validBanks = bankAccounts
                            .filter { it.bank.isNotBlank() && it.number.isNotBlank() && it.holder.isNotBlank() }
                            .map { mapOf("bank" to it.bank.trim(), "number" to it.number.trim(), "holder" to it.holder.trim()) }
                        val payload = buildMap<String, Any> {
                            put("kost_name", kostName.trim())
                            put("kost_address", kostAddress.trim())
                            kostLat?.let { put("kost_latitude", it) }
                            kostLng?.let { put("kost_longitude", it) }
                            put("bank_accounts", validBanks)
                            put("billing_day", billingDay.toIntOrNull()?.coerceIn(1, 28) ?: 5)
                            put("late_fee_percent", lateFeePercent.toIntOrNull()?.coerceIn(0, 100) ?: 10)
                            put("deposit_amount", depositAmount.toLongOrNull() ?: 150000L)
                        }
                        runCatching { container.api.updateSettings(payload) }
                            .onSuccess { onDismiss() }
                        saving = false
                    }
                },
            )
        }
    }
}
