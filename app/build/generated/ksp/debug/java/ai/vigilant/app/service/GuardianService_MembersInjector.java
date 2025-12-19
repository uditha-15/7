package ai.vigilant.app.service;

import ai.vigilant.app.ble.BleHeartRateClient;
import ai.vigilant.app.datalayer.PhoneDataLayerClient;
import ai.vigilant.app.ml.HateSpeechDetector;
import ai.vigilant.app.ml.SpeechRecognizer;
import ai.vigilant.app.ml.YamnetClassifier;
import ai.vigilant.app.sensing.AlertManager;
import ai.vigilant.app.sensing.AudioCapturer;
import ai.vigilant.app.sensing.FusionEngine;
import ai.vigilant.app.sensing.MotionHeuristics;
import ai.vigilant.app.sensing.PhoneSensors;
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
public final class GuardianService_MembersInjector implements MembersInjector<GuardianService> {
  private final Provider<AudioCapturer> audioProvider;

  private final Provider<FusionEngine> fusionProvider;

  private final Provider<AlertManager> alertsProvider;

  private final Provider<YamnetClassifier> yamnetClassifierProvider;

  private final Provider<MotionHeuristics> motionHeuristicsProvider;

  private final Provider<PhoneSensors> phoneSensorsProvider;

  private final Provider<BleHeartRateClient> bleClientProvider;

  private final Provider<PhoneDataLayerClient> phoneDataLayerClientProvider;

  private final Provider<HateSpeechDetector> hateSpeechDetectorProvider;

  private final Provider<SpeechRecognizer> speechRecognizerProvider;

  public GuardianService_MembersInjector(Provider<AudioCapturer> audioProvider,
      Provider<FusionEngine> fusionProvider, Provider<AlertManager> alertsProvider,
      Provider<YamnetClassifier> yamnetClassifierProvider,
      Provider<MotionHeuristics> motionHeuristicsProvider,
      Provider<PhoneSensors> phoneSensorsProvider, Provider<BleHeartRateClient> bleClientProvider,
      Provider<PhoneDataLayerClient> phoneDataLayerClientProvider,
      Provider<HateSpeechDetector> hateSpeechDetectorProvider,
      Provider<SpeechRecognizer> speechRecognizerProvider) {
    this.audioProvider = audioProvider;
    this.fusionProvider = fusionProvider;
    this.alertsProvider = alertsProvider;
    this.yamnetClassifierProvider = yamnetClassifierProvider;
    this.motionHeuristicsProvider = motionHeuristicsProvider;
    this.phoneSensorsProvider = phoneSensorsProvider;
    this.bleClientProvider = bleClientProvider;
    this.phoneDataLayerClientProvider = phoneDataLayerClientProvider;
    this.hateSpeechDetectorProvider = hateSpeechDetectorProvider;
    this.speechRecognizerProvider = speechRecognizerProvider;
  }

  public static MembersInjector<GuardianService> create(Provider<AudioCapturer> audioProvider,
      Provider<FusionEngine> fusionProvider, Provider<AlertManager> alertsProvider,
      Provider<YamnetClassifier> yamnetClassifierProvider,
      Provider<MotionHeuristics> motionHeuristicsProvider,
      Provider<PhoneSensors> phoneSensorsProvider, Provider<BleHeartRateClient> bleClientProvider,
      Provider<PhoneDataLayerClient> phoneDataLayerClientProvider,
      Provider<HateSpeechDetector> hateSpeechDetectorProvider,
      Provider<SpeechRecognizer> speechRecognizerProvider) {
    return new GuardianService_MembersInjector(audioProvider, fusionProvider, alertsProvider, yamnetClassifierProvider, motionHeuristicsProvider, phoneSensorsProvider, bleClientProvider, phoneDataLayerClientProvider, hateSpeechDetectorProvider, speechRecognizerProvider);
  }

  @Override
  public void injectMembers(GuardianService instance) {
    injectAudio(instance, audioProvider.get());
    injectFusion(instance, fusionProvider.get());
    injectAlerts(instance, alertsProvider.get());
    injectYamnetClassifier(instance, yamnetClassifierProvider.get());
    injectMotionHeuristics(instance, motionHeuristicsProvider.get());
    injectPhoneSensors(instance, phoneSensorsProvider.get());
    injectBleClient(instance, bleClientProvider.get());
    injectPhoneDataLayerClient(instance, phoneDataLayerClientProvider.get());
    injectHateSpeechDetector(instance, hateSpeechDetectorProvider.get());
    injectSpeechRecognizer(instance, speechRecognizerProvider.get());
  }

  @InjectedFieldSignature("ai.vigilant.app.service.GuardianService.audio")
  public static void injectAudio(GuardianService instance, AudioCapturer audio) {
    instance.audio = audio;
  }

  @InjectedFieldSignature("ai.vigilant.app.service.GuardianService.fusion")
  public static void injectFusion(GuardianService instance, FusionEngine fusion) {
    instance.fusion = fusion;
  }

  @InjectedFieldSignature("ai.vigilant.app.service.GuardianService.alerts")
  public static void injectAlerts(GuardianService instance, AlertManager alerts) {
    instance.alerts = alerts;
  }

  @InjectedFieldSignature("ai.vigilant.app.service.GuardianService.yamnetClassifier")
  public static void injectYamnetClassifier(GuardianService instance,
      YamnetClassifier yamnetClassifier) {
    instance.yamnetClassifier = yamnetClassifier;
  }

  @InjectedFieldSignature("ai.vigilant.app.service.GuardianService.motionHeuristics")
  public static void injectMotionHeuristics(GuardianService instance,
      MotionHeuristics motionHeuristics) {
    instance.motionHeuristics = motionHeuristics;
  }

  @InjectedFieldSignature("ai.vigilant.app.service.GuardianService.phoneSensors")
  public static void injectPhoneSensors(GuardianService instance, PhoneSensors phoneSensors) {
    instance.phoneSensors = phoneSensors;
  }

  @InjectedFieldSignature("ai.vigilant.app.service.GuardianService.bleClient")
  public static void injectBleClient(GuardianService instance, BleHeartRateClient bleClient) {
    instance.bleClient = bleClient;
  }

  @InjectedFieldSignature("ai.vigilant.app.service.GuardianService.phoneDataLayerClient")
  public static void injectPhoneDataLayerClient(GuardianService instance,
      PhoneDataLayerClient phoneDataLayerClient) {
    instance.phoneDataLayerClient = phoneDataLayerClient;
  }

  @InjectedFieldSignature("ai.vigilant.app.service.GuardianService.hateSpeechDetector")
  public static void injectHateSpeechDetector(GuardianService instance,
      HateSpeechDetector hateSpeechDetector) {
    instance.hateSpeechDetector = hateSpeechDetector;
  }

  @InjectedFieldSignature("ai.vigilant.app.service.GuardianService.speechRecognizer")
  public static void injectSpeechRecognizer(GuardianService instance,
      SpeechRecognizer speechRecognizer) {
    instance.speechRecognizer = speechRecognizer;
  }
}
