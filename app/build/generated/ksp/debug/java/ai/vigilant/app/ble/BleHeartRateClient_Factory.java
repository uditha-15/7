package ai.vigilant.app.ble;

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
public final class BleHeartRateClient_Factory implements Factory<BleHeartRateClient> {
  private final Provider<Context> contextProvider;

  public BleHeartRateClient_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public BleHeartRateClient get() {
    return newInstance(contextProvider.get());
  }

  public static BleHeartRateClient_Factory create(Provider<Context> contextProvider) {
    return new BleHeartRateClient_Factory(contextProvider);
  }

  public static BleHeartRateClient newInstance(Context context) {
    return new BleHeartRateClient(context);
  }
}
