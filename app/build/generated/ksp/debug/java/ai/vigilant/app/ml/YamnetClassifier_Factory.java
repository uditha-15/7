package ai.vigilant.app.ml;

import android.content.res.AssetManager;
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
public final class YamnetClassifier_Factory implements Factory<YamnetClassifier> {
  private final Provider<AssetManager> assetManagerProvider;

  public YamnetClassifier_Factory(Provider<AssetManager> assetManagerProvider) {
    this.assetManagerProvider = assetManagerProvider;
  }

  @Override
  public YamnetClassifier get() {
    return newInstance(assetManagerProvider.get());
  }

  public static YamnetClassifier_Factory create(Provider<AssetManager> assetManagerProvider) {
    return new YamnetClassifier_Factory(assetManagerProvider);
  }

  public static YamnetClassifier newInstance(AssetManager assetManager) {
    return new YamnetClassifier(assetManager);
  }
}
