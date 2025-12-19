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
public final class PhoneSensors_Factory implements Factory<PhoneSensors> {
  private final Provider<Context> contextProvider;

  public PhoneSensors_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public PhoneSensors get() {
    return newInstance(contextProvider.get());
  }

  public static PhoneSensors_Factory create(Provider<Context> contextProvider) {
    return new PhoneSensors_Factory(contextProvider);
  }

  public static PhoneSensors newInstance(Context context) {
    return new PhoneSensors(context);
  }
}
