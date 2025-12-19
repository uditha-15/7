package ai.vigilant.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "incidents")
data class Incident(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMs: Long,
    val latitude: Double?,
    val longitude: Double?,
    val riskScore: Double,
    val labelsJson: String?,
    val notes: String?
)