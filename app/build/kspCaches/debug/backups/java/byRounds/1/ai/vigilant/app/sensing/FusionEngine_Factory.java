package ai.vigilant.app.sensing;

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
public final class FusionEngine_Factory implements Factory<FusionEngine> {
  @Override
  public FusionEngine get() {
    return newInstance();
  }

  public static FusionEngine_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static FusionEngine newInstance() {
    return new FusionEngine();
  }

  private static final class InstanceHolder {
    private static final FusionEngine_Factory INSTANCE = new FusionEngine_Factory();
  }
}
