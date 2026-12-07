package id.kostkus.app.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.Uri
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

object LocationHelper {

    private const val LOCATION_TIMEOUT_MS = 10_000L

    fun isLocationEnabled(context: Context): Boolean {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return false
        return LocationManagerCompat.isLocationEnabled(manager)
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentCoordinates(context: Context): Pair<Double, Double>? {
        if (!isLocationEnabled(context)) return null

        val client = LocationServices.getFusedLocationProviderClient(context)
        val hasFinePermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED

        val priority = if (hasFinePermission) {
            Priority.PRIORITY_HIGH_ACCURACY
        } else {
            Priority.PRIORITY_BALANCED_POWER_ACCURACY
        }

        val tokenSource = CancellationTokenSource()
        val loc = try {
            withTimeoutOrNull(LOCATION_TIMEOUT_MS) {
                runCatching {
                    client.getCurrentLocation(priority, tokenSource.token).await()
                }.getOrNull()
                    ?: runCatching { client.lastLocation.await() }.getOrNull()
            }
        } finally {
            tokenSource.cancel()
        }

        return loc?.let { it.latitude to it.longitude }
    }

    fun openInMaps(
        context: Context,
        latitude: Double,
        longitude: Double,
        label: String,
    ) {
        val encodedLabel = Uri.encode(label.ifBlank { "Lokasi Kostkus" })
        val geoUri = Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude($encodedLabel)")
        val geoIntent = Intent(Intent.ACTION_VIEW, geoUri)
        if (geoIntent.resolveActivity(context.packageManager) != null) {
            context.startActivity(geoIntent)
            return
        }

        val webUri = Uri.parse("https://maps.google.com/?q=$latitude,$longitude")
        val webIntent = Intent(Intent.ACTION_VIEW, webUri)
        if (webIntent.resolveActivity(context.packageManager) != null) {
            context.startActivity(webIntent)
        } else {
            Toast.makeText(context, "Aplikasi peta tidak tersedia di perangkat ini.", Toast.LENGTH_SHORT).show()
        }
    }
}
