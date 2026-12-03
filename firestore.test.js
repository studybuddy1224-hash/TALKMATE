const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_parent_1";
const BOB_UID = "bob_parent_2";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated user: denied all reads and writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("childProfiles").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Hacker",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner create, read, list, and partial update succeed across TalkMate collections", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 10000);
  const nowish = new Date(Date.now() - 1000);

  // ParentAccount
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Parent",
      email: "alice@example.com",
      activeChildId: "child_1",
      createdAt: past,
      updatedAt: past,
    })
  );

  // ChildProfile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("childProfiles").doc("child_1").set({
      userId: ALICE_UID,
      name: "Aarav",
      nickname: "Avi",
      age: "7",
      communicationStyle: "Uses picture cards",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("childProfiles").get()
  );

  // Settings
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("settings").doc("preferences").set({
      userId: ALICE_UID,
      languageCode: "en",
      themeMode: "DARK",
      highContrastMode: false,
      sosEnabledInChildMode: true,
      sosCountdownSeconds: 5,
      autoSmsOnSymbolTapEnabled: true,
      autoSmsCooldownSeconds: 30,
      buzzerEnabled: true,
      buzzerAllSymbolsEnabled: true,
      buzzerVolume: 80,
      buzzerDurationMs: 1200,
      buzzerDefaultPattern: "PULSE",
      buzzerQuietHoursEnabled: false,
      autoHardwareAlertsEnabled: true,
      ledYellowEnabled: true,
      ledGreenEnabled: true,
      ledBlueEnabled: true,
      ledRedEnabled: true,
      hardwareQuietModeEnabled: false,
      sosPriorityModeEnabled: true,
      hardwareTestModeEnabled: false,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("settings").doc("preferences").update({
      themeMode: "LIGHT",
      languageCode: "hi",
      autoSmsCooldownSeconds: 45,
      buzzerVolume: 90,
      buzzerDefaultPattern: "URGENT_BEACON",
      hardwareQuietModeEnabled: true,
      ledBlueEnabled: false,
      updatedAt: nowish,
    })
  );

  // CustomSymbol
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("customSymbols").doc("sym_1").set({
      userId: ALICE_UID,
      categoryKey: "FOOD_DRINKS",
      labelEn: "Mango Juice",
      spokenEn: "Mom, I want mango juice.",
      iconKey: "WATER",
      favorite: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  // EmergencyContact
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("emergencyContacts").doc("ec_1").set({
      userId: ALICE_UID,
      name: "Dad",
      countryCode: "+91",
      phoneNumber: "9876543210",
      relationship: "Father",
      primaryContact: true,
      verified: true,
      receiveAutoSms: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  // SmsLog (including auto-triggered symbol metadata)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("smsLogs").doc("sms_1").set({
      userId: ALICE_UID,
      contactName: "Dad",
      phoneNumber: "+919876543210",
      message: "Aarav is hungry and needs food. Please help.",
      deliveryStatus: "SENT",
      providerResponse: "Queued by Twilio",
      providerMessageId: "SM1234567890",
      symbolId: "need_hungry",
      symbolLabel: "I am hungry",
      autoTriggered: true,
      emergency: false,
      createdAt: past,
    })
  );

  // SymbolSmsRule & CategorySmsRule
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("symbolSmsRules").doc("need_hungry").set({
      userId: ALICE_UID,
      symbolId: "need_hungry",
      symbolLabel: "I am hungry",
      categoryKey: "FOOD_DRINKS",
      enabled: true,
      customMessage: "{childName} would like a snack now.",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("categorySmsRules").doc("FOOD_DRINKS").set({
      userId: ALICE_UID,
      categoryKey: "FOOD_DRINKS",
      enabled: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  // SoundAlert
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("soundAlerts").doc("snd_1").set({
      userId: ALICE_UID,
      alertType: "Loud sound detected",
      decibelLevel: 78,
      thresholdDb: 70,
      summary: "Peak sound 78 dB exceeded 70 dB threshold",
      createdAt: past,
    })
  );

  // Survey
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("surveys").doc("srv_1").set({
      userId: ALICE_UID,
      surveyType: "Voice quality survey",
      rating: 5,
      multipleChoiceAnswer: "Very clear",
      writtenFeedback: "Works reliably offline",
      createdAt: past,
    })
  );

  // Feedback
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("feedback").doc("fb_1").set({
      userId: ALICE_UID,
      category: "Feature suggestion",
      description: "Would love regional voice hints",
      status: "SUBMITTED",
      createdAt: past,
    })
  );

  // SymbolBuzzerRule, CategoryBuzzerRule, BuzzerAlertLog
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("symbolBuzzerRules").doc("need_hungry").set({
      userId: ALICE_UID,
      symbolId: "need_hungry",
      symbolLabel: "I am hungry",
      categoryKey: "FOOD_DRINKS",
      enabled: true,
      patternOverride: "DOUBLE_CHIME",
      ledOverride: "YELLOW",
      buzzerMode: "AUTO",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("symbolBuzzerRules").doc("bad_mode").set({
      userId: ALICE_UID,
      symbolId: "bad_mode",
      symbolLabel: "Bad",
      categoryKey: "FOOD_DRINKS",
      enabled: true,
      buzzerMode: "INVALID_MODE",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("categoryBuzzerRules").doc("FOOD_DRINKS").set({
      userId: ALICE_UID,
      categoryKey: "FOOD_DRINKS",
      enabled: true,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("buzzerLogs").doc("buzz_1").set({
      userId: ALICE_UID,
      symbolId: "need_hungry",
      symbolLabel: "I am hungry",
      categoryKey: "FOOD_DRINKS",
      deviceName: "TalkMate Buzzer",
      pattern: "DOUBLE_CHIME",
      status: "TRIGGERED",
      detail: "Sent via Nordic UART",
      createdAt: past,
    })
  );

  // Extended Settings fields (animationIntensity, esp32BuzzerPin, music prefs, OS style & recent symbols)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("settings").doc("preferences").update({
      preferredTargetDeviceAddress: "CC_DD_EE_11_22_33",
      preferredTargetDeviceName: "TalkMate-ESP32",
      esp32BuzzerPin: 25,
      animationIntensity: "SUBTLE",
      childMusicEnabled: true,
      musicBackgroundPlayback: true,
      musicVolume: 0.8,
      musicRepeatMode: "ONE",
      musicShuffleEnabled: true,
      musicSleepTimerMinutes: 20,
      osDesignStyle: "IOS",
      symbolSizePreset: "LARGE",
      symbolSpacingPreset: "RELAXED",
      recentSymbolIdsCsv: "need_water,need_hungry,feeling_happy",
      updatedAt: nowish,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("settings").doc("preferences").update({
      osDesignStyle: "WINDOWS_PHONE",
      updatedAt: nowish,
    })
  );

  // Full 74-field UserSettings document create + update (matching TalkMateFirestoreRepository.upsertSettings)
  const fullPrefs = {
    userId: ALICE_UID,
    languageCode: "en",
    themeMode: "DARK",
    highContrastMode: false,
    showEnglishSubtitle: true,
    speechRate: 1.0,
    speechPitch: 1.0,
    autoSpeakOnTap: true,
    largeTextMode: false,
    calmReducedMotion: false,
    showQuickResponseBar: true,
    lockLanguageInChildMode: false,
    activeContextKey: "HOME",
    pinEnabled: false,
    parentPin: "1234",
    schoolTeacherNotes: "Loves visual cue cards",
    sosEnabledInChildMode: true,
    sosDefaultMessage: "Need caregiver help",
    sosShareLocation: false,
    sosCountdownSeconds: 5,
    elevenLabsEnabled: false,
    elevenLabsBackendUrl: "",
    elevenLabsVoiceId: "",
    elevenLabsVoiceName: "",
    elevenLabsLanguageCode: "en",
    elevenLabsSpeed: 1.0,
    elevenLabsStability: 0.5,
    elevenLabsSimilarity: 0.75,
    smsBackendUrl: "",
    smsIncludeLocation: false,
    autoSmsOnSymbolTapEnabled: false,
    autoSmsCooldownSeconds: 30,
    soundMonitorThresholdDb: 65,
    soundMonitorSensitivity: 1.0,
    soundMonitorAlertsEnabled: false,
    buzzerEnabled: false,
    buzzerAllSymbolsEnabled: true,
    buzzerDeviceName: "TalkMate-ESP32",
    buzzerDeviceAddress: "CC:DD:EE:11:22:33",
    buzzerLastConnectedAt: 1000,
    buzzerVolume: 80,
    buzzerDurationMs: 1000,
    buzzerDefaultPattern: "PULSE",
    buzzerQuietHoursEnabled: false,
    buzzerQuietStartMinutes: 1320,
    buzzerQuietEndMinutes: 420,
    autoHardwareAlertsEnabled: true,
    ledYellowEnabled: true,
    ledGreenEnabled: true,
    ledBlueEnabled: true,
    ledRedEnabled: true,
    hardwareQuietModeEnabled: false,
    sosPriorityModeEnabled: true,
    hardwareTestModeEnabled: false,
    preferredTargetDeviceAddress: "CC:DD:EE:11:22:33",
    preferredTargetDeviceName: "TalkMate-ESP32",
    esp32BuzzerPin: 25,
    animationIntensity: "CINEMATIC",
    childMusicEnabled: true,
    musicBackgroundPlayback: true,
    musicVolume: 0.8,
    musicRepeatMode: "OFF",
    musicShuffleEnabled: false,
    musicDefaultCategory: "SENSORY_CALMING",
    musicSleepTimerMinutes: 0,
    hapticEnabled: true,
    hapticStrength: "MEDIUM",
    hapticLevel: 0.55,
    osDesignStyle: "FUSION",
    symbolSizePreset: "STANDARD",
    symbolSpacingPreset: "STANDARD",
    recentSymbolIdsCsv: "need_water,need_hungry",
    childGamesEnabled: true,
    spotifyEnabled: true,
    favoriteGameIdsCsv: "poki_2048,poki_cut_the_rope",
    createdAt: past,
    updatedAt: nowish,
  };
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("settings").doc("full_prefs").set(fullPrefs)
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("settings").doc("full_prefs").update({
      ...fullPrefs,
      osDesignStyle: "ANDROID",
      updatedAt: nowish,
    })
  );

  // SavedExternalDevice, MusicTrack, MusicPlaylist
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedExternalDevices").doc("CC_DD_EE_11_22_33").set({
      userId: ALICE_UID,
      address: "CC:DD:EE:11:22:33",
      name: "TalkMate-ESP32",
      categoryKey: "ESP32_IOT",
      protocolHint: "TALKMATE_ESP32",
      lastConnectedAt: 900000,
      isPreferredTarget: true,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("musicTracks").doc("calm_rain").set({
      userId: ALICE_UID,
      trackId: "calm_rain",
      title: "Soft Rain & Warm Hum",
      artist: "TalkMate Soundscapes",
      categoryKey: "SENSORY_CALMING",
      sourceType: "BUNDLED_CALM",
      durationMs: 28000,
      isFavorite: true,
      playCount: 3,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("musicPlaylists").doc("pl_1").set({
      userId: ALICE_UID,
      playlistId: 1,
      name: "Bedtime Wind-Down",
      description: "Evening gentle drones",
      categoryKey: "RELAXATION",
      trackIdsCsv: "calm_rain,calm_drone",
      createdAt: past,
      updatedAt: past,
    })
  );

  // SpotifyLink create, update, and non-Spotify URL rejection
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("spotifyLinks").doc("sp_peaceful_piano").set({
      userId: ALICE_UID,
      linkId: "sp_peaceful_piano",
      title: "Peaceful Piano",
      subtitle: "Calm piano",
      categoryKey: "CALM",
      spotifyUrl: "https://open.spotify.com/playlist/37i9dQZF1DX4sWSpwq3LiO",
      embedUrl: "https://open.spotify.com/embed/playlist/37i9dQZF1DX4sWSpwq3LiO?utm_source=generator&theme=0",
      contentType: "playlist",
      isFavorite: true,
      isParentApproved: true,
      playCount: 1,
      lastPlayedAt: 1700000000,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("spotifyLinks").doc("bad_link").set({
      userId: ALICE_UID,
      linkId: "bad_link",
      title: "Bad External",
      spotifyUrl: "https://evil.example.com/music",
      embedUrl: "https://evil.example.com/embed",
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Cross-user isolation and security invariants reject unauthorized or invalid writes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("childProfiles").doc("child_1").set({
      userId: ALICE_UID,
      name: "Aarav",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Bob cannot read or write Alice's data
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("childProfiles").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("childProfiles").doc("child_1").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("childProfiles").doc("child_1").update({
      name: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Shadow/ghost field injection rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("childProfiles").doc("child_bad").set({
      userId: ALICE_UID,
      name: "Test",
      isAdmin: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Immutable createdAt mutation rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("childProfiles").doc("child_1").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("surveys").doc("srv_future").set({
      userId: ALICE_UID,
      surveyType: "Parent satisfaction",
      rating: 5,
      createdAt: new Date(Date.now() + 60000),
    })
  );
});
