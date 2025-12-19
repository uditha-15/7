package ai.vigilant.app.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.telephony.SmsManager
import android.telephony.SubscriptionManager
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SmsUtil @Inject constructor(
    @ApplicationContext private val context: Context
) {

    fun sendEmergencySms(contacts: List<String>, message: String) {
        val cleanedContacts = contacts.mapNotNull { cleanPhoneNumber(it) }

        if (cleanedContacts.isEmpty()) {
            android.util.Log.e(Config.TAG_SERVICE, "No valid contacts to send SMS to.")
            return
        }
        
        if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.SEND_SMS) 
            != PackageManager.PERMISSION_GRANTED) {
            android.util.Log.e(Config.TAG_SERVICE, "SEND_SMS permission not granted.")
            return
        }

        val smsManager = getSmsManager()
        if (smsManager == null) {
            // Fallback to intent
             cleanedContacts.forEach { contact ->
                openSmsIntent(contact, message)
            }
            return
        }

        cleanedContacts.forEach { contact ->
            try {
                smsManager.sendTextMessage(contact, null, message, null, null)
                android.util.Log.d(Config.TAG_SERVICE, "SMS sent to $contact")
            } catch (e: Exception) {
                android.util.Log.e(Config.TAG_SERVICE, "Failed to send SMS to $contact", e)
                // Fallback to intent on failure
                openSmsIntent(contact, message)
            }
        }
    }
    
    // Helper functionality refactored from AlertManager
     fun cleanPhoneNumber(phoneNumber: String): String? {
        if (phoneNumber.isBlank()) return null
        
        // Remove all non-digit characters except +
        var cleaned = phoneNumber.replace(Regex("[^+\\d]"), "")
        
        // Remove leading + if it's followed by another +
        cleaned = cleaned.replace(Regex("^\\+\\+"), "+")
        
        // If number doesn't start with +, try to add it (simple heuristic)
        if (!cleaned.startsWith("+")) {
            // If it starts with 1 and is 11 digits, assume US number
            if (cleaned.startsWith("1") && cleaned.length == 11) {
                cleaned = "+$cleaned"
            } else if (cleaned.length >= 10) {
                // For other numbers, add + prefix
                cleaned = "+$cleaned"
            }
        }
        
        // Remove any remaining non-digit characters except leading +
        cleaned = cleaned.replace(Regex("(?!^)\\+"), "")
        
        // Final validation - should start with + and have at least 10 digits
        if (cleaned.startsWith("+") && cleaned.length >= 11) {
            return cleaned
        }
        
        return null
    }

    private fun getSmsManager(): SmsManager? {
        return try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                val subscriptionId = SubscriptionManager.getDefaultSubscriptionId()
                if (subscriptionId != SubscriptionManager.INVALID_SUBSCRIPTION_ID) {
                    SmsManager.getSmsManagerForSubscriptionId(subscriptionId)
                } else {
                    SmsManager.getDefault()
                }
            } else {
                @Suppress("DEPRECATION")
                SmsManager.getDefault()
            }
        } catch (e: Exception) {
            android.util.Log.e(Config.TAG_SERVICE, "Error getting SmsManager", e)
            null
        }
    }

    private fun openSmsIntent(phoneNumber: String, message: String) {
        try {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("smsto:$phoneNumber")
                putExtra("sms_body", message)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
             android.util.Log.e(Config.TAG_SERVICE, "Failed to open SMS intent", e)
        }
    }
}
