package ai.vigilant.app.di;

import androidx.work.Configuration;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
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
public final class WorkModule_ProvideWorkConfigFactory implements Factory<Configuration> {
  @Override
  public Configuration get() {
    return provideWorkConfig();
  }

  public static WorkModule_ProvideWorkConfigFactory create() {
    return InstanceHolder.INSTANCE;
  }

  public static Configuration provideWorkConfig() {
    return Preconditions.checkNotNullFromProvides(WorkModule.INSTANCE.provideWorkConfig());
  }

  private static final class InstanceHolder {
    private static final WorkModule_ProvideWorkConfigFactory INSTANCE = new WorkModule_ProvideWorkConfigFactory();
  }
}
