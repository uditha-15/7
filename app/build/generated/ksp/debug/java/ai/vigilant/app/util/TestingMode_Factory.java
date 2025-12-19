package ai.vigilant.app.util;

import ai.vigilant.app.sensing.FusionEngine;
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
public final class TestingMode_Factory implements Factory<TestingMode> {
  private final Provider<FusionEngine> fusionEngineProvider;

  public TestingMode_Factory(Provider<FusionEngine> fusionEngineProvider) {
    this.fusionEngineProvider = fusionEngineProvider;
  }

  @Override
  public TestingMode get() {
    return newInstance(fusionEngineProvider.get());
  }

  public static TestingMode_Factory create(Provider<FusionEngine> fusionEngineProvider) {
    return new TestingMode_Factory(fusionEngineProvider);
  }

  public static TestingMode newInstance(FusionEngine fusionEngine) {
    return new TestingMode(fusionEngine);
  }
}
