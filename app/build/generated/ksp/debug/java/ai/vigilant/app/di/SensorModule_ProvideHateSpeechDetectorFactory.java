package ai.vigilant.app.di;

import ai.vigilant.app.ml.HateSpeechDetector;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast"
})
public final class SensorModule_ProvideHateSpeechDetectorFactory implements Factory<HateSpeechDetector> {
  @Override
  public HateSpeechDetector get() {
    return provideHateSpeechDetector();
  }

  public static SensorModule_ProvideHateSpeechDetectorFactory create() {
    return InstanceHolder.INSTANCE;
  }

  public static HateSpeechDetector provideHateSpeechDetector() {
    return Preconditions.checkNotNullFromProvides(SensorModule.INSTANCE.provideHateSpeechDetector());
  }

  private static final class InstanceHolder {
    private static final SensorModule_ProvideHateSpeechDetectorFactory INSTANCE = new SensorModule_ProvideHateSpeechDetectorFactory();
  }
}
