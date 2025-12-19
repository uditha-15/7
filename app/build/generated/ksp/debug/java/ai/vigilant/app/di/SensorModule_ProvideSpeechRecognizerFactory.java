package ai.vigilant.app.di;

import ai.vigilant.app.ml.SpeechRecognizer;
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
public final class SensorModule_ProvideSpeechRecognizerFactory implements Factory<SpeechRecognizer> {
  private final Provider<Context> contextProvider;

  public SensorModule_ProvideSpeechRecognizerFactory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public SpeechRecognizer get() {
    return provideSpeechRecognizer(contextProvider.get());
  }

  public static SensorModule_ProvideSpeechRecognizerFactory create(
      Provider<Context> contextProvider) {
    return new SensorModule_ProvideSpeechRecognizerFactory(contextProvider);
  }

  public static SpeechRecognizer provideSpeechRecognizer(Context context) {
    return Preconditions.checkNotNullFromProvides(SensorModule.INSTANCE.provideSpeechRecognizer(context));
  }
}
