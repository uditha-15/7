package ai.vigilant.app.ml;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class HateSpeechDetector_Factory implements Factory<HateSpeechDetector> {
  @Override
  public HateSpeechDetector get() {
    return newInstance();
  }

  public static HateSpeechDetector_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static HateSpeechDetector newInstance() {
    return new HateSpeechDetector();
  }

  private static final class InstanceHolder {
    private static final HateSpeechDetector_Factory INSTANCE = new HateSpeechDetector_Factory();
  }
}
