package ai.vigilant.app.di;

import ai.vigilant.app.sensing.MotionHeuristics;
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
public final class SensorModule_ProvideMotionHeuristicsFactory implements Factory<MotionHeuristics> {
  @Override
  public MotionHeuristics get() {
    return provideMotionHeuristics();
  }

  public static SensorModule_ProvideMotionHeuristicsFactory create() {
    return InstanceHolder.INSTANCE;
  }

  public static MotionHeuristics provideMotionHeuristics() {
    return Preconditions.checkNotNullFromProvides(SensorModule.INSTANCE.provideMotionHeuristics());
  }

  private static final class InstanceHolder {
    private static final SensorModule_ProvideMotionHeuristicsFactory INSTANCE = new SensorModule_ProvideMotionHeuristicsFactory();
  }
}
