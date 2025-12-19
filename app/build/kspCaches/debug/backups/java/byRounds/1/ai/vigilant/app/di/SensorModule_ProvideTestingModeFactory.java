package ai.vigilant.app.di;

import ai.vigilant.app.util.TestingMode;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class SensorModule_ProvideTestingModeFactory implements Factory<TestingMode> {
  private final Provider<TestingMode> testingModeProvider;

  public SensorModule_ProvideTestingModeFactory(Provider<TestingMode> testingModeProvider) {
    this.testingModeProvider = testingModeProvider;
  }

  @Override
  public TestingMode get() {
    return provideTestingMode(testingModeProvider.get());
  }

  public static SensorModule_ProvideTestingModeFactory create(
      Provider<TestingMode> testingModeProvider) {
    return new SensorModule_ProvideTestingModeFactory(testingModeProvider);
  }

  public static TestingMode provideTestingMode(TestingMode testingMode) {
    return Preconditions.checkNotNullFromProvides(SensorModule.INSTANCE.provideTestingMode(testingMode));
  }
}
