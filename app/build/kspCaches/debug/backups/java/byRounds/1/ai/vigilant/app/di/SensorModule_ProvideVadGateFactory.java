package ai.vigilant.app.di;

import ai.vigilant.app.ml.VadGate;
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
public final class SensorModule_ProvideVadGateFactory implements Factory<VadGate> {
  @Override
  public VadGate get() {
    return provideVadGate();
  }

  public static SensorModule_ProvideVadGateFactory create() {
    return InstanceHolder.INSTANCE;
  }

  public static VadGate provideVadGate() {
    return Preconditions.checkNotNullFromProvides(SensorModule.INSTANCE.provideVadGate());
  }

  private static final class InstanceHolder {
    private static final SensorModule_ProvideVadGateFactory INSTANCE = new SensorModule_ProvideVadGateFactory();
  }
}
