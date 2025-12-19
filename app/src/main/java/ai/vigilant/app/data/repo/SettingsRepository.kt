package ai.vigilant.app.data.repo

import ai.vigilant.app.util.Config
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<androidx.datastore.preferences.core.Preferences> by preferencesDataStore(name = "settings")

@Singleton
class SettingsRepository @Inject constructor(
    private val context: Context
) {
    private val dataStore = context.dataStore
    
    companion object {
        private val KEY_TESTING_MODE = booleanPreferencesKey("testing_mode")
        private val KEY_DWELL_MINUTES = longPreferencesKey("dwell_minutes")
        private val KEY_HR_BASELINE = floatPreferencesKey("hr_baseline")
        private val KEY_HOME_LAT = doublePreferencesKey("home_lat")
        private val KEY_HOME_LNG = doublePreferencesKey("home_lng")
        private val KEY_HOME_RADIUS = floatPreferencesKey("home_radius")
        private val KEY_WORK_LAT = doublePreferencesKey("work_lat")
        private val KEY_WORK_LNG = doublePreferencesKey("work_lng")
        private val KEY_WORK_RADIUS = floatPreferencesKey("work_radius")
        
        // Emergency contacts (legacy - for backward compatibility)
        private val KEY_CONTACT_1 = stringPreferencesKey("emergency_contact_1")
        private val KEY_CONTACT_2 = stringPreferencesKey("emergency_contact_2")
        private val KEY_CONTACT_3 = stringPreferencesKey("emergency_contact_3")
        // New: Store list of contacts as string set
        private val KEY_EMERGENCY_CONTACTS = stringSetPreferencesKey("emergency_contacts")
        private val KEY_CONTACTS_SETUP_COMPLETE = booleanPreferencesKey("contacts_setup_complete")
    }
    
    val testingMode: Flow<Boolean> = dataStore.data.map { it[KEY_TESTING_MODE] ?: false }
    val dwellMinutes: Flow<Long> = dataStore.data.map { it[KEY_DWELL_MINUTES] ?: Config.dwellMinutesDefault }
    val hrBaseline: Flow<Float> = dataStore.data.map { it[KEY_HR_BASELINE] ?: Config.hrBaselineDefault }
    
    suspend fun setTestingMode(enabled: Boolean) {
        dataStore.edit { it[KEY_TESTING_MODE] = enabled }
    }
    
    suspend fun setDwellMinutes(minutes: Long) {
        dataStore.edit { it[KEY_DWELL_MINUTES] = minutes }
    }
    
    suspend fun setHrBaseline(baseline: Float) {
        dataStore.edit { it[KEY_HR_BASELINE] = baseline }
    }
    
    suspend fun setHomeGeofence(lat: Double, lng: Double, radius: Float) {
        dataStore.edit {
            it[KEY_HOME_LAT] = lat
            it[KEY_HOME_LNG] = lng
            it[KEY_HOME_RADIUS] = radius
        }
    }
    
    suspend fun setWorkGeofence(lat: Double, lng: Double, radius: Float) {
        dataStore.edit {
            it[KEY_WORK_LAT] = lat
            it[KEY_WORK_LNG] = lng
            it[KEY_WORK_RADIUS] = radius
        }
    }
    
    fun getHomeGeofence(): Flow<Triple<Double, Double, Float>> = dataStore.data.map {
        Triple(
            it[KEY_HOME_LAT] ?: 0.0,
            it[KEY_HOME_LNG] ?: 0.0,
            it[KEY_HOME_RADIUS] ?: 100f
        )
    }
    
    fun getWorkGeofence(): Flow<Triple<Double, Double, Float>> = dataStore.data.map {
        Triple(
            it[KEY_WORK_LAT] ?: 0.0,
            it[KEY_WORK_LNG] ?: 0.0,
            it[KEY_WORK_RADIUS] ?: 100f
        )
    }
    
    // Emergency contacts - Legacy method (for backward compatibility)
    suspend fun setEmergencyContacts(contact1: String, contact2: String, contact3: String) {
        setEmergencyContactsList(listOfNotNull(contact1, contact2, contact3).filter { it.isNotBlank() })
    }
    
    // New method: Set list of emergency contacts
    suspend fun setEmergencyContactsList(contacts: List<String>) {
        dataStore.edit {
            it[KEY_EMERGENCY_CONTACTS] = contacts.toSet()
            it[KEY_CONTACTS_SETUP_COMPLETE] = contacts.isNotEmpty()
        }
    }
    
    fun getEmergencyContacts(): Flow<List<String>> = dataStore.data.map {
        val newContacts = it[KEY_EMERGENCY_CONTACTS]?.toList() ?: emptyList()
        if (newContacts.isNotEmpty()) {
            newContacts
        } else {
            // Fallback to legacy format for backward compatibility
            listOfNotNull(
                it[KEY_CONTACT_1],
                it[KEY_CONTACT_2],
                it[KEY_CONTACT_3]
            )
        }
    }
    
    fun isContactsSetupComplete(): Flow<Boolean> = dataStore.data.map {
        it[KEY_CONTACTS_SETUP_COMPLETE] ?: false
    }
    
    suspend fun getEmergencyContactsSync(): List<String> {
        val prefs = dataStore.data.first()
        val newContacts = prefs[KEY_EMERGENCY_CONTACTS]?.toList() ?: emptyList()
        return if (newContacts.isNotEmpty()) {
            newContacts
        } else {
            // Fallback to legacy format for backward compatibility
            listOfNotNull(
                prefs[KEY_CONTACT_1],
                prefs[KEY_CONTACT_2],
                prefs[KEY_CONTACT_3]
            )
        }
    }
}

