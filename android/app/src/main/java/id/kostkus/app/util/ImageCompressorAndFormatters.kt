package id.kostkus.app.util

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.media.ExifInterface
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import id.kostkus.app.R
import id.kostkus.app.data.model.ReceiptDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.util.Locale
import java.util.UUID

object ImageCompressor {

    suspend fun uriToMultipart(
        context: Context,
        uri: Uri,
        partName: String,
        maxDimension: Int = 1440,
        quality: Int = 80,
    ): MultipartBody.Part = withContext(Dispatchers.IO) {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: error("Gagal membuka gambar yang dipilih.")

        // 1. Baca dimensi tanpa memuat seluruh piksel ke RAM
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            error("Format gambar tidak didukung.")
        }

        // 2. Hitung inSampleSize (kelipatan 2) agar hemat memori saat decode
        var sampleSize = 1
        while (bounds.outWidth / (sampleSize * 2) >= maxDimension &&
            bounds.outHeight / (sampleSize * 2) >= maxDimension
        ) {
            sampleSize *= 2
        }

        val decoded = BitmapFactory.decodeByteArray(
            bytes,
            0,
            bytes.size,
            BitmapFactory.Options().apply { inSampleSize = sampleSize },
        ) ?: error("Format gambar tidak didukung.")

        // 3. Koreksi orientasi EXIF agar hasil foto kamera tidak miring
        val oriented = applyExifOrientation(decoded, bytes)
        if (oriented !== decoded) {
            decoded.recycle()
        }

        // 4. Skala akhir ke batas maxDimension lalu kompres JPEG
        val scaled = scaleDown(oriented, maxDimension)
        val outFile = File(context.cacheDir, "upload_${UUID.randomUUID()}.jpg")

        FileOutputStream(outFile).use { out ->
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
        }
        if (scaled !== oriented) {
            scaled.recycle()
        }
        oriented.recycle()

        val requestFile = outFile.asRequestBody("image/jpeg".toMediaType())
        MultipartBody.Part.createFormData(partName, outFile.name, requestFile)
    }

    private fun applyExifOrientation(bitmap: Bitmap, rawBytes: ByteArray): Bitmap {
        val orientation = runCatching {
            ExifInterface(ByteArrayInputStream(rawBytes)).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL,
            )
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(270f)
                matrix.postScale(-1f, 1f)
            }
            else -> return bitmap
        }

        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    private fun scaleDown(source: Bitmap, maxDimension: Int): Bitmap {
        val width = source.width
        val height = source.height
        if (width <= maxDimension && height <= maxDimension) {
            return source
        }
        val ratio = minOf(maxDimension.toFloat() / width, maxDimension.toFloat() / height)
        val targetWidth = (width * ratio).toInt().coerceAtLeast(1)
        val targetHeight = (height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, targetWidth, targetHeight, true)
    }
}

fun String.toPlainTextBody(): RequestBody =
    toRequestBody("text/plain".toMediaType())

object Formatters {
    private val rupiahFormatter = NumberFormat.getCurrencyInstance(Locale("in", "ID")).apply {
        maximumFractionDigits = 0
    }

    fun rupiah(amount: Long): String = rupiahFormatter.format(amount)

    fun monthYear(month: Int, year: Int): String {
        val names = listOf(
            "", "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
        )
        val label = names.getOrElse(month) { month.toString() }
        return "$label $year"
    }

    fun readableStatus(raw: String): String =
        raw.replace('_', ' ').replaceFirstChar { it.uppercase() }

    fun defaultPasswordPreview(roomNumber: String?): String {
        val clean = roomNumber.orEmpty().filter { it.isLetterOrDigit() }.uppercase()
        return if (clean.isNotEmpty()) "Kostkus$clean" else "Kostkus123"
    }

    fun shortDateTime(raw: String): String =
        raw.take(16).replace('T', ' ')
}

object WhatsAppHelper {

    fun normalizePhone(raw: String?): String {
        val digits = raw.orEmpty().filter(Char::isDigit)
        return when {
            digits.startsWith("0") -> "62" + digits.drop(1)
            digits.startsWith("8") -> "62$digits"
            else -> digits
        }
    }

    fun openChat(context: Context, phone: String?, message: String) {
        val normalized = normalizePhone(phone)
        if (normalized.length < 9) {
            Toast.makeText(context, "Nomor WhatsApp penghuni belum tersedia.", Toast.LENGTH_SHORT).show()
            return
        }
        val uri = Uri.parse("https://wa.me/$normalized?text=${Uri.encode(message)}")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "Tidak dapat membuka WhatsApp di perangkat ini.", Toast.LENGTH_SHORT).show()
        }
    }
}

object ReceiptImageExporter {

    // Renders a clean 1080x1320 official receipt PNG matching MASTER.md Navy & White tokens
    suspend fun shareReceiptImage(context: Context, rc: ReceiptDto) {
        val uri = withContext(Dispatchers.IO) {
            val width = 1080
            val height = 1320
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            val baseFace = runCatching { ResourcesCompat.getFont(context, R.font.plus_jakarta_sans) }
                .getOrNull() ?: Typeface.SANS_SERIF
            val boldFace = Typeface.create(baseFace, Typeface.BOLD)
            val regularFace = Typeface.create(baseFace, Typeface.NORMAL)

            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF8F9FB.toInt() }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

            val cardRect = RectF(64f, 64f, width - 64f, height - 64f)
            val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() }
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFE7E9EF.toInt()
                style = Paint.Style.STROKE
                strokeWidth = 3f
            }
            canvas.drawRoundRect(cardRect, 56f, 56f, cardPaint)
            canvas.drawRoundRect(cardRect, 56f, 56f, borderPaint)

            // Top Navy Header Stage inside receipt card
            val stageRect = RectF(104f, 104f, width - 104f, 470f)
            val navyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF111524.toInt() }
            canvas.drawRoundRect(stageRect, 44f, 44f, navyPaint)

            val captionLight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFC7CCDC.toInt()
                textSize = 30f
                typeface = regularFace
            }
            val titleLight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFFFFFF.toInt()
                textSize = 42f
                typeface = boldFace
            }
            val amountLight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFFFFFF.toInt()
                textSize = 74f
                typeface = boldFace
            }

            canvas.drawText("KWITANSI PEMBAYARAN RESMI", 152f, 178f, captionLight)
            canvas.drawText(rc.kostName, 152f, 236f, titleLight)
            canvas.drawText(Formatters.rupiah(rc.total), 152f, 356f, amountLight)

            // Paid status pill
            val pillRect = RectF(152f, 386f, 314f, 438f)
            val pillBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFEAF6EF.toInt() }
            val pillFg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF0E6435.toInt()
                textSize = 28f
                typeface = boldFace
                textAlign = Paint.Align.CENTER
            }
            canvas.drawRoundRect(pillRect, 99f, 99f, pillBg)
            canvas.drawText("LUNAS", pillRect.centerX(), 422f, pillFg)

            val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF555B6E.toInt()
                textSize = 32f
                typeface = regularFace
            }
            val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF111524.toInt()
                textSize = 34f
                typeface = boldFace
                textAlign = Paint.Align.RIGHT
            }
            val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFEDEFF5.toInt()
                strokeWidth = 2f
            }

            val rows = buildList {
                add("Nomor Invoice" to (rc.invoiceNumber ?: "-"))
                add("Nama Penghuni" to (rc.residentName ?: "-"))
                add("Unit Kamar" to "Kamar ${rc.roomNumber ?: "-"}")
                add("Periode Sewa" to rc.period)
                add("Sewa Pokok" to Formatters.rupiah(rc.amount))
                if (rc.lateFee > 0) {
                    add("Denda Keterlambatan" to Formatters.rupiah(rc.lateFee))
                }
                add("Metode Pembayaran" to Formatters.readableStatus(rc.paymentMethod ?: "-"))
                add("Diverifikasi Oleh" to (rc.verifiedBy ?: "Pengelola"))
            }

            var y = 556f
            rows.forEachIndexed { index, (label, value) ->
                canvas.drawText(label, 124f, y, labelPaint)
                val trimmed = if (value.length > 28) value.take(27) + "…" else value
                canvas.drawText(trimmed, width - 124f, y, valuePaint)
                if (index < rows.lastIndex) {
                    canvas.drawLine(124f, y + 32f, width - 124f, y + 32f, rulePaint)
                }
                y += 84f
            }

            val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF687086.toInt()
                textSize = 26f
                typeface = regularFace
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(
                "Diterbitkan otomatis oleh sistem manajemen hunian Kostkus",
                width / 2f,
                height - 110f,
                footPaint,
            )

            val dir = File(context.cacheDir, "receipts").apply { mkdirs() }
            val safeInvoice = (rc.invoiceNumber ?: "kostkus").replace(Regex("[^A-Za-z0-9_-]"), "_")
            val file = File(dir, "kwitansi_$safeInvoice.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            bitmap.recycle()

            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "Kwitansi resmi ${rc.kostName} (${rc.period}) - ${Formatters.rupiah(rc.total)}")
            clipData = ClipData.newRawUri("Kwitansi Kostkus", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Bagikan Kwitansi"))
    }
}
