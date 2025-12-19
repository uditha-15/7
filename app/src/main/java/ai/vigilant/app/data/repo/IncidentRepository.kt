package ai.vigilant.app.data.repo

import ai.vigilant.app.data.db.Incident
import ai.vigilant.app.data.db.IncidentDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IncidentRepository @Inject constructor(
    private val incidentDao: IncidentDao
) {
    fun getAllIncidents(): Flow<List<Incident>> = incidentDao.getAll()
    
    fun getIncidentById(id: Long): Flow<Incident?> = incidentDao.getById(id)
    
    suspend fun insertIncident(incident: Incident) = incidentDao.insert(incident)
    
    suspend fun deleteIncident(id: Long) = incidentDao.delete(id)
    
    suspend fun deleteAllIncidents() = incidentDao.deleteAll()
}

