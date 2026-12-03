package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.DeepAmber
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MintTeal
import com.example.ui.theme.RadiantPink
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftCoral
import com.example.ui.theme.SoftPeriwinkle
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.VividMagenta
import com.example.ui.theme.WarmPeach
import com.example.ui.theme.WarmRose
import java.util.Locale

enum class AppLanguage(
    val code: String,
    val displayName: String,
    val nativeName: String,
    val shortBadge: String,
    val ttsLocale: Locale,
    val elevenLabsCompatibilityNote: String
) {
    ENGLISH(
        "en", "English", "English", "EN", Locale("en", "IN"),
        "Fully supported on Android TTS & ElevenLabs"
    ),
    HINDI(
        "hi", "Hindi", "हिन्दी", "हि", Locale("hi", "IN"),
        "Supported on Android TTS & ElevenLabs Multilingual v2"
    ),
    TELUGU(
        "te", "Telugu", "తెలుగు", "తె", Locale("te", "IN"),
        "Recommended: Android/Google TTS Telugu voice pack (ElevenLabs support limited)"
    ),
    KANNADA(
        "kn", "Kannada", "ಕನ್ನಡ", "ಕ", Locale("kn", "IN"),
        "Recommended: Android/Google TTS Kannada voice pack (ElevenLabs support limited)"
    ),
    TAMIL(
        "ta", "Tamil", "தமிழ்", "த", Locale("ta", "IN"),
        "Supported on Android TTS & ElevenLabs Multilingual v2"
    ),
    MALAYALAM(
        "ml", "Malayalam", "മലയാളം", "മ", Locale("ml", "IN"),
        "Recommended: Android/Google TTS Malayalam voice pack (ElevenLabs support limited)"
    ),
    SPANISH(
        "es", "Spanish", "Español", "ES", Locale("es", "ES"),
        "Fully supported on Android TTS & ElevenLabs Multilingual v2"
    ),
    FRENCH(
        "fr", "French", "Français", "FR", Locale("fr", "FR"),
        "Fully supported on Android TTS & ElevenLabs Multilingual v2"
    );

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
    }
}

enum class CommunicationContext(
    val key: String,
    val label: MultilingualText,
    val iconKey: CardIconKey,
    val startColor: Color,
    val endColor: Color
) {
    HOME(
        key = "HOME",
        label = MultilingualText("Home", "ఇల్లు", "घर", "ಮನೆ", "வீடு", "വീട്", "Casa", "Maison"),
        iconKey = CardIconKey.HOME,
        startColor = ElectricCyan,
        endColor = ElectricBlue
    ),
    SCHOOL(
        key = "SCHOOL",
        label = MultilingualText("School", "పాఠశాల", "स्कूल", "ಶಾಲೆ", "பள்ளி", "സ്കൂൾ", "Escuela", "École"),
        iconKey = CardIconKey.SCHOOL,
        startColor = SoftViolet,
        endColor = RoyalViolet
    ),
    HOSPITAL(
        key = "HOSPITAL",
        label = MultilingualText("Hospital", "ఆసుపత్రి", "अस्पताल", "ಆಸ್ಪತ್ರೆ", "மருத்துவமனை", "ആശുപത്രി", "Hospital", "Hôpital"),
        iconKey = CardIconKey.MEDICAL,
        startColor = SoftCoral,
        endColor = WarmRose
    ),
    TRAVEL(
        key = "TRAVEL",
        label = MultilingualText("Travel", "ప్రయాణం", "यात्रा", "ಪ್ರಯಾಣ", "பயணம்", "യാത്ര", "Viaje", "Voyage"),
        iconKey = CardIconKey.TRAVEL,
        startColor = MintTeal,
        endColor = EmeraldSuccess
    );

    companion object {
        fun fromKey(key: String): CommunicationContext =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: HOME
    }
}

enum class ChildSymbolCategory(
    val key: String,
    val title: MultilingualText,
    val iconKey: CardIconKey,
    val startColor: Color,
    val endColor: Color
) {
    FOOD_DRINKS(
        "FOOD_DRINKS",
        MultilingualText("Food & Drinks", "ఆహారం & పానీయాలు", "खाना और पानी", "ಆಹಾರ ಮತ್ತು ಪಾನೀಯ", "உணவு & பானம்", "ഭക്ഷണവും പാനീയവും", "Comida y Bebida", "Nourriture"),
        CardIconKey.FOOD,
        SunnyAmber,
        WarmPeach
    ),
    FEELINGS(
        "FEELINGS",
        MultilingualText("Feelings", "భావాలు", "भावनाएँ", "ಭಾವನೆಗಳು", "உணர்வுகள்", "വികാരങ്ങൾ", "Sentimientos", "Émotions"),
        CardIconKey.HEART,
        RadiantPink,
        VividMagenta
    ),
    NEEDS_WANTS(
        "NEEDS_WANTS",
        MultilingualText("Needs & Wants", "అవసరాలు", "ज़रूरतें", "ಅಗತ್ಯಗಳು", "தேவைகள்", "ആവശ്യങ്ങൾ", "Necesidades", "Besoins"),
        CardIconKey.STAR,
        ElectricCyan,
        ElectricBlue
    ),
    PEOPLE(
        "PEOPLE",
        MultilingualText("People", "వ్యక్తులు", "लोग", "ಜನರು", "மக்கள்", "ആളുകൾ", "Personas", "Personnes"),
        CardIconKey.FAMILY,
        SoftViolet,
        RoyalViolet
    ),
    ACTIVITIES(
        "ACTIVITIES",
        MultilingualText("Activities", "కార్యకలాపాలు", "गतिविधियाँ", "ಚಟುವಟಿಕೆಗಳು", "செயல்பாடுகள்", "പ്രവർത്തനങ്ങൾ", "Actividades", "Activités"),
        CardIconKey.PLAY,
        MintTeal,
        EmeraldSuccess
    ),
    PLACES(
        "PLACES",
        MultilingualText("Places", "ప్రదేశాలు", "जगहें", "ಸ್ಥಳಗಳು", "இடங்கள்", "സ്ഥലങ്ങൾ", "Lugares", "Lieux"),
        CardIconKey.OUTSIDE,
        EmeraldBright,
        ElectricCyan
    ),
    HEALTH_COMFORT(
        "HEALTH_COMFORT",
        MultilingualText("Health & Comfort", "ఆరోగ్యం & విశ్రాంతి", "स्वास्थ्य और आराम", "ಆರೋಗ್ಯ ಮತ್ತು ಆರಾಮ", "உடல்நலம் & ஆறுதல்", "ആരോഗ്യവും ആശ്വാസവും", "Salud y Confort", "Santé et Confort"),
        CardIconKey.MEDICAL,
        SoftCoral,
        WarmRose
    ),
    CUSTOM_SYMBOLS(
        "CUSTOM_SYMBOLS",
        MultilingualText("Custom Symbols", "కస్టమ్ కార్డులు", "कस्टम कार्ड", "ಕಸ್ಟಮ್ ಕಾರ್ಡ್", "தனிப்பயன் சின்னங்கள்", "ഇഷ്ടാനുസൃത ചിഹ്നങ്ങൾ", "Personalizados", "Personnalisés"),
        CardIconKey.CHAT,
        ElectricBlue,
        RadiantPink
    );

    companion object {
        fun fromKey(key: String): ChildSymbolCategory =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: NEEDS_WANTS
    }
}

enum class SentenceCategory(
    val key: String,
    val label: MultilingualText,
    val accentColor: Color
) {
    PEOPLE("PEOPLE", MultilingualText("People", "వ్యక్తులు", "लोग", "ಜನರು", "மக்கள்", "ആളുകൾ", "Personas", "Personnes"), ElectricCyan),
    ACTIONS("ACTIONS", MultilingualText("Actions", "పనులు", "काम", "ಕ್ರಿಯೆಗಳು", "செயல்கள்", "പ്രവൃത്തികൾ", "Acciones", "Actions"), SoftViolet),
    OBJECTS("OBJECTS", MultilingualText("Objects", "వస్తువులు", "चीज़ें", "ವಸ್ತುಗಳು", "பொருட்கள்", "വസ്തുക്കൾ", "Objetos", "Objets"), SunnyAmber),
    PLACES("PLACES", MultilingualText("Places", "ప్రదేశాలు", "जगह", "ಸ್ಥಳಗಳು", "இடங்கள்", "സ്ഥലങ്ങൾ", "Lugares", "Lieux"), MintTeal),
    FEELINGS("FEELINGS", MultilingualText("Feelings", "భావాలు", "भावनाएँ", "ಭಾವನೆಗಳು", "உணர்வுகள்", "വികാരങ്ങൾ", "Sentimientos", "Émotions"), RadiantPink);

    companion object {
        fun fromKey(key: String): SentenceCategory =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: OBJECTS
    }
}

enum class MyWorldCategory(
    val key: String,
    val label: MultilingualText,
    val accentColor: Color,
    val iconKey: CardIconKey
) {
    FAMILY("FAMILY", MultilingualText("Family", "కుటుంబం", "परिवार", "ಕುಟುಂಬ", "குடும்பம்", "കുടുംബം", "Familia", "Famille"), RadiantPink, CardIconKey.FAMILY),
    FRIENDS("FRIENDS", MultilingualText("Friends", "స్నేహితులు", "दोस्त", "ಸ್ನೇಹಿತರು", "நண்பர்கள்", "സുഹൃത്തുക്കൾ", "Amigos", "Amis"), ElectricCyan, CardIconKey.FRIENDS),
    TEACHERS("TEACHERS", MultilingualText("Teachers", "ఉపాధ్యాయులు", "शिक्षक", "ಶಿಕ್ಷಕರು", "ஆசிரியர்கள்", "അധ്യാപകർ", "Maestros", "Enseignants"), SoftViolet, CardIconKey.SCHOOL),
    FOODS("FOODS", MultilingualText("Favourite Foods", "ఇష్టమైన ఆహారం", "पसंदीदा खाना", "ಇಷ್ಟವಾದ ಆಹಾರ", "பிடித்த உணவு", "ഇഷ്ടപ്പെട്ട ഭക്ഷണം", "Comida Favorita", "Aliments Favoris"), WarmPeach, CardIconKey.FOOD),
    TOYS("TOYS", MultilingualText("Toys", "బొమ్మలు", "खिलौने", "ಆಟಿಕೆಗಳು", "பொம்மைகள்", "കളിപ്പാട്ടങ്ങൾ", "Juguetes", "Jouets"), SunnyAmber, CardIconKey.TOY),
    PLACES("PLACES", MultilingualText("Places", "ప్రదేశాలు", "जगहें", "ಸ್ಥಳಗಳು", "இடங்கள்", "സ്ഥലങ്ങൾ", "Lugares", "Lieux"), MintTeal, CardIconKey.OUTSIDE);

    companion object {
        fun fromKey(key: String): MyWorldCategory =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: FAMILY
    }
}

enum class FeelingKind {
    HAPPY, SAD, ANGRY, SCARED, TIRED, EXCITED, CONFUSED, UNCOMFORTABLE, DONT_KNOW
}

enum class CardIconKey(val key: String) {
    HUNGRY("HUNGRY"),
    THIRSTY("THIRSTY"),
    WATER("WATER"),
    FOOD("FOOD"),
    PLAY("PLAY"),
    SLEEP("SLEEP"),
    TOILET("TOILET"),
    PARENT("PARENT"),
    BREAK("BREAK"),
    OUTSIDE("OUTSIDE"),
    TOY("TOY"),
    HOME("HOME"),
    SCHOOL("SCHOOL"),
    MEDICAL("MEDICAL"),
    TRAVEL("TRAVEL"),
    HELP("HELP"),
    COME_HERE("COME_HERE"),
    UNCOMFORTABLE("UNCOMFORTABLE"),
    QUIET("QUIET"),
    WAKE_UP("WAKE_UP"),
    BRUSH_TEETH("BRUSH_TEETH"),
    BREAKFAST("BREAKFAST"),
    LUNCH("LUNCH"),
    HOMEWORK("HOMEWORK"),
    DINNER("DINNER"),
    FAMILY("FAMILY"),
    FRIENDS("FRIENDS"),
    MUSIC("MUSIC"),
    BOOK("BOOK"),
    HEADPHONES("HEADPHONES"),
    STAR("STAR"),
    HEART("HEART"),
    CHAT("CHAT"),
    PERSON("PERSON"),
    CHECK("CHECK");

    companion object {
        fun fromKey(key: String): CardIconKey =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: STAR
    }
}

data class MultilingualText(
    val en: String,
    val te: String = en,
    val hi: String = en,
    val kn: String = en,
    val ta: String = en,
    val ml: String = en,
    val es: String = en,
    val fr: String = en
) {
    fun get(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> en
        AppLanguage.TELUGU -> te.ifBlank { en }
        AppLanguage.HINDI -> hi.ifBlank { en }
        AppLanguage.KANNADA -> kn.ifBlank { en }
        AppLanguage.TAMIL -> ta.ifBlank { en }
        AppLanguage.MALAYALAM -> ml.ifBlank { en }
        AppLanguage.SPANISH -> es.ifBlank { en }
        AppLanguage.FRENCH -> fr.ifBlank { en }
    }
}

data class CommunicationCardItem(
    val id: String,
    val label: MultilingualText,
    val spokenText: MultilingualText,
    val iconKey: CardIconKey,
    val startColor: Color,
    val endColor: Color,
    val context: CommunicationContext? = null,
    val category: ChildSymbolCategory = ChildSymbolCategory.NEEDS_WANTS,
    val isCustom: Boolean = false
)

data class FeelingCardItem(
    val id: String,
    val kind: FeelingKind,
    val label: MultilingualText,
    val spokenText: MultilingualText,
    val primaryColor: Color,
    val secondaryColor: Color,
    val supportiveTip: MultilingualText
)

data class SentenceWordItem(
    val id: String,
    val category: SentenceCategory,
    val word: MultilingualText,
    val iconKey: CardIconKey,
    val isCustom: Boolean = false
)

data class HelpCardItem(
    val id: String,
    val label: MultilingualText,
    val spokenText: MultilingualText,
    val iconKey: CardIconKey,
    val startColor: Color,
    val endColor: Color,
    val isUrgent: Boolean = false
)

enum class AccentPreset(val key: String, val startColor: Color, val endColor: Color) {
    OCEAN("OCEAN", ElectricCyan, ElectricBlue),
    VIOLET("VIOLET", SoftViolet, RoyalViolet),
    ROSE("ROSE", RadiantPink, VividMagenta),
    MINT("MINT", MintTeal, EmeraldSuccess),
    SUNSET("SUNSET", SunnyAmber, WarmPeach),
    CORAL("CORAL", SoftCoral, WarmRose),
    EMERALD("EMERALD", EmeraldBright, EmeraldSuccess),
    SLATE("SLATE", SoftPeriwinkle, DeepAmber);

    companion object {
        fun fromKey(key: String): AccentPreset =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: OCEAN
    }
}

enum class SmsDeliveryStatus(val key: String, val label: String) {
    PENDING("PENDING", "Pending"),
    SENT("SENT", "Sent"),
    DELIVERED("DELIVERED", "Delivered"),
    FAILED("FAILED", "Failed");

    companion object {
        fun fromKey(key: String): SmsDeliveryStatus =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: PENDING
    }
}

data class CountryCodeOption(
    val dialCode: String,
    val countryName: String,
    val flagLabel: String
)

data class ElevenLabsVoiceOption(
    val voiceId: String,
    val name: String,
    val category: String = "",
    val previewUrl: String? = null
)

data class SurveySpec(
    val id: String,
    val title: String,
    val prompt: String,
    val choices: List<String>
)

data class FeedbackCategorySpec(
    val id: String,
    val title: String,
    val hint: String
)

data class GuideVideoTopic(
    val id: String,
    val title: String,
    val durationLabel: String,
    val category: String,
    val summary: String,
    val steps: List<String>,
    val transcript: String
)

enum class ParentSection(
    val key: String,
    val title: String,
    val subtitle: String
) {
    DASHBOARD("DASHBOARD", "Dashboard", "Overview & quick status"),
    CHILD_PROFILES("CHILD_PROFILES", "Child Profiles", "Switch children & passport"),
    SYMBOLS("SYMBOLS", "Symbols & My World", "Custom cards, photos & school"),
    VOICE_SETTINGS("VOICE_SETTINGS", "Voice Settings", "Speed, pitch & auto-speak"),
    ELEVENLABS("ELEVENLABS", "ElevenLabs API", "AI voice integration & fallback"),
    LANGUAGES("LANGUAGES", "Languages", "8 languages & voice notes"),
    EMERGENCY_CONTACTS("EMERGENCY_CONTACTS", "Emergency Contacts", "Trusted caregivers & verification"),
    SMS_NOTIFICATIONS("SMS_NOTIFICATIONS", "SMS Notifications", "Alerts, status & history"),
    BUZZER_SETUP("BUZZER_SETUP", "Buzzer Setup", "Bluetooth buzzer, rules & history"),
    EXTERNAL_DEVICES("EXTERNAL_DEVICES", "External Devices", "ESP32, Bluetooth, audio & switches"),
    MUSIC_CENTRE("MUSIC_CENTRE", "Music Centre", "Calm soundscapes, playlists & audio"),
    SOS_SETTINGS("SOS_SETTINGS", "SOS Settings", "Countdown, message & location"),
    SOUND_MONITOR("SOUND_MONITOR", "Room Sound Monitor", "Live dB meter & alerts"),
    GUIDE_VIDEOS("GUIDE_VIDEOS", "Guide Videos", "12 tutorials & transcripts"),
    SURVEYS("SURVEYS", "Surveys", "6 feedback questionnaires"),
    FEEDBACK("FEEDBACK", "Feedback", "Bug reports & suggestions"),
    THEME_SETTINGS("THEME_SETTINGS", "Theme Settings", "Theme, sensory motion & haptic strength"),
    ACCOUNT_SETTINGS("ACCOUNT_SETTINGS", "Account Settings", "Google account, PIN & privacy");
}
