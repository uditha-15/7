package ai.vigilant.app.di

import android.content.Context
import androidx.room.Room
import ai.vigilant.app.data.db.AppDatabase
import ai.vigilant.app.data.db.IncidentDao
import ai.vigilant.app.data.repo.IncidentRepository
import ai.vigilant.app.data.repo.SettingsRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "vigilant.db").build()

    @Provides
    fun provideIncidentDao(db: AppDatabase): IncidentDao = db.incidentDao()
    
    @Provides
    @Singleton
    fun provideIncidentRepository(dao: IncidentDao): IncidentRepository = IncidentRepository(dao)
    
    @Provides
    @Singleton
    fun provideSettingsRepository(@ApplicationContext context: Context): SettingsRepository = SettingsRepository(context)
}