package id.kostkus.app.ui.penghuni

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Chair
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Refresh
import id.kostkus.app.util.LocationHelper
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.kostkus.app.AppContainer
import id.kostkus.app.data.model.CctvRequestDto
import id.kostkus.app.data.model.ComplaintDto
import id.kostkus.app.data.model.NotificationItemDto
import id.kostkus.app.data.model.PackageDto
import id.kostkus.app.data.model.PaymentDto
import id.kostkus.app.data.model.PenghuniDashboardDto
import id.kostkus.app.data.model.RoomInventoryDto
import id.kostkus.app.data.model.SettingsDto
import id.kostkus.app.data.remote.ApiErrorParser
import id.kostkus.app.ui.components.AnimatedMessageBanner
import id.kostkus.app.ui.components.AnnouncementsCard
import id.kostkus.app.ui.components.ProfileBottomSheet
import id.kostkus.app.ui.components.CardHeaderWithBadge
import id.kostkus.app.ui.components.CircleHeaderAction
import id.kostkus.app.ui.components.ConnectionErrorStateView
import id.kostkus.app.ui.components.GroupedActionRow
import id.kostkus.app.ui.components.KostkusBottomBar
import id.kostkus.app.ui.components.KostkusBottomSheet
import id.kostkus.app.ui.components.KostkusPullToRefreshBox
import id.kostkus.app.ui.components.KostkusSkeletonList
import id.kostkus.app.ui.components.KostkusTopBar
import id.kostkus.app.ui.components.LoadingBox
import id.kostkus.app.ui.components.NavTabItem
import id.kostkus.app.ui.components.NavyHeroCard
import id.kostkus.app.ui.components.OfflineConnectivityBanner
import id.kostkus.app.ui.components.ShuttlePillButton
import id.kostkus.app.ui.components.WhiteSurfaceCard
import id.kostkus.app.ui.theme.CanvasAlabaster
import id.kostkus.app.ui.theme.HairlineDivider
import id.kostkus.app.ui.theme.HairlineSubtle
import id.kostkus.app.ui.theme.InkNavy900
import id.kostkus.app.ui.theme.KostkusMotion
import id.kostkus.app.ui.theme.KostkusRadii
import id.kostkus.app.ui.theme.KostkusSpace
import id.kostkus.app.ui.theme.MutedInk
import id.kostkus.app.ui.theme.StaggerItem
import id.kostkus.app.ui.theme.SurfaceMuted
import id.kostkus.app.ui.theme.SurfacePure
import id.kostkus.app.ui.theme.WhiteOnNavyMuted
import id.kostkus.app.ui.theme.WhiteOnNavyRule
import id.kostkus.app.ui.theme.rememberReduceMotion
import id.kostkus.app.util.Formatters
import kotlinx.coroutines.launch

class PenghuniSessionCache {
    var dashboard by mutableStateOf<PenghuniDashboardDto?>(null)
    var settings by mutableStateOf<SettingsDto?>(null)
    var dashboardStaggerDone by mutableStateOf(false)

    val paymentsByStatus = mutableStateMapOf<String, List<PaymentDto>>()
    var complaints by mutableStateOf<List<ComplaintDto>?>(null)
    var packages by mutableStateOf<List<PackageDto>?>(null)
    var cctvRequests by mutableStateOf<List<CctvRequestDto>?>(null)
}

@Composable
fun PenghuniMainScreen(
    container: AppContainer,
    userName: String,
    openTabRequest: String? = null,
    onOpenTabHandled: () -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    val reduceMotion = rememberReduceMotion()
    val stateHolder = rememberSaveableStateHolder()
    val cache = remember { PenghuniSessionCache() }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var initialServiceSection by rememberSaveable { mutableIntStateOf(0) }
    var unreadCount by remember { mutableIntStateOf(0) }
    var roomCaption by rememberSaveable { mutableStateOf("Penghuni") }
    var showNotifications by remember { mutableStateOf(false) }
    var showProfile by remember { mutableStateOf(false) }
    var hasResumedOnce by remember { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (hasResumedOnce) {
                    scope.launch {
                        runCatching { container.api.penghuniDashboard().data }
                            .onSuccess { dash ->
                                if (dash != null) {
                                    cache.dashboard = dash
                                    unreadCount = dash.counts.unreadNotifications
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

    LaunchedEffect(openTabRequest) {
        when (openTabRequest) {
            "payments" -> {
                selectedTab = 1
                onOpenTabHandled()
            }
            "complaints" -> {
                selectedTab = 2
                onOpenTabHandled()
            }
            "services" -> {
                selectedTab = 3
                onOpenTabHandled()
            }
        }
    }

    val tabs = remember {
        listOf(
            NavTabItem("Beranda", Icons.Filled.Home, Icons.Outlined.Home),
            NavTabItem("Tagihan", Icons.Filled.Payments, Icons.Outlined.Payments),
            NavTabItem("Kendala", Icons.Filled.Build, Icons.Outlined.Build),
            NavTabItem("Layanan", Icons.Filled.Inventory2, Icons.Outlined.Inventory2),
        )
    }

    val (title, subtitle) = when (selectedTab) {
        0 -> userName to roomCaption
        1 -> "Tagihan Sewa" to roomCaption
        2 -> "Kendala Kamar" to roomCaption
        else -> "Paket & CCTV" to roomCaption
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
                            badgeCount = unreadCount,
                            onClick = { showNotifications = true },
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
                label = "penghuniTabSwap",
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) { tab ->
                stateHolder.SaveableStateProvider("penghuni_tab_$tab") {
                    when (tab) {
                        0 -> PenghuniDashboardTab(
                            container = container,
                            cache = cache,
                            onDashboardMetaLoaded = { unread, caption ->
                                unreadCount = unread
                                roomCaption = caption
                            },
                            onNavigateTab = { targetTab, serviceSection ->
                                initialServiceSection = serviceSection
                                selectedTab = targetTab
                            },
                        )
                        1 -> PenghuniPaymentsTab(
                            container = container,
                            cache = cache,
                        )
                        2 -> PenghuniComplaintsTab(
                            container = container,
                            cache = cache,
                        )
                        else -> PenghuniServicesTab(
                            container = container,
                            cache = cache,
                            initialSection = initialServiceSection,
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
            onMarkedAllRead = { unreadCount = 0 },
            onOneRead = { if (unreadCount > 0) unreadCount -= 1 },
        )
    }

    if (showProfile) {
        ProfileBottomSheet(container = container, onDismiss = { showProfile = false })
    }
}

@Composable
private fun PenghuniDashboardTab(
    container: AppContainer,
    cache: PenghuniSessionCache,
    onDashboardMetaLoaded: (Int, String) -> Unit,
    onNavigateTab: (Int, Int) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val dashboard = cache.dashboard
    val settings = cache.settings
    var inventories by remember { mutableStateOf<List<RoomInventoryDto>?>(null) }
    var showInventorySheet by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(dashboard == null) }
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
                val dash = container.api.penghuniDashboard().data
                val cfg = dash?.settings ?: container.api.getSettings().data
                dash to cfg
            }.onSuccess { (dash, cfg) ->
                cache.dashboard = dash
                cache.settings = cfg
                cache.dashboardStaggerDone = true
                val room = dash?.activeLease?.room
                val caption = if (room != null) {
                    "Kamar ${room.roomNumber}, Lantai ${room.floor}"
                } else {
                    cfg?.kostName ?: "Penghuni"
                }
                onDashboardMetaLoaded(dash?.counts?.unreadNotifications ?: 0, caption)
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

    if (isLoading && dashboard == null) {
        KostkusSkeletonList(cardCount = 2, showHeroStage = true)
        return
    }
    if (dashboard == null && !errorMessage.isNullOrBlank()) {
        ConnectionErrorStateView(
            errorMessage = errorMessage.orEmpty(),
            onRetry = { reload() },
        )
        return
    }

    val lease = dashboard?.activeLease
    val currentPayment = dashboard?.currentPayment
    val primaryBank = settings?.bankAccounts?.firstOrNull()
    val uncollectedPackages = dashboard?.counts?.uncollectedPackages ?: 0
    val activeComplaints = dashboard?.counts?.activeComplaints ?: 0
    val announcements = dashboard?.announcements.orEmpty()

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
                AnimatedMessageBanner(
                    message = errorMessage,
                    onDismiss = { errorMessage = null },
                )
            }
        }

        // Standalone Deep Navy Billing Stage (1:1 with validated preview)
        item {
            StaggerItem(index = 0, alreadyPlayed = skipStagger) {
                NavyHeroCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (currentPayment != null) {
                                "Tagihan ${Formatters.monthYear(currentPayment.billingMonth, currentPayment.billingYear)}"
                            } else {
                                "Biaya Sewa Bulanan"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = WhiteOnNavyMuted,
                        )
                        Text(
                            text = when {
                                currentPayment?.dueDate != null -> "Jatuh tempo ${currentPayment.dueDate}"
                                lease != null -> "Tiap tanggal ${lease.billingDay}"
                                else -> "Kontrak belum aktif"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = WhiteOnNavyMuted,
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(KostkusSpace.xs)) {
                        Text(
                            text = Formatters.rupiah(
                                currentPayment?.total ?: lease?.monthlyPrice ?: 0L
                            ),
                            style = MaterialTheme.typography.displayMedium,
                            color = SurfacePure,
                        )
                        val statusLine = when {
                            currentPayment != null && currentPayment.lateFee > 0 ->
                                "${Formatters.readableStatus(currentPayment.status)}, termasuk denda ${Formatters.rupiah(currentPayment.lateFee)}"
                            currentPayment != null ->
                                Formatters.readableStatus(currentPayment.status)
                            lease != null ->
                                "Deposit kontrak ${Formatters.rupiah(lease.depositAmount ?: 0L)}"
                            else ->
                                "Hubungi pengelola untuk aktivasi kamar"
                        }
                        Text(
                            text = statusLine,
                            style = MaterialTheme.typography.labelMedium,
                            color = WhiteOnNavyMuted,
                        )
                    }

                    if (primaryBank != null) {
                        HorizontalDivider(color = WhiteOnNavyRule)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${primaryBank.bank} ${primaryBank.number} (${primaryBank.holder})",
                                style = MaterialTheme.typography.labelMedium,
                                color = WhiteOnNavyMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Box(
                                modifier = Modifier
                                    .heightIn(min = KostkusSpace.touchMin)
                                    .semantics { role = Role.Button }
                                    .clickable {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText("Nomor Rekening", primaryBank.number))
                                        Toast.makeText(context, "Nomor rekening disalin", Toast.LENGTH_SHORT).show()
                                    }
                                    .padding(start = KostkusSpace.md),
                                contentAlignment = Alignment.CenterEnd,
                            ) {
                                Text(
                                    text = "Salin",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SurfacePure,
                                    textDecoration = TextDecoration.Underline,
                                )
                            }
                        }
                    }

                    ShuttlePillButton(
                        text = when (currentPayment?.status) {
                            "lunas" -> "Lihat Kwitansi Pembayaran"
                            "menunggu_verifikasi" -> "Cek Status Verifikasi"
                            else -> "Unggah Bukti Bayar"
                        },
                        inverseOnNavy = true,
                        onClick = { onNavigateTab(1, 0) },
                    )
                }
            }
        }

        // Contextual Active Alert Card (appears when resident has waiting packages)
        if (announcements.isNotEmpty()) {
            item {
                StaggerItem(index = 1, alreadyPlayed = skipStagger) {
                    AnnouncementsCard(items = announcements)
                }
            }
        }

        if (uncollectedPackages > 0) {
            item {
                StaggerItem(index = 1, alreadyPlayed = skipStagger) {
                    WhiteSurfaceCard(
                        contentPadding = PaddingValues(14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(KostkusSpace.md),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceMuted),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Inventory2,
                                    contentDescription = null,
                                    tint = InkNavy900,
                                    modifier = Modifier.size(KostkusSpace.iconMd),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "$uncollectedPackages Paket di Pos Jaga",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkNavy900,
                                )
                                Text(
                                    text = "Menunggu diambil penghuni",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedInk,
                                )
                            }
                            Surface(
                                shape = KostkusRadii.pill,
                                color = SurfacePure,
                                border = BorderStroke(KostkusSpace.hairline, InkNavy900),
                                modifier = Modifier
                                    .heightIn(min = 40.dp)
                                    .semantics { role = Role.Button }
                                    .clickable { onNavigateTab(3, 0) },
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = KostkusSpace.sm),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "Lihat",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = InkNavy900,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Clean Grouped Service List (asymmetric real hierarchy, zero 2x2 equal bento squares)
        item {
            StaggerItem(index = 2, alreadyPlayed = skipStagger) {
                WhiteSurfaceCard(
                    contentPadding = PaddingValues(0.dp),
                ) {
                    GroupedActionRow(
                        icon = Icons.Outlined.Build,
                        title = "Lapor Kendala Kamar",
                        subtitle = if (activeComplaints > 0) {
                            "$activeComplaints laporan sedang ditangani"
                        } else {
                            "Tidak ada laporan aktif"
                        },
                        onClick = { onNavigateTab(2, 0) },
                    )
                    HorizontalDivider(color = HairlineDivider)
                    GroupedActionRow(
                        icon = Icons.Outlined.Videocam,
                        title = "Permintaan Cek CCTV",
                        subtitle = "Area koridor dan parkiran",
                        onClick = { onNavigateTab(3, 1) },
                    )
                    if (lease?.room != null) {
                        HorizontalDivider(color = HairlineDivider)
                        GroupedActionRow(
                            icon = Icons.Outlined.Chair,
                            title = "Inventaris Kamar",
                            subtitle = "Daftar fasilitas Kamar ${lease.room.roomNumber}",
                            onClick = {
                                scope.launch {
                                    runCatching {
                                        container.api.getRoomInventories(lease.room.id).data.orEmpty()
                                    }.onSuccess {
                                        inventories = it
                                        showInventorySheet = true
                                    }
                                }
                            },
                        )
                    }
                    HorizontalDivider(color = HairlineDivider)
                    val lat = settings?.kostLatitude
                    val lng = settings?.kostLongitude
                    if (lat != null && lng != null) {
                        GroupedActionRow(
                            icon = Icons.Outlined.LocationOn,
                            title = "Lokasi Kost di Peta",
                            subtitle = settings?.kostAddress?.takeIf { it.isNotBlank() }
                                ?: "%.5f, %.5f".format(lat, lng),
                            onClick = {
                                LocationHelper.openInMaps(
                                    context = context,
                                    latitude = lat,
                                    longitude = lng,
                                    label = settings?.kostName ?: "Kostkus",
                                )
                            },
                        )
                        HorizontalDivider(color = HairlineDivider)
                    }
                    GroupedActionRow(
                        icon = Icons.Outlined.Refresh,
                        title = "Segarkan Data Hunian",
                        subtitle = settings?.kostAddress ?: "Tarik layar ke bawah atau ketuk di sini",
                        onClick = { reload(manualRefresh = true) },
                    )
                }
            }
        }
    }
    }

    if (showInventorySheet) {
        KostkusBottomSheet(
            title = "Inventaris Kamar",
            subtitle = "Daftar fasilitas dan kondisi barang tercatat",
            onDismiss = { showInventorySheet = false },
        ) {
            val list = inventories.orEmpty()
            if (list.isEmpty()) {
                Text(
                    text = "Belum ada data inventaris tercatat untuk kamar ini.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedInk,
                )
            } else {
                list.forEach { item ->
                    Surface(
                        color = SurfaceMuted,
                        shape = KostkusRadii.cell,
                        border = BorderStroke(KostkusSpace.hairline, HairlineSubtle),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Box(Modifier.padding(14.dp)) {
                            CardHeaderWithBadge(
                                title = "${item.itemName} (${item.quantity} unit)",
                                subtitle = item.brandOrCode ?: "Fasilitas kamar",
                                status = item.condition,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsBottomSheet(
    container: AppContainer,
    onDismiss: () -> Unit,
    onMarkedAllRead: () -> Unit,
    onOneRead: () -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    var items by remember { mutableStateOf<List<NotificationItemDto>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        runCatching { container.api.getNotifications().data }
            .onSuccess { items = it }
        isLoading = false
    }

    KostkusBottomSheet(
        title = "Pemberitahuan",
        subtitle = "Ketuk item belum dibaca untuk menandai dibaca",
        onDismiss = onDismiss,
    ) {
        if (isLoading) {
            LoadingBox(Modifier.height(160.dp))
        } else if (items.isEmpty()) {
            Text(
                text = "Belum ada pemberitahuan baru saat ini.",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedInk,
                modifier = Modifier.padding(vertical = KostkusSpace.lg),
            )
        } else {
            items.forEach { notif ->
                Surface(
                    color = if (notif.readAt == null) SurfacePure else SurfaceMuted,
                    shape = KostkusRadii.cell,
                    border = BorderStroke(
                        KostkusSpace.hairline,
                        if (notif.readAt == null) InkNavy900 else HairlineSubtle,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(KostkusRadii.cell)
                        .clickable(enabled = notif.readAt == null) {
                            scope.launch {
                                runCatching { container.api.markNotificationRead(notif.id) }
                                    .onSuccess { res ->
                                        val stamp = res.data?.get("read_at") ?: "read"
                                        items = items.map {
                                            if (it.id == notif.id) it.copy(readAt = stamp) else it
                                        }
                                        onOneRead()
                                    }
                            }
                        },
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(KostkusSpace.xs),
                    ) {
                        Text(
                            text = notif.data.title ?: "Pemberitahuan Kostkus",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkNavy900,
                        )
                        Text(
                            text = notif.data.body.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedInk,
                        )
                    }
                }
            }

            ShuttlePillButton(
                text = "Tandai Semua Dibaca",
                onClick = {
                    scope.launch {
                        runCatching { container.api.markAllNotificationsRead() }
                        onMarkedAllRead()
                        onDismiss()
                    }
                },
            )
        }
    }
}
