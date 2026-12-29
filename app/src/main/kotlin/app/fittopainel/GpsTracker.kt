package app.fittopainel

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle

/**
 * Acompanha a velocidade do GPS e avisa [listener] na thread principal.
 * Quem chama deve garantir a permissão de localização antes de [start].
 */
class GpsTracker(
    context: Context,
    private val listener: (GpsStatus, Float?) -> Unit,
) : LocationListener {

    private val locationManager = context.getSystemService(LocationManager::class.java)

    /** Devolve false se o registro não foi feito e precisa ser tentado de novo. */
    @SuppressLint("MissingPermission")
    fun start(): Boolean {
        if (LocationManager.GPS_PROVIDER !in locationManager.allProviders) {
            listener(GpsStatus.GPS_OFF, null)
            return false
        }
        val enabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        listener(if (enabled) GpsStatus.WAITING_FIX else GpsStatus.GPS_OFF, null)
        try {
            // Registra mesmo com o GPS desligado: ao ligar, onProviderEnabled avisa.
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, UPDATE_MS, 0f, this)
        } catch (e: SecurityException) {
            listener(GpsStatus.NO_PERMISSION, null)
            return false
        }
        return true
    }

    fun stop() {
        locationManager.removeUpdates(this)
    }

    override fun onLocationChanged(location: Location) {
        if (location.hasSpeed()) {
            listener(GpsStatus.OK, location.speed)
        } else {
            listener(GpsStatus.NO_SPEED, null)
        }
    }

    override fun onProviderEnabled(provider: String) {
        listener(GpsStatus.WAITING_FIX, null)
    }

    override fun onProviderDisabled(provider: String) {
        listener(GpsStatus.GPS_OFF, null)
    }

    // Exigido em versões do Android anteriores à 11, onde o método não tem implementação padrão.
    @Deprecated("Obsoleto desde o Android 10")
    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit

    private companion object {
        const val UPDATE_MS = 1000L
    }
}
