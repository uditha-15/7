package ai.vigilant.app.sensing;

import android.content.Context;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class AudioCapturer_Factory implements Factory<AudioCapturer> {
  private final Provider<Context> contextProvider;

  public AudioCapturer_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public AudioCapturer get() {
    return newInstance(contextProvider.get());
  }

  public static AudioCapturer_Factory create(Provider<Context> contextProvider) {
    return new AudioCapturer_Factory(contextProvider);
  }

  public static AudioCapturer newInstance(Context context) {
    return new AudioCapturer(context);
  }
}
