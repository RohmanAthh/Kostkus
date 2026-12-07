package id.kostkus.app.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import id.kostkus.app.AppContainer
import id.kostkus.app.BuildConfig
import id.kostkus.app.data.model.ChangePasswordRequest
import id.kostkus.app.data.model.LoginRequest
import id.kostkus.app.data.remote.ApiErrorParser
import id.kostkus.app.ui.components.AnimatedMessageBanner
import id.kostkus.app.ui.components.CircleHeaderAction
import id.kostkus.app.ui.components.KostkusBottomSheet
import id.kostkus.app.ui.components.KostkusCleanField
import id.kostkus.app.ui.components.KostkusTopBar
import id.kostkus.app.ui.components.SecondaryOutlineButton
import id.kostkus.app.ui.components.SelectablePill
import id.kostkus.app.ui.components.ShuttlePillButton
import id.kostkus.app.ui.components.SlideToConfirmButton
import id.kostkus.app.ui.theme.CanvasAlabaster
import id.kostkus.app.ui.theme.HairlineSubtle
import id.kostkus.app.ui.theme.InkNavy900
import id.kostkus.app.ui.theme.KostkusRadii
import id.kostkus.app.ui.theme.KostkusSpace
import id.kostkus.app.ui.theme.MutedInk
import id.kostkus.app.ui.theme.SlateNavy700
import id.kostkus.app.ui.theme.StaggerItem
import id.kostkus.app.ui.theme.SurfacePure
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(container: AppContainer) {
    val scope = rememberCoroutineScope()
    val notice by container.sessionManager.sessionNotice.collectAsState()

    var login by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showServerSheet by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasAlabaster)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = KostkusSpace.screenHorizontal,
                vertical = KostkusSpace.lg,
            ),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(KostkusSpace.xl),
        ) {
            StaggerItem(index = 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Kostkus",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = InkNavy900,
                    )
                    CircleHeaderAction(
                        icon = Icons.Outlined.Settings,
                        contentDesc = "Pengaturan server API",
                        onClick = { showServerSheet = true },
                    )
                }
            }

            StaggerItem(index = 1) {
                Column(verticalArrangement = Arrangement.spacedBy(KostkusSpace.xs)) {
                    Text(
                        text = "Masuk ke akun Anda",
                        style = MaterialTheme.typography.headlineLarge,
                        color = InkNavy900,
                    )
                    Text(
                        text = "Gunakan nomor WhatsApp atau email yang didaftarkan pengelola kost.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedInk,
                    )
                }
            }

            StaggerItem(index = 2) {
                Card(
                    shape = KostkusRadii.formCard,
                    colors = CardDefaults.cardColors(containerColor = SurfacePure),
                    border = BorderStroke(KostkusSpace.hairline, HairlineSubtle),
                    elevation = CardDefaults.cardElevation(defaultElevation = KostkusSpace.cardElevation),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(KostkusSpace.screenHorizontal),
                        verticalArrangement = Arrangement.spacedBy(KostkusSpace.screenHorizontal),
                    ) {
                        AnimatedMessageBanner(
                            message = notice,
                            onDismiss = { container.sessionManager.consumeNotice() },
                        )
                        AnimatedMessageBanner(
                            message = errorMessage,
                            onDismiss = { errorMessage = null },
                        )

                        KostkusCleanField(
                            value = login,
                            onValueChange = { login = it },
                            label = "Nomor WhatsApp atau Email",
                            placeholder = "Contoh: 081234567890",
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next,
                            ),
                        )

                        KostkusCleanField(
                            value = password,
                            onValueChange = { password = it },
                            label = "Kata Sandi",
                            placeholder = "Masukkan kata sandi",
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done,
                            ),
                            trailing = {
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = KostkusSpace.touchMin)
                                        .semantics { role = Role.Button }
                                        .clickable { showPassword = !showPassword }
                                        .padding(horizontal = KostkusSpace.xs),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = if (showPassword) "Sembunyikan" else "Tampilkan",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SlateNavy700,
                                    )
                                }
                            },
                        )

                        ShuttlePillButton(
                            text = "Masuk",
                            loading = isLoading,
                            onClick = {
                                if (login.isBlank() || password.isBlank()) {
                                    errorMessage = "Nomor WhatsApp/email dan kata sandi wajib diisi."
                                    return@ShuttlePillButton
                                }
                                isLoading = true
                                errorMessage = null
                                container.sessionManager.consumeNotice()
                                scope.launch {
                                    runCatching {
                                        container.api.login(LoginRequest(login = login.trim(), password = password))
                                    }.onSuccess { resp ->
                                        val data = resp.data
                                        if (data != null) {
                                            container.sessionManager.saveLogin(
                                                token = data.token,
                                                role = data.role,
                                                userName = data.user.name,
                                                mustChangePassword = data.mustChangePassword,
                                            )
                                        } else {
                                            errorMessage = resp.message
                                        }
                                    }.onFailure { err ->
                                        errorMessage = ApiErrorParser.extractMessage(err)
                                    }
                                    isLoading = false
                                }
                            },
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(KostkusSpace.xl))

        StaggerItem(index = 3) {
            Text(
                text = "Lupa kata sandi? Hubungi pengelola kost untuk pengaturan ulang kata sandi.",
                style = MaterialTheme.typography.labelMedium,
                color = MutedInk,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = KostkusSpace.sm),
            )
        }
    }

    if (showServerSheet) {
        var url by rememberSaveable { mutableStateOf(container.sessionManager.getApiBaseUrl()) }

        KostkusBottomSheet(
            title = "Koneksi Server API",
            subtitle = "Alamat server lokal atau produksi untuk sinkronisasi data",
            onDismiss = { showServerSheet = false },
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(KostkusSpace.sm)) {
                SelectablePill(
                    label = "Server Utama",
                    selected = url == BuildConfig.DEFAULT_API_BASE_URL,
                    onClick = { url = BuildConfig.DEFAULT_API_BASE_URL },
                )
                SelectablePill(
                    label = "Emulator",
                    selected = url.contains("10.0.2.2"),
                    onClick = { url = "http://10.0.2.2:8000/api/v1/" },
                )
            }
            KostkusCleanField(
                value = url,
                onValueChange = { url = it },
                label = "Alamat Server (/api/v1/)",
                placeholder = BuildConfig.DEFAULT_API_BASE_URL,
            )
            ShuttlePillButton(
                text = "Simpan Alamat Server",
                onClick = {
                    container.sessionManager.setApiBaseUrl(url)
                    showServerSheet = false
                },
            )
        }
    }
}

@Composable
fun ForceChangePasswordScreen(container: AppContainer, userName: String) {
    val scope = rememberCoroutineScope()
    var currentPassword by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = CanvasAlabaster,
        topBar = {
            Box(Modifier.statusBarsPadding()) {
                KostkusTopBar(
                    title = "Ubah Kata Sandi Awal",
                    subtitle = userName,
                    actions = {
                        CircleHeaderAction(
                            icon = Icons.AutoMirrored.Outlined.Logout,
                            contentDesc = "Keluar akun",
                            onClick = {
                                scope.launch {
                                    runCatching { container.api.logout() }
                                    container.sessionManager.clearSession()
                                }
                            },
                        )
                    },
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(KostkusSpace.screenHorizontal),
            verticalArrangement = Arrangement.spacedBy(KostkusSpace.lg),
        ) {
            Text(
                text = "Buat kata sandi pribadi minimal 8 karakter untuk mengaktifkan akses akun Anda.",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedInk,
            )

            Card(
                shape = KostkusRadii.formCard,
                colors = CardDefaults.cardColors(containerColor = SurfacePure),
                border = BorderStroke(KostkusSpace.hairline, HairlineSubtle),
                elevation = CardDefaults.cardElevation(defaultElevation = KostkusSpace.cardElevation),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(KostkusSpace.screenHorizontal),
                    verticalArrangement = Arrangement.spacedBy(KostkusSpace.screenHorizontal),
                ) {
                    AnimatedMessageBanner(
                        message = errorMessage,
                        onDismiss = { errorMessage = null },
                    )

                    KostkusCleanField(
                        value = currentPassword,
                        onValueChange = { currentPassword = it },
                        label = "Kata Sandi Awal dari Pengelola",
                        placeholder = "Masukkan kata sandi sementara",
                        visualTransformation = PasswordVisualTransformation(),
                    )

                    KostkusCleanField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        label = "Kata Sandi Baru",
                        placeholder = "Minimal 8 karakter",
                        visualTransformation = PasswordVisualTransformation(),
                    )

                    KostkusCleanField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = "Konfirmasi Kata Sandi Baru",
                        placeholder = "Ketik ulang kata sandi baru",
                        visualTransformation = PasswordVisualTransformation(),
                    )

                    SlideToConfirmButton(
                        text = "Geser untuk Simpan Sandi",
                        loading = isLoading,
                        onConfirm = {
                            if (newPassword.length < 8) {
                                errorMessage = "Kata sandi baru minimal 8 karakter."
                                return@SlideToConfirmButton
                            }
                            if (newPassword != confirmPassword) {
                                errorMessage = "Konfirmasi kata sandi baru tidak cocok."
                                return@SlideToConfirmButton
                            }
                            isLoading = true
                            errorMessage = null
                            scope.launch {
                                runCatching {
                                    container.api.changePassword(
                                        ChangePasswordRequest(
                                            currentPassword = currentPassword,
                                            password = newPassword,
                                            passwordConfirmation = confirmPassword,
                                        )
                                    )
                                }.onSuccess {
                                    container.sessionManager.markPasswordChanged()
                                }.onFailure { err ->
                                    errorMessage = ApiErrorParser.extractMessage(err)
                                }
                                isLoading = false
                            }
                        },
                    )

                    SecondaryOutlineButton(
                        text = "Keluar dari Akun",
                        onClick = {
                            scope.launch {
                                runCatching { container.api.logout() }
                                container.sessionManager.clearSession()
                            }
                        },
                    )
                }
            }
        }
    }
}
