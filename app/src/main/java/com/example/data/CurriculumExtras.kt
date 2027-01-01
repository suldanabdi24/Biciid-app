package com.example.data

import com.example.data.phrases.bank01DailyGreetings
import com.example.data.phrases.bank02ShoppingMoney
import com.example.data.phrases.bank03TaxisCity
import com.example.data.phrases.bank04FoodTeashops
import com.example.data.phrases.bank05HomeWork
import com.example.data.phrases.bank06HealthSafety
import com.example.data.phrases.bank07PeoplePhone
import com.example.data.phrases.bank08TimeWeatherClothes
import com.example.data.phrases.bank09VerbsSlang
import com.example.model.BadgeItem
import com.example.model.CognatePair
import com.example.model.DialectContrast
import com.example.model.DialogueCheckQuestion
import com.example.model.DialogueLine
import com.example.model.DialogueScenario
import com.example.model.LevelInfo
import com.example.model.LibyanReply
import com.example.model.PhraseEntry
import com.example.model.SoundRule
import com.example.model.UserProgressState

object CurriculumRepository {
    private val bankLessonsByLevel = listOf(
        bank01DailyGreetings,
        bank02ShoppingMoney,
        bank03TaxisCity,
        bank04FoodTeashops,
        bank05HomeWork,
        bank06HealthSafety,
        bank07PeoplePhone,
        bank08TimeWeatherClothes,
        bank09VerbsSlang
    ).groupBy { it.levelId }

    val levels: List<LevelInfo> = (tripoliLevels1to3 + tripoliLevels4to5).map { level ->
        val extras = bankLessonsByLevel[level.id].orEmpty()
        if (extras.isEmpty()) level else level.copy(lessons = (level.lessons + extras).sortedBy { it.order })
    }

    val allLessons by lazy { levels.flatMap { it.lessons } }

    val allPhrases: List<PhraseEntry> by lazy { allLessons.flatMap { it.phrases } }

    val categories: List<String> by lazy { listOf("All") + allPhrases.map { it.category }.distinct().sorted() }

    fun getLevel(levelId: Int): LevelInfo? = levels.firstOrNull { it.id == levelId }

    fun getLesson(lessonId: String): com.example.model.Lesson? =
        allLessons.firstOrNull { it.id == lessonId }

    fun getPhrase(phraseId: String): PhraseEntry? =
        allPhrases.firstOrNull { it.id == phraseId }

    fun getPhraseOfTheDay(epochDay: Long): PhraseEntry {
        val index = (kotlin.math.abs(epochDay) % allPhrases.size.toLong()).toInt()
        return allPhrases[index]
    }

    val soundRules: List<SoundRule> = listOf(
        SoundRule(
            id = "sr_qaf",
            arabicSymbol = "ق → G",
            title = "Hard 'G' Rule (Tripoli Signature)",
            somaliBridge = "Identical to Somali 'g' in guri or gaari!",
            explanation = "In Tripoli and Western Libya, the letter ق (Qaaf) is pronounced as a hard 'g' — never a deep 'q'.",
            exampleArabic = "قَدَّاشْ السُّوقْ قْرِيبْ؟",
            examplePlain = "قداش السوق قريب؟",
            exampleTranslit = "Gaddaash is-suug gariib?",
            exampleSomali = "Intee buu u jiraa suuqu?"
        ),
        SoundRule(
            id = "sr_negation",
            arabicSymbol = "ما ... ش",
            title = "Negation Sandwich",
            somaliBridge = "Like Somali 'ma ...-n' wrapping the verb.",
            explanation = "Put 'ma' before any verb and attach '-sh' at the very end to say 'not / don't / didn't'.",
            exampleArabic = "مَا نْعْرِفْشْ / مَا نْفْهَمْشْ",
            examplePlain = "ما نعرفش، ما نفهمش",
            exampleTranslit = "Ma na‘rif-sh / Ma nifham-sh",
            exampleSomali = "Ma aqaan / Ma fahmo"
        ),
        SoundRule(
            id = "sr_verb_n",
            arabicSymbol = "نـ / نـ...ـو",
            title = "I vs We Verb Prefix",
            somaliBridge = "Super predictable pattern across all Tripoli verbs.",
            explanation = "Unlike Eastern dialects, Tripoli uses 'n-' for 'I' and adds '-u' at the end for 'we'.",
            exampleArabic = "نِمْشِي / نِمْشُو",
            examplePlain = "نمشي، نمشو",
            exampleTranslit = "Nimshi (I go) / Nimshu (we go)",
            exampleSomali = "Waan tagaa / Waan tagnaa"
        ),
        SoundRule(
            id = "sr_future",
            arabicSymbol = "بـ + فعل",
            title = "Easy Future Prefix",
            somaliBridge = "Shortcut for Somali 'doonaa' (will).",
            explanation = "Attach 'b-' right before the present verb to turn it into future tense immediately.",
            exampleArabic = "بِنْقُوْلَّكْ / بِنْمْشِي",
            examplePlain = "بنقولك، بنمشي",
            exampleTranslit = "B-nguul-lak / B-nimshi",
            exampleSomali = "Waan kuu sheegi doonaa / Waan aadi doonaa"
        ),
        SoundRule(
            id = "sr_ayn_haa",
            arabicSymbol = "ع / ح",
            title = "Throat Letters (Easy for Somalis!)",
            somaliBridge = "Exact match for Somali 'c' (calool) and 'x' (xabad).",
            explanation = "Good news: Somali speakers already pronounce Arabic ع (c) and ح (x) effortlessly from childhood!",
            exampleArabic = "عَنْدِي صَبَاحْ الْخَيْرْ",
            examplePlain = "عندي صباح الخير",
            exampleTranslit = "‘Andi sabaah il-kheyr",
            exampleSomali = "Waxaan haystaa subax wanaagsan"
        ),
        SoundRule(
            id = "sr_kh_gh",
            arabicSymbol = "خ / غ",
            title = "Soft Scraping Consonants",
            somaliBridge = "خ matches Somali 'kh' (khamiis); غ is a gentle rolled 'gh'.",
            explanation = "Use خ for words like 'kheyr' (good) and 'khubza' (bread), and غ for 'ghaali' (expensive) and 'ghudwa' (tomorrow).",
            exampleArabic = "خُبْزَهْ غَالِيَهْ",
            examplePlain = "خبزه غاليه",
            exampleTranslit = "Khubza ghaaliya",
            exampleSomali = "Rooti qaali ah"
        )
    )

    val cognatePairs: List<CognatePair> = listOf(
        CognatePair("c1", "قَلَمْ", "قلم", "galam", "Qalin", "Pen"),
        CognatePair("c2", "سُوقْ", "سوق", "suug", "Suuq", "Market"),
        CognatePair("c3", "شَاهِي", "شاهي", "shaahi", "Shaah", "Tea"),
        CognatePair("c4", "سُكَّرْ", "سكر", "sukkar", "Sonkor", "Sugar"),
        CognatePair("c5", "صَبَاحْ", "صباح", "sabaah", "Subax", "Morning"),
        CognatePair("c6", "وَقْتْ", "وقت", "wagt", "Waqti", "Time"),
        CognatePair("c7", "صَبْرْ", "صبر", "sabr", "Sabir", "Patience"),
        CognatePair("c8", "مُعَلِّمْ", "معلم", "m‘allim", "Macallin", "Teacher / Master"),
        CognatePair("c9", "فِكْرَهْ", "فكره", "fikra", "Fikrad", "Idea"),
        CognatePair("c10", "غَالِي", "غالي", "ghaali", "Qaali", "Expensive"),
        CognatePair("c11", "حَقّ", "حق", "hagg", "Xaq", "Right / Truth"),
        CognatePair("c12", "أَخْبَارْ", "أخبار", "akhbaar", "Akhbaar", "News"),
        CognatePair("c13", "شَرِكَهْ", "شركه", "sharika", "Shirkad", "Company"),
        CognatePair("c14", "قِصَّهْ", "قصه", "gissa", "Qiso", "Story")
    )

    val libyanReplies: List<LibyanReply> = listOf(
        LibyanReply(
            id = "r1",
            contextLabel = "Thanking someone",
            heardArabic = "صَحِّيْتْ / يَعْطِيْكْ الصَّحَّهْ",
            heardPlain = "صحيت، يعطيك الصحة",
            heardTranslit = "Sahheet / Ya‘tiik is-sahha",
            heardSomali = "Mahadsanid / Allaah caafimaad ha ku siiyo",
            replyArabic = "اللَّهْ يْسَلِّمَكْ، مَا بَيْنَا!",
            replyPlain = "الله يسلمك، ما بينا!",
            replyTranslit = "Allah ysallm-ak, ma beyna!",
            replySomali = "Allaah ha ku badbaadiyo, wax dhexdeenna ah ma jiraan!",
            socialTip = "Every day in Tripoli, 'sahheet' earns 'ysallm-ak' or 'laa shukr ‘ala waajib'."
        ),
        LibyanReply(
            id = "r2",
            contextLabel = "Street greeting",
            heardArabic = "شْنُّو جَوَّكْ؟ / شْنُّو أُمُورَكْ؟",
            heardPlain = "شنو جوك؟ شنو أمورك؟",
            heardTranslit = "Shnu jaww-ak? / Shnu umuur-ak?",
            heardSomali = "Jawigaagu sidee yahay? / Arrimahaagu waa sidee?",
            replyArabic = "مِيَّهْ مِيَّهْ، الْحَمْدُ للهِ!",
            replyPlain = "مية مية، الحمد لله!",
            replyTranslit = "Miyya miyya, alhamdulillah!",
            replySomali = "Boqolkiiba boqol waan fiicanahay, Alxamdulillaah!",
            socialTip = "Sound effortlessly local by replying 'miyya miyya' (100/100) or 'maashya' (going well)."
        ),
        LibyanReply(
            id = "r3",
            contextLabel = "Warm compliment",
            heardArabic = "مْنَوِّرْ يَا غَالِي!",
            heardPlain = "منور يا غالي!",
            heardTranslit = "Mnawwir yaa ghaali!",
            heardSomali = "Waad na iftiimisay walaalow qaali ah!",
            replyArabic = "بْنُوْرَكْ يَا خُوْيَا!",
            replyPlain = "بنورك يا خويا!",
            replyTranslit = "B-nuur-ak yaa khuuya!",
            replySomali = "Iftiinkaaga weeye walaalow!",
            socialTip = "Tripoli etiquette: reflect the light right back with 'b-nuurak'!"
        ),
        LibyanReply(
            id = "r4",
            contextLabel = "Checking on a friend",
            heardArabic = "خَيْرَكْ؟ شِنْ صَارْ؟",
            heardPlain = "خيرك؟ شن صار؟",
            heardTranslit = "Kheyr-ak? Shin saar?",
            heardSomali = "Maxaa kugu dhacay? Maxaa dhacay?",
            replyArabic = "مَا فِي شَيْ، غَيْرْ مَشْغُولْ شْوَيَّهْ",
            replyPlain = "ما في شي، غير مشغول شوية",
            replyTranslit = "Ma fi shay, gheer mashghuul shwayya",
            replySomali = "Waxba ma jiraan, xoogaa baan mashquulsanahay uun",
            socialTip = "'Gheer' (just/only) softens the reply nicely."
        ),
        LibyanReply(
            id = "r5",
            contextLabel = "Saying goodbye",
            heardArabic = "دِيرْ بَالَكْ عْلَى رُوْحَكْ!",
            heardPlain = "دير بالك على روحك!",
            heardTranslit = "Diir baal-ak ‘ala ruuh-ak!",
            heardSomali = "Naftaada u taxadar!",
            replyArabic = "حَاضِرْ، وْانْتَ مَا تْقَصِّرْشْ!",
            replyPlain = "حاضر، وانت ما تقصرش!",
            replyTranslit = "Haadir, w-inta ma tgassir-sh!",
            replySomali = "Waa yahay, adiguna mahadsanid!",
            socialTip = "Said to family, taxi drivers, and friends when parting ways."
        ),
        LibyanReply(
            id = "r6",
            contextLabel = "Inviting for tea",
            heardArabic = "نْصَبِّلَكْ طَاسَةْ شَاهِي؟",
            heardPlain = "نصبلك طاسة شاهي؟",
            heardTranslit = "Nsabb-lak taasat shaahi?",
            heardSomali = "Koob shaah ah ma kuu shubaa?",
            replyArabic = "سَلَّمْ إِيْدَيْكْ، أَعْطِيْنِي وَاحِدْ بَاللُّوزْ!",
            replyPlain = "سلم إيديك، أعطيني واحد باللوز!",
            replyTranslit = "Sallam iideyk, a‘tiini waahid bil-looz!",
            replySomali = "Gacmahaaga Allaah ha barakeeyo, mid yicib leh i sii!",
            socialTip = "Famous Libyan foam tea is often topped with mint ('na‘naa‘') or roasted almonds/peanuts ('looz')."
        ),
        LibyanReply(
            id = "r7",
            contextLabel = "Apologizing",
            heardArabic = "سَامِحْنِي عَطَّلْتَكْ",
            heardPlain = "سامحني عطلتك",
            heardTranslit = "Saamih-ni ‘attalt-ak",
            heardSomali = "Iga raali noqo waan ku daahiyay",
            replyArabic = "وَلَا يْهِمَّكْ، مَا صَارْ شَيْ!",
            replyPlain = "ولا يهمك، ما صار شي!",
            replyTranslit = "Wala yihimm-ak, ma saar shay!",
            replySomali = "Ha ka welwelin, waxba ma dhicin!",
            socialTip = "Calm reassurance that preserves warmth between people."
        ),
        LibyanReply(
            id = "r8",
            contextLabel = "Friend offering to pay",
            heardArabic = "خَلِّيْهَا عَلَيَّ، مَا تْدَوِّرْشْ!",
            heardPlain = "خليها علي، ما تدورش!",
            heardTranslit = "Khalli-ha ‘alayya, ma tdawwir-sh!",
            heardSomali = "Aniga ii daa, ha welwelin!",
            replyArabic = "رَبِّي يْخَلِّيْكْ، الْمَرَّهْ الْجَايَهْ عَلَيَّ!",
            replyPlain = "ربي يخليك، المرة الجاية علي!",
            replyTranslit = "Rabbi ykhalliik, il-marra il-jaaya ‘alayya!",
            replySomali = "Rabbi ha ku daayo, marka xigta aniga ayay i saaran tahay!",
            socialTip = "Hospitality etiquette in Tripoli: always insist warmly, then graciously accept!"
        ),
        LibyanReply(
            id = "r9",
            contextLabel = "Asking someone to wait",
            heardArabic = "اِسْتَنَّانِي غَادِي دْقِيْقَهْ",
            heardPlain = "استناني غادي دقيقه",
            heardTranslit = "Istanna-ni ghaadi dgiiga",
            heardSomali = "Halkaas daqiiqad igu sug",
            replyArabic = "بَاهِي، تَوَّا نْشُوفَكْ غَادِي",
            replyPlain = "باهي، توا نشوفك غادي",
            replyTranslit = "Baahi, tawwa nshuuf-ak ghaadi",
            replySomali = "Haye, hadda halkaas baynu isku arkaynaa",
            socialTip = "'Ghaadi' (over there) and 'hni' (here) anchor almost every street meetup."
        ),
        LibyanReply(
            id = "r10",
            contextLabel = "Polite favor request",
            heardArabic = "بَالَّلهِ عَلَيْكْ سَاعِدْنِي شْوَيَّهْ",
            heardPlain = "بالله عليك ساعدني شوية",
            heardTranslit = "Ballaahi ‘aleyk saa‘id-ni shwayya",
            heardSomali = "Fadlan wax yar i caawi",
            replyArabic = "عَلَى عَيْنِي وَرَاسِي، مِنْ عُيُوْنِي!",
            replyPlain = "على عيني وراسي، من عيوني!",
            replyTranslit = "‘Ala ‘eyni w-raasi, min ‘uyuuni!",
            replySomali = "Farxad baan kuu caawinayaa (ishayda iyo madaxayga)!",
            socialTip = "The warmest possible Libyan 'sure, gladly!' response."
        )
    )

    val dialectContrasts: List<DialectContrast> = listOf(
        DialectContrast("dc1", "What?", "مَاذَا؟", "شْنُّو؟", "شنو؟", "Shnu?"),
        DialectContrast("dc2", "Where?", "أَيْنَ؟", "وَيْن؟", "وين؟", "Weyn?"),
        DialectContrast("dc3", "Now", "الْآنَ", "تَوَّا", "توا", "Tawwa"),
        DialectContrast("dc4", "Very / A lot", "كَثِيراً", "هَلْبَا", "هلبا", "Halba"),
        DialectContrast("dc5", "Tomorrow", "غَداً", "غُدْوَا", "غدوا", "Ghudwa"),
        DialectContrast("dc6", "Okay / Good", "حَسَناً", "بَاهِي / مِيَّهْ مِيَّهْ", "باهي", "Baahi / Miyya miyya"),
        DialectContrast("dc7", "Here / There", "هُنَا / هُنَاكَ", "هْنِي / غَادِي", "هني، غادي", "Hni / Ghaadi"),
        DialectContrast("dc8", "Do / Make", "أَفْعَلُ", "نْدِيرْ", "ندير", "Ndiir"),
        DialectContrast("dc9", "I want", "أُرِيدُ", "نِبِّي", "نبي", "Nibbi"),
        DialectContrast("dc10", "Please", "مِنْ فَضْلِكَ", "بَالَّلهِ عَلَيْكْ", "بالله عليك", "Ballaahi ‘aleyk")
    )

    val dialogues: List<DialogueScenario> = listOf(
        DialogueScenario(
            id = "d_souq",
            levelId = 1,
            titleSomali = "Suuqa Qadiimiga ah ee Tripoli",
            titleArabic = "في السوق القديم",
            setting = "Tripoli Old Medina Market",
            summary = "Practice greeting a shopkeeper, asking prices, and politely bargaining.",
            lines = listOf(
                DialogueLine(
                    "Buyer (Adiga)", true,
                    "السَّلَامُ عَلَيْكُمْ يَا خُوْيَا، كِيفْ حَالَكْ؟",
                    "السلام عليكم يا خويا، كيف حالك؟",
                    "As-salaamu ‘aleykum yaa khuuya, kiif haal-ak?",
                    "Assalaamu calaykum walaalow, sidee tahay?",
                    "Warm opener before asking about prices."
                ),
                DialogueLine(
                    "Seller (Dukaanle)", false,
                    "أَهْلَيْنْ وَسَهْلَيْنْ! الْحَمْدُ للهِ، تْفَضَّلْ شْنُّو تِبِّي؟",
                    "أهلين وسهلين! الحمد لله، تفضل شنو تبي؟",
                    "Ahleyn wa sahleyn! Alhamdulillah, tfaddal shnu tibbi?",
                    "Soo dhawoow! Alxamdulillaah, maxaad rabtaa?",
                    "'Shnu tibbi?' = What do you want?"
                ),
                DialogueLine(
                    "Buyer (Adiga)", true,
                    "بْقَدَّاشْ كِيْلُو التَّمْرْ هَذَا؟",
                    "بقداش كيلو التمر هذا؟",
                    "B-gaddaash kiilo it-tamr haadha?",
                    "Waa imisa kiilada timirtani?",
                    "Hard 'g' in 'gaddaash'."
                ),
                DialogueLine(
                    "Seller (Dukaanle)", false,
                    "بْعِشْرِينْ دِينَارْ، تَمْرْ مْلِيحْ هَلْبَا!",
                    "بعشرين دينار، تمر مليح هلبا!",
                    "B-‘ishriin diinaar, tamr mliih halba!",
                    "Waa labaatan diinaar, timir aad u fiican!",
                    "'Mliih halba' = very good."
                ),
                DialogueLine(
                    "Buyer (Adiga)", true,
                    "غَالِي شْوَيَّهْ، نَقِّصْلِي بَارَكَ اللهُ فِيْكْ.",
                    "غالي شوية، نقصلي بارك الله فيك.",
                    "Ghaali shwayya, naggis-li baarakallahu fiik.",
                    "Wax yar bay qaali tahay, iga dhim mahadsanid.",
                    "Always keep bargaining friendly."
                ),
                DialogueLine(
                    "Seller (Dukaanle)", false,
                    "بَاهِيْ، عَلَى خَاطْرَكْ، خُذَاهْ بِخَمْسَطَاشْ!",
                    "باهي، على خاطرك، خذاه بخمسطاش!",
                    "Baahi, ‘ala khaatr-ak, khudaah b-khamstaash!",
                    "Haye, adiga dartaa shan iyo toban ku qaado!",
                    "'‘Ala khaatrak' = for your sake (generous gesture)."
                )
            ),
            checks = listOf(
                DialogueCheckQuestion(
                    "Muxuu suuqleyda ugu yeeray 'tamar mliih halba'?",
                    listOf("Timir aad u fiican", "Timir qoyan", "Timir qaali ah"),
                    0
                ),
                DialogueCheckQuestion(
                    "Qiimihii ugu dambeeyay ee uu ku iibiyay waa imisa?",
                    listOf("Labaatan diinaar", "Shan iyo toban diinaar", "Toban diinaar"),
                    1
                )
            )
        ),
        DialogueScenario(
            id = "d_shahi",
            levelId = 1,
            titleSomali = "Shaaha & Sheekada Maqaaxida",
            titleArabic = "طاسة شاهي في المقهى",
            setting = "Seafront Café in Tripoli",
            summary = "Order Libyan mint tea and make friendly small talk.",
            lines = listOf(
                DialogueLine(
                    "Friend (Saaxiib)", true,
                    "شْنُّو جَوَّكْ؟ نِمْشُو نْشْرْبُو طَاسَةْ شَاهِي؟",
                    "شنو جوك؟ نمشو نشربو طاسة شاهي؟",
                    "Shnu jaww-ak? Nimshu nishrubu taasat shaahi?",
                    "Jawigaagu sidee yahay? Ma tagnaa aan koob shaah ah cabno?",
                    "'Nimshu' = we go!"
                ),
                DialogueLine(
                    "You (Adiga)", false,
                    "فِكْرَهْ مُمتَازَهْ! أَنِي عَطْشَانْ هَلْبَا.",
                    "فكره ممتازه! أني عطشان هلبا.",
                    "Fikra mumtaaza! Ani ‘atshaan halba.",
                    "Fikrad heer sare ah! Aad baan u harraadsanahay.",
                    "Both 'fikra' and 'mumtaaza' feel natural."
                ),
                DialogueLine(
                    "Waiter", true,
                    "تْفَضَّلُو، شْنُّو تْحِبُّو؟",
                    "تفضلو، شنو تحبو؟",
                    "Tfaddalu, shnu thibbu?",
                    "Soo dhawaada, maxaad jeceshihiin?",
                    "Plural ending '-u' addresses two people."
                ),
                DialogueLine(
                    "You (Adiga)", false,
                    "زُوْزْ شَاهِي بَالنَّعْنَاعْ، وَاحِدْ بَاللُّوزْ وَوَاحِدْ بْلَا سُكَّرْ بَالَّلهِ عَلَيْكْ.",
                    "زوز شاهي بالنعناع، واحد باللوز وواحد بلا سكر بالله عليك.",
                    "Zooz shaahi bin-na‘naa‘, waahid bil-looz w-waahid blaa sukkar ballaahi ‘aleyk.",
                    "Labo shaah oo reexaan leh, mid yicib leh iyo mid sonkor la'aan fadlan.",
                    "Libyan café culture: mint + almonds/peanuts!"
                ),
                DialogueLine(
                    "Friend (Saaxiib)", true,
                    "يَعْطِيْكْ الصَّحَّهْ، الْجَوْ الْيَوْمْ سَمْحْ عَالْبَحَرْ.",
                    "يعطيك الصحة، الجو اليوم سمح عالبحر.",
                    "Ya‘tiik is-sahha, il-jaww il-yoom samh ‘al-bahar.",
                    "Mahadsanid, hawada maanta badda agteeda way qurux badan tahay.",
                    "'Samh' = lovely/pleasant in Libyan."
                )
            ),
            checks = listOf(
                DialogueCheckQuestion(
                    "Immisa koob oo shaah ah ayay dalbadeen?",
                    listOf("Mid", "Labo (zooz)", "Saddex"),
                    1
                ),
                DialogueCheckQuestion(
                    "Macnaha 'blaa sukkar' waa maxay?",
                    listOf("Sonkor badan", "Sonkor la'aan", "Reexaan la'aan"),
                    1
                )
            )
        ),
        DialogueScenario(
            id = "d_taxi",
            levelId = 1,
            titleSomali = "Raacitaanka Taksiga",
            titleArabic = "مع التاكسي",
            setting = "Tripoli Street Ride",
            summary = "Ask a driver to take you downtown and give smooth turn directions.",
            lines = listOf(
                DialogueLine(
                    "Passenger (Adiga)", true,
                    "أَهْلَيْنْ، تْمْشِي لِوُسْطْ الْبَلَادْ؟",
                    "أهلين، تمشي لوسط البلاد؟",
                    "Ahleyn, timshi li-wast il-bilaad?",
                    "Salaam, ma tagtaa bartamaha magaalada?",
                    "Check destination before getting in."
                ),
                DialogueLine(
                    "Driver", false,
                    "أَيْوَا تْفَضَّلْ، اِرْكَبْ.",
                    "أيوا تفضل، اركب.",
                    "Aywa tfaddal, irkab.",
                    "Haa soo dhawoow, soo fuul.",
                    "'Irkab' = hop in / board."
                ),
                DialogueLine(
                    "Passenger (Adiga)", true,
                    "اِمْشِي دُغْرِي، بَعْدَيْنْ عَالْيَسَارْ بَعْدْ الْإِشَارَهْ.",
                    "امشي دغري، بعدين عاليسار بعد الإشارة.",
                    "Imshi dughri, ba‘deyn ‘al-yasaar ba‘d il-ishaara.",
                    "Toos u soco, kaddib bidix u leexo samaafarka kaddib.",
                    "'Ishaara' = traffic light."
                ),
                DialogueLine(
                    "Driver", false,
                    "تْمَامْ، هْنِيْ وَلَّا قُدَّامْ شْوَيَّهْ؟",
                    "تمام، هني ولا قدام شوية؟",
                    "Tamaam, hni walla guddaam shwayya?",
                    "Waa yahay, halkaan mise wax yar hore?",
                    "Pure Tripoli: 'hni' (here), never 'hina'!"
                ),
                DialogueLine(
                    "Passenger (Adiga)", true,
                    "وَقِّفْ هْنِيْ، صَحِّيْتْ بَارَكَ اللهُ فِيْكْ!",
                    "وقف هني، صحيت بارك الله فيك!",
                    "Waggif hni, sahheet baarakallahu fiik!",
                    "Halkaan ku jooji, mahadsanid Allaah ha ku barakeeyo!",
                    "'Sahheet' = classic Libyan thanks!"
                )
            ),
            checks = listOf(
                DialogueCheckQuestion(
                    "Macnaha 'dughri' waa maxay?",
                    listOf("Midig", "Bidix", "Toos u soco"),
                    2
                ),
                DialogueCheckQuestion(
                    "Maxaa loo isticmaalaa 'waggif hni'?",
                    listOf("Halkaan ku jooji", "Dhaqso u soco", "Dib u noqo"),
                    0
                )
            )
        ),
        DialogueScenario(
            id = "d_guest",
            levelId = 4,
            titleSomali = "Booqasho & Martigelin",
            titleArabic = "زيارة وضيافة",
            setting = "Visiting a Libyan Home",
            summary = "Use natural Tripoli hospitality expressions when visiting friends or neighbors.",
            lines = listOf(
                DialogueLine(
                    "Host", true,
                    "تْفَضَّلْ تْفَضَّلْ، الْحَوْشْ حَوْشَكْ!",
                    "تفضل تفضل، الحوش حوشك!",
                    "Tfaddal tfaddal, il-hoosh hoosh-ak!",
                    "Soo dhawoow soo dhawoow, gurigu waa gurigaagii!",
                    "Said with genuine warmth at the door."
                ),
                DialogueLine(
                    "Guest (Adiga)", false,
                    "رَبِّي يْخَلِّيْكْ، كِيفْ حَالْ الْعَيْلَهْ؟",
                    "ربي يخليك، كيف حال العيلة؟",
                    "Rabbi ykhalliik, kiif haal il-‘eyla?",
                    "Rabbi ha ku daayo, qoysku sidee yahay?",
                    "Asking about family shows deep respect."
                ),
                DialogueLine(
                    "Host", true,
                    "كُلْهُمْ بِخَيْرْ، قَعْمِزْ رِيِّحْ شْوَيَّهْ.",
                    "كلهم بخير، قعمز ريح شوية.",
                    "Kul-hum bi-kheyr, ga‘miz rayyih shwayya.",
                    "Dhammaantood way fiican yihiin, fariiso wax yar naso.",
                    "'Ga‘miz' = sit down (signature Libyan verb)."
                ),
                DialogueLine(
                    "Guest (Adiga)", false,
                    "سَامِحْنِي، مَا نْبِّيْشْ نْتْعِبْكُمْ.",
                    "سامحني، ما نبيش نتعبكم.",
                    "Saamih-ni, ma nibbiish nit‘ib-kum.",
                    "Iga raali noqo, ma rabo inaan idin dhibo.",
                    "Polite modesty as a guest."
                ),
                DialogueLine(
                    "Host", true,
                    "فُوتْ هَالْكَلَامْ، مَا فِيْشْ تَكْلِيفْ كُلْنَا خُوْتْ!",
                    "فوت هالكلام، ما فيش تكليف كلنا خوت!",
                    "Fuut hal-kalaam, ma fiish takliif kul-na khuut!",
                    "Hadalkaas iska daa, xishood ma jiro dhammaanteen walaalo ayaan nahay!",
                    "Warmest closing reassurance!"
                )
            ),
            checks = listOf(
                DialogueCheckQuestion(
                    "Erayga 'ga‘miz' macnihiisu waa maxay?",
                    listOf("Istaag", "Fariiso", "Cun"),
                    1
                ),
                DialogueCheckQuestion(
                    "Maxaa loola jeedaa 'il-hoosh hoosh-ak'?",
                    listOf("Gurigu waa fog yahay", "Gurigu waa gurigaagii", "Gurigu waa cusub yahay"),
                    1
                )
            )
        )
    )

    fun computeBadges(state: UserProgressState): List<BadgeItem> = listOf(
        BadgeItem(
            id = "b_first",
            title = "First Step",
            somaliTitle = "Tallaabada 1aad",
            requirement = "Complete 1 lesson",
            isUnlocked = state.completedLessonIds.isNotEmpty()
        ),
        BadgeItem(
            id = "b_streak3",
            title = "3-Day Spark",
            somaliTitle = "3 Maalmood",
            requirement = "Reach a 3-day streak",
            isUnlocked = state.streakDays >= 3
        ),
        BadgeItem(
            id = "b_sound",
            title = "Sound Explorer",
            somaliTitle = "Cod-yaqaan",
            requirement = "Visit the Sound Lab",
            isUnlocked = state.visitedSoundLab
        ),
        BadgeItem(
            id = "b_saver",
            title = "Collector",
            somaliTitle = "Keydiye",
            requirement = "Bookmark 5 phrases",
            isUnlocked = state.bookmarkedPhraseIds.size >= 5
        ),
        BadgeItem(
            id = "b_cards10",
            title = "Memory Builder",
            somaliTitle = "Xasuus Adag",
            requirement = "Master 10 flashcards",
            isUnlocked = state.masteredCount >= 10
        ),
        BadgeItem(
            id = "b_quiz_ace",
            title = "Quiz Ace",
            somaliTitle = "Guulayste",
            requirement = "Score 80%+ on any quiz",
            isUnlocked = state.quizBestScores.values.any { it >= 80 }
        ),
        BadgeItem(
            id = "b_dialogue",
            title = "Street Talker",
            somaliTitle = "Wadahadal",
            requirement = "Finish 2 dialogues",
            isUnlocked = state.completedDialogueIds.size >= 2
        ),
        BadgeItem(
            id = "b_xp300",
            title = "Tripoli Star",
            somaliTitle = "Xiddigta Tripoli",
            requirement = "Earn 300 XP total",
            isUnlocked = state.totalXp >= 300
        )
    )
}
