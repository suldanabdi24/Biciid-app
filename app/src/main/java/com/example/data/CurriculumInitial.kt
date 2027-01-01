package com.example.data

import com.example.model.Lesson
import com.example.model.PhraseEntry
import com.example.model.WordToken

internal val initialLibyanLesson = Lesson(
    id = "l1_0",
    levelId = 1,
    order = 1,
    titleSomali = "Erayada Bilowga (Initial Libyan)",
    titleArabic = "كلمات البداية الليبية",
    description = "19 eray iyo jumladood oo aasaasi ah oo dadka Liibiyaanku isticmaalaan daqiiqad kasta.",
    teacherIntro = "Ku baro 19-kan eray ee ugu horreeya ka hor intaadan u bixin suuqa, taksiga, ama maqaaxida. Maalin kasta ayaad Tripoli ku maqli doontaa!",
    phrases = listOf(
        PhraseEntry(
            id = "p0_1",
            levelId = 1,
            lessonId = "l1_0",
            category = "Initial Libyan",
            arabicTashkeel = "حَوْشْ",
            arabicPlain = "حوش",
            transliteration = "Hōsh",
            somali = "Guri",
            literalMeaning = "House",
            teacherTip = "Liibiya gudaha guri waxaa lagu yiraahdaa 'Hōsh' (حوش) — maaha 'bayt'. Waa erayga maalin kasta la adeegsado.",
            tokens = listOf(WordToken("حوش", "Hōsh", "Guri", "House • noun"))
        ),
        PhraseEntry(
            id = "p0_2",
            levelId = 1,
            lessonId = "l1_0",
            category = "Initial Libyan",
            arabicTashkeel = "مَحَلْ",
            arabicPlain = "محل",
            transliteration = "Maḥal",
            somali = "Dukaan",
            literalMeaning = "Shop",
            teacherTip = "Markaad dukaan raadinayso Tripoli dheh 'weyn maḥal?' (aaway dukaanku?).",
            tokens = listOf(WordToken("محل", "Maḥal", "Dukaan", "Shop • noun"))
        ),
        PhraseEntry(
            id = "p0_3",
            levelId = 1,
            lessonId = "l1_0",
            category = "Initial Libyan",
            arabicTashkeel = "دُخَانْ",
            arabicPlain = "دخان",
            transliteration = "Dukhān",
            somali = "Sigaar / tubaako (qiic)",
            literalMeaning = "Cigarettes / tobacco / smoke",
            teacherTip = "Eraygan wuxuu kaloo macno ahaan tilmaamaa qiica dabka ama baabuurta.",
            tokens = listOf(WordToken("دخان", "Dukhān", "Sigaar / tubaako", "Cigarettes / smoke • noun"))
        ),
        PhraseEntry(
            id = "p0_4",
            levelId = 1,
            lessonId = "l1_0",
            category = "Initial Libyan",
            arabicTashkeel = "شِنْ حَالَكْ؟",
            arabicPlain = "شن حالك؟",
            transliteration = "Shin ḥālak?",
            somali = "Sidee tahay?",
            literalMeaning = "How are you?",
            teacherTip = "Salaanta ugu fudud uguna caansan Tripoli! Dumarka waxaa lagu yiraahdaa 'Shin ḥālik?'.",
            tokens = listOf(
                WordToken("شن", "Shin", "sidee / maxaa", "Tripoli question word"),
                WordToken("حالك", "ḥālak", "xaalkaagu", "condition + your")
            ),
            isCognate = true,
            replyArabic = "الْحَمْدُ للهِ، بَاهِي!",
            replyPlain = "الحمد لله، باهي!",
            replyTranslit = "Alhamdulillah, bāhi!",
            replySomali = "Alxamdulillaah, waan fiicanahay!"
        ),
        PhraseEntry(
            id = "p0_5",
            levelId = 1,
            lessonId = "l1_0",
            category = "Initial Libyan",
            arabicTashkeel = "شِنْ الْجَوّ؟",
            arabicPlain = "شن الجو؟",
            transliteration = "Shin el-jaw?",
            somali = "Maxaa cusub?",
            literalMeaning = "What's up?",
            teacherTip = "Jawaabta ugu caansan ee dhallinyarada Tripoli waa 'el-jaw tamaam' ama 'miyya miyya'.",
            tokens = listOf(
                WordToken("شن", "Shin", "maxaa", "what"),
                WordToken("الجو", "el-jaw", "jawiga", "atmosphere / vibe")
            ),
            replyArabic = "مِيَّهْ مِيَّهْ، كُلَّهْ تْمَامْ!",
            replyPlain = "مية مية، كله تمام!",
            replyTranslit = "Miyya miyya, kul-ha tamaam!",
            replySomali = "Boqolkiiba boqol, wax walba waa wanaag!"
        ),
        PhraseEntry(
            id = "p0_6",
            levelId = 1,
            lessonId = "l1_0",
            category = "Initial Libyan",
            arabicTashkeel = "شِنْ أُمُورَكْ؟",
            arabicPlain = "شن أمورك؟",
            transliteration = "Shin umūrak?",
            somali = "Sidee wax yihiin?",
            literalMeaning = "How are things?",
            teacherTip = "Erayga 'umūr' wuxuu la mid yahay 'arrimo/umuuro' ee Soomaaliga!",
            tokens = listOf(
                WordToken("شن", "Shin", "sidee", "how / what"),
                WordToken("أمورك", "umūrak", "arrimahaagu", "matters + your")
            ),
            isCognate = true,
            replyArabic = "تْمَامْ الْحَمْدُ للهِ، وَانْتَ؟",
            replyPlain = "تمام الحمد لله، وانت؟",
            replyTranslit = "Tamām alhamdulillah, w-inta?",
            replySomali = "Waa wanaag Alxamdulillaah, adiguna?"
        ),
        PhraseEntry(
            id = "p0_7",
            levelId = 1,
            lessonId = "l1_0",
            category = "Initial Libyan",
            arabicTashkeel = "شِنْ اِسْمَكْ؟",
            arabicPlain = "شن اسمك؟",
            transliteration = "Shin ismak?",
            somali = "Magacaa?",
            literalMeaning = "What's your name?",
            teacherTip = "Ku jawaab: 'Anī ismī...' (magacaygu waa...). Dumarka waxaa lagu yiraahdaa 'Shin ismik?'.",
            tokens = listOf(
                WordToken("شن", "Shin", "maxaa", "what"),
                WordToken("اسمك", "ismak", "magacaagu", "name + your")
            ),
            replyArabic = "أَنِي اسْمِي ... تْشَرَّفْنَا!",
            replyPlain = "أني اسمي ... تشرفنا!",
            replyTranslit = "Anī ismī ... tsharrafna!",
            replySomali = "Magacaygu waa ... sharaf bay ii tahay!"
        ),
        PhraseEntry(
            id = "p0_8",
            levelId = 1,
            lessonId = "l1_0",
            category = "Initial Libyan",
            arabicTashkeel = "وَيْنَكْ؟",
            arabicPlain = "وينك؟",
            transliteration = "Wēnak?",
            somali = "Aaway adigu? / Xaggee joogtaa?",
            literalMeaning = "Where are you?",
            teacherTip = "Waxaa kaloo loo adeegsadaa saaxiibka oo muddo lagaa maqnaa si diirran: 'wēnak yā khūya?'!",
            tokens = listOf(
                WordToken("وينك", "Wēnak", "aaway adigu", "where + you")
            ),
            replyArabic = "أَنِي هْنِيْ، تَوَّا جَايْ!",
            replyPlain = "أني هني، توا جاي!",
            replyTranslit = "Anī hni, tawwa jāy!",
            replySomali = "Halkaan baan joogaa, hadda baan soo socdaa!"
        ),
        PhraseEntry(
            id = "p0_9",
            levelId = 1,
            lessonId = "l1_0",
            category = "Initial Libyan",
            arabicTashkeel = "شِنْ تِبِّي؟",
            arabicPlain = "شن تبي؟",
            transliteration = "Shin tibbi?",
            somali = "Maxaad rabtaa?",
            literalMeaning = "What do you want?",
            teacherTip = "Suuqleyda iyo shaqaalaha maqaaxiyaha ayaa mar kasta ku weydiin doona jumladdan!",
            tokens = listOf(
                WordToken("شن", "Shin", "maxaa", "what"),
                WordToken("تبي", "tibbi", "rabtaa", "Tripoli 'you want'")
            ),
            replyArabic = "نَبِّي طَاسَةْ شَاهِي، بَارَكَ اللهُ فِيْكْ",
            replyPlain = "نبي طاسة شاهي، بارك الله فيك",
            replyTranslit = "Nabbi ṭāsat shāhi, bārakallāhu fīk",
            replySomali = "Waxaan rabaa koob shaah ah, mahadsanid"
        ),
        PhraseEntry(
            id = "p0_10",
            levelId = 1,
            lessonId = "l1_0",
            category = "Initial Libyan",
            arabicTashkeel = "نَبِّي",
            arabicPlain = "نبي",
            transliteration = "Nabbi",
            somali = "Waan rabaa",
            literalMeaning = "I want",
            teacherTip = "Erayga furaha u ah dalbashada wax kasta! (Sidoo kale waxaa loogu dhawaaqaa 'Nibbi').",
            tokens = listOf(
                WordToken("نبي", "Nabbi", "Waan rabaa", "I want • verb")
            )
        ),
        PhraseEntry(
            id = "p0_11",
            levelId = 1,
            lessonId = "l1_0",
            category = "Initial Libyan",
            arabicTashkeel = "مَا نَبِّيشْ",
            arabicPlain = "ما نبيش",
            transliteration = "Mā nabīsh",
            somali = "Ma rabo",
            literalMeaning = "I don't want",
            teacherTip = "Xeerka diidmada Tripoli: 'mā' horay + '-sh' gadaal! 'Nabbi' → 'mā nabīsh'.",
            tokens = listOf(
                WordToken("ما", "mā", "ma", "negation start"),
                WordToken("نبيش", "nabīsh", "rabo", "I want + -sh")
            )
        ),
        PhraseEntry(
            id = "p0_12",
            levelId = 1,
            lessonId = "l1_0",
            category = "Initial Libyan",
            arabicTashkeel = "تَوَّا",
            arabicPlain = "توا",
            transliteration = "Tawwa",
            somali = "Hadda",
            literalMeaning = "Now",
            teacherTip = "Erayga ugu caansan Tripoli ee 'hadda' — laguma yiraahdo 'al-ān' hadalka caadiga ah.",
            tokens = listOf(
                WordToken("توا", "Tawwa", "Hadda", "Now • Tripoli signature")
            )
        ),
        PhraseEntry(
            id = "p0_13",
            levelId = 1,
            lessonId = "l1_0",
            category = "Initial Libyan",
            arabicTashkeel = "هَلْبَة",
            arabicPlain = "هلبة",
            transliteration = "Halba",
            somali = "Aad / badan",
            literalMeaning = "A lot / very much",
            teacherTip = "Halba (هلبة / هلبا) waa astaanta dhabta ah ee lahjadda Liibiya! Tusaale: 'shukran halba', 'ghāli halba'.",
            tokens = listOf(
                WordToken("هلبة", "Halba", "Aad / badan", "Very much • Tripoli signature")
            )
        ),
        PhraseEntry(
            id = "p0_14",
            levelId = 1,
            lessonId = "l1_0",
            category = "Initial Libyan",
            arabicTashkeel = "بَاهِي",
            arabicPlain = "باهي",
            transliteration = "Bāhi",
            somali = "Waa yahay / fiican",
            literalMeaning = "Good / okay",
            teacherTip = "Waxaa loo adeegsadaa 'haye', 'wanaagsan', ama 'waa yahay' hadalka Tripoli maalin kasta.",
            tokens = listOf(
                WordToken("باهي", "Bāhi", "Waa yahay / fiican", "Okay / good")
            )
        ),
        PhraseEntry(
            id = "p0_15",
            levelId = 1,
            lessonId = "l1_0",
            category = "Initial Libyan",
            arabicTashkeel = "مْلِيحْ",
            arabicPlain = "مليح",
            transliteration = "Mlīḥ",
            somali = "Fiican / qurux badan",
            literalMeaning = "Good / nice",
            teacherTip = "Waxaad ku ammaani kartaa qof, cunto, ama alaab: 'mlīḥ halba!' (aad bay u fiican tahay!).",
            tokens = listOf(
                WordToken("مليح", "Mlīḥ", "Fiican / qurux badan", "Good / nice")
            )
        ),
        PhraseEntry(
            id = "p0_16",
            levelId = 1,
            lessonId = "l1_0",
            category = "Initial Libyan",
            arabicTashkeel = "خَلَاصْ",
            arabicPlain = "خلاص",
            transliteration = "Khalāṣ",
            somali = "Waa ku filan tahay / dhammaatay",
            literalMeaning = "Enough / finished",
            teacherTip = "Waxaa loo adeegsadaa markaad joojinayso wax ama hawl dhammaato.",
            tokens = listOf(
                WordToken("خلاص", "Khalāṣ", "Waa ku filan / dhammaatay", "Enough / finished")
            )
        ),
        PhraseEntry(
            id = "p0_17",
            levelId = 1,
            lessonId = "l1_0",
            category = "Initial Libyan",
            arabicTashkeel = "مَا نَعْرَفْشْ",
            arabicPlain = "ما نعرفش",
            transliteration = "Mā naʿrafsh",
            somali = "Ma aqaan",
            literalMeaning = "I don't know",
            teacherTip = "Si xushmad leh u dheh: 'sāmiḥ-nī, mā naʿrafsh' (iga raali noqo, ma aqaan).",
            tokens = listOf(
                WordToken("ما", "mā", "ma", "negation start"),
                WordToken("نعرفش", "naʿrafsh", "aqaan", "I know + -sh")
            )
        ),
        PhraseEntry(
            id = "p0_18",
            levelId = 1,
            lessonId = "l1_0",
            category = "Initial Libyan",
            arabicTashkeel = "مَا فِيْشْ مُشْكِلَهْ",
            arabicPlain = "ما فيش مشكلة",
            transliteration = "Mā fīsh mushkila",
            somali = "Dhib ma laha",
            literalMeaning = "No problem",
            teacherTip = "Erayga 'mushkila' wuxuu la mid yahay 'mushkilad' ee Soomaaliga — aad bay u fududahay!",
            tokens = listOf(
                WordToken("ما فيش", "Mā fīsh", "ma jiro / ma laha", "there isn't"),
                WordToken("مشكلة", "mushkila", "dhib / mushkilad", "problem")
            ),
            isCognate = true
        ),
        PhraseEntry(
            id = "p0_19",
            levelId = 1,
            lessonId = "l1_0",
            category = "Initial Libyan",
            arabicTashkeel = "اِسْتَنَّى شْوَيَّهْ",
            arabicPlain = "استنى شوية",
            transliteration = "Istanna shwayya",
            somali = "Wax yar sug",
            literalMeaning = "Wait a little",
            teacherTip = "Jumladdan waa furaha suuqa iyo taksiga! Waxaad kaloo maqli doontaa 'istannānī' (i sug).",
            tokens = listOf(
                WordToken("استنى", "Istanna", "sug", "wait (command)"),
                WordToken("شوية", "shwayya", "wax yar", "a little")
            )
        )
    )
)
