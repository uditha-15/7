package ai.vigilant.app.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface IncidentDao {
    @Insert
    suspend fun insert(incident: Incident): Long

    @Query("SELECT * FROM incidents ORDER BY timestampMs DESC")
    fun getAll(): Flow<List<Incident>>
    
    @Query("SELECT * FROM incidents WHERE id = :id")
    fun getById(id: Long): Flow<Incident?>
    
    @Query("DELETE FROM incidents WHERE id = :id")
    suspend fun delete(id: Long)
    
    @Query("DELETE FROM incidents")
    suspend fun deleteAll()
}