package ai.vigilant.app.util

object LocationUtil {
    fun generateGoogleMapsLink(lat: Double, lng: Double): String {
        return "https://maps.google.com/?q=$lat,$lng"
    }
}
