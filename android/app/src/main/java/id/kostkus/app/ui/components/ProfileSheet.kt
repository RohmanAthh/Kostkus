package id.kostkus.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import id.kostkus.app.AppContainer
import id.kostkus.app.data.model.ChangePasswordRequest
import id.kostkus.app.data.model.MeDto
import id.kostkus.app.data.remote.ApiErrorParser
import id.kostkus.app.ui.theme.HairlineDivider
import id.kostkus.app.ui.theme.HairlineSubtle
import id.kostkus.app.ui.theme.InkNavy900
import id.kostkus.app.ui.theme.KostkusRadii
import id.kostkus.app.ui.theme.KostkusSpace
import id.kostkus.app.ui.theme.MutedInk
import id.kostkus.app.ui.theme.StatusSuccessFg
import id.kostkus.app.ui.theme.SurfaceMuted
import id.kostkus.app.util.Formatters
import kotlinx.coroutines.launch

@Composable
fun ProfileBottomSheet(
    container: AppContainer,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var me by remember { mutableStateOf<MeDto?>(null) }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var success by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        runCatching { container.api.me().data }.onSuccess { me = it }
    }

    KostkusBottomSheet(
        title = "Profil Akun",
        subtitle = me?.name,
        onDismiss = { if (!saving) onDismiss() },
    ) {
        val profile = me
        if (profile == null) {
            LoadingBox(Modifier.height(120.dp))
        } else {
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
                    ProfileRow("Nomor HP", profile.phone)
                    ProfileRow("Peran", Formatters.readableStatus(profile.role))
                    profile.activeLease?.let { lease ->
                        HorizontalDivider(color = HairlineDivider)
                        ProfileRow("Kamar", lease.room?.roomNumber ?: "-")
                        ProfileRow("Mulai Sewa", lease.startDate ?: "-")
                        ProfileRow("Sewa Bulanan", Formatters.rupiah(lease.monthlyPrice))
                        ProfileRow("Tanggal Tagih", "Tiap tanggal ${lease.billingDay}")
                        lease.depositAmount?.let { ProfileRow("Deposit", Formatters.rupiah(it)) }
                    }
                }
            }
        }

        HorizontalDivider(color = HairlineDivider)
        Text("Ganti Kata Sandi", style = MaterialTheme.typography.titleMedium, color = InkNavy900)
        AnimatedMessageBanner(message = error, onDismiss = { error = null })
        success?.let {
            Text(text = it, style = MaterialTheme.typography.bodyMedium, color = StatusSuccessFg)
        }
        KostkusCleanField(
            value = currentPassword,
            onValueChange = { currentPassword = it },
            label = "Kata Sandi Saat Ini",
            visualTransformation = PasswordVisualTransformation(),
        )
        KostkusCleanField(
            value = newPassword,
            onValueChange = { newPassword = it },
            label = "Kata Sandi Baru (min. 8 karakter)",
            visualTransformation = PasswordVisualTransformation(),
        )
        KostkusCleanField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = "Konfirmasi Kata Sandi Baru",
            visualTransformation = PasswordVisualTransformation(),
        )
        SlideToConfirmButton(
            text = "Geser untuk Ganti Sandi",
            loading = saving,
            enabled = currentPassword.isNotBlank() && newPassword.isNotBlank(),
            onConfirm = {
                saving = true
                error = null
                success = null
                scope.launch {
                    when {
                        newPassword.length < 8 -> error = "Kata sandi baru minimal 8 karakter."
                        newPassword != confirmPassword -> error = "Konfirmasi kata sandi tidak cocok."
                        else -> runCatching {
                            container.api.changePassword(
                                ChangePasswordRequest(currentPassword, newPassword, confirmPassword),
                            )
                        }.onSuccess {
                            currentPassword = ""
                            newPassword = ""
                            confirmPassword = ""
                            success = "Kata sandi diperbarui. Perangkat lain otomatis keluar."
                        }.onFailure { error = ApiErrorParser.extractMessage(it) }
                    }
                    saving = false
                }
            },
        )

        HorizontalDivider(color = HairlineDivider)
        SecondaryOutlineButton(
            text = "Keluar dari Akun",
            isDanger = true,
            onClick = {
                scope.launch {
                    runCatching { container.api.logout() }
                    container.sessionManager.clearSession()
                }
            },
        )
    }
}

@Composable
private fun ProfileRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MutedInk)
        Text(value, style = MaterialTheme.typography.titleMedium, color = InkNavy900)
    }
}
