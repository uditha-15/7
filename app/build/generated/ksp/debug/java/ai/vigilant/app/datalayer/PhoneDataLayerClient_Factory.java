package ai.vigilant.app.datalayer;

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
public final class PhoneDataLayerClient_Factory implements Factory<PhoneDataLayerClient> {
  @Override
  public PhoneDataLayerClient get() {
    return newInstance();
  }

  public static PhoneDataLayerClient_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static PhoneDataLayerClient newInstance() {
    return new PhoneDataLayerClient();
  }

  private static final class InstanceHolder {
    private static final PhoneDataLayerClient_Factory INSTANCE = new PhoneDataLayerClient_Factory();
  }
}
