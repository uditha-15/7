package ai.vigilant.app.sensing;

import ai.vigilant.app.data.db.IncidentDao;
import ai.vigilant.app.data.repo.SettingsRepository;
import ai.vigilant.app.util.SmsUtil;
import android.content.Context;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class AlertManager_Factory implements Factory<AlertManager> {
  private final Provider<Context> contextProvider;

  private final Provider<IncidentDao> incidentDaoProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private final Provider<SmsUtil> smsUtilProvider;

  public AlertManager_Factory(Provider<Context> contextProvider,
      Provider<IncidentDao> incidentDaoProvider,
      Provider<SettingsRepository> settingsRepositoryProvider, Provider<SmsUtil> smsUtilProvider) {
    this.contextProvider = contextProvider;
    this.incidentDaoProvider = incidentDaoProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.smsUtilProvider = smsUtilProvider;
  }

  @Override
  public AlertManager get() {
    return newInstance(contextProvider.get(), incidentDaoProvider.get(), settingsRepositoryProvider.get(), smsUtilProvider.get());
  }

  public static AlertManager_Factory create(Provider<Context> contextProvider,
      Provider<IncidentDao> incidentDaoProvider,
      Provider<SettingsRepository> settingsRepositoryProvider, Provider<SmsUtil> smsUtilProvider) {
    return new AlertManager_Factory(contextProvider, incidentDaoProvider, settingsRepositoryProvider, smsUtilProvider);
  }

  public static AlertManager newInstance(Context context, IncidentDao incidentDao,
      SettingsRepository settingsRepository, SmsUtil smsUtil) {
    return new AlertManager(context, incidentDao, settingsRepository, smsUtil);
  }
}
