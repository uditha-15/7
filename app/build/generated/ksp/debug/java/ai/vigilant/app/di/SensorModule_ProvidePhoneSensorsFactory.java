package ai.vigilant.app.di;

import ai.vigilant.app.sensing.PhoneSensors;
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
public final class SensorModule_ProvidePhoneSensorsFactory implements Factory<PhoneSensors> {
  private final Provider<Context> contextProvider;

  public SensorModule_ProvidePhoneSensorsFactory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public PhoneSensors get() {
    return providePhoneSensors(contextProvider.get());
  }

  public static SensorModule_ProvidePhoneSensorsFactory create(Provider<Context> contextProvider) {
    return new SensorModule_ProvidePhoneSensorsFactory(contextProvider);
  }

  public static PhoneSensors providePhoneSensors(Context context) {
    return Preconditions.checkNotNullFromProvides(SensorModule.INSTANCE.providePhoneSensors(context));
  }
}
