package com.example.data.model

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

object TalkMateCatalog {

    // Quick Response Bar (YES / NO / NOT SURE) in all 8 languages
    val quickYes = MultilingualText(
        en = "YES", te = "అవును", hi = "हाँ", kn = "ಹೌದು",
        ta = "ஆம்", ml = "അതെ", es = "SÍ", fr = "OUI"
    )
    val quickNo = MultilingualText(
        en = "NO", te = "కాదు", hi = "नहीं", kn = "ಇಲ್ಲ",
        ta = "இல்லை", ml = "ഇല്ല", es = "NO", fr = "NON"
    )
    val quickNotSure = MultilingualText(
        en = "NOT SURE", te = "తెలియదు", hi = "पता नहीं", kn = "ಗೊತ್ತಿಲ್ಲ",
        ta = "தெரியவில்லை", ml = "അറിയില്ല", es = "NO SÉ", fr = "PAS SÛR"
    )

    // Friendly Talky Greetings in all 8 languages
    val talkyGreeting = MultilingualText(
        en = "Hi! I am Talky. Tap any card and I will speak for you!",
        te = "హాయ్! నేను టాకీ. ఏదైనా కార్డ్ నొక్కండి, నేను మీ కోసం మాట్లాడుతాను!",
        hi = "नमस्ते! मैं टॉकी हूँ। किसी भी कार्ड पर टैप करें और मैं आपके लिए बोलूँगा!",
        kn = "ಹಾಯ್! ನಾನು ಟಾಕಿ. ಯಾವುದೇ ಕಾರ್ಡ್ ಒತ್ತಿ, ನಾನು ನಿಮಗಾಗಿ ಮಾತನಾಡುತ್ತೇನೆ!",
        ta = "வணக்கம்! நான் டாக்கி. எந்த கார்டையும் தொடுங்கள், நான் உங்களுக்காகப் பேசுவேன்!",
        ml = "ഹായ്! ഞാൻ ടോക്കി ആണ്. ഏതെങ്കിലും കാർഡിൽ തൊടൂ, ഞാൻ നിങ്ങൾക്കായി സംസാരിക്കാം!",
        es = "¡Hola! Soy Talky. ¡Toca cualquier tarjeta y hablaré por ti!",
        fr = "Bonjour ! Je suis Talky. Appuie sur une carte et je parlerai pour toi !"
    )

    val tagline = MultilingualText(
        en = "Every Child Deserves a Voice.",
        te = "ప్రతి బిడ్డకు తన గొంతు ఉండాలి.",
        hi = "हर बच्चे को अपनी आवाज़ का अधिकार है।",
        kn = "ಪ್ರತಿ ಮಗುವಿಗೂ ತನ್ನ ಧ್ವನಿಯ ಹಕ್ಕಿದೆ.",
        ta = "ஒவ்வொரு குழந்தைக்கும் ஒரு குரல் உண்டு.",
        ml = "ഓരോ കുട്ടിക്കും സ്വന്തമായ ഒരു ശബ്ദമുണ്ട്.",
        es = "Cada niño merece una voz.",
        fr = "Chaque enfant mérite une voix."
    )

    // Dashboard Module Labels in all 8 languages
    val moduleNeeds = MultilingualText("MY NEEDS", "నా అవసరాలు", "मेरी ज़रूरतें", "ನನ್ನ ಅಗತ್ಯಗಳು", "என் தேவைகள்", "എന്റെ ആവശ്യങ്ങൾ", "MIS NECESIDADES", "MES BESOINS")
    val moduleFeelings = MultilingualText("MY FEELINGS", "నా భావాలు", "मेरी भावनाएँ", "ನನ್ನ ಭಾವನೆಗಳು", "என் உணர்வுகள்", "എന്റെ വികാരങ്ങൾ", "MIS SENTIMIENTOS", "MES ÉMOTIONS")
    val moduleSentence = MultilingualText("BUILD MY SENTENCE", "వాక్యం తయారుచేయి", "वाक्य बनाओ", "ವಾಕ್ಯ ರಚಿಸು", "வாக்கியம் அமை", "വാക്യം നിർമ്മിക്കൂ", "CREAR MI FRASE", "CRÉER MA PHRASE")
    val moduleRoutine = MultilingualText("MY DAILY ROUTINE", "నా రోజువారీ పనులు", "मेरी दिनचर्या", "ನನ್ನ ದಿನಚರಿ", "என் தினசரி வழக்கம்", "എന്റെ ദിനചര്യ", "MI RUTINA DIARIA", "MA ROUTINE")
    val moduleHelp = MultilingualText("I NEED HELP", "నాకు సహాయం కావాలి", "मुझे मदद चाहिए", "ನನಗೆ ಸಹಾಯ ಬೇಕು", "எனக்கு உதவி வேண்டும்", "എനിക്ക് സഹായം വേണം", "NECESITO AYUDA", "J'AI BESOIN D'AIDE")
    val moduleWorld = MultilingualText("MY WORLD", "నా ప్రపంచం", "मेरी दुनिया", "ನನ್ನ ಪ್ರಪಂಚ", "என் உலகம்", "എന്റെ ലോകം", "MI MUNDO", "MON MONDE")

    // All 11 Core MY NEEDS Cards (8 Languages)
    val coreNeedsCards: List<CommunicationCardItem> = listOf(
        CommunicationCardItem(
            id = "need_hungry",
            label = MultilingualText("I am hungry", "నాకు ఆకలిగా ఉంది", "मुझे भूख लगी है", "ನನಗೆ ಹಸಿವಾಗಿದೆ", "எனக்கு பசிக்கிறது", "എനിക്ക് വിശക്കുന്നു", "Tengo hambre", "J'ai faim"),
            spokenText = MultilingualText("I am hungry.", "నాకు ఆకలిగా ఉంది.", "मुझे भूख लगी है।", "ನನಗೆ ಹಸಿವಾಗಿದೆ.", "எனக்கு பசிக்கிறது.", "എനിക്ക് വിശക്കുന്നു.", "Tengo hambre.", "J'ai faim."),
            iconKey = CardIconKey.HUNGRY,
            startColor = WarmPeach,
            endColor = DeepAmber,
            category = ChildSymbolCategory.FOOD_DRINKS
        ),
        CommunicationCardItem(
            id = "need_thirsty",
            label = MultilingualText("I am thirsty", "నాకు దాహంగా ఉంది", "मुझे प्यास लगी है", "ನನಗೆ ಬಾಯಾರಿಕೆಯಾಗಿದೆ", "எனக்கு தாகமாக உள்ளது", "എനിക്ക് ദാഹിക്കുന്നു", "Tengo sed", "J'ai soif"),
            spokenText = MultilingualText("I am thirsty.", "నాకు దాహంగా ఉంది.", "मुझे प्यास लगी है।", "ನನಗೆ ಬಾಯಾರಿಕೆಯಾಗಿದೆ.", "எனக்கு தாகமாக உள்ளது.", "എനിക്ക് ദാഹിക്കുന്നു.", "Tengo sed.", "J'ai soif."),
            iconKey = CardIconKey.THIRSTY,
            startColor = ElectricCyan,
            endColor = ElectricBlue,
            category = ChildSymbolCategory.FOOD_DRINKS
        ),
        CommunicationCardItem(
            id = "need_water",
            label = MultilingualText("I want water", "నాకు నీళ్లు కావాలి", "मुझे पानी चाहिए", "ನನಗೆ ನೀರು ಬೇಕು", "எனக்கு தண்ணீர் வேண்டும்", "എനിക്ക് വെള്ളം വേണം", "Quiero agua", "Je veux de l'eau"),
            spokenText = MultilingualText("I want water.", "నాకు నీళ్లు కావాలి.", "मुझे पानी चाहिए।", "ನನಗೆ ನೀರು ಬೇಕು.", "எனக்கு தண்ணீர் வேண்டும்.", "എനിക്ക് വെള്ളം വേണം.", "Quiero agua.", "Je veux de l'eau."),
            iconKey = CardIconKey.WATER,
            startColor = MintTeal,
            endColor = ElectricCyan,
            category = ChildSymbolCategory.FOOD_DRINKS
        ),
        CommunicationCardItem(
            id = "need_food",
            label = MultilingualText("I want food", "నాకు ఆహారం కావాలి", "मुझे खाना चाहिए", "ನನಗೆ ಆಹಾರ ಬೇಕು", "எனக்கு உணவு வேண்டும்", "എനിക്ക് ഭക്ഷണം വേണം", "Quiero comida", "Je veux à manger"),
            spokenText = MultilingualText("I want food.", "నాకు ఆహారం కావాలి.", "मुझे खाना चाहिए।", "ನನಗೆ ಆಹಾರ ಬೇಕು.", "எனக்கு உணவு வேண்டும்.", "എനിക്ക് ഭക്ഷണം വേണം.", "Quiero comida.", "Je veux à manger."),
            iconKey = CardIconKey.FOOD,
            startColor = SunnyAmber,
            endColor = WarmPeach,
            category = ChildSymbolCategory.FOOD_DRINKS
        ),
        CommunicationCardItem(
            id = "need_play",
            label = MultilingualText("I want to play", "నేను ఆడుకోవాలనుకుంటున్నాను", "मुझे खेलना है", "ನಾನು ಆಟವಾಡಬೇಕು", "நான் விளையாட வேண்டும்", "എനിക്ക് കളിക്കണം", "Quiero jugar", "Je veux jouer"),
            spokenText = MultilingualText("I want to play.", "నేను ఆడుకోవాలనుకుంటున్నాను.", "मुझे खेलना है।", "ನಾನು ಆಟವಾಡಲು ಬಯಸುತ್ತೇನೆ.", "நான் விளையாட வேண்டும்.", "എനിക്ക് കളിക്കണം.", "Quiero jugar.", "Je veux jouer."),
            iconKey = CardIconKey.PLAY,
            startColor = RadiantPink,
            endColor = SoftViolet,
            category = ChildSymbolCategory.ACTIVITIES
        ),
        CommunicationCardItem(
            id = "need_sleep",
            label = MultilingualText("I want to sleep", "నాకు నిద్ర వస్తోంది", "मुझे सोना है", "ನನಗೆ ನಿದ್ದೆ ಬರುತ್ತಿದೆ", "எனக்கு தூங்க வேண்டும்", "എനിക്ക് ഉറങ്ങണം", "Quiero dormir", "Je veux dormir"),
            spokenText = MultilingualText("I want to sleep.", "నాకు నిద్ర వస్తోంది.", "मुझे सोना है।", "ನಾನು ಮಲಗಬೇಕು.", "நான் தூங்க வேண்டும்.", "എനിക്ക് ഉറങ്ങണം.", "Quiero dormir.", "Je veux dormir."),
            iconKey = CardIconKey.SLEEP,
            startColor = SoftViolet,
            endColor = RoyalViolet,
            category = ChildSymbolCategory.HEALTH_COMFORT
        ),
        CommunicationCardItem(
            id = "need_toilet",
            label = MultilingualText("I need the toilet", "నాకు టాయిలెట్‌కు వెళ్లాలి", "मुझे टॉयलेट जाना है", "ನಾನು ಶೌಚಾಲಯಕ್ಕೆ ಹೋಗಬೇಕು", "நான் கழிவறைக்கு செல்ல வேண்டும்", "എനിക്ക് ടോയ്‌ലറ്റിൽ പോകണം", "Necesito ir al baño", "J'ai besoin des toilettes"),
            spokenText = MultilingualText("I need the toilet.", "నాకు టాయిలెట్‌కు వెళ్లాలి.", "मुझे टॉयलेट जाना है।", "ನನಗೆ ಶೌಚಾಲಯಕ್ಕೆ ಹೋಗಬೇಕು.", "எனக்கு கழிவறைக்கு செல்ல வேண்டும்.", "എനിക്ക് ടോയ്‌ലറ്റിൽ പോകണം.", "Necesito ir al baño.", "J'ai besoin d'aller aux toilettes."),
            iconKey = CardIconKey.TOILET,
            startColor = EmeraldBright,
            endColor = MintTeal,
            category = ChildSymbolCategory.HEALTH_COMFORT
        ),
        CommunicationCardItem(
            id = "need_parent",
            label = MultilingualText("I want my parent", "నాకు అమ్మానాన్న కావాలి", "मुझे मम्मी-पापा चाहिए", "ನನಗೆ ಅಮ್ಮ-ಅಪ್ಪ ಬೇಕು", "எனக்கு அம்மா அப்பா வேண்டும்", "എനിക്ക് അമ്മയെയോ അച്ഛനെയോ വേണം", "Quiero a mis padres", "Je veux mes parents"),
            spokenText = MultilingualText("I want my parent.", "నాకు అమ్మానాన్న కావాలి.", "मुझे मम्मी-पापा चाहिए।", "ನನಗೆ ನನ್ನ ಪೋಷಕರು ಬೇಕು.", "எனக்கு என் பெற்றோர் வேண்டும்.", "എനിക്ക് എന്റെ മാതാപിതാക്കളെ കാണണം.", "Quiero a mis padres.", "Je veux voir mes parents."),
            iconKey = CardIconKey.PARENT,
            startColor = VividMagenta,
            endColor = RadiantPink,
            category = ChildSymbolCategory.PEOPLE
        ),
        CommunicationCardItem(
            id = "need_break",
            label = MultilingualText("I need a break", "నాకు విరామం కావాలి", "मुझे थोड़ा आराम चाहिए", "ನನಗೆ ವಿಶ್ರಾಂತಿ ಬೇಕು", "எனக்கு ஓய்வு வேண்டும்", "എനിക്ക് ഒരു ഇടവേള വേണം", "Necesito un descanso", "J'ai besoin d'une pause"),
            spokenText = MultilingualText("I need a break.", "నాకు విరామం కావాలి.", "मुझे थोड़ा आराम चाहिए।", "ನನಗೆ ಸ್ವಲ್ಪ ವಿರಾಮ ಬೇಕು.", "எனக்கு ஒரு இடைவேளை வேண்டும்.", "എനിക്ക് കുറച്ച് വിശ്രമം വേണം.", "Necesito un descanso.", "J'ai besoin d'une pause."),
            iconKey = CardIconKey.BREAK,
            startColor = ElectricBlue,
            endColor = RoyalViolet,
            category = ChildSymbolCategory.HEALTH_COMFORT
        ),
        CommunicationCardItem(
            id = "need_outside",
            label = MultilingualText("I want to go outside", "నేను బయటకు వెళ్లాలనుకుంటున్నాను", "मुझे बाहर जाना है", "ನಾನು ಹೊರಗೆ ಹೋಗಬೇಕು", "நான் வெளியே செல்ல வேண்டும்", "എനിക്ക് പുറത്തു പോകണം", "Quiero salir afuera", "Je veux sortir dehors"),
            spokenText = MultilingualText("I want to go outside.", "నేను బయటకు వెళ్లాలనుకుంటున్నాను.", "मुझे बाहर जाना है।", "ನಾನು ಹೊರಗೆ ಹೋಗಲು ಬಯಸುತ್ತೇನೆ.", "நான் வெளியே செல்ல வேண்டும்.", "എനിക്ക് പുറത്തു പോകണം.", "Quiero salir afuera.", "Je veux sortir dehors."),
            iconKey = CardIconKey.OUTSIDE,
            startColor = EmeraldSuccess,
            endColor = ElectricCyan,
            category = ChildSymbolCategory.PLACES
        ),
        CommunicationCardItem(
            id = "need_toy",
            label = MultilingualText("I want my favourite toy", "నాకు నా ఇష్టమైన బొమ్మ కావాలి", "मुझे मेरा पसंदीदा खिलौना चाहिए", "ನನಗೆ ನನ್ನ ಇಷ್ಟದ ಆಟಿಕೆ ಬೇಕು", "எனக்கு பிடித்த பொம்மை வேண்டும்", "എനിക്ക് ഇഷ്ടപ്പെട്ട കളിപ്പാട്ടം വേണം", "Quiero mi juguete favorito", "Je veux mon jouet préféré"),
            spokenText = MultilingualText("I want my favourite toy.", "నాకు నా ఇష్టమైన బొమ్మ కావాలి.", "मुझे मेरा पसंदीदा खिलौना चाहिए।", "ನನಗೆ ನನ್ನ ನೆಚ್ಚಿನ ಆಟಿಕೆ ಬೇಕು.", "எனக்கு பிடித்த பொம்மை வேண்டும்.", "എനിക്ക് എന്റെ ഇഷ്ടപ്പെട്ട കളിപ്പാട്ടം വേണം.", "Quiero mi juguete favorito.", "Je veux mon jouet préféré."),
            iconKey = CardIconKey.TOY,
            startColor = SunnyAmber,
            endColor = RadiantPink,
            category = ChildSymbolCategory.NEEDS_WANTS
        )
    )

    // Contextual Communication Boards (Home, School, Hospital, Travel) in all 8 languages
    fun contextCards(context: CommunicationContext): List<CommunicationCardItem> = when (context) {
        CommunicationContext.HOME -> listOf(
            CommunicationCardItem(
                id = "ctx_home_music",
                label = MultilingualText("Play my music", "నా సంగీతం పెట్టు", "मेरा संगीत चलाओ", "ನನ್ನ ಸಂಗೀತ ಹಾಕು", "என் இசையைப் போடு", "എന്റെ പാട്ട് ഇടൂ", "Pon mi música", "Mets ma musique"),
                spokenText = MultilingualText("Please play my favourite music.", "దయచేసి నా ఇష్టమైన సంగీతం పెట్టు.", "कृपया मेरा पसंदीदा संगीत चलाएँ।", "ದಯವಿಟ್ಟು ನನ್ನ ಇಷ್ಟದ ಸಂಗೀತ ಹಾಕಿ.", "தயவுசெய்து எனக்குப் பிடித்த இசையைப் போடுங்கள்.", "ദയവായി എന്റെ ഇഷ്ടപ്പെട്ട പാട്ട് ഇടൂ.", "Por favor pon mi música favorita.", "S'il te plaît, mets ma musique préférée."),
                iconKey = CardIconKey.MUSIC,
                startColor = ElectricCyan,
                endColor = SoftViolet,
                context = CommunicationContext.HOME,
                category = ChildSymbolCategory.ACTIVITIES
            ),
            CommunicationCardItem(
                id = "ctx_home_story",
                label = MultilingualText("Read me a book", "నాకు కథ చదువు", "मुझे कहानी सुनाओ", "ನನಗೆ ಕಥೆ ಓದು", "எனக்கு கதை படி", "എനിക്ക് കഥ വായിച്ചു തരൂ", "Léeme un libro", "Lis-moi un livre"),
                spokenText = MultilingualText("Can you read me a book?", "నాకు ఒక కథ చదువుతారా?", "क्या आप मुझे कहानी सुनाएंगे?", "ನನಗೊಂದು ಕಥೆ ಓದುತ್ತೀರಾ?", "எனக்கு ஒரு புத்தகம் படித்துக் காட்டுகிறீர்களா?", "എനിക്ക് ഒരു പുസ്തകം വായിച്ചു തരാമോ?", "¿Puedes leerme un libro?", "Peux-tu me lire un livre ?"),
                iconKey = CardIconKey.BOOK,
                startColor = MintTeal,
                endColor = ElectricBlue,
                context = CommunicationContext.HOME,
                category = ChildSymbolCategory.ACTIVITIES
            ),
            CommunicationCardItem(
                id = "ctx_home_hug",
                label = MultilingualText("I want a hug", "నన్ను హత్తుకోండి", "मुझे गले लगाओ", "ನನ್ನನ್ನು ತಬ್ಬಿಕೋ", "என்னை அணைத்துக் கொள்", "എന്നെ കെട്ടിപ്പിടിക്കൂ", "Quiero un abrazo", "Je veux un câlin"),
                spokenText = MultilingualText("I would like a hug.", "నన్ను హత్తుకోండి.", "मुझे गले लगा लीजिए।", "ನನಗೆ ಒಂದು ಅಪ್ಪುಗೆ ಬೇಕು.", "எனக்கு ஒரு அரவணைப்பு வேண்டும்.", "എനിക്ക് ഒരു ആലിംഗനം വേണം.", "Me gustaría un abrazo.", "J'aimerais un câlin."),
                iconKey = CardIconKey.HEART,
                startColor = RadiantPink,
                endColor = VividMagenta,
                context = CommunicationContext.HOME,
                category = ChildSymbolCategory.NEEDS_WANTS
            ),
            CommunicationCardItem(
                id = "ctx_home_headphones",
                label = MultilingualText("My headphones", "నా హెడ్‌ఫోన్స్ కావాలి", "मेरे हेडफ़ोन चाहिए", "ನನ್ನ ಹೆಡ್‌ಫೋನ್ ಬೇಕು", "என் ஹெட்ஃபோன் வேண்டும்", "എന്റെ ഹെഡ്‌ഫോൺ വേണം", "Mis audífonos", "Mon casque"),
                spokenText = MultilingualText("I want my headphones please.", "నాకు నా హెడ్‌ఫోన్స్ కావాలి.", "मुझे मेरे हेडफ़ोन चाहिए।", "ದಯವಿಟ್ಟು ನನ್ನ ಹೆಡ್‌ಫೋನ್ ಕೊಡಿ.", "தயவுசெய்து என் ஹெட்ஃபோன்களைக் கொடுங்கள்.", "ദയവായി എന്റെ ഹെഡ്‌ഫോൺ തരൂ.", "Quiero mis audífonos por favor.", "Je veux mon casque s'il te plaît."),
                iconKey = CardIconKey.HEADPHONES,
                startColor = SoftViolet,
                endColor = RoyalViolet,
                context = CommunicationContext.HOME,
                category = ChildSymbolCategory.HEALTH_COMFORT
            )
        )
        CommunicationContext.SCHOOL -> listOf(
            CommunicationCardItem(
                id = "ctx_school_teacher",
                label = MultilingualText("I need my teacher", "నాకు టీచర్ కావాలి", "मुझे टीचर चाहिए", "ನನಗೆ ಟೀಚರ್ ಬೇಕು", "எனக்கு ஆசிரியர் வேண்டும்", "എനിക്ക് ടീച്ചറെ കാണണം", "Necesito a mi maestro", "J'ai besoin de mon enseignant"),
                spokenText = MultilingualText("Excuse me, I need my teacher.", "క్షమించండి, నాకు టీచర్ కావాలి.", "माफ़ कीजिए, मुझे मेरी टीचर चाहिए।", "ಕ್ಷಮಿಸಿ, ನನಗೆ ನನ್ನ ಟೀಚರ್ ಬೇಕು.", "மன்னிக்கவும், எனக்கு என் ஆசிரியர் வேண்டும்.", "ക്ഷമിക്കണം, എനിക്ക് എന്റെ ടീച്ചറെ വേണം.", "Disculpa, necesito a mi maestro.", "Excusez-moi, j'ai besoin de mon enseignant."),
                iconKey = CardIconKey.SCHOOL,
                startColor = SoftViolet,
                endColor = RoyalViolet,
                context = CommunicationContext.SCHOOL,
                category = ChildSymbolCategory.PEOPLE
            ),
            CommunicationCardItem(
                id = "ctx_school_done",
                label = MultilingualText("I finished my work", "నా పని అయిపోయింది", "मेरा काम हो गया", "ನನ್ನ ಕೆಲಸ ಮುಗಿಯಿತು", "என் வேலை முடிந்தது", "എന്റെ ജോലി കഴിഞ്ഞു", "Terminé mi trabajo", "J'ai fini mon travail"),
                spokenText = MultilingualText("I finished my work.", "నా పని పూర్తి అయింది.", "मेरा काम पूरा हो गया है।", "ನಾನು ನನ್ನ ಕೆಲಸವನ್ನು ಮುಗಿಸಿದ್ದೇನೆ.", "நான் என் வேலையை முடித்துவிட்டேன்.", "ഞാൻ എന്റെ ജോലി പൂർത്തിയാക്കി.", "Terminé mi trabajo.", "J'ai fini mon travail."),
                iconKey = CardIconKey.CHECK,
                startColor = EmeraldBright,
                endColor = EmeraldSuccess,
                context = CommunicationContext.SCHOOL,
                category = ChildSymbolCategory.ACTIVITIES
            ),
            CommunicationCardItem(
                id = "ctx_school_quiet",
                label = MultilingualText("Sensory break", "శాంతంగా కూర్చోవాలి", "शांत जगह चाहिए", "ಶಾಂತ ವಿರಾಮ ಬೇಕು", "அமைதியான இடைவேளை", "ശാന്തമായ ഇടവേള", "Descanso tranquilo", "Pause calme"),
                spokenText = MultilingualText("I need a sensory break in a quiet corner.", "నాకు ప్రశాంతమైన చోట కొద్దిసేపు విరామం కావాలి.", "मुझे शांत कोने में थोड़ा आराम चाहिए।", "ನನಗೆ ಶಾಂತವಾದ ಸ್ಥಳದಲ್ಲಿ ಸ್ವಲ್ಪ ವಿರಾಮ ಬೇಕು.", "எனக்கு அமைதியான இடத்தில் சிறிது ஓய்வு வேண்டும்.", "എനിക്ക് ശാന്തമായ ഒരിടത്ത് അല്പം വിശ്രമം വേണം.", "Necesito un descanso en un lugar tranquilo.", "J'ai besoin d'une pause dans un endroit calme."),
                iconKey = CardIconKey.QUIET,
                startColor = ElectricCyan,
                endColor = ElectricBlue,
                context = CommunicationContext.SCHOOL,
                category = ChildSymbolCategory.HEALTH_COMFORT
            ),
            CommunicationCardItem(
                id = "ctx_school_lunch",
                label = MultilingualText("Help with lunchbox", "లంచ్ బాక్స్ తెరవండి", "लंचबॉक्स खोलने में मदद", "ಲಂಚ್ ಬಾಕ್ಸ್ ತೆಗೆಯಿರಿ", "மதிய உணவு பெட்டி உதவி", "ലഞ്ച് ബോക്സ് തുറക്കാൻ സഹായിക്കൂ", "Ayuda con mi lonchera", "Aide pour ma boîte repas"),
                spokenText = MultilingualText("Please help me open my lunchbox.", "దయచేసి నా లంచ్ బాక్స్ తెరవడంలో సహాయం చేయండి.", "कृपया मेरा लंचबॉक्स खोलने में मदद करें।", "ದಯವಿಟ್ಟು ನನ್ನ ಲಂಚ್ ಬಾಕ್ಸ್ ತೆರೆಯಲು ಸಹಾಯ ಮಾಡಿ.", "தயவுசெய்து என் உணவுப் பெட்டியைத் திறக்க உதவுங்கள்.", "ദയവായി എന്റെ ലഞ്ച് ബോക്സ് തുറക്കാൻ സഹായിക്കൂ.", "Por favor ayúdame a abrir mi lonchera.", "Aide-moi à ouvrir ma boîte repas s'il te plaît."),
                iconKey = CardIconKey.FOOD,
                startColor = SunnyAmber,
                endColor = WarmPeach,
                context = CommunicationContext.SCHOOL,
                category = ChildSymbolCategory.FOOD_DRINKS
            )
        )
        CommunicationContext.HOSPITAL -> listOf(
            CommunicationCardItem(
                id = "ctx_hosp_hurts",
                label = MultilingualText("It hurts here", "ఇక్కడ నొప్పిగా ఉంది", "यहाँ दर्द हो रहा है", "ಇಲ್ಲಿ ನೋವಾಗುತ್ತಿದೆ", "இங்கே வலிக்கிறது", "ഇവിടെ വേദനിക്കുന്നു", "Me duele aquí", "J'ai mal ici"),
                spokenText = MultilingualText("It hurts here.", "నాకు ఇక్కడ నొప్పిగా ఉంది.", "मुझे यहाँ दर्द हो रहा है।", "ನನಗೆ ಇಲ್ಲಿ ನೋವಾಗುತ್ತಿದೆ.", "எனக்கு இங்கே வலிக்கிறது.", "എനിക്ക് ഇവിടെ വേദനിക്കുന്നുണ്ട്.", "Me duele aquí.", "J'ai mal ici."),
                iconKey = CardIconKey.MEDICAL,
                startColor = SoftCoral,
                endColor = WarmRose,
                context = CommunicationContext.HOSPITAL,
                category = ChildSymbolCategory.HEALTH_COMFORT
            ),
            CommunicationCardItem(
                id = "ctx_hosp_slow",
                label = MultilingualText("Please go slowly", "దయచేసి నెమ్మదిగా చేయండి", "कृपया धीरे करें", "ದಯವಿಟ್ಟು ನಿಧಾನವಾಗಿ ಮಾಡಿ", "தயவுசெய்து மெதுவாக செய்யுங்கள்", "ദയവായി പതുക്കെ ചെയ്യൂ", "Por favor ve despacio", "Doucement s'il vous plaît"),
                spokenText = MultilingualText("Please go slowly and tell me first.", "దయచేసి నెమ్మదిగా చేయండి, ముందుగా నాకు చెప్పండి.", "कृपया धीरे करें और मुझे पहले बताएँ।", "ದಯವಿಟ್ಟು ನಿಧಾನವಾಗಿ ಮಾಡಿ, ಮೊದಲು ನನಗೆ ತಿಳಿಸಿ.", "தயவுசெய்து மெதுவாகச் செய்து எனக்கு முதலில் சொல்லுங்கள்.", "ദയവായി പതുക്കെ ചെയ്യൂ, ആദ്യം എന്നോട് പറയൂ.", "Por favor ve despacio y dime primero.", "Allez-y doucement et prévenez-moi d'abord."),
                iconKey = CardIconKey.BREAK,
                startColor = ElectricCyan,
                endColor = SoftViolet,
                context = CommunicationContext.HOSPITAL,
                category = ChildSymbolCategory.HEALTH_COMFORT
            ),
            CommunicationCardItem(
                id = "ctx_hosp_parent",
                label = MultilingualText("Hold my hand", "నా చేయి పట్టుకోండి", "मेरा हाथ पकड़ो", "ನನ್ನ ಕೈ ಹಿಡಿಯಿರಿ", "என் கையைப் பிடியுங்கள்", "എന്റെ കൈ പിടിക്കൂ", "Toma mi mano", "Tiens ma main"),
                spokenText = MultilingualText("Please stay close and hold my hand.", "దయచేసి నా దగ్గరే ఉండి నా చేయి పట్టుకోండి.", "कृपया मेरे पास रहें और मेरा हाथ पकड़ें।", "ದಯವಿಟ್ಟು ನನ್ನ ಹತ್ತಿರವಿರಿ ಮತ್ತು ನನ್ನ ಕೈ ಹಿಡಿಯಿರಿ.", "தயவுசெய்து அருகில் இருந்து என் கையைப் பிடியுங்கள்.", "ദയവായി അടുത്തു നിന്ന് എന്റെ കൈ പിടിക്കൂ.", "Quédate cerca y toma mi mano por favor.", "Reste près de moi et tiens ma main."),
                iconKey = CardIconKey.PARENT,
                startColor = RadiantPink,
                endColor = VividMagenta,
                context = CommunicationContext.HOSPITAL,
                category = ChildSymbolCategory.PEOPLE
            ),
            CommunicationCardItem(
                id = "ctx_hosp_wait",
                label = MultilingualText("Wait a moment", "ఒక నిమిషం ఆగండి", "एक मिनट रुकें", "ಒಂದು ನಿಮಿಷ ಇರಿ", "ஒரு நிமிடம் காத்திருங்கள்", "ഒരു നിമിഷം നിൽക്കൂ", "Espera un momento", "Attendez un instant"),
                spokenText = MultilingualText("Please wait a moment. I need to breathe.", "దయచేసి ఒక నిమిషం ఆగండి.", "कृपया एक मिनट रुकें, मुझे साँस लेनी है।", "ದಯವಿಟ್ಟು ಒಂದು ನಿಮಿಷ ಇರಿ.", "தயவுசெய்து ஒரு நிமிடம் பொறுங்கள்.", "ദയവായി ഒരു നിമിഷം കാത്തിരിക്കൂ.", "Espera un momento por favor.", "Attendez un moment s'il vous plaît."),
                iconKey = CardIconKey.QUIET,
                startColor = MintTeal,
                endColor = ElectricBlue,
                context = CommunicationContext.HOSPITAL,
                category = ChildSymbolCategory.HEALTH_COMFORT
            )
        )
        CommunicationContext.TRAVEL -> listOf(
            CommunicationCardItem(
                id = "ctx_travel_loud",
                label = MultilingualText("Too loud here", "ఇక్కడ శబ్దం ఎక్కువగా ఉంది", "यहाँ बहुत शोर है", "ಇಲ್ಲಿ ತುಂಬಾ ಶಬ್ದವಿದೆ", "இங்கே அதிக சத்தம்", "ഇവിടെ വലിയ ശബ്ദമാണ്", "Mucho ruido aquí", "Trop de bruit ici"),
                spokenText = MultilingualText("It is too loud here. I need my headphones.", "ఇక్కడ శబ్దం చాలా ఎక్కువగా ఉంది. నాకు హెడ్‌ఫోన్స్ కావాలి.", "यहाँ बहुत शोर है। मुझे मेरे हेडफ़ोन चाहिए।", "ಇಲ್ಲಿ ತುಂಬಾ ಶಬ್ದವಿದೆ, ನನಗೆ ಹೆಡ್‌ಫೋನ್ ಬೇಕು.", "இங்கே சத்தம் அதிகமாக உள்ளது, எனக்கு ஹெட்ஃபோன் வேண்டும்.", "ഇവിടെ ശബ്ദം കൂടുതലാണ്, എനിക്ക് ഹെഡ്‌ഫോൺ വേണം.", "Hay mucho ruido aquí. Necesito mis audífonos.", "Il y a trop de bruit ici. J'ai besoin de mon casque."),
                iconKey = CardIconKey.HEADPHONES,
                startColor = SoftViolet,
                endColor = RadiantPink,
                context = CommunicationContext.TRAVEL,
                category = ChildSymbolCategory.HEALTH_COMFORT
            ),
            CommunicationCardItem(
                id = "ctx_travel_sit",
                label = MultilingualText("I need to sit", "నేను కూర్చోవాలి", "मुझे बैठना है", "ನಾನು ಕುಳಿತುಕೊಳ್ಳಬೇಕು", "நான் உட்கார வேண்டும்", "എനിക്ക് ഇരിക്കണം", "Necesito sentarme", "J'ai besoin de m'asseoir"),
                spokenText = MultilingualText("I am tired and I need to sit down.", "నేను అలసిపోయాను, కూర్చోవాలి.", "मैं थक गया हूँ, मुझे बैठना है।", "ನನಗೆ ಸುಸ್ತಾಗಿದೆ, ಕುಳಿತುಕೊಳ್ಳಬೇಕು.", "நான் சோர்வாக இருக்கிறேன், உட்கார வேண்டும்.", "എനിക്ക് ക്ഷീണമുണ്ട്, ഇരിക്കണം.", "Estoy cansado y necesito sentarme.", "Je suis fatigué et je dois m'asseoir."),
                iconKey = CardIconKey.BREAK,
                startColor = ElectricCyan,
                endColor = MintTeal,
                context = CommunicationContext.TRAVEL,
                category = ChildSymbolCategory.HEALTH_COMFORT
            ),
            CommunicationCardItem(
                id = "ctx_travel_when",
                label = MultilingualText("How much longer?", "ఇంకా ఎంత సమయం?", "कितनी देर और?", "ಇನ್ನೆಷ್ಟು ಸಮಯ?", "இன்னும் எவ்வளவு நேரம்?", "ഇനി എത്ര നേരം?", "¿Cuánto falta?", "C'est encore long ?"),
                spokenText = MultilingualText("How much longer until we arrive?", "మనం చేరుకోవడానికి ఇంకా ఎంత సమయం పడుతుంది?", "हम पहुँचने में और कितनी देर लगेगी?", "ನಾವು ತಲುಪಲು ಇನ್ನೆಷ್ಟು ಸಮಯ ಬೇಕು?", "நாம் சேர இன்னும் எவ்வளவு நேரம் ஆகும்?", "നമ്മൾ എത്താൻ ഇനി എത്ര സമയമാകും?", "¿Cuánto tiempo falta para llegar?", "Dans combien de temps arrivons-nous ?"),
                iconKey = CardIconKey.TRAVEL,
                startColor = SunnyAmber,
                endColor = WarmPeach,
                context = CommunicationContext.TRAVEL,
                category = ChildSymbolCategory.PLACES
            ),
            CommunicationCardItem(
                id = "ctx_travel_restroom",
                label = MultilingualText("Find a restroom", "బాత్రూమ్ కావాలి", "टॉयलेट ढूँढो", "ಶೌಚಾಲಯ ಬೇಕು", "கழிவறை எங்கே", "ടോയ്‌ലറ്റ് എവിടെയാണ്", "Buscar un baño", "Trouver des toilettes"),
                spokenText = MultilingualText("We need to find a restroom soon.", "నాకు త్వరగా టాయిలెట్ కావాలి.", "हमें जल्दी टॉयलेट जाना है।", "ನನಗೆ ಬೇಗ ಶೌಚಾಲಯ ಬೇಕು.", "எனக்கு விரைவில் கழிவறைக்கு செல்ல வேண்டும்.", "എനിക്ക് വേഗം ടോയ്‌ലറ്റിൽ പോകണം.", "Necesitamos encontrar un baño pronto.", "Nous devons trouver des toilettes vite."),
                iconKey = CardIconKey.TOILET,
                startColor = EmeraldBright,
                endColor = ElectricBlue,
                context = CommunicationContext.TRAVEL,
                category = ChildSymbolCategory.PLACES
            )
        )
    }

    // Delegated extended catalog items
    val feelingsCards: List<FeelingCardItem> get() = TalkMateExtendedCatalog.feelingsCards
    val helpCards: List<HelpCardItem> get() = TalkMateExtendedCatalog.helpCards
    val sentenceWords: List<SentenceWordItem> get() = TalkMateExtendedCatalog.sentenceWords
    val defaultRoutineSeeds get() = TalkMateExtendedCatalog.defaultRoutineSeeds
    fun categoryCards(category: ChildSymbolCategory): List<CommunicationCardItem> =
        TalkMateExtendedCatalog.categoryCards(category)
}
