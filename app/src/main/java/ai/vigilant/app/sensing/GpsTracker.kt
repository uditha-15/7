package ai.vigilant.app.sensing

import ai.vigilant.app.util.Config
import com.google.android.gms.location.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

sealed class DwellState { object Moving: DwellState(); data class Dwelling(val minutes: Long): DwellState() }

data class HomeGeofence(val lat: Double, val lng: Double, val radiusMeters: Float)

class GpsTracker(
    private val fused: FusedLocationProviderClient,
    private val home: HomeGeofence,
    private val dwellMinutes: Long = Config.dwellMinutesDefault
) {
    fun dwellFlow(): Flow<DwellState> = callbackFlow {
        val req = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 10_000).build()
        var lastOutsideHomeTs: Long? = null
        var lastLocLat = 0.0
        var lastLocLng = 0.0
        var haveLast = false
        val cb = object: LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation ?: return
                val distHome = haversineMeters(loc.latitude, loc.longitude, home.lat, home.lng)
                val outsideHome = distHome > home.radiusMeters
                if (!outsideHome) {
                    lastOutsideHomeTs = null
                    trySend(DwellState.Moving)
                    haveLast = false
                    return
                }
                if (!haveLast) {
                    haveLast = true
                    lastLocLat = loc.latitude
                    lastLocLng = loc.longitude
                    lastOutsideHomeTs = System.currentTimeMillis()
                    trySend(DwellState.Moving)
                    return
                }
                val moveDist = haversineMeters(loc.latitude, loc.longitude, lastLocLat, lastLocLng)
                lastLocLat = loc.latitude
                lastLocLng = loc.longitude
                val now = System.currentTimeMillis()
                if (moveDist <= Config.dwellRadiusMeters) {
                    if (lastOutsideHomeTs == null) lastOutsideHomeTs = now
                    val mins = ((now - lastOutsideHomeTs!!) / 60000L)
                    if (mins >= dwellMinutes) {
                        trySend(DwellState.Dwelling(mins))
                    } else {
                        trySend(DwellState.Moving)
                    }
                } else {
                    lastOutsideHomeTs = now
                    trySend(DwellState.Moving)
                }
            }
        }
        fused.requestLocationUpdates(req, cb, null)
        awaitClose { fused.removeLocationUpdates(cb) }
    }

    private fun haversineMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Float {
        val R = 6371000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat/2)*Math.sin(dLat/2) + Math.cos(Math.toRadians(lat1))*Math.cos(Math.toRadians(lat2))*Math.sin(dLon/2)*Math.sin(dLon/2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a))
        return (R*c).toFloat()
    }
}
