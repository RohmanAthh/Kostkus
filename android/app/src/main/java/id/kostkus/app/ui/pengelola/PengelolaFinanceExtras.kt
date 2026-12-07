package id.kostkus.app.ui.pengelola

import android.net.Uri
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import id.kostkus.app.AppContainer
import id.kostkus.app.data.model.AnnouncementDto
import id.kostkus.app.data.model.CreateAnnouncementRequest
import id.kostkus.app.data.model.CreateExpenseRequest
import id.kostkus.app.data.model.ExpenseDto
import id.kostkus.app.data.model.FinancialReportDto
import id.kostkus.app.data.remote.ApiErrorParser
import id.kostkus.app.ui.components.AnimatedMessageBanner
import id.kostkus.app.ui.components.ConnectionErrorStateView
import id.kostkus.app.ui.components.EmptyStateView
import id.kostkus.app.ui.components.ImagePreviewDialog
import id.kostkus.app.ui.components.KostkusBottomSheet
import id.kostkus.app.ui.components.KostkusCleanField
import id.kostkus.app.ui.components.KostkusConfirmDialog
import id.kostkus.app.ui.components.KostkusDateField
import id.kostkus.app.ui.components.KostkusPullToRefreshBox
import id.kostkus.app.ui.components.KostkusRupiahField
import id.kostkus.app.ui.components.KostkusSkeletonList
import id.kostkus.app.ui.components.LoadingBox
import id.kostkus.app.ui.components.NavyHeroCard
import id.kostkus.app.ui.components.SecondaryOutlineButton
import id.kostkus.app.ui.components.SelectablePill
import id.kostkus.app.ui.components.SlideToConfirmButton
import id.kostkus.app.ui.components.WhiteSurfaceCard
import id.kostkus.app.ui.components.rememberPhotoSourceLauncher
import id.kostkus.app.ui.theme.HairlineDivider
import id.kostkus.app.ui.theme.InkNavy900
import id.kostkus.app.ui.theme.KostkusSpace
import id.kostkus.app.ui.theme.MutedInk
import id.kostkus.app.ui.theme.SlateNavy700
import id.kostkus.app.ui.theme.StatusDangerFg
import id.kostkus.app.ui.theme.SurfacePure
import id.kostkus.app.ui.theme.WhiteOnNavyMuted
import id.kostkus.app.ui.theme.WhiteOnNavyRule
import id.kostkus.app.util.Formatters
import id.kostkus.app.util.ImageCompressor
import id.kostkus.app.util.ReportExporter
import id.kostkus.app.util.toPlainTextBody
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import java.time.LocalDate

private val expenseCategories = listOf("perbaikan", "listrik", "air", "gaji", "lainnya")

@Composable
fun PengelolaExpensesSection(container: AppContainer) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val thisMonth = remember { LocalDate.now().withDayOfMonth(1) }

    var period by rememberSaveable { mutableStateOf(thisMonth.toString()) }
    val ym = remember(period) { LocalDate.parse(period) }
    var report by remember { mutableStateOf<FinancialReportDto?>(null) }
    var expenses by remember { mutableStateOf<List<ExpenseDto>?>(null) }
    var trendReports by remember { mutableStateOf<List<FinancialReportDto>>(emptyList()) }
    var isRefreshing by remember { mutableStateOf(false) }
    var exporting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showAdd by remember { mutableStateOf(false) }
    var receiptPreviewUrl by remember { mutableStateOf<String?>(null) }

    fun load(manual: Boolean = false) {
        if (manual) isRefreshing = true
        errorMessage = null
        scope.launch {
            runCatching {
                coroutineScope {
                    val r = async { container.api.getFinancialReport(ym.monthValue, ym.year).data }
                    val e = async { container.api.getExpenses(ym.monthValue, ym.year).data }
                    r.await() to e.await()
                }
            }.onSuccess { (r, e) ->
                report = r
                expenses = e
            }.onFailure { errorMessage = ApiErrorParser.extractMessage(it) }
            isRefreshing = false
        }
    }

    LaunchedEffect(period) {
        report = null
        expenses = null
        load()
    }

    LaunchedEffect(Unit) {
        runCatching {
            coroutineScope {
                (5 downTo 0).map { offset ->
                    val target = thisMonth.minusMonths(offset.toLong())
                    async { container.api.getFinancialReport(target.monthValue, target.year).data }
                }.mapNotNull { it.await() }
            }
        }.onSuccess { trendReports = it }
    }

    Box(modifier = Modifier.fillMaxSize()) {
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

            Box(Modifier.padding(horizontal = KostkusSpace.screenHorizontal)) {
                AnimatedMessageBanner(message = errorMessage, onDismiss = { errorMessage = null })
            }

            val list = expenses
            val rep = report
            if ((list == null || rep == null) && !errorMessage.isNullOrBlank()) {
                ConnectionErrorStateView(
                    errorMessage = errorMessage.orEmpty(),
                    onRetry = { load() },
                )
            } else if (list == null || rep == null) {
                KostkusSkeletonList(cardCount = 2, showHeroStage = true)
            } else {
                KostkusPullToRefreshBox(isRefreshing = isRefreshing, onRefresh = { load(manual = true) }) {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = KostkusSpace.screenHorizontal,
                            end = KostkusSpace.screenHorizontal,
                            top = KostkusSpace.xs,
                            bottom = KostkusSpace.fabBottomClearance,
                        ),
                        verticalArrangement = Arrangement.spacedBy(KostkusSpace.md),
                    ) {
                        item {
                            NavyHeroCard {
                                Text(
                                    text = "Laba Bersih ${Formatters.monthYear(rep.month, rep.year)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = WhiteOnNavyMuted,
                                )
                                Text(
                                    text = Formatters.rupiah(rep.netIncome),
                                    style = MaterialTheme.typography.displayMedium,
                                    color = SurfacePure,
                                )
                                HorizontalDivider(color = WhiteOnNavyRule)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column {
                                        Text("Pemasukan", style = MaterialTheme.typography.labelMedium, color = WhiteOnNavyMuted)
                                        Text(Formatters.rupiah(rep.totalIncome), style = MaterialTheme.typography.titleMedium, color = SurfacePure)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Pengeluaran", style = MaterialTheme.typography.labelMedium, color = WhiteOnNavyMuted)
                                        Text(Formatters.rupiah(rep.totalExpenses), style = MaterialTheme.typography.titleMedium, color = SurfacePure)
                                    }
                                }
                            }
                        }

                        item {
                            SecondaryOutlineButton(
                                text = if (exporting) "Menyiapkan Berkas..." else "Unduh & Bagikan Laporan CSV",
                                leadingIcon = Icons.Outlined.Share,
                                enabled = !exporting,
                                onClick = {
                                    exporting = true
                                    scope.launch {
                                        runCatching {
                                            val body = container.api.exportFinancialReport(ym.monthValue, ym.year)
                                            ReportExporter.shareCsv(
                                                context = context,
                                                body = body,
                                                fileName = "laporan-keuangan-%04d-%02d.csv".format(ym.year, ym.monthValue),
                                            )
                                        }.onFailure { errorMessage = ApiErrorParser.extractMessage(it) }
                                        exporting = false
                                    }
                                },
                            )
                        }

                        if (trendReports.isNotEmpty()) {
                            item {
                                SixMonthCashflowChartCard(reports = trendReports)
                            }
                        }

                        if (rep.expensesByCategory.isNotEmpty()) {
                            item {
                                WhiteSurfaceCard {
                                    Text("Rincian per Kategori", style = MaterialTheme.typography.titleMedium, color = InkNavy900)
                                    rep.expensesByCategory.entries.sortedByDescending { it.value }.forEach { (cat, total) ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(Formatters.readableStatus(cat), style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                                            Text(Formatters.rupiah(total), style = MaterialTheme.typography.labelLarge, color = InkNavy900)
                                        }
                                    }
                                }
                            }
                        }

                        if (list.isEmpty()) {
                            item {
                                EmptyStateView(
                                    title = "Belum Ada Pengeluaran",
                                    subtitle = "Catat biaya listrik, air, gaji, atau perbaikan lewat tombol di kanan bawah.",
                                    modifier = Modifier.height(220.dp),
                                )
                            }
                        } else {
                            items(list, key = { it.id }) { exp ->
                                WhiteSurfaceCard(modifier = Modifier.animateItem()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(KostkusSpace.md),
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(exp.description, style = MaterialTheme.typography.titleMedium, color = InkNavy900)
                                            Text(
                                                "${Formatters.readableStatus(exp.category)}, ${exp.spentAt ?: "-"}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MutedInk,
                                            )
                                        }
                                        Text("-${Formatters.rupiah(exp.amount)}", style = MaterialTheme.typography.titleMedium, color = StatusDangerFg)
                                    }
                                    if (!exp.receiptUrl.isNullOrBlank()) {
                                        TextButton(
                                            onClick = { receiptPreviewUrl = exp.receiptUrl },
                                            modifier = Modifier.heightIn(min = KostkusSpace.touchMin),
                                        ) {
                                            Text("Lihat Foto Nota", color = SlateNavy700)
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
            onClick = { showAdd = true },
            shape = id.kostkus.app.ui.theme.KostkusRadii.pill,
            containerColor = InkNavy900,
            contentColor = SurfacePure,
            icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
            text = { Text("Catat Pengeluaran", style = MaterialTheme.typography.labelLarge) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(KostkusSpace.screenHorizontal),
        )
    }

    if (showAdd) {
        var category by remember { mutableStateOf("lainnya") }
        var amount by remember { mutableStateOf("") }
        var spentAt by remember { mutableStateOf(LocalDate.now().toString()) }
        var description by remember { mutableStateOf("") }
        var receiptUri by remember { mutableStateOf<Uri?>(null) }
        var saving by remember { mutableStateOf(false) }
        var err by remember { mutableStateOf<String?>(null) }
        var fieldErrors by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

        val receiptPicker = rememberPhotoSourceLauncher("Foto Nota Pengeluaran") { uri ->
            receiptUri = uri
        }

        KostkusBottomSheet(
            title = "Catat Pengeluaran",
            subtitle = "Biaya operasional yang mengurangi laba bersih",
            onDismiss = { if (!saving) showAdd = false },
        ) {
            AnimatedMessageBanner(message = err, onDismiss = { err = null })
            Text("Kategori", style = MaterialTheme.typography.labelMedium, color = MutedInk)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(KostkusSpace.sm),
            ) {
                expenseCategories.forEach { cat ->
                    SelectablePill(
                        label = Formatters.readableStatus(cat),
                        selected = category == cat,
                        onClick = { category = cat },
                    )
                }
            }
            KostkusRupiahField(
                value = amount,
                onValueChange = {
                    amount = it
                    fieldErrors = fieldErrors - "amount"
                },
                label = "Nominal (Rp)",
                errorText = fieldErrors["amount"],
            )
            KostkusDateField(value = spentAt, onValueChange = {
                spentAt = it
                fieldErrors = fieldErrors - "spent_at"
            }, label = "Tanggal Pengeluaran")
            fieldErrors["spent_at"]?.let { msg ->
                Text(text = msg, style = MaterialTheme.typography.labelSmall, color = StatusDangerFg)
            }
            KostkusCleanField(
                value = description,
                onValueChange = {
                    description = it
                    fieldErrors = fieldErrors - "description"
                },
                label = "Keterangan",
                placeholder = "Contoh: Token listrik gedung",
                errorText = fieldErrors["description"],
            )
            SecondaryOutlineButton(
                text = if (receiptUri != null) "Foto Nota Siap Diunggah" else "Lampirkan Foto Nota / Struk (Opsional)",
                leadingIcon = Icons.Outlined.Image,
                onClick = { receiptPicker.openSourcePicker() },
            )
            SlideToConfirmButton(
                text = "Geser untuk Simpan Pengeluaran",
                enabled = (amount.toLongOrNull() ?: 0L) > 0L && description.isNotBlank(),
                loading = saving,
                onConfirm = {
                    saving = true
                    err = null
                    fieldErrors = emptyMap()
                    scope.launch {
                        runCatching {
                            val picked = receiptUri
                            if (picked != null) {
                                val receiptPart = ImageCompressor.uriToMultipart(context, picked, "receipt")
                                container.api.createExpenseMultipart(
                                    category = category.toPlainTextBody(),
                                    amount = amount.trim().toPlainTextBody(),
                                    spentAt = spentAt.trim().toPlainTextBody(),
                                    description = description.trim().toPlainTextBody(),
                                    receipt = receiptPart,
                                )
                            } else {
                                container.api.createExpense(
                                    CreateExpenseRequest(category, amount.toLong(), spentAt, description.trim()),
                                )
                            }
                        }.onSuccess {
                            showAdd = false
                            load()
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

    receiptPreviewUrl?.let { url ->
        ImagePreviewDialog("Foto Nota Pengeluaran", url) { receiptPreviewUrl = null }
    }
}

@Composable
fun AnnouncementManagerSheet(
    container: AppContainer,
    onDismiss: () -> Unit,
    onChanged: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var items by remember { mutableStateOf<List<AnnouncementDto>?>(null) }
    var pendingDelete by remember { mutableStateOf<AnnouncementDto?>(null) }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }

    fun reload() {
        scope.launch {
            runCatching { container.api.getAnnouncements().data }.onSuccess { items = it }
        }
    }

    LaunchedEffect(Unit) { reload() }

    KostkusBottomSheet(
        title = "Pengumuman Kost",
        subtitle = "Dikirim ke beranda & notifikasi seluruh penghuni aktif",
        onDismiss = { if (!saving) onDismiss() },
    ) {
        AnimatedMessageBanner(message = err, onDismiss = { err = null })
        KostkusCleanField(value = title, onValueChange = { title = it }, label = "Judul", placeholder = "Contoh: Kuras tandon air")
        KostkusCleanField(
            value = body,
            onValueChange = { body = it },
            label = "Isi Pengumuman",
            singleLine = false,
            minLines = 3,
        )
        SlideToConfirmButton(
            text = "Geser untuk Kirim ke Semua",
            enabled = title.isNotBlank() && body.isNotBlank(),
            loading = saving,
            onConfirm = {
                saving = true
                err = null
                scope.launch {
                    runCatching {
                        container.api.createAnnouncement(CreateAnnouncementRequest(title.trim(), body.trim()))
                    }.onSuccess {
                        title = ""
                        body = ""
                        reload()
                        onChanged()
                    }.onFailure { err = ApiErrorParser.extractMessage(it) }
                    saving = false
                }
            },
        )

        HorizontalDivider(color = HairlineDivider)
        val list = items
        when {
            list == null -> LoadingBox(Modifier.height(100.dp))
            list.isEmpty() -> Text(
                "Belum ada pengumuman terkirim.",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedInk,
            )
            else -> list.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.title, style = MaterialTheme.typography.titleMedium, color = InkNavy900)
                        Text(
                            item.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedInk,
                            maxLines = 2,
                        )
                    }
                    IconButton(
                        onClick = { pendingDelete = item },
                        modifier = Modifier.size(KostkusSpace.touchMin),
                    ) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Hapus pengumuman", tint = StatusDangerFg)
                    }
                }
            }
        }
    }

    pendingDelete?.let { target ->
        KostkusConfirmDialog(
            title = "Hapus Pengumuman?",
            message = "Pengumuman \"${target.title}\" akan dihapus dari beranda penghuni.",
            onDismiss = { pendingDelete = null },
            onConfirm = {
                pendingDelete = null
                scope.launch {
                    runCatching { container.api.deleteAnnouncement(target.id) }
                        .onSuccess {
                            reload()
                            onChanged()
                        }
                        .onFailure { err = ApiErrorParser.extractMessage(it) }
                }
            },
        )
    }
}

@Composable
private fun SixMonthCashflowChartCard(reports: List<FinancialReportDto>) {
    val maxVal = remember(reports) {
        reports.maxOfOrNull { maxOf(it.totalIncome, it.totalExpenses) }?.coerceAtLeast(1L) ?: 1L
    }
    val shortMonths = remember {
        listOf("", "Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")
    }

    WhiteSurfaceCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Tren 6 Bulan Terakhir", style = MaterialTheme.typography.titleMedium, color = InkNavy900)
            Row(horizontalArrangement = Arrangement.spacedBy(KostkusSpace.md)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(InkNavy900),
                    )
                    Text("Masuk", style = MaterialTheme.typography.labelSmall, color = MutedInk)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(StatusDangerFg),
                    )
                    Text("Keluar", style = MaterialTheme.typography.labelSmall, color = MutedInk)
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(118.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            reports.forEach { item ->
                val inRatio = (item.totalIncome.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                val outRatio = (item.totalExpenses.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    Row(
                        modifier = Modifier.height(84.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .width(10.dp)
                                .height((80.dp * inRatio).coerceAtLeast(4.dp))
                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                .background(InkNavy900),
                        )
                        Box(
                            modifier = Modifier
                                .width(10.dp)
                                .height((80.dp * outRatio).coerceAtLeast(4.dp))
                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                .background(StatusDangerFg),
                        )
                    }
                    Text(
                        text = shortMonths.getOrElse(item.month) { item.month.toString() },
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedInk,
                    )
                }
            }
        }
    }
}
