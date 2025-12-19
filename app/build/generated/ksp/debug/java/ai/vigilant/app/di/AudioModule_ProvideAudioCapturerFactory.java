package ai.vigilant.app.di;

import ai.vigilant.app.sensing.AudioCapturer;
import android.content.Context;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class AudioModule_ProvideAudioCapturerFactory implements Factory<AudioCapturer> {
  private final Provider<Context> contextProvider;

  public AudioModule_ProvideAudioCapturerFactory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public AudioCapturer get() {
    return provideAudioCapturer(contextProvider.get());
  }

  public static AudioModule_ProvideAudioCapturerFactory create(Provider<Context> contextProvider) {
    return new AudioModule_ProvideAudioCapturerFactory(contextProvider);
  }

  public static AudioCapturer provideAudioCapturer(Context context) {
    return Preconditions.checkNotNullFromProvides(AudioModule.INSTANCE.provideAudioCapturer(context));
  }
}
