package id.kostkus.app.util

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

fun Context.findActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}

fun openAppSettings(context: Context) {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null),
    ).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
}

class PermissionFlowState(
    val request: () -> Unit,
)

/**
 * Alur izin runtime sesuai Pertemuan 12:
 * Cek izin -> dialog alasan (rationale) -> minta izin -> arahkan ke Pengaturan jika ditolak permanen.
 */
@Composable
fun rememberPermissionFlow(
    permissions: Array<String>,
    rationaleTitle: String,
    rationaleMessage: String,
    settingsTitle: String = "Izin Diperlukan di Pengaturan",
    settingsMessage: String,
    acceptAnyGranted: Boolean = false,
    onGranted: () -> Unit,
    onDenied: () -> Unit = {},
): PermissionFlowState {
    val context = LocalContext.current
    val currentOnGranted by rememberUpdatedState(onGranted)
    val currentOnDenied by rememberUpdatedState(onDenied)
    var showRationale by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { result ->
        val granted = if (acceptAnyGranted) {
            result.values.any { it }
        } else {
            permissions.all { result[it] == true }
        }
        if (granted) {
            currentOnGranted()
        } else {
            val activity = context.findActivity()
            val canAskAgain = activity != null && permissions.any {
                ActivityCompat.shouldShowRequestPermissionRationale(activity, it)
            }
            if (!canAskAgain) {
                showSettingsDialog = true
            } else {
                currentOnDenied()
            }
        }
    }

    if (showRationale) {
        AlertDialog(
            onDismissRequest = {
                showRationale = false
                onDenied()
            },
            title = { Text(rationaleTitle) },
            text = { Text(rationaleMessage) },
            confirmButton = {
                TextButton(onClick = {
                    showRationale = false
                    launcher.launch(permissions)
                }) {
                    Text("Izinkan")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showRationale = false
                    onDenied()
                }) {
                    Text("Batal")
                }
            },
        )
    }

    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = {
                showSettingsDialog = false
                onDenied()
            },
            title = { Text(settingsTitle) },
            text = { Text(settingsMessage) },
            confirmButton = {
                TextButton(onClick = {
                    showSettingsDialog = false
                    openAppSettings(context)
                }) {
                    Text("Buka Pengaturan")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showSettingsDialog = false
                    onDenied()
                }) {
                    Text("Nanti Saja")
                }
            },
        )
    }

    return remember(permissions, acceptAnyGranted) {
        PermissionFlowState {
            val isGranted = if (acceptAnyGranted) {
                permissions.any {
                    ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
                }
            } else {
                permissions.all {
                    ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
                }
            }

            if (isGranted) {
                currentOnGranted()
                return@PermissionFlowState
            }

            val activity = context.findActivity()
            val shouldShowRationale = activity != null && permissions.any {
                ActivityCompat.shouldShowRequestPermissionRationale(activity, it)
            }

            if (shouldShowRationale) {
                showRationale = true
            } else {
                launcher.launch(permissions)
            }
        }
    }
}
