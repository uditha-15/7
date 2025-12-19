package ai.vigilant.app.di

import ai.vigilant.app.ml.VadGate
import ai.vigilant.app.ml.YamnetClassifier
import ai.vigilant.app.ml.HateSpeechDetector
import ai.vigilant.app.ml.SpeechRecognizer
import ai.vigilant.app.sensing.MotionHeuristics
import ai.vigilant.app.sensing.PhoneSensors
import ai.vigilant.app.util.TestingMode
import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SensorModule {
    
    @Provides
    @Singleton
    fun provideVadGate(): VadGate = VadGate()
    
    @Provides
    @Singleton
    fun provideMotionHeuristics(): MotionHeuristics = MotionHeuristics()
    
    @Provides
    @Singleton
    fun providePhoneSensors(@ApplicationContext context: Context): PhoneSensors = PhoneSensors(context)
    
    @Provides
    @Singleton
    fun provideHateSpeechDetector(): HateSpeechDetector = HateSpeechDetector()
    
    @Provides
    @Singleton
    fun provideSpeechRecognizer(@ApplicationContext context: Context): SpeechRecognizer = SpeechRecognizer(context)
    
    @Provides
    @Singleton
    fun provideTestingMode(testingMode: TestingMode): TestingMode = testingMode
}
