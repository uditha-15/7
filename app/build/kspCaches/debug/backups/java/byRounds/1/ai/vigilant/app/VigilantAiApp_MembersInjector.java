package ai.vigilant.app;

import ai.vigilant.app.sensing.AlertManager;
import ai.vigilant.app.sensing.FusionEngine;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class VigilantAiApp_MembersInjector implements MembersInjector<VigilantAiApp> {
  private final Provider<AlertManager> alertManagerProvider;

  private final Provider<FusionEngine> fusionEngineProvider;

  public VigilantAiApp_MembersInjector(Provider<AlertManager> alertManagerProvider,
      Provider<FusionEngine> fusionEngineProvider) {
    this.alertManagerProvider = alertManagerProvider;
    this.fusionEngineProvider = fusionEngineProvider;
  }

  public static MembersInjector<VigilantAiApp> create(Provider<AlertManager> alertManagerProvider,
      Provider<FusionEngine> fusionEngineProvider) {
    return new VigilantAiApp_MembersInjector(alertManagerProvider, fusionEngineProvider);
  }

  @Override
  public void injectMembers(VigilantAiApp instance) {
    injectAlertManager(instance, alertManagerProvider.get());
    injectFusionEngine(instance, fusionEngineProvider.get());
  }

  @InjectedFieldSignature("ai.vigilant.app.VigilantAiApp.alertManager")
  public static void injectAlertManager(VigilantAiApp instance, AlertManager alertManager) {
    instance.alertManager = alertManager;
  }

  @InjectedFieldSignature("ai.vigilant.app.VigilantAiApp.fusionEngine")
  public static void injectFusionEngine(VigilantAiApp instance, FusionEngine fusionEngine) {
    instance.fusionEngine = fusionEngine;
  }
}
