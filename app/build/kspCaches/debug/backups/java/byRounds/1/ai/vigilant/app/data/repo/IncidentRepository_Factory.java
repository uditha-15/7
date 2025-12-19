package ai.vigilant.app.data.repo;

import ai.vigilant.app.data.db.IncidentDao;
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
public final class IncidentRepository_Factory implements Factory<IncidentRepository> {
  private final Provider<IncidentDao> incidentDaoProvider;

  public IncidentRepository_Factory(Provider<IncidentDao> incidentDaoProvider) {
    this.incidentDaoProvider = incidentDaoProvider;
  }

  @Override
  public IncidentRepository get() {
    return newInstance(incidentDaoProvider.get());
  }

  public static IncidentRepository_Factory create(Provider<IncidentDao> incidentDaoProvider) {
    return new IncidentRepository_Factory(incidentDaoProvider);
  }

  public static IncidentRepository newInstance(IncidentDao incidentDao) {
    return new IncidentRepository(incidentDao);
  }
}
