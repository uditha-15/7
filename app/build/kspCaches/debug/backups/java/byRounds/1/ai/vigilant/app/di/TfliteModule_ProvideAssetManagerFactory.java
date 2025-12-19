package ai.vigilant.app.di;

import android.content.Context;
import android.content.res.AssetManager;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class TfliteModule_ProvideAssetManagerFactory implements Factory<AssetManager> {
  private final Provider<Context> contextProvider;

  public TfliteModule_ProvideAssetManagerFactory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public AssetManager get() {
    return provideAssetManager(contextProvider.get());
  }

  public static TfliteModule_ProvideAssetManagerFactory create(Provider<Context> contextProvider) {
    return new TfliteModule_ProvideAssetManagerFactory(contextProvider);
  }

  public static AssetManager provideAssetManager(Context context) {
    return Preconditions.checkNotNullFromProvides(TfliteModule.INSTANCE.provideAssetManager(context));
  }
}
