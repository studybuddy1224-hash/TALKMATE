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

object TalkMateExtendedCatalog {

    // All 9 Voluntary MY FEELINGS Cards (8 Languages, never auto-guesses)
    val feelingsCards: List<FeelingCardItem> = listOf(
        FeelingCardItem(
            id = "feel_happy",
            kind = FeelingKind.HAPPY,
            label = MultilingualText("Happy", "సంతోషంగా", "खुश", "ಸಂತೋಷ", "மகிழ்ச்சி", "സന്തോഷം", "Feliz", "Heureux"),
            spokenText = MultilingualText("I feel happy.", "నేను సంతోషంగా ఉన్నాను.", "मैं खुश हूँ।", "ನನಗೆ ಸಂತೋಷವಾಗಿದೆ.", "நான் மகிழ்ச்சியாக இருக்கிறேன்.", "എനിക്ക് സന്തോഷമുണ്ട്.", "Me siento feliz.", "Je me sens heureux."),
            primaryColor = SunnyAmber,
            secondaryColor = WarmPeach,
            supportiveTip = MultilingualText("It is wonderful that you feel happy!", "మీరు సంతోషంగా ఉన్నందుకు చాలా ఆనందం!", "यह बहुत अच्छा है कि आप खुश हैं!", "ನೀವು ಸಂತೋಷವಾಗಿರುವುದು ತುಂಬಾ ಒಳ್ಳೆಯದು!", "நீங்கள் மகிழ்ச்சியாக இருப்பது மிகவும் நல்லது!", "നിങ്ങൾക്ക് സന്തോഷമുണ്ടെന്നറിയുന്നതിൽ സന്തോഷം!", "¡Qué maravilla que te sientas feliz!", "C'est merveilleux que tu te sentes heureux !")
        ),
        FeelingCardItem(
            id = "feel_sad",
            kind = FeelingKind.SAD,
            label = MultilingualText("Sad", "బాధగా", "उदास", "ದುಃಖ", "சோகம்", "സങ്കടം", "Triste", "Triste"),
            spokenText = MultilingualText("I feel sad.", "నేను బాధగా ఉన్నాను.", "मैं उदास हूँ।", "ನನಗೆ ದುಃಖವಾಗಿದೆ.", "நான் சோகமாக இருக்கிறேன்.", "എനിക്ക് സങ്കടമുണ്ട്.", "Me siento triste.", "Je me sens triste."),
            primaryColor = ElectricCyan,
            secondaryColor = ElectricBlue,
            supportiveTip = MultilingualText("It is okay to feel sad. Would you like comfort?", "బాధపడటం సహజం. మీకు ఎవరైనా తోడు కావాలా?", "उदास होना ठीक है। क्या आपको किसी का साथ चाहिए?", "ದುಃಖವಾಗುವುದು ಸಹಜ. ನಿಮಗೆ ಸಾಂತ್ವನ ಬೇಕೇ?", "சோகமாக இருப்பது இயல்பு. உங்களுக்கு ஆறுதல் வேண்டுமா?", "സങ്കടം വരുന്നത് സ്വാഭാവികമാണ്. ആരെങ്കിലും കൂടെ വേണോ?", "Está bien sentirse triste. ¿Quieres un abrazo?", "C'est normal d'être triste. Veux-tu du réconfort ?")
        ),
        FeelingCardItem(
            id = "feel_angry",
            kind = FeelingKind.ANGRY,
            label = MultilingualText("Angry", "కోపంగా", "गुस्सा", "ಕೋಪ", "கோபம்", "ദേഷ്യം", "Enojado", "En colère"),
            spokenText = MultilingualText("I feel angry.", "నాకు కోపంగా ఉంది.", "मुझे गुस्सा आ रहा है।", "ನನಗೆ ಕೋಪ ಬಂದಿದೆ.", "எனக்கு கோபமாக உள்ளது.", "എനിക്ക് ദേഷ്യം വരുന്നു.", "Me siento enojado.", "Je suis en colère."),
            primaryColor = WarmRose,
            secondaryColor = SoftCoral,
            supportiveTip = MultilingualText("Thank you for telling me. Let us take slow breaths.", "చెప్పినందుకు ధన్యవాదాలు. నెమ్మదిగా ఊపిరి పీల్చుకుందాం.", "बताने के लिए धन्यवाद। आइए धीरे-धीरे साँस लें।", "ಹೇಳಿದ್ದಕ್ಕೆ ಧನ್ಯವಾದಗಳು. ನಿಧಾನವಾಗಿ ಉಸಿರಾಡೋಣ.", "சொன்னதற்கு நன்றி. மெதுவாக மூச்சு விடுவோம்.", "പറഞ്ഞതിന് നന്ദി. നമുക്ക് പതുക്കെ ശ്വാസം എടുക്കാം.", "Gracias por decirlo. Respiremos despacio.", "Merci de le dire. Respirons doucement.")
        ),
        FeelingCardItem(
            id = "feel_scared",
            kind = FeelingKind.SCARED,
            label = MultilingualText("Scared", "భయంగా", "डरा हुआ", "ಭಯ", "பயம்", "പേടി", "Asustado", "Effrayé"),
            spokenText = MultilingualText("I feel scared.", "నాకు భయంగా ఉంది.", "मुझे डर लग रहा है।", "ನನಗೆ ಭಯವಾಗುತ್ತಿದೆ.", "எனக்கு பயமாக உள்ளது.", "എനിക്ക് പേടിയാകുന്നു.", "Tengo miedo.", "J'ai peur."),
            primaryColor = SoftViolet,
            secondaryColor = RoyalViolet,
            supportiveTip = MultilingualText("You are safe here. You can ask for your parent or a quiet place.", "మీరు సురక్షితంగా ఉన్నారు. అమ్మానాన్నను పిలవవచ్చు.", "आप सुरक्षित हैं। आप मम्मी-पापा या शांत जगह माँग सकते हैं।", "ನೀವು ಇಲ್ಲಿ ಸುರಕ್ಷಿತವಾಗಿದ್ದೀರಿ.", "நீங்கள் இங்கே பாதுகாப்பாக இருக்கிறீர்கள்.", "നിങ്ങൾ ഇവിടെ സുരക്ഷിതനാണ്.", "Estás a salvo aquí.", "Tu es en sécurité ici.")
        ),
        FeelingCardItem(
            id = "feel_tired",
            kind = FeelingKind.TIRED,
            label = MultilingualText("Tired", "అలసిపోయాను", "थका हुआ", "ಸುಸ್ತು", "சோர்வு", "ക്ഷീണം", "Cansado", "Fatigué"),
            spokenText = MultilingualText("I feel tired.", "నేను అలసిపోయాను.", "मैं थक गया हूँ।", "ನನಗೆ ಸುಸ್ತಾಗಿದೆ.", "நான் சோர்வாக இருக்கிறேன்.", "എനിക്ക് ക്ഷീണമുണ്ട്.", "Estoy cansado.", "Je suis fatigué."),
            primaryColor = ElectricBlue,
            secondaryColor = SoftViolet,
            supportiveTip = MultilingualText("Rest is important. Would you like a break or sleep?", "విశ్రాంతి ముఖ్యం. మీకు కొద్దిసేపు విరామం కావాలా?", "आराम ज़रूरी है। क्या आपको थोड़ा ब्रेक चाहिए?", "ವಿಶ್ರಾಂತಿ ಮುಖ್ಯ. ನಿಮಗೆ ವಿರಾಮ ಬೇಕೇ?", "ஓய்வு முக்கியம். உங்களுக்கு ஓய்வு வேண்டுமா?", "വിശ്രമം പ്രധാനമാണ്.", "El descanso es importante.", "Le repos est important.")
        ),
        FeelingCardItem(
            id = "feel_excited",
            kind = FeelingKind.EXCITED,
            label = MultilingualText("Excited", "ఉత్సాహంగా", "उत्साहित", "ಉತ್ಸಾಹ", "உற்சாகம்", "ആവേശം", "Emocionado", "Excité"),
            spokenText = MultilingualText("I feel excited!", "నేను చాలా ఉత్సాహంగా ఉన్నాను!", "मैं बहुत उत्साहित हूँ!", "ನನಗೆ ತುಂಬಾ ಉತ್ಸಾಹವಾಗಿದೆ!", "நான் மிகவும் உற்சாகமாக இருக்கிறேன்!", "എനിക്ക് വലിയ ആവേശമുണ്ട്!", "¡Estoy emocionado!", "Je suis excité !"),
            primaryColor = RadiantPink,
            secondaryColor = VividMagenta,
            supportiveTip = MultilingualText("Yay! So much great energy!", "సూపర్! చాలా ఉత్సాహంగా ఉంది!", "वाह! कितनी अच्छी ऊर्जा है!", "ತುಂಬಾ ಒಳ್ಳೆಯ ಶಕ್ತಿ!", "சூப்பர்! அருமையான உற்சாகம்!", "അടിപൊളി! നല്ല ഉത്സാഹം!", "¡Qué buena energía!", "Quelle belle énergie !")
        ),
        FeelingCardItem(
            id = "feel_confused",
            kind = FeelingKind.CONFUSED,
            label = MultilingualText("Confused", "గందరగోళంగా", "उलझन में", "ಗೊಂದಲ", "குழப்பம்", "ആശയക്കുഴപ്പം", "Confundido", "Confus"),
            spokenText = MultilingualText("I feel confused.", "నాకు అర్థం కావడం లేదు.", "मुझे समझ नहीं आ रहा है।", "ನನಗೆ ಗೊಂದಲವಾಗಿದೆ.", "எனக்கு குழப்பமாக உள்ளது.", "എനിക്ക് മനസ്സിലാകുന്നില്ല.", "Estoy confundido.", "Je suis confus."),
            primaryColor = MintTeal,
            secondaryColor = ElectricCyan,
            supportiveTip = MultilingualText("It is always okay to ask for help or go slower.", "సహాయం అడగడం ఎప్పుడూ మంచిదే.", "मदद माँगना या धीरे चलना हमेशा ठीक है।", "ಸಹಾಯ ಕೇಳುವುದು ಯಾವಾಗಲೂ ಸರಿ.", "உதவி கேட்பது எப்போதும் சரிதான்.", "സഹായം ചോദിക്കുന്നത് എപ്പോഴും നല്ലതാണ്.", "Siempre está bien pedir ayuda.", "Il est toujours bien de demander de l'aide.")
        ),
        FeelingCardItem(
            id = "feel_uncomfortable",
            kind = FeelingKind.UNCOMFORTABLE,
            label = MultilingualText("Uncomfortable", "అసౌకర్యంగా", "असहज", "ಅಹಿತಕರ", "சங்கடம்", "അസ്വസ്ഥത", "Incómodo", "Mal à l'aise"),
            spokenText = MultilingualText("I feel uncomfortable.", "నాకు అసౌకర్యంగా ఉంది.", "मुझे असहज लग रहा है।", "ನನಗೆ ಅಹಿತಕರ ಎನಿಸುತ್ತಿದೆ.", "எனக்கு அசௌகரியமாக உள்ளது.", "എനിക്ക് അസ്വസ്ഥത തോന്നുന്നു.", "Me siento incómodo.", "Je me sens mal à l'aise."),
            primaryColor = WarmPeach,
            secondaryColor = SoftCoral,
            supportiveTip = MultilingualText("Let us change what is bothering you right away.", "మీకు ఇబ్బంది కలిగించే దానిని వెంటనే మారుద్దాం.", "चलिए जो चीज़ परेशान कर रही है उसे बदलते हैं।", "ನಿಮಗೆ ತೊಂದರೆಯಾಗುತ್ತಿರುವುದನ್ನು ತಕ್ಷಣ ಬದಲಾಯಿಸೋಣ.", "உங்களுக்கு சிரமம் தருவதை உடனே மாற்றுவோம்.", "നിങ്ങൾക്ക് ബുദ്ധിമുട്ടുണ്ടാക്കുന്നത് നമുക്ക് മാറ്റാം.", "Cambiemos lo que te molesta ahora.", "Changeons ce qui te dérange tout de suite.")
        ),
        FeelingCardItem(
            id = "feel_dont_know",
            kind = FeelingKind.DONT_KNOW,
            label = MultilingualText("I Don't Know", "నాకు తెలియదు", "मुझे पता नहीं", "ನನಗೆ ಗೊತ್ತಿಲ್ಲ", "எனக்குத் தெரியாது", "എനിക്കറിയില്ല", "No lo sé", "Je ne sais pas"),
            spokenText = MultilingualText("I don't know how I feel right now.", "ఇప్పుడు నాకు ఎలా అనిపిస్తుందో తెలియదు.", "मुझे अभी पता नहीं कि मैं कैसा महसूस कर रहा हूँ।", "ಈಗ ನನಗೆ ಹೇಗೆ ಅನಿಸುತ್ತಿದೆ ಎಂದು ಗೊತ್ತಿಲ್ಲ.", "இப்போது எனக்கு எப்படி இருக்கிறது என்று தெரியவில்லை.", "ഇപ്പോൾ എനിക്ക് എങ്ങനെയാണ് തോന്നുന്നതെന്ന് അറിയില്ല.", "No sé cómo me siento ahora.", "Je ne sais pas comment je me sens maintenant."),
            primaryColor = SoftPeriwinkle,
            secondaryColor = ElectricBlue,
            supportiveTip = MultilingualText("That is completely okay. Take all the time you need.", "అది పూర్తిగా సరైనదే. మీకు కావలసినంత సమయం తీసుకోండి.", "यह बिल्कुल ठीक है। आप जितना चाहें समय लें।", "ಅದು ಸಂಪೂರ್ಣವಾಗಿ ಸರಿ. ಬೇಕಾದಷ್ಟು ಸಮಯ ತೆಗೆದುಕೊಳ್ಳಿ.", "அது முற்றிலும் சரி. தேவையான நேரத்தை எடுத்துக்கொள்ளுங்கள்.", "അത് സാരമില്ല. ആവശ്യമുള്ളത്ര സമയം എടുക്കൂ.", "Está completamente bien. Tómate tu tiempo.", "C'est tout à fait normal. Prends ton temps.")
        )
    )

    // All 6 I NEED HELP Cards (8 Languages)
    val helpCards: List<HelpCardItem> = listOf(
        HelpCardItem(
            id = "help_me",
            label = MultilingualText("Help Me", "నాకు సహాయం చేయండి", "मेरी मदद करो", "ನನಗೆ ಸಹಾಯ ಮಾಡಿ", "எனக்கு உதவுங்கள்", "എന്നെ സഹായിക്കൂ", "Ayúdame", "Aidez-moi"),
            spokenText = MultilingualText("Help me, please.", "దయచేసి నాకు సహాయం చేయండి.", "कृपया मेरी मदद करें।", "ದಯವಿಟ್ಟು ನನಗೆ ಸಹಾಯ ಮಾಡಿ.", "தயவுசெய்து எனக்கு உதவுங்கள்.", "ദയവായി എന്നെ സഹായിക്കൂ.", "Ayúdame por favor.", "Aidez-moi s'il vous plaît."),
            iconKey = CardIconKey.HELP,
            startColor = WarmRose,
            endColor = SoftCoral,
            isUrgent = true
        ),
        HelpCardItem(
            id = "help_come_here",
            label = MultilingualText("Come Here", "ఇక్కడికి రండి", "यहाँ आओ", "ಇಲ್ಲಿ ಬನ್ನಿ", "இங்கே வாருங்கள்", "ഇവിടെ വരൂ", "Ven aquí", "Venez ici"),
            spokenText = MultilingualText("Please come here.", "దయచేసి ఇక్కడికి రండి.", "कृपया यहाँ आएँ।", "ದಯವಿಟ್ಟು ಇಲ್ಲಿ ಬನ್ನಿ.", "தயவுசெய்து இங்கே வாருங்கள்.", "ദയവായി ഇവിടെ വരൂ.", "Por favor ven aquí.", "Venez ici s'il vous plaît."),
            iconKey = CardIconKey.COME_HERE,
            startColor = WarmPeach,
            endColor = DeepAmber
        ),
        HelpCardItem(
            id = "help_parent",
            label = MultilingualText("I Need My Parent", "నాకు అమ్మానాన్న కావాలి", "मुझे मेरे माता-पिता चाहिए", "ನನಗೆ ನನ್ನ ಪೋಷಕರು ಬೇಕು", "எனக்கு என் பெற்றோர் வேண்டும்", "എനിക്ക് എന്റെ മാതാപിതാക്കളെ വേണം", "Necesito a mis padres", "J'ai besoin de mes parents"),
            spokenText = MultilingualText("I need my parent right now.", "నాకు వెంటనే అమ్మానాన్న కావాలి.", "मुझे अभी मेरे मम्मी-पापा चाहिए।", "ನನಗೆ ಈಗಲೇ ನನ್ನ ಪೋಷಕರು ಬೇಕು.", "எனக்கு இப்போதே என் பெற்றோர் வேண்டும்.", "എനിക്ക് ഇപ്പോൾ എന്റെ മാതാപിതാക്കളെ വേണം.", "Necesito a mis padres ahora mismo.", "J'ai besoin de mes parents maintenant."),
            iconKey = CardIconKey.PARENT,
            startColor = VividMagenta,
            endColor = RadiantPink,
            isUrgent = true
        ),
        HelpCardItem(
            id = "help_uncomfortable",
            label = MultilingualText("I Feel Uncomfortable", "నాకు అసౌకర్యంగా ఉంది", "मुझे असहज लग रहा है", "ನನಗೆ ಅಹಿತಕರ ಎನಿಸುತ್ತಿದೆ", "எனக்கு சங்கடமாக உள்ளது", "എനിക്ക് അസ്വസ്ഥത തോന്നുന്നു", "Me siento incómodo", "Je suis mal à l'aise"),
            spokenText = MultilingualText("I feel uncomfortable. Please help me.", "నాకు అసౌకర్యంగా ఉంది. దయచేసి సహాయం చేయండి.", "मुझे असहज लग रहा है। कृपया मेरी मदद करें।", "ನನಗೆ ಅಹಿತಕರ ಎನಿಸುತ್ತಿದೆ. ದಯವಿಟ್ಟು ಸಹಾಯ ಮಾಡಿ.", "எனக்கு அசௌகரியமாக உள்ளது. உதவுங்கள்.", "എനിക്ക് അസ്വസ്ഥത തോന്നുന്നു. സഹായിക്കൂ.", "Me siento incómodo. Ayúdame por favor.", "Je me sens mal à l'aise. Aidez-moi."),
            iconKey = CardIconKey.UNCOMFORTABLE,
            startColor = SoftViolet,
            endColor = RoyalViolet
        ),
        HelpCardItem(
            id = "help_medical",
            label = MultilingualText("I Need Medical Help", "నాకు వైద్య సహాయం కావాలి", "मुझे डॉक्टरी मदद चाहिए", "ನನಗೆ ವೈದ್ಯಕೀಯ ಸಹಾಯ ಬೇಕು", "எனக்கு மருத்துவ உதவி வேண்டும்", "എനിക്ക് വൈദ്യസഹായം വേണം", "Necesito ayuda médica", "J'ai besoin d'aide médicale"),
            spokenText = MultilingualText("I need medical help right away.", "నాకు వెంటనే వైద్య సహాయం కావాలి.", "मुझे तुरंत डॉक्टरी मदद चाहिए।", "ನನಗೆ ತಕ್ಷಣ ವೈದ್ಯಕೀಯ ಸಹಾಯ ಬೇಕು.", "எனக்கு உடனடியாக மருத்துவ உதவி வேண்டும்.", "എനിക്ക് ഉടൻ വൈദ്യസഹായം വേണം.", "Necesito ayuda médica ahora.", "J'ai besoin d'une aide médicale urgente."),
            iconKey = CardIconKey.MEDICAL,
            startColor = WarmRose,
            endColor = VividMagenta,
            isUrgent = true
        ),
        HelpCardItem(
            id = "help_quiet",
            label = MultilingualText("I Need a Quiet Place", "నాకు ప్రశాంతమైన చోటు కావాలి", "मुझे शांत जगह चाहिए", "ನನಗೆ ಶಾಂತ ಸ್ಥಳ ಬೇಕು", "எனக்கு அமைதியான இடம் வேண்டும்", "എനിക്ക് ശാന്തമായ സ്ഥലം വേണം", "Necesito un lugar tranquilo", "J'ai besoin d'un endroit calme"),
            spokenText = MultilingualText("It is too much right now. I need a quiet place.", "నాకు ప్రశాంతమైన చోటు కావాలి.", "मुझे अभी एक शांत जगह चाहिए।", "ನನಗೆ ಈಗ ಶಾಂತವಾದ ಸ್ಥಳ ಬೇಕು.", "எனக்கு இப்போது அமைதியான இடம் வேண்டும்.", "എനിക്ക് ഇപ്പോൾ ശാന്തമായ ഒരിടം വേണം.", "Necesito un lugar tranquilo.", "J'ai besoin d'un endroit calme."),
            iconKey = CardIconKey.QUIET,
            startColor = ElectricCyan,
            endColor = ElectricBlue
        )
    )

    // Extra Category Cards across all 9 Child Navigation Categories
    fun categoryCards(category: ChildSymbolCategory): List<CommunicationCardItem> = when (category) {
        ChildSymbolCategory.FOOD_DRINKS -> listOf(
            TalkMateCatalog.coreNeedsCards[0],
            TalkMateCatalog.coreNeedsCards[1],
            TalkMateCatalog.coreNeedsCards[2],
            TalkMateCatalog.coreNeedsCards[3],
            CommunicationCardItem(
                id = "cat_food_milk",
                label = MultilingualText("Warm milk", "వేడి పాలు", "गरम दूध", "ಬಿಸಿ ಹಾಲು", "சூடான பால்", "ചൂടുള്ള പാൽ", "Leche tibia", "Lait chaud"),
                spokenText = MultilingualText("I would like milk please.", "నాకు పాలు కావాలి.", "मुझे दूध चाहिए।", "ನನಗೆ ಹಾಲು ಬೇಕು.", "எனக்கு பால் வேண்டும்.", "എനിക്ക് പാൽ വേണം.", "Quiero leche por favor.", "Je voudrais du lait s'il te plaît."),
                iconKey = CardIconKey.THIRSTY,
                startColor = ElectricCyan,
                endColor = MintTeal,
                category = ChildSymbolCategory.FOOD_DRINKS
            ),
            CommunicationCardItem(
                id = "cat_food_snack",
                label = MultilingualText("Favourite snack", "నా ఇష్టమైన స్నాక్", "पसंदीदा नाश्ता", "ಇಷ್ಟದ ತಿಂಡಿ", "பிடித்த சிற்றுண்டி", "ഇഷ്ടപ്പെട്ട പലഹാരം", "Merienda favorita", "Goûter préféré"),
                spokenText = MultilingualText("Can I have a snack?", "నాకు స్నాక్ ఇస్తారా?", "क्या मुझे नाश्ता मिल सकता है?", "ನನಗೆ ಸ್ವಲ್ಪ ತಿಂಡಿ ಸಿಗುತ್ತದೆಯೇ?", "எனக்கு சிற்றுண்டி கிடைக்குமா?", "എനിക്ക് ലഘുഭക്ഷണം തരാമോ?", "¿Puedo comer algo?", "Puis-je avoir un goûter ?"),
                iconKey = CardIconKey.BREAKFAST,
                startColor = SunnyAmber,
                endColor = DeepAmber,
                category = ChildSymbolCategory.FOOD_DRINKS
            )
        )
        ChildSymbolCategory.PEOPLE -> listOf(
            TalkMateCatalog.coreNeedsCards[7],
            CommunicationCardItem(
                id = "cat_ppl_mom",
                label = MultilingualText("Mom", "అమ్మ", "मम्मी", "ಅಮ್ಮ", "அம்மா", "അമ്മ", "Mamá", "Maman"),
                spokenText = MultilingualText("I want Mom.", "నాకు అమ్మ కావాలి.", "मुझे मम्मी चाहिए।", "ನನಗೆ ಅಮ್ಮ ಬೇಕು.", "எனக்கு அம்மா வேண்டும்.", "എനിക്ക് അമ്മയെ വേണം.", "Quiero a mamá.", "Je veux maman."),
                iconKey = CardIconKey.PARENT,
                startColor = RadiantPink,
                endColor = VividMagenta,
                category = ChildSymbolCategory.PEOPLE
            ),
            CommunicationCardItem(
                id = "cat_ppl_dad",
                label = MultilingualText("Dad", "నాన్న", "पापा", "ಅಪ್ಪ", "அப்பா", "അച്ഛൻ", "Papá", "Papa"),
                spokenText = MultilingualText("I want Dad.", "నాకు నాన్న కావాలి.", "मुझे पापा चाहिए।", "ನನಗೆ ಅಪ್ಪ ಬೇಕು.", "எனக்கு அப்பா வேண்டும்.", "എനിക്ക് അച്ഛനെ വേണം.", "Quiero a papá.", "Je veux papa."),
                iconKey = CardIconKey.FAMILY,
                startColor = ElectricBlue,
                endColor = RoyalViolet,
                category = ChildSymbolCategory.PEOPLE
            ),
            CommunicationCardItem(
                id = "cat_ppl_teacher",
                label = MultilingualText("Teacher", "టీచర్", "टीचर", "ಶಿಕ್ಷಕರು", "ஆசிரியர்", "ടീച്ചർ", "Maestro", "Enseignant"),
                spokenText = MultilingualText("I need my teacher.", "నాకు టీచర్ కావాలి.", "मुझे टीचर चाहिए।", "ನನಗೆ ಟೀಚರ್ ಬೇಕು.", "எனக்கு ஆசிரியர் வேண்டும்.", "എനിക്ക് ടീച്ചറെ വേണം.", "Necesito a mi maestro.", "J'ai besoin de mon enseignant."),
                iconKey = CardIconKey.SCHOOL,
                startColor = SoftViolet,
                endColor = RoyalViolet,
                category = ChildSymbolCategory.PEOPLE
            ),
            CommunicationCardItem(
                id = "cat_ppl_friend",
                label = MultilingualText("Friend", "స్నేహితుడు", "दोस्त", "ಗೆಳೆಯ", "நண்பர்", "സുഹൃത്ത്", "Amigo", "Ami"),
                spokenText = MultilingualText("I want to see my friend.", "నేను నా స్నేహితుడిని కలవాలి.", "मैं अपने दोस्त से मिलना चाहता हूँ।", "ನಾನು ನನ್ನ ಗೆಳೆಯನನ್ನು ನೋಡಬೇಕು.", "நான் என் நண்பரைப் பார்க்க வேண்டும்.", "എനിക്ക് എന്റെ സുഹൃത്തിനെ കാണണം.", "Quiero ver a mi amigo.", "Je veux voir mon ami."),
                iconKey = CardIconKey.FRIENDS,
                startColor = MintTeal,
                endColor = ElectricCyan,
                category = ChildSymbolCategory.PEOPLE
            )
        )
        ChildSymbolCategory.ACTIVITIES -> listOf(
            TalkMateCatalog.coreNeedsCards[4],
            CommunicationCardItem(
                id = "cat_act_music",
                label = MultilingualText("Listen to music", "పాటలు వినాలి", "संगीत सुनना है", "ಸಂಗೀತ ಕೇಳಬೇಕು", "பாடல் கேட்க வேண்டும்", "പാട്ട് കേൾക്കണം", "Escuchar música", "Écouter de la musique"),
                spokenText = MultilingualText("I want to listen to music.", "నేను పాటలు వినాలనుకుంటున్నాను.", "मैं संगीत सुनना चाहता हूँ।", "ನನಗೆ ಸಂಗೀತ ಕೇಳಬೇಕು.", "நான் இசை கேட்க வேண்டும்.", "എനിക്ക് പാട്ട് കേൾക്കണം.", "Quiero escuchar música.", "Je veux écouter de la musique."),
                iconKey = CardIconKey.MUSIC,
                startColor = ElectricCyan,
                endColor = SoftViolet,
                category = ChildSymbolCategory.ACTIVITIES
            ),
            CommunicationCardItem(
                id = "cat_act_book",
                label = MultilingualText("Read a book", "పుస్తకం చదవాలి", "किताब पढ़नी है", "ಪುಸ್ತಕ ಓದಬೇಕು", "புத்தகம் படிக்க வேண்டும்", "പുസ്തകം വായിക്കണം", "Leer un libro", "Lire un livre"),
                spokenText = MultilingualText("I want to read a book.", "నేను పుస్తకం చదవాలి.", "मैं किताब पढ़ना चाहता हूँ।", "ನಾನು ಪುಸ್ತಕ ಓದಬೇಕು.", "நான் புத்தகம் படிக்க வேண்டும்.", "എനിക്ക് പുസ്തകം വായിക്കണം.", "Quiero leer un libro.", "Je veux lire un livre."),
                iconKey = CardIconKey.BOOK,
                startColor = MintTeal,
                endColor = EmeraldSuccess,
                category = ChildSymbolCategory.ACTIVITIES
            ),
            CommunicationCardItem(
                id = "cat_act_draw",
                label = MultilingualText("Draw & colour", "బొమ్మ గీయాలి", "चित्र बनाना है", "ಚಿತ್ರ ಬಿಡಿಸಬೇಕು", "படம் வரைய வேண்டும்", "ചിത്രം വരയ്ക്കണം", "Dibujar", "Dessiner"),
                spokenText = MultilingualText("I want to draw and colour.", "నేను బొమ్మ గీయాలనుకుంటున్నాను.", "मैं चित्र बनाना चाहता हूँ।", "ನಾನು ಚಿತ್ರ ಬಿಡಿಸಬೇಕು.", "நான் படம் வரைய வேண்டும்.", "എനിക്ക് ചിത്രം വരയ്ക്കണം.", "Quiero dibujar y pintar.", "Je veux dessiner et colorier."),
                iconKey = CardIconKey.STAR,
                startColor = SunnyAmber,
                endColor = RadiantPink,
                category = ChildSymbolCategory.ACTIVITIES
            )
        )
        ChildSymbolCategory.PLACES -> listOf(
            TalkMateCatalog.coreNeedsCards[9],
            CommunicationCardItem(
                id = "cat_place_home",
                label = MultilingualText("Go home", "ఇంటికి వెళ్లాలి", "घर जाना है", "ಮನೆಗೆ ಹೋಗಬೇಕು", "வீட்டிற்கு செல்ல வேண்டும்", "വീട്ടിൽ പോകണം", "Ir a casa", "Rentrer à la maison"),
                spokenText = MultilingualText("I want to go home.", "నేను ఇంటికి వెళ్లాలనుకుంటున్నాను.", "मुझे घर जाना है।", "ನನಗೆ ಮನೆಗೆ ಹೋಗಬೇಕು.", "நான் வீட்டிற்கு செல்ல வேண்டும்.", "എനിക്ക് വീട്ടിൽ പോകണം.", "Quiero ir a casa.", "Je veux rentrer à la maison."),
                iconKey = CardIconKey.HOME,
                startColor = ElectricCyan,
                endColor = ElectricBlue,
                category = ChildSymbolCategory.PLACES
            ),
            CommunicationCardItem(
                id = "cat_place_school",
                label = MultilingualText("School", "పాఠశాల", "स्कूल", "ಶಾಲೆ", "பள்ளி", "സ്കൂൾ", "Escuela", "École"),
                spokenText = MultilingualText("I am going to school.", "నేను స్కూల్‌కు వెళ్తున్నాను.", "मैं स्कूल जा रहा हूँ।", "ನಾನು ಶಾಲೆಗೆ ಹೋಗುತ್ತಿದ್ದೇನೆ.", "நான் பள்ளிக்குச் செல்கிறேன்.", "ഞാൻ സ്കൂളിലേക്ക് പോകുന്നു.", "Voy a la escuela.", "Je vais à l'école."),
                iconKey = CardIconKey.SCHOOL,
                startColor = SoftViolet,
                endColor = RoyalViolet,
                category = ChildSymbolCategory.PLACES
            ),
            CommunicationCardItem(
                id = "cat_place_park",
                label = MultilingualText("Park", "పార్క్", "पार्क", "ಪಾರ್ಕ್", "பூங்கா", "പാർക്ക്", "Parque", "Parc"),
                spokenText = MultilingualText("I want to go to the park.", "నేను పార్కుకు వెళ్లాలనుకుంటున్నాను.", "मुझे पार्क जाना है।", "ನನಗೆ ಪಾರ್ಕ್‌ಗೆ ಹೋಗಬೇಕು.", "நான் பூங்காவிற்குச் செல்ல வேண்டும்.", "എനിക്ക് പാർക്കിൽ പോകണം.", "Quiero ir al parque.", "Je veux aller au parc."),
                iconKey = CardIconKey.OUTSIDE,
                startColor = EmeraldBright,
                endColor = EmeraldSuccess,
                category = ChildSymbolCategory.PLACES
            )
        )
        ChildSymbolCategory.HEALTH_COMFORT -> listOf(
            TalkMateCatalog.coreNeedsCards[5],
            TalkMateCatalog.coreNeedsCards[6],
            TalkMateCatalog.coreNeedsCards[8],
            CommunicationCardItem(
                id = "cat_hc_loud",
                label = MultilingualText("Too loud", "శబ్దం ఎక్కువగా ఉంది", "बहुत शोर है", "ತುಂಬಾ ಶಬ್ದ", "அதிக சத்தம்", "വലിയ ശബ്ദം", "Muy ruidoso", "Trop bruyant"),
                spokenText = MultilingualText("It is too loud. Please lower the sound.", "ఇక్కడ శబ్దం ఎక్కువగా ఉంది.", "यहाँ बहुत शोर है।", "ಇಲ್ಲಿ ತುಂಬಾ ಶಬ್ದವಿದೆ.", "இங்கே சத்தம் அதிகமாக உள்ளது.", "ഇവിടെ വലിയ ശബ്ദമാണ്.", "Hay mucho ruido.", "C'est trop bruyant."),
                iconKey = CardIconKey.HEADPHONES,
                startColor = SoftCoral,
                endColor = WarmRose,
                category = ChildSymbolCategory.HEALTH_COMFORT
            ),
            CommunicationCardItem(
                id = "cat_hc_hurt",
                label = MultilingualText("Something hurts", "నాకు నొప్పిగా ఉంది", "दर्द हो रहा है", "ನೋವಾಗುತ್ತಿದೆ", "வலிக்கிறது", "വേദനിക്കുന്നു", "Me duele algo", "J'ai mal"),
                spokenText = MultilingualText("Something hurts. Please check.", "నాకు నొప్పిగా ఉంది, చూడండి.", "मुझे दर्द हो रहा है।", "ನನಗೆ ನೋವಾಗುತ್ತಿದೆ.", "எனக்கு வலிக்கிறது.", "എനിക്ക് വേദനിക്കുന്നു.", "Me duele algo.", "Quelque chose me fait mal."),
                iconKey = CardIconKey.MEDICAL,
                startColor = WarmRose,
                endColor = VividMagenta,
                category = ChildSymbolCategory.HEALTH_COMFORT
            )
        )
        ChildSymbolCategory.NEEDS_WANTS -> TalkMateCatalog.coreNeedsCards
        ChildSymbolCategory.FEELINGS -> feelingsCards.map {
            CommunicationCardItem(
                id = it.id,
                label = it.label,
                spokenText = it.spokenText,
                iconKey = CardIconKey.HEART,
                startColor = it.primaryColor,
                endColor = it.secondaryColor,
                category = ChildSymbolCategory.FEELINGS
            )
        }
        ChildSymbolCategory.CUSTOM_SYMBOLS -> emptyList()
    }

    // Sentence Builder Core Word Bank in all 8 languages
    val sentenceWords: List<SentenceWordItem> = listOf(
        // PEOPLE
        SentenceWordItem("w_i", SentenceCategory.PEOPLE, MultilingualText("I", "నేను", "मैं", "ನಾನು", "நான்", "ഞാൻ", "YO", "JE"), CardIconKey.PERSON),
        SentenceWordItem("w_you", SentenceCategory.PEOPLE, MultilingualText("YOU", "నువ్వు", "तुम", "ನೀವು", "நீங்கள்", "നിങ്ങൾ", "TÚ", "TU"), CardIconKey.FRIENDS),
        SentenceWordItem("w_mom", SentenceCategory.PEOPLE, MultilingualText("MOM", "అమ్మ", "मम्मी", "ಅಮ್ಮ", "அம்மா", "അമ്മ", "MAMÁ", "MAMAN"), CardIconKey.PARENT),
        SentenceWordItem("w_dad", SentenceCategory.PEOPLE, MultilingualText("DAD", "నాన్న", "पापा", "ಅಪ್ಪ", "அப்பா", "അച്ഛൻ", "PAPÁ", "PAPA"), CardIconKey.FAMILY),
        SentenceWordItem("w_teacher", SentenceCategory.PEOPLE, MultilingualText("TEACHER", "టీచర్", "टीचर", "ಟೀಚರ್", "ஆசிரியர்", "ടീച്ചർ", "MAESTRO", "PROF"), CardIconKey.SCHOOL),
        SentenceWordItem("w_friend", SentenceCategory.PEOPLE, MultilingualText("FRIEND", "స్నేహితుడు", "दोस्त", "ಗೆಳೆಯ", "நண்பர்", "സുഹൃത്ത്", "AMIGO", "AMI"), CardIconKey.FRIENDS),
        SentenceWordItem("w_doctor", SentenceCategory.PEOPLE, MultilingualText("DOCTOR", "డాక్టర్", "डॉक्टर", "ಡಾಕ್ಟರ್", "மருத்துவர்", "ഡോക്ടർ", "DOCTOR", "MÉDECIN"), CardIconKey.MEDICAL),
        SentenceWordItem("w_we", SentenceCategory.PEOPLE, MultilingualText("WE", "మనం", "हम", "ನಾವು", "நாம்", "നമ്മൾ", "NOSOTROS", "NOUS"), CardIconKey.FAMILY),

        // ACTIONS
        SentenceWordItem("w_want", SentenceCategory.ACTIONS, MultilingualText("WANT", "కావాలి", "चाहिए", "ಬೇಕು", "வேண்டும்", "വേണം", "QUIERO", "VEUX"), CardIconKey.STAR),
        SentenceWordItem("w_need", SentenceCategory.ACTIONS, MultilingualText("NEED", "అవసరం", "ज़रूरत", "ಅಗತ್ಯ", "தேவை", "ആവശ്യമാണ്", "NECESITO", "BESOIN DE"), CardIconKey.HELP),
        SentenceWordItem("w_like", SentenceCategory.ACTIONS, MultilingualText("LIKE", "ఇష్టం", "पसंद", "ಇಷ್ಟ", "பிடிக்கும்", "ഇഷ്ടമാണ്", "ME GUSTA", "AIME"), CardIconKey.HEART),
        SentenceWordItem("w_dont_want", SentenceCategory.ACTIONS, MultilingualText("DON'T WANT", "వద్దు", "नहीं चाहिए", "ಬೇಡ", "வேண்டாம்", "വേണ്ട", "NO QUIERO", "NE VEUX PAS"), CardIconKey.BREAK),
        SentenceWordItem("w_eat", SentenceCategory.ACTIONS, MultilingualText("EAT", "తినాలి", "खाना", "ತಿನ್ನು", "சாப்பிடு", "തിന്നുക", "COMER", "MANGER"), CardIconKey.FOOD),
        SentenceWordItem("w_drink", SentenceCategory.ACTIONS, MultilingualText("DRINK", "తాగాలి", "पीना", "ಕುಡಿ", "குடி", "കുടിക്കുക", "BEBER", "BOIRE"), CardIconKey.WATER),
        SentenceWordItem("w_play", SentenceCategory.ACTIONS, MultilingualText("PLAY", "ఆడాలి", "खेलना", "ಆಡು", "விளையாடு", "കളിക്കുക", "JUGAR", "JOUER"), CardIconKey.PLAY),
        SentenceWordItem("w_go", SentenceCategory.ACTIONS, MultilingualText("GO", "వెళ్లాలి", "जाना", "ಹೋಗು", "போ", "പോകുക", "IR", "ALLER"), CardIconKey.OUTSIDE),
        SentenceWordItem("w_help", SentenceCategory.ACTIONS, MultilingualText("HELP", "సహాయం", "मदद", "ಸಹಾಯ", "உதவி", "സഹായം", "AYUDA", "AIDE"), CardIconKey.HELP),
        SentenceWordItem("w_stop", SentenceCategory.ACTIONS, MultilingualText("STOP", "ఆపు", "रुको", "ನಿಲ್ಲಿಸು", "நிறுத்து", "നിർത്തുക", "PARA", "STOP"), CardIconKey.QUIET),
        SentenceWordItem("w_sleep", SentenceCategory.ACTIONS, MultilingualText("SLEEP", "నిద్ర", "सोना", "ಮಲಗು", "தூங்கு", "ഉറങ്ങുക", "DORMIR", "DORMIR"), CardIconKey.SLEEP),

        // OBJECTS
        SentenceWordItem("w_water", SentenceCategory.OBJECTS, MultilingualText("WATER", "నీళ్లు", "पानी", "ನೀರು", "தண்ணீர்", "വെള്ളം", "AGUA", "EAU"), CardIconKey.WATER),
        SentenceWordItem("w_food", SentenceCategory.OBJECTS, MultilingualText("FOOD", "ఆహారం", "खाना", "ಆಹಾರ", "உணவு", "ഭക്ഷണം", "COMIDA", "REPAS"), CardIconKey.FOOD),
        SentenceWordItem("w_toy", SentenceCategory.OBJECTS, MultilingualText("TOY", "బొమ్మ", "खिलौना", "ಆಟಿಕೆ", "பொம்மை", "കളിപ്പാട്ടം", "JUGUETE", "JOUET"), CardIconKey.TOY),
        SentenceWordItem("w_book", SentenceCategory.OBJECTS, MultilingualText("BOOK", "పుస్తకం", "किताब", "ಪುಸ್ತಕ", "புத்தகம்", "പുസ്തകം", "LIBRO", "LIVRE"), CardIconKey.BOOK),
        SentenceWordItem("w_music", SentenceCategory.OBJECTS, MultilingualText("MUSIC", "సంగీతం", "संगीत", "ಸಂಗೀತ", "இசை", "സംഗീതം", "MÚSICA", "MUSIQUE"), CardIconKey.MUSIC),
        SentenceWordItem("w_headphones", SentenceCategory.OBJECTS, MultilingualText("HEADPHONES", "హెడ్‌ఫోన్స్", "हेडफ़ोन", "ಹೆಡ್‌ಫೋನ್", "ஹெட்ஃபோன்", "ഹെഡ്‌ഫോൺ", "AUDÍFONOS", "CASQUE"), CardIconKey.HEADPHONES),
        SentenceWordItem("w_snack", SentenceCategory.OBJECTS, MultilingualText("SNACK", "స్నాక్", "नाश्ता", "ತಿಂಡಿ", "சிற்றுண்டி", "പലഹാരം", "MERIENDA", "GOÛTER"), CardIconKey.HUNGRY),
        SentenceWordItem("w_milk", SentenceCategory.OBJECTS, MultilingualText("MILK", "పాలు", "दूध", "ಹಾಲು", "பால்", "പാൽ", "LECHE", "LAIT"), CardIconKey.THIRSTY),

        // PLACES
        SentenceWordItem("w_home", SentenceCategory.PLACES, MultilingualText("HOME", "ఇల్లు", "घर", "ಮನೆ", "வீடு", "വീട്", "CASA", "MAISON"), CardIconKey.HOME),
        SentenceWordItem("w_school", SentenceCategory.PLACES, MultilingualText("SCHOOL", "పాఠశాల", "स्कूल", "ಶಾಲೆ", "பள்ளி", "സ്കൂൾ", "ESCUELA", "ÉCOLE"), CardIconKey.SCHOOL),
        SentenceWordItem("w_outside", SentenceCategory.PLACES, MultilingualText("OUTSIDE", "బయట", "बाहर", "ಹೊರಗೆ", "வெளியே", "പുറത്ത്", "AFUERA", "DEHORS"), CardIconKey.OUTSIDE),
        SentenceWordItem("w_toilet", SentenceCategory.PLACES, MultilingualText("TOILET", "టాయిలెట్", "टॉयलेट", "ಶೌಚಾಲಯ", "கழிவறை", "ടോയ്‌ലറ്റ്", "BAÑO", "TOILETTES"), CardIconKey.TOILET),
        SentenceWordItem("w_quiet_place", SentenceCategory.PLACES, MultilingualText("QUIET PLACE", "శాంతమైన చోటు", "शांत जगह", "ಶಾಂತ ಸ್ಥಳ", "அமைதியான இடம்", "ശാന്തമായ സ്ഥലം", "LUGAR TRANQUILO", "ENDROIT CALME"), CardIconKey.QUIET),
        SentenceWordItem("w_park", SentenceCategory.PLACES, MultilingualText("PARK", "పార్క్", "पार्क", "ಪಾರ್ಕ್", "பூங்கா", "പാർക്ക്", "PARQUE", "PARC"), CardIconKey.PLAY),
        SentenceWordItem("w_bed", SentenceCategory.PLACES, MultilingualText("BED", "మంచం", "बिस्तर", "ಹಾಸಿಗೆ", "படுக்கை", "കിടക്ക", "CAMA", "LIT"), CardIconKey.SLEEP),

        // FEELINGS
        SentenceWordItem("w_happy", SentenceCategory.FEELINGS, MultilingualText("HAPPY", "సంతోషం", "खुश", "ಸಂತೋಷ", "மகிழ்ச்சி", "സന്തോഷം", "FELIZ", "HEUREUX"), CardIconKey.STAR),
        SentenceWordItem("w_sad", SentenceCategory.FEELINGS, MultilingualText("SAD", "బాధ", "उदास", "ದುಃಖ", "சோகம்", "സങ്കടം", "TRISTE", "TRISTE"), CardIconKey.HEART),
        SentenceWordItem("w_tired", SentenceCategory.FEELINGS, MultilingualText("TIRED", "అలసట", "थका", "ಸುಸ್ತು", "சோர்வு", "ക്ഷീണം", "CANSADO", "FATIGUÉ"), CardIconKey.SLEEP),
        SentenceWordItem("w_scared", SentenceCategory.FEELINGS, MultilingualText("SCARED", "భయం", "डरा", "ಭಯ", "பயம்", "പേടി", "ASUSTADO", "EFFRAYÉ"), CardIconKey.QUIET),
        SentenceWordItem("w_angry", SentenceCategory.FEELINGS, MultilingualText("ANGRY", "కోపం", "गुस्सा", "ಕೋಪ", "கோபம்", "ദേഷ്യം", "ENOJADO", "EN COLÈRE"), CardIconKey.UNCOMFORTABLE),
        SentenceWordItem("w_excited", SentenceCategory.FEELINGS, MultilingualText("EXCITED", "ఉత్సాహం", "उत्साहित", "ಉತ್ಸಾಹ", "உற்சாகம்", "ആവേശം", "EMOCIONADO", "EXCITÉ"), CardIconKey.PLAY),
        SentenceWordItem("w_calm", SentenceCategory.FEELINGS, MultilingualText("CALM", "శాంతం", "शांत", "ಶಾಂತ", "அமைதி", "ശാന്തത", "TRANQUILO", "CALME"), CardIconKey.BREAK),
    )

    data class RoutineSeed(
        val titleEn: String,
        val titleTe: String,
        val titleHi: String,
        val timeLabel: String,
        val iconKey: String,
        val notes: String
    )

    val defaultRoutineSeeds: List<RoutineSeed> = listOf(
        RoutineSeed("Wake Up", "నిద్ర లేవడం", "उठना", "07:00 AM", CardIconKey.WAKE_UP.key, "Stretch and greet the morning"),
        RoutineSeed("Brush Teeth", "పళ్ళు తోముకోవడం", "दाँत ब्रश करना", "07:15 AM", CardIconKey.BRUSH_TEETH.key, "2 minutes gentle brushing"),
        RoutineSeed("Breakfast", "అల్పాహారం", "नाश्ता", "07:45 AM", CardIconKey.BREAKFAST.key, "Healthy morning meal & water"),
        RoutineSeed("School", "పాఠశాల", "स्कूल", "08:30 AM", CardIconKey.SCHOOL.key, "Learning and friends time"),
        RoutineSeed("Lunch", "మధ్యాహ్న భోజనం", "दोपहर का खाना", "12:30 PM", CardIconKey.LUNCH.key, "Midday meal and rest"),
        RoutineSeed("Playtime", "ఆట సమయం", "खेलने का समय", "04:00 PM", CardIconKey.PLAY.key, "Favourite toys or park play"),
        RoutineSeed("Homework", "హోంవర్క్", "होमवर्क", "05:30 PM", CardIconKey.HOMEWORK.key, "Short study with breaks"),
        RoutineSeed("Dinner", "రాత్రి భోజనం", "रात का खाना", "07:30 PM", CardIconKey.DINNER.key, "Family dinner together"),
        RoutineSeed("Sleep", "నిద్ర", "सोना", "09:00 PM", CardIconKey.SLEEP.key, "Quiet story and cozy bedtime")
    )

    val countryCodes: List<CountryCodeOption> = listOf(
        CountryCodeOption("+91", "India", "IN"),
        CountryCodeOption("+1", "United States / Canada", "US"),
        CountryCodeOption("+44", "United Kingdom", "UK"),
        CountryCodeOption("+61", "Australia", "AU"),
        CountryCodeOption("+971", "UAE", "AE"),
        CountryCodeOption("+65", "Singapore", "SG"),
        CountryCodeOption("+33", "France", "FR"),
        CountryCodeOption("+34", "Spain", "ES"),
        CountryCodeOption("+49", "Germany", "DE"),
        CountryCodeOption("+81", "Japan", "JP")
    )

    // 6 Surveys
    val surveyCatalog: List<SurveySpec> = listOf(
        SurveySpec(
            id = "parent_satisfaction",
            title = "Parent satisfaction survey",
            prompt = "How satisfied are you with TalkMate supporting your family's daily communication?",
            choices = listOf("Very satisfied", "Satisfied", "Neutral", "Needs improvement")
        ),
        SurveySpec(
            id = "app_usability",
            title = "App usability survey",
            prompt = "How easy is it to navigate Child Mode and Parent Mode?",
            choices = listOf("Effortless", "Easy to learn", "Somewhat complex", "Confusing")
        ),
        SurveySpec(
            id = "communication_effectiveness",
            title = "Child communication effectiveness survey",
            prompt = "Has TalkMate helped your child express needs, feelings, or routines faster?",
            choices = listOf("Significant improvement", "Noticeable help", "Just starting", "Not yet")
        ),
        SurveySpec(
            id = "voice_quality",
            title = "Voice quality survey",
            prompt = "How clear and natural does spoken output sound for your child?",
            choices = listOf("Very clear", "Good clarity", "Acceptable", "Unclear accent/speed")
        ),
        SurveySpec(
            id = "accessibility",
            title = "Accessibility survey",
            prompt = "Do font sizes, button targets, themes, and calm motion settings meet sensory needs?",
            choices = listOf("Excellent sensory fit", "Works well", "Needs larger contrast", "Overstimulating")
        ),
        SurveySpec(
            id = "feature_request",
            title = "Feature request survey",
            prompt = "Which enhancement would help your child or classroom most next?",
            choices = listOf("More regional symbols", "Custom audio clips", "Visual timers", "Therapist sharing")
        )
    )

    // 6 Feedback Categories
    val feedbackCategories: List<FeedbackCategorySpec> = listOf(
        FeedbackCategorySpec("Bug report", "Bug report", "Report a crash, layout issue, or broken button"),
        FeedbackCategorySpec("Feature suggestion", "Feature suggestion", "Suggest new AAC tools or parent controls"),
        FeedbackCategorySpec("Voice quality", "Voice quality", "Share feedback on speech clarity, speed, or ElevenLabs"),
        FeedbackCategorySpec("Translation accuracy", "Translation accuracy", "Flag a better phrase in any of the 8 languages"),
        FeedbackCategorySpec("Accessibility", "Accessibility", "Suggest contrast, sensory motion, or motor target improvements"),
        FeedbackCategorySpec("General feedback", "General feedback", "Tell us anything else about your family's experience")
    )

    // All 12 Guide Videos & Help Articles
    val guideVideoTopics: List<GuideVideoTopic> = listOf(
        GuideVideoTopic(
            id = "gv_child_profile",
            title = "1. How to create a child profile",
            durationLabel = "02:15",
            category = "Profiles",
            summary = "Set up multiple child profiles with names, sensory comforts, triggers, and Communication Passports.",
            steps = listOf(
                "Open Parent Mode -> Child Profiles.",
                "Tap Add Child or edit the active profile card.",
                "Enter name, preferred nickname, communication style, comforts, and triggers.",
                "Tap Save Child Profile to sync with cloud & switch children anytime."
            ),
            transcript = "Welcome to TalkMate Child Profiles. In Parent Mode, select Child Profiles to create a dedicated profile for each child..."
        ),
        GuideVideoTopic(
            id = "gv_switch_profiles",
            title = "2. How to switch profiles safely",
            durationLabel = "01:40",
            category = "Profiles",
            summary = "Switch between Child Mode and Parent Mode with PIN protection, or swap between multiple children.",
            steps = listOf(
                "Tap the Lock icon in Child Mode and enter your 4-digit Parent PIN.",
                "Select Child Profiles to switch active child without signing out.",
                "Tap Child Mode in the top bar when handing the tablet back."
            ),
            transcript = "Profile switching lets parents switch between children seamlessly while keeping settings protected behind a 4-digit PIN..."
        ),
        GuideVideoTopic(
            id = "gv_custom_symbols",
            title = "3. How to add custom communication symbols",
            durationLabel = "02:45",
            category = "Symbols",
            summary = "Create personalized picture cards, spoken phrases, and My World family photo cards.",
            steps = listOf(
                "Open Parent Mode -> Symbols & My World.",
                "Choose a Child Category, Context Board, or Sentence Word.",
                "Enter the card label, spoken phrase, and optional translations in 8 languages.",
                "For personal photos, open My World Cards and select a photo via Photo Picker."
            ),
            transcript = "Every child has unique favourite toys, snacks, and people. Here is how to add custom symbols and My World photo cards..."
        ),
        GuideVideoTopic(
            id = "gv_elevenlabs",
            title = "4. How to configure ElevenLabs voice",
            durationLabel = "03:05",
            category = "Voice & AI",
            summary = "Connect your server proxy or session key, test voices, adjust speed/stability, and verify fallback.",
            steps = listOf(
                "Open Parent Mode -> ElevenLabs API.",
                "Enter your HTTPS backend proxy URL (recommended) or runtime session key.",
                "Tap Test Connection to fetch real voices and character quota.",
                "Choose a voice, adjust speed/stability, and tap Preview Voice. Android TTS acts as automatic fallback."
            ),
            transcript = "TalkMate supports natural AI speech via ElevenLabs when online, and automatically falls back to offline Android TTS..."
        ),
        GuideVideoTopic(
            id = "gv_languages",
            title = "5. How to change voice and text languages",
            durationLabel = "02:00",
            category = "Languages",
            summary = "Switch instantly across English, Hindi, Telugu, Kannada, Tamil, Malayalam, Spanish, and French.",
            steps = listOf(
                "Open Parent Mode -> Languages or tap the Language Bridge pill in Child Mode.",
                "Select any of the 8 supported languages.",
                "Toggle Show English Subtitles and Child Mode Language Lock as needed.",
                "Check the TTS voice pack notice if an offline regional pack needs downloading in Android Settings."
            ),
            transcript = "TalkMate speaks 8 languages with instant visual subtitles so caregivers and children share understanding..."
        ),
        GuideVideoTopic(
            id = "gv_contacts_sms",
            title = "6. How to add emergency contacts & send SMS alerts",
            durationLabel = "02:50",
            category = "Safety",
            summary = "Save trusted contacts with country codes, mark primary caregiver, configure SMS webhook, or use device SMS.",
            steps = listOf(
                "Open Parent Mode -> Emergency Contacts and add caregivers with country code & phone number.",
                "Mark one contact as Primary Emergency Contact.",
                "In SMS Notifications, configure your secure HTTPS SMS backend endpoint or use the Open SMS App fallback.",
                "Track real Pending, Sent, Delivered, or Failed statuses in Notification History."
            ),
            transcript = "Never store Twilio or SMS gateway secrets inside a mobile app. TalkMate sends authenticated requests to your backend endpoint..."
        ),
        GuideVideoTopic(
            id = "gv_sos",
            title = "7. How to use SOS emergency support",
            durationLabel = "02:20",
            category = "Safety",
            summary = "Enable Child Mode SOS with countdown cancel safeguard, custom message, and optional coarse location.",
            steps = listOf(
                "Open Parent Mode -> SOS Settings.",
                "Configure countdown duration (3–15s), default alert message, and Child Mode visibility.",
                "Optionally grant Coarse Location permission when enabling location attachment.",
                "Tapping SOS opens a clear countdown with a large Cancel SOS button before sending."
            ),
            transcript = "TalkMate SOS provides a calm, mistake-proof countdown so children or parents can trigger help or cancel safely..."
        ),
        GuideVideoTopic(
            id = "gv_sound_monitor",
            title = "8. How to use Room Sound Monitor",
            durationLabel = "02:35",
            category = "Sensory",
            summary = "Monitor live ambient decibel levels on-device without recording audio, and log sensory noise spikes.",
            steps = listOf(
                "Open Parent Mode -> Room Sound Monitor.",
                "Grant Microphone permission when prompted; no audio is ever saved or uploaded.",
                "Adjust the decibel threshold (30–110 dB) and microphone sensitivity.",
                "Review loud/sudden/continuous alerts in Alert History."
            ),
            transcript = "Sensory overload often starts with sudden loud noise. Room Sound Monitor calculates decibel RMS strictly in memory..."
        ),
        GuideVideoTopic(
            id = "gv_themes",
            title = "9. How to switch Dark Mode and Light Mode",
            durationLabel = "01:25",
            category = "Accessibility",
            summary = "Switch smoothly between Dark Mode, Light Mode, Follow System Theme, and High Contrast.",
            steps = listOf(
                "Open Parent Mode -> Theme Settings.",
                "Choose Dark Mode, Light Mode, or Follow System Theme.",
                "Enable High Contrast, Large Text, or Calm Reduced Motion for sensory comfort."
            ),
            transcript = "Every child's visual sensory needs differ. Dark Cosmic reduces glare while Aurora Light improves bright-room legibility..."
        ),
        GuideVideoTopic(
            id = "gv_surveys",
            title = "10. How to complete surveys and send feedback",
            durationLabel = "01:45",
            category = "Community",
            summary = "Share ratings across 6 surveys or attach screenshots to bug reports in Feedback Centre.",
            steps = listOf(
                "Open Parent Mode -> Surveys to select any of the 6 topics.",
                "Rate 1–5 stars, answer the multiple-choice item, and submit.",
                "Open Feedback to send categorized notes or attach an optional screenshot via Photo Picker."
            ),
            transcript = "Your family's feedback helps make TalkMate clearer, calmer, and better localized..."
        ),
        GuideVideoTopic(
            id = "gv_privacy_account",
            title = "11. Account Sign-In, Sync & Child Privacy",
            durationLabel = "02:10",
            category = "Privacy",
            summary = "Understand Google Sign-In sessions, multi-collection Firestore isolation, and data clearing.",
            steps = listOf(
                "Sign in once with Google to establish an isolated parent workspace.",
                "All child profiles, contacts, and logs are locked strictly to your authenticated account ID.",
                "Use Clear Photos or Reset All anytime in Account Settings."
            ),
            transcript = "TalkMate protects family privacy with strict per-parent cloud rules and local photo storage on device..."
        ),
        GuideVideoTopic(
            id = "gv_routines_changes",
            title = "12. Visual Daily Schedules & Change Alerts",
            durationLabel = "02:30",
            category = "Routines",
            summary = "Prepare children calmly for daily steps and unexpected schedule transitions.",
            steps = listOf(
                "Open Child Mode -> My Daily Routine to mark steps completed.",
                "Create gentle Before -> Today Instead Change Alerts for unexpected changes.",
                "Tap the banner in Child Mode so Talky reads the reassurance story aloud."
            ),
            transcript = "Predictability lowers anxiety. TalkMate's Change Alerts introduce schedule updates gently with clear visual stories..."
        )
    )
}
