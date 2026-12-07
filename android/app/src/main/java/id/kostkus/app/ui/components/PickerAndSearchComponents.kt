package id.kostkus.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import id.kostkus.app.data.model.AnnouncementDto
import id.kostkus.app.ui.theme.FieldRuleIdle
import id.kostkus.app.ui.theme.HairlineDivider
import id.kostkus.app.ui.theme.HairlineSubtle
import id.kostkus.app.ui.theme.InkNavy900
import id.kostkus.app.ui.theme.KostkusRadii
import id.kostkus.app.ui.theme.KostkusSpace
import id.kostkus.app.ui.theme.MutedInk
import id.kostkus.app.ui.theme.SubtleInk
import id.kostkus.app.ui.theme.SurfacePure
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private val dateTimeFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

@Composable
fun KostkusSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = KostkusRadii.pill,
        color = SurfacePure,
        border = BorderStroke(KostkusSpace.hairline, HairlineSubtle),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = KostkusSpace.screenHorizontal, vertical = KostkusSpace.xs),
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 44.dp)
                .padding(horizontal = KostkusSpace.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(KostkusSpace.sm),
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = MutedInk,
                modifier = Modifier.size(KostkusSpace.iconMd),
            )
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge,
                        color = SubtleInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = InkNavy900),
                    cursorBrush = SolidColor(InkNavy900),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (value.isNotEmpty()) {
                IconButton(onClick = { onValueChange("") }, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Hapus pencarian",
                        tint = MutedInk,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun PickerFieldShell(
    label: String,
    display: String,
    icon: ImageVector,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics { role = Role.Button }
            .clickable(onClick = onClick),
    ) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = MutedInk)
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 38.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = display,
                style = MaterialTheme.typography.bodyLarge,
                color = InkNavy900,
                modifier = Modifier.weight(1f),
            )
            Icon(imageVector = icon, contentDescription = null, tint = MutedInk, modifier = Modifier.size(KostkusSpace.iconMd))
        }
        Spacer(Modifier.height(KostkusSpace.xs))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(KostkusSpace.hairline)
                .background(FieldRuleIdle),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KostkusDatePickerDialog(
    initial: LocalDate?,
    onDismiss: () -> Unit,
    onPicked: (LocalDate) -> Unit,
) {
    val state = rememberDatePickerState(
        initialSelectedDateMillis = (initial ?: LocalDate.now())
            .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                val millis = state.selectedDateMillis
                if (millis == null) {
                    onDismiss()
                } else {
                    onPicked(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
                }
            }) { Text("Pilih", color = InkNavy900) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal", color = MutedInk) } },
    ) {
        DatePicker(state = state)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KostkusTimePickerDialog(
    initial: LocalTime,
    onDismiss: () -> Unit,
    onPicked: (LocalTime) -> Unit,
) {
    val state = rememberTimePickerState(initialHour = initial.hour, initialMinute = initial.minute, is24Hour = true)
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = KostkusRadii.card, color = SurfacePure) {
            Column(
                modifier = Modifier.padding(KostkusSpace.lg),
                verticalArrangement = Arrangement.spacedBy(KostkusSpace.md),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                TimePicker(state = state)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) { Text("Batal", color = MutedInk) }
                    TextButton(onClick = { onPicked(LocalTime.of(state.hour, state.minute)) }) {
                        Text("Pilih", color = InkNavy900)
                    }
                }
            }
        }
    }
}

/** Nilai berformat `yyyy-MM-dd`. */
@Composable
fun KostkusDateField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
) {
    var open by remember { mutableStateOf(false) }
    PickerFieldShell(
        label = label,
        display = value.ifBlank { "Pilih tanggal" },
        icon = Icons.Outlined.CalendarMonth,
        modifier = modifier,
        onClick = { open = true },
    )
    if (open) {
        KostkusDatePickerDialog(
            initial = runCatching { LocalDate.parse(value) }.getOrNull(),
            onDismiss = { open = false },
            onPicked = {
                onValueChange(it.toString())
                open = false
            },
        )
    }
}

/** Nilai berformat `HH:mm`. */
@Composable
fun KostkusTimeField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
) {
    var open by remember { mutableStateOf(false) }
    PickerFieldShell(
        label = label,
        display = value.ifBlank { "Pilih jam" },
        icon = Icons.Outlined.Schedule,
        modifier = modifier,
        onClick = { open = true },
    )
    if (open) {
        KostkusTimePickerDialog(
            initial = runCatching { LocalTime.parse(value) }.getOrDefault(LocalTime.of(10, 0)),
            onDismiss = { open = false },
            onPicked = {
                onValueChange("%02d:%02d".format(it.hour, it.minute))
                open = false
            },
        )
    }
}

/** Nilai berformat `yyyy-MM-dd HH:mm`; pilih tanggal dulu, lalu jam. */
@Composable
fun KostkusDateTimeField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
) {
    var stage by remember { mutableIntStateOf(0) }
    var pendingDate by remember { mutableStateOf<LocalDate?>(null) }
    val current = runCatching { LocalDateTime.parse(value, dateTimeFormat) }.getOrNull()

    PickerFieldShell(
        label = label,
        display = value.ifBlank { "Pilih tanggal & jam" },
        icon = Icons.Outlined.CalendarMonth,
        modifier = modifier,
        onClick = { stage = 1 },
    )
    when (stage) {
        1 -> KostkusDatePickerDialog(
            initial = current?.toLocalDate(),
            onDismiss = { stage = 0 },
            onPicked = {
                pendingDate = it
                stage = 2
            },
        )
        2 -> KostkusTimePickerDialog(
            initial = current?.toLocalTime() ?: LocalTime.of(10, 0),
            onDismiss = { stage = 0 },
            onPicked = { time ->
                pendingDate?.let { onValueChange(LocalDateTime.of(it, time).format(dateTimeFormat)) }
                stage = 0
            },
        )
    }
}

@Composable
fun AnnouncementsCard(
    items: List<AnnouncementDto>,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return
    WhiteSurfaceCard(modifier = modifier) {
        Text(text = "Pengumuman Kost", style = MaterialTheme.typography.titleMedium, color = InkNavy900)
        items.forEachIndexed { index, item ->
            if (index > 0) HorizontalDivider(color = HairlineDivider)
            Column(verticalArrangement = Arrangement.spacedBy(KostkusSpace.xxs)) {
                Text(text = item.title, style = MaterialTheme.typography.labelLarge, color = InkNavy900)
                Text(
                    text = item.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedInk,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                )
                item.createdAt?.take(10)?.let {
                    Text(text = it, style = MaterialTheme.typography.labelMedium, color = SubtleInk)
                }
            }
        }
    }
}
