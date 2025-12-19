package ai.vigilant.app.di;

import ai.vigilant.app.data.db.AppDatabase;
import ai.vigilant.app.data.db.IncidentDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class DatabaseModule_ProvideIncidentDaoFactory implements Factory<IncidentDao> {
  private final Provider<AppDatabase> dbProvider;

  public DatabaseModule_ProvideIncidentDaoFactory(Provider<AppDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public IncidentDao get() {
    return provideIncidentDao(dbProvider.get());
  }

  public static DatabaseModule_ProvideIncidentDaoFactory create(Provider<AppDatabase> dbProvider) {
    return new DatabaseModule_ProvideIncidentDaoFactory(dbProvider);
  }

  public static IncidentDao provideIncidentDao(AppDatabase db) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideIncidentDao(db));
  }
}
