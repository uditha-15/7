package ai.vigilant.app.util;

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
public final class SmsUtil_Factory implements Factory<SmsUtil> {
  private final Provider<Context> contextProvider;

  public SmsUtil_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public SmsUtil get() {
    return newInstance(contextProvider.get());
  }

  public static SmsUtil_Factory create(Provider<Context> contextProvider) {
    return new SmsUtil_Factory(contextProvider);
  }

  public static SmsUtil newInstance(Context context) {
    return new SmsUtil(context);
  }
}
