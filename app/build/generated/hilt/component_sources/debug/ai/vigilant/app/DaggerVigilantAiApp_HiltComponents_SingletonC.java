package ai.vigilant.app;

import ai.vigilant.app.ble.BleHeartRateClient;
import ai.vigilant.app.data.db.AppDatabase;
import ai.vigilant.app.data.db.IncidentDao;
import ai.vigilant.app.data.repo.SettingsRepository;
import ai.vigilant.app.datalayer.PhoneDataLayerClient;
import ai.vigilant.app.di.AudioModule_ProvideAudioCapturerFactory;
import ai.vigilant.app.di.BleModule_ProvideContextFactory;
import ai.vigilant.app.di.DatabaseModule_ProvideDatabaseFactory;
import ai.vigilant.app.di.DatabaseModule_ProvideIncidentDaoFactory;
import ai.vigilant.app.di.DatabaseModule_ProvideSettingsRepositoryFactory;
import ai.vigilant.app.di.SensorModule_ProvideHateSpeechDetectorFactory;
import ai.vigilant.app.di.SensorModule_ProvideMotionHeuristicsFactory;
import ai.vigilant.app.di.SensorModule_ProvidePhoneSensorsFactory;
import ai.vigilant.app.di.SensorModule_ProvideSpeechRecognizerFactory;
import ai.vigilant.app.di.TfliteModule_ProvideAssetManagerFactory;
import ai.vigilant.app.ml.HateSpeechDetector;
import ai.vigilant.app.ml.SpeechRecognizer;
import ai.vigilant.app.ml.YamnetClassifier;
import ai.vigilant.app.sensing.AlertManager;
import ai.vigilant.app.sensing.AudioCapturer;
import ai.vigilant.app.sensing.FusionEngine;
import ai.vigilant.app.sensing.MotionHeuristics;
import ai.vigilant.app.sensing.PhoneSensors;
import ai.vigilant.app.service.GuardianService;
import ai.vigilant.app.service.GuardianService_MembersInjector;
import ai.vigilant.app.util.SmsUtil;
import android.app.Activity;
import android.app.Service;
import android.content.Context;
import android.content.res.AssetManager;
import android.view.View;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import dagger.hilt.android.ActivityRetainedLifecycle;
import dagger.hilt.android.ViewModelLifecycle;
import dagger.hilt.android.internal.builders.ActivityComponentBuilder;
import dagger.hilt.android.internal.builders.ActivityRetainedComponentBuilder;
import dagger.hilt.android.internal.builders.FragmentComponentBuilder;
import dagger.hilt.android.internal.builders.ServiceComponentBuilder;
import dagger.hilt.android.internal.builders.ViewComponentBuilder;
import dagger.hilt.android.internal.builders.ViewModelComponentBuilder;
import dagger.hilt.android.internal.builders.ViewWithFragmentComponentBuilder;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories_InternalFactoryFactory_Factory;
import dagger.hilt.android.internal.managers.ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory;
import dagger.hilt.android.internal.managers.SavedStateHandleHolder;
import dagger.hilt.android.internal.modules.ApplicationContextModule;
import dagger.hilt.android.internal.modules.ApplicationContextModule_ProvideContextFactory;
import dagger.internal.DaggerGenerated;
import dagger.internal.DoubleCheck;
import dagger.internal.Preconditions;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class DaggerVigilantAiApp_HiltComponents_SingletonC {
  private DaggerVigilantAiApp_HiltComponents_SingletonC() {
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private ApplicationContextModule applicationContextModule;

    private Builder() {
    }

    public Builder applicationContextModule(ApplicationContextModule applicationContextModule) {
      this.applicationContextModule = Preconditions.checkNotNull(applicationContextModule);
      return this;
    }

    public VigilantAiApp_HiltComponents.SingletonC build() {
      Preconditions.checkBuilderRequirement(applicationContextModule, ApplicationContextModule.class);
      return new SingletonCImpl(applicationContextModule);
    }
  }

  private static final class ActivityRetainedCBuilder implements VigilantAiApp_HiltComponents.ActivityRetainedC.Builder {
    private final SingletonCImpl singletonCImpl;

    private SavedStateHandleHolder savedStateHandleHolder;

    private ActivityRetainedCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ActivityRetainedCBuilder savedStateHandleHolder(
        SavedStateHandleHolder savedStateHandleHolder) {
      this.savedStateHandleHolder = Preconditions.checkNotNull(savedStateHandleHolder);
      return this;
    }

    @Override
    public VigilantAiApp_HiltComponents.ActivityRetainedC build() {
      Preconditions.checkBuilderRequirement(savedStateHandleHolder, SavedStateHandleHolder.class);
      return new ActivityRetainedCImpl(singletonCImpl, savedStateHandleHolder);
    }
  }

  private static final class ActivityCBuilder implements VigilantAiApp_HiltComponents.ActivityC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private Activity activity;

    private ActivityCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ActivityCBuilder activity(Activity activity) {
      this.activity = Preconditions.checkNotNull(activity);
      return this;
    }

    @Override
    public VigilantAiApp_HiltComponents.ActivityC build() {
      Preconditions.checkBuilderRequirement(activity, Activity.class);
      return new ActivityCImpl(singletonCImpl, activityRetainedCImpl, activity);
    }
  }

  private static final class FragmentCBuilder implements VigilantAiApp_HiltComponents.FragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private Fragment fragment;

    private FragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public FragmentCBuilder fragment(Fragment fragment) {
      this.fragment = Preconditions.checkNotNull(fragment);
      return this;
    }

    @Override
    public VigilantAiApp_HiltComponents.FragmentC build() {
      Preconditions.checkBuilderRequirement(fragment, Fragment.class);
      return new FragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragment);
    }
  }

  private static final class ViewWithFragmentCBuilder implements VigilantAiApp_HiltComponents.ViewWithFragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private View view;

    private ViewWithFragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;
    }

    @Override
    public ViewWithFragmentCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public VigilantAiApp_HiltComponents.ViewWithFragmentC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewWithFragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl, view);
    }
  }

  private static final class ViewCBuilder implements VigilantAiApp_HiltComponents.ViewC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private View view;

    private ViewCBuilder(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public ViewCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public VigilantAiApp_HiltComponents.ViewC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, view);
    }
  }

  private static final class ViewModelCBuilder implements VigilantAiApp_HiltComponents.ViewModelC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private SavedStateHandle savedStateHandle;

    private ViewModelLifecycle viewModelLifecycle;

    private ViewModelCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ViewModelCBuilder savedStateHandle(SavedStateHandle handle) {
      this.savedStateHandle = Preconditions.checkNotNull(handle);
      return this;
    }

    @Override
    public ViewModelCBuilder viewModelLifecycle(ViewModelLifecycle viewModelLifecycle) {
      this.viewModelLifecycle = Preconditions.checkNotNull(viewModelLifecycle);
      return this;
    }

    @Override
    public VigilantAiApp_HiltComponents.ViewModelC build() {
      Preconditions.checkBuilderRequirement(savedStateHandle, SavedStateHandle.class);
      Preconditions.checkBuilderRequirement(viewModelLifecycle, ViewModelLifecycle.class);
      return new ViewModelCImpl(singletonCImpl, activityRetainedCImpl, savedStateHandle, viewModelLifecycle);
    }
  }

  private static final class ServiceCBuilder implements VigilantAiApp_HiltComponents.ServiceC.Builder {
    private final SingletonCImpl singletonCImpl;

    private Service service;

    private ServiceCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ServiceCBuilder service(Service service) {
      this.service = Preconditions.checkNotNull(service);
      return this;
    }

    @Override
    public VigilantAiApp_HiltComponents.ServiceC build() {
      Preconditions.checkBuilderRequirement(service, Service.class);
      return new ServiceCImpl(singletonCImpl, service);
    }
  }

  private static final class ViewWithFragmentCImpl extends VigilantAiApp_HiltComponents.ViewWithFragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private final ViewWithFragmentCImpl viewWithFragmentCImpl = this;

    private ViewWithFragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;


    }
  }

  private static final class FragmentCImpl extends VigilantAiApp_HiltComponents.FragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl = this;

    private FragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        Fragment fragmentParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return activityCImpl.getHiltInternalFactoryFactory();
    }

    @Override
    public ViewWithFragmentComponentBuilder viewWithFragmentComponentBuilder() {
      return new ViewWithFragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl);
    }
  }

  private static final class ViewCImpl extends VigilantAiApp_HiltComponents.ViewC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final ViewCImpl viewCImpl = this;

    private ViewCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }
  }

  private static final class ActivityCImpl extends VigilantAiApp_HiltComponents.ActivityC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl = this;

    private ActivityCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, Activity activityParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;


    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return DefaultViewModelFactories_InternalFactoryFactory_Factory.newInstance(Collections.<Class<?>, Boolean>emptyMap(), new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl));
    }

    @Override
    public Map<Class<?>, Boolean> getViewModelKeys() {
      return Collections.<Class<?>, Boolean>emptyMap();
    }

    @Override
    public ViewModelComponentBuilder getViewModelComponentBuilder() {
      return new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public FragmentComponentBuilder fragmentComponentBuilder() {
      return new FragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @Override
    public ViewComponentBuilder viewComponentBuilder() {
      return new ViewCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }
  }

  private static final class ViewModelCImpl extends VigilantAiApp_HiltComponents.ViewModelC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ViewModelCImpl viewModelCImpl = this;

    private ViewModelCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, SavedStateHandle savedStateHandleParam,
        ViewModelLifecycle viewModelLifecycleParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;


    }

    @Override
    public Map<Class<?>, Provider<ViewModel>> getHiltViewModelMap() {
      return Collections.<Class<?>, Provider<ViewModel>>emptyMap();
    }

    @Override
    public Map<Class<?>, Object> getHiltViewModelAssistedMap() {
      return Collections.<Class<?>, Object>emptyMap();
    }
  }

  private static final class ActivityRetainedCImpl extends VigilantAiApp_HiltComponents.ActivityRetainedC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl = this;

    private dagger.internal.Provider<ActivityRetainedLifecycle> provideActivityRetainedLifecycleProvider;

    private ActivityRetainedCImpl(SingletonCImpl singletonCImpl,
        SavedStateHandleHolder savedStateHandleHolderParam) {
      this.singletonCImpl = singletonCImpl;

      initialize(savedStateHandleHolderParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandleHolder savedStateHandleHolderParam) {
      this.provideActivityRetainedLifecycleProvider = DoubleCheck.provider(new SwitchingProvider<ActivityRetainedLifecycle>(singletonCImpl, activityRetainedCImpl, 0));
    }

    @Override
    public ActivityComponentBuilder activityComponentBuilder() {
      return new ActivityCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public ActivityRetainedLifecycle getActivityRetainedLifecycle() {
      return provideActivityRetainedLifecycleProvider.get();
    }

    private static final class SwitchingProvider<T> implements dagger.internal.Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // dagger.hilt.android.ActivityRetainedLifecycle 
          return (T) ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory.provideActivityRetainedLifecycle();

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ServiceCImpl extends VigilantAiApp_HiltComponents.ServiceC {
    private final SingletonCImpl singletonCImpl;

    private final ServiceCImpl serviceCImpl = this;

    private ServiceCImpl(SingletonCImpl singletonCImpl, Service serviceParam) {
      this.singletonCImpl = singletonCImpl;


    }

    @Override
    public void injectGuardianService(GuardianService guardianService) {
      injectGuardianService2(guardianService);
    }

    private GuardianService injectGuardianService2(GuardianService instance) {
      GuardianService_MembersInjector.injectAudio(instance, singletonCImpl.provideAudioCapturerProvider.get());
      GuardianService_MembersInjector.injectFusion(instance, singletonCImpl.fusionEngineProvider.get());
      GuardianService_MembersInjector.injectAlerts(instance, singletonCImpl.alertManagerProvider.get());
      GuardianService_MembersInjector.injectYamnetClassifier(instance, singletonCImpl.yamnetClassifierProvider.get());
      GuardianService_MembersInjector.injectMotionHeuristics(instance, singletonCImpl.provideMotionHeuristicsProvider.get());
      GuardianService_MembersInjector.injectPhoneSensors(instance, singletonCImpl.providePhoneSensorsProvider.get());
      GuardianService_MembersInjector.injectBleClient(instance, singletonCImpl.bleHeartRateClientProvider.get());
      GuardianService_MembersInjector.injectPhoneDataLayerClient(instance, singletonCImpl.phoneDataLayerClientProvider.get());
      GuardianService_MembersInjector.injectHateSpeechDetector(instance, singletonCImpl.provideHateSpeechDetectorProvider.get());
      GuardianService_MembersInjector.injectSpeechRecognizer(instance, singletonCImpl.provideSpeechRecognizerProvider.get());
      return instance;
    }
  }

  private static final class SingletonCImpl extends VigilantAiApp_HiltComponents.SingletonC {
    private final ApplicationContextModule applicationContextModule;

    private final SingletonCImpl singletonCImpl = this;

    private dagger.internal.Provider<AppDatabase> provideDatabaseProvider;

    private dagger.internal.Provider<SettingsRepository> provideSettingsRepositoryProvider;

    private dagger.internal.Provider<SmsUtil> smsUtilProvider;

    private dagger.internal.Provider<AlertManager> alertManagerProvider;

    private dagger.internal.Provider<FusionEngine> fusionEngineProvider;

    private dagger.internal.Provider<AudioCapturer> provideAudioCapturerProvider;

    private dagger.internal.Provider<AssetManager> provideAssetManagerProvider;

    private dagger.internal.Provider<YamnetClassifier> yamnetClassifierProvider;

    private dagger.internal.Provider<MotionHeuristics> provideMotionHeuristicsProvider;

    private dagger.internal.Provider<PhoneSensors> providePhoneSensorsProvider;

    private dagger.internal.Provider<Context> provideContextProvider;

    private dagger.internal.Provider<BleHeartRateClient> bleHeartRateClientProvider;

    private dagger.internal.Provider<PhoneDataLayerClient> phoneDataLayerClientProvider;

    private dagger.internal.Provider<HateSpeechDetector> provideHateSpeechDetectorProvider;

    private dagger.internal.Provider<SpeechRecognizer> provideSpeechRecognizerProvider;

    private SingletonCImpl(ApplicationContextModule applicationContextModuleParam) {
      this.applicationContextModule = applicationContextModuleParam;
      initialize(applicationContextModuleParam);

    }

    private IncidentDao incidentDao() {
      return DatabaseModule_ProvideIncidentDaoFactory.provideIncidentDao(provideDatabaseProvider.get());
    }

    @SuppressWarnings("unchecked")
    private void initialize(final ApplicationContextModule applicationContextModuleParam) {
      this.provideDatabaseProvider = DoubleCheck.provider(new SwitchingProvider<AppDatabase>(singletonCImpl, 1));
      this.provideSettingsRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<SettingsRepository>(singletonCImpl, 2));
      this.smsUtilProvider = DoubleCheck.provider(new SwitchingProvider<SmsUtil>(singletonCImpl, 3));
      this.alertManagerProvider = DoubleCheck.provider(new SwitchingProvider<AlertManager>(singletonCImpl, 0));
      this.fusionEngineProvider = DoubleCheck.provider(new SwitchingProvider<FusionEngine>(singletonCImpl, 4));
      this.provideAudioCapturerProvider = DoubleCheck.provider(new SwitchingProvider<AudioCapturer>(singletonCImpl, 5));
      this.provideAssetManagerProvider = DoubleCheck.provider(new SwitchingProvider<AssetManager>(singletonCImpl, 7));
      this.yamnetClassifierProvider = DoubleCheck.provider(new SwitchingProvider<YamnetClassifier>(singletonCImpl, 6));
      this.provideMotionHeuristicsProvider = DoubleCheck.provider(new SwitchingProvider<MotionHeuristics>(singletonCImpl, 8));
      this.providePhoneSensorsProvider = DoubleCheck.provider(new SwitchingProvider<PhoneSensors>(singletonCImpl, 9));
      this.provideContextProvider = DoubleCheck.provider(new SwitchingProvider<Context>(singletonCImpl, 11));
      this.bleHeartRateClientProvider = DoubleCheck.provider(new SwitchingProvider<BleHeartRateClient>(singletonCImpl, 10));
      this.phoneDataLayerClientProvider = DoubleCheck.provider(new SwitchingProvider<PhoneDataLayerClient>(singletonCImpl, 12));
      this.provideHateSpeechDetectorProvider = DoubleCheck.provider(new SwitchingProvider<HateSpeechDetector>(singletonCImpl, 13));
      this.provideSpeechRecognizerProvider = DoubleCheck.provider(new SwitchingProvider<SpeechRecognizer>(singletonCImpl, 14));
    }

    @Override
    public void injectVigilantAiApp(VigilantAiApp vigilantAiApp) {
      injectVigilantAiApp2(vigilantAiApp);
    }

    @Override
    public Set<Boolean> getDisableFragmentGetContextFix() {
      return Collections.<Boolean>emptySet();
    }

    @Override
    public ActivityRetainedComponentBuilder retainedComponentBuilder() {
      return new ActivityRetainedCBuilder(singletonCImpl);
    }

    @Override
    public ServiceComponentBuilder serviceComponentBuilder() {
      return new ServiceCBuilder(singletonCImpl);
    }

    private VigilantAiApp injectVigilantAiApp2(VigilantAiApp instance) {
      VigilantAiApp_MembersInjector.injectAlertManager(instance, alertManagerProvider.get());
      VigilantAiApp_MembersInjector.injectFusionEngine(instance, fusionEngineProvider.get());
      return instance;
    }

    private static final class SwitchingProvider<T> implements dagger.internal.Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // ai.vigilant.app.sensing.AlertManager 
          return (T) new AlertManager(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.incidentDao(), singletonCImpl.provideSettingsRepositoryProvider.get(), singletonCImpl.smsUtilProvider.get());

          case 1: // ai.vigilant.app.data.db.AppDatabase 
          return (T) DatabaseModule_ProvideDatabaseFactory.provideDatabase(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 2: // ai.vigilant.app.data.repo.SettingsRepository 
          return (T) DatabaseModule_ProvideSettingsRepositoryFactory.provideSettingsRepository(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 3: // ai.vigilant.app.util.SmsUtil 
          return (T) new SmsUtil(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 4: // ai.vigilant.app.sensing.FusionEngine 
          return (T) new FusionEngine();

          case 5: // ai.vigilant.app.sensing.AudioCapturer 
          return (T) AudioModule_ProvideAudioCapturerFactory.provideAudioCapturer(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 6: // ai.vigilant.app.ml.YamnetClassifier 
          return (T) new YamnetClassifier(singletonCImpl.provideAssetManagerProvider.get());

          case 7: // android.content.res.AssetManager 
          return (T) TfliteModule_ProvideAssetManagerFactory.provideAssetManager(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 8: // ai.vigilant.app.sensing.MotionHeuristics 
          return (T) SensorModule_ProvideMotionHeuristicsFactory.provideMotionHeuristics();

          case 9: // ai.vigilant.app.sensing.PhoneSensors 
          return (T) SensorModule_ProvidePhoneSensorsFactory.providePhoneSensors(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 10: // ai.vigilant.app.ble.BleHeartRateClient 
          return (T) new BleHeartRateClient(singletonCImpl.provideContextProvider.get());

          case 11: // android.content.Context 
          return (T) BleModule_ProvideContextFactory.provideContext(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 12: // ai.vigilant.app.datalayer.PhoneDataLayerClient 
          return (T) new PhoneDataLayerClient();

          case 13: // ai.vigilant.app.ml.HateSpeechDetector 
          return (T) SensorModule_ProvideHateSpeechDetectorFactory.provideHateSpeechDetector();

          case 14: // ai.vigilant.app.ml.SpeechRecognizer 
          return (T) SensorModule_ProvideSpeechRecognizerFactory.provideSpeechRecognizer(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          default: throw new AssertionError(id);
        }
      }
    }
  }
}
