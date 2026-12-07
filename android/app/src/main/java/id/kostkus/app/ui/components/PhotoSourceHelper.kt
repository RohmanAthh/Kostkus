package id.kostkus.app.ui.components

import android.Manifest
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import id.kostkus.app.ui.theme.KostkusSpace
import id.kostkus.app.util.rememberPermissionFlow
import java.io.File

class PhotoSourceLauncher(
    val openSourcePicker: () -> Unit,
)

/**
 * Pemilih sumber foto seragam sesuai Pertemuan 12:
 * - Kamera (TakePicture + FileProvider + runtime permission CAMERA ber-rationale)
 * - Galeri (PickVisualMedia Photo Picker tanpa perlu izin penyimpanan)
 */
@Composable
fun rememberPhotoSourceLauncher(
    title: String = "Pilih Sumber Foto",
    onPhotoPicked: (Uri) -> Unit,
): PhotoSourceLauncher {
    val context = LocalContext.current
    var showChooser by rememberSaveable { mutableStateOf(false) }
    var pendingCameraUriString by rememberSaveable { mutableStateOf<String?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) onPhotoPicked(uri)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture(),
    ) { success ->
        val raw = pendingCameraUriString
        pendingCameraUriString = null
        if (success && !raw.isNullOrBlank()) {
            onPhotoPicked(Uri.parse(raw))
        }
    }

    val cameraPermissionFlow = rememberPermissionFlow(
        permissions = arrayOf(Manifest.permission.CAMERA),
        rationaleTitle = "Izin Kamera Diperlukan",
        rationaleMessage = "Kostkus membutuhkan akses kamera agar Anda dapat memotret bukti transfer, kondisi kamar, atau paket secara langsung.",
        settingsMessage = "Izin kamera ditolak permanen. Buka Pengaturan untuk mengaktifkan kamera, atau tetap gunakan Pilih dari Galeri.",
        onGranted = {
            val dir = File(context.cacheDir, "camera").apply { mkdirs() }
            val file = File(dir, "kostkus_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            pendingCameraUriString = uri.toString()
            cameraLauncher.launch(uri)
        },
        onDenied = {
            Toast.makeText(
                context,
                "Kamera tidak diizinkan. Anda tetap dapat memilih foto dari Galeri.",
                Toast.LENGTH_SHORT,
            ).show()
        },
    )

    if (showChooser) {
        AlertDialog(
            onDismissRequest = { showChooser = false },
            title = { Text(title) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(KostkusSpace.sm),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    SecondaryOutlineButton(
                        text = "Ambil Foto (Kamera)",
                        leadingIcon = Icons.Outlined.CameraAlt,
                        onClick = {
                            showChooser = false
                            cameraPermissionFlow.request()
                        },
                    )
                    SecondaryOutlineButton(
                        text = "Pilih dari Galeri",
                        leadingIcon = Icons.Outlined.PhotoLibrary,
                        onClick = {
                            showChooser = false
                            galleryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        },
                    )
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showChooser = false }) {
                    Text("Batal")
                }
            },
        )
    }

    return remember {
        PhotoSourceLauncher { showChooser = true }
    }
}
