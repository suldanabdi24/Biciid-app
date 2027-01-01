package com.example.data

import com.example.model.Lesson
import com.example.model.LevelInfo
import com.example.model.PhraseEntry
import com.example.model.WordToken

internal val tripoliLevels1to3: List<LevelInfo> = listOf(
    LevelInfo(
        id = 1,
        titleSomali = "Bilowga & Nolosha Tripoli",
        titleArabic = "الأساسيات والحياة اليومية",
        difficultyLabel = "Beginner",
        summary = "19 eray oo bilow ah, salaanta, suuqa (shopping), taksiga (taxis), iyo maqaaxida shaaha (teashops) ee Tripoli.",
        lessons = listOf(
            initialLibyanLesson,
            Lesson(
                id = "l1_1",
                levelId = 1,
                order = 2,
                titleSomali = "Erayada Maalin Kasta & Salaanta",
                titleArabic = "كلام كل يوم والسلام",
                description = "Jumladaha ay dadka Liibiyaanku isticmaalaan mar kasta waddooyinka, guryaha iyo suuqa.",
                teacherIntro = "Bilowga koowaad: ku bilow salaan diirran iyo erayada Tripoli ee maalin kasta sida 'shnu haalak?', 'shnu jaww-ak?', iyo 'miyya miyya'.",
                phrases = listOf(
                    PhraseEntry(
                        id = "p1_1_1",
                        levelId = 1,
                        lessonId = "l1_1",
                        category = "Greetings",
                        arabicTashkeel = "أَهْلَيْنْ وَسَهْلَيْنْ",
                        arabicPlain = "أهلين وسهلين",
                        transliteration = "Ahleyn wa sahleyn",
                        somali = "Soo dhawoow (salaan diirran)",
                        literalMeaning = "Two welcomes and ease",
                        teacherTip = "Waxaa laga isticmaalaa Tripoli meel kasta markaad dukaan ama guri galayso. Way ka diirran tahay salaan caadi ah.",
                        tokens = listOf(
                            WordToken("أهلين", "ahleyn", "soo dhawoow", "dual welcome"),
                            WordToken("وسهلين", "wa sahleyn", "iyo fudeyd", "friendly echo")
                        ),
                        isCognate = true,
                        replyArabic = "أَهْلَيْنْ بِيكْ، مْنَوِّرْ!",
                        replyPlain = "أهلين بيك، منور!",
                        replyTranslit = "Ahleyn biik, mnawwir!",
                        replySomali = "Soo dhawoow adiguba, waad na iftiimisay!",
                        fushaContrast = "Fusha: مَرْحَباً  →  Tripoli: أَهْلَيْنْ بِيكْ / مَرْحَبْتَيْنْ"
                    ),
                    PhraseEntry(
                        id = "p1_1_2",
                        levelId = 1,
                        lessonId = "l1_1",
                        category = "Greetings",
                        arabicTashkeel = "كِيفْ حَالَكْ؟",
                        arabicPlain = "كيف حالك؟",
                        transliteration = "Kiif haal-ak?",
                        somali = "Sidee tahay? (lab) / Kiif haal-ik? (dheddig)",
                        literalMeaning = "How is your condition?",
                        teacherTip = "U isticmaal '-ak' ragga iyo '-ik' dumarka. Erayga 'haal' wuxuu la mid yahay 'xaal' ee Soomaaliga!",
                        tokens = listOf(
                            WordToken("كيف", "kiif", "sidee", "question word"),
                            WordToken("حالك", "haal-ak", "xaalkaagu", "noun + your")
                        ),
                        isCognate = true,
                        replyArabic = "الْحَمْدُ للهِ، مِيَّهْ مِيَّهْ!",
                        replyPlain = "الحمد لله، مية مية!",
                        replyTranslit = "Alhamdulillah, miyya miyya!",
                        replySomali = "Alxamdulillaah, boqolkiiba boqol waan fiicanahay!",
                        fushaContrast = "Tripoli locals also ask: شْنُّو أُمُورَكْ؟ (shnu umuurak?)"
                    ),
                    PhraseEntry(
                        id = "p1_1_3",
                        levelId = 1,
                        lessonId = "l1_1",
                        category = "Greetings",
                        arabicTashkeel = "شْنُّو الأَخْبَارْ؟",
                        arabicPlain = "شنو الأخبار؟",
                        transliteration = "Shnu l-akhbaar?",
                        somali = "Maxaa war ah? / Sidee wax u socdaan?",
                        literalMeaning = "What is the news?",
                        teacherTip = "'Shnu' (شنو) waa erayga Tripoli ee 'maxaa'. Soomaaliguna wuxuu wadaagaa 'akhbaar' (warar)!",
                        tokens = listOf(
                            WordToken("شنو", "shnu", "maxaa", "Tripoli 'what'"),
                            WordToken("الأخبار", "l-akhbaar", "wararka", "definite noun")
                        ),
                        isCognate = true,
                        replyArabic = "مَا فِي شَيْ، كُلَّهْ تْمَامْ",
                        replyPlain = "ما في شي، كله تمام",
                        replyTranslit = "Ma fi shay, kul-ha tamaam",
                        replySomali = "Waxba ma jiraan, wax walba waa wanaag",
                        fushaContrast = "Fusha: مَا الأَخْبَارُ؟  →  Tripoli: شْنُّو الأَخْبَارْ / شِنْ جَوِّكْ؟"
                    ),
                    PhraseEntry(
                        id = "p1_1_4",
                        levelId = 1,
                        lessonId = "l1_1",
                        category = "Greetings",
                        arabicTashkeel = "الْحَمْدُ للهِ، مْلِيحْ",
                        arabicPlain = "الحمد لله، مليح",
                        transliteration = "Alhamdulillah, mliih",
                        somali = "Alxamdulillaah, waan fiicanahay",
                        literalMeaning = "Praise to God, well/good",
                        teacherTip = "Galbeedka Liibiya, 'mliih' (مليح) iyo 'baahi' (باهي) labaduba waa jawaabaha maalinlaha ah ee 'fiican/haye'.",
                        tokens = listOf(
                            WordToken("الحمد لله", "alhamdulillah", "Alxamdulillaah", "gratitude"),
                            WordToken("مليح", "mliih", "fiican", "Tripoli adjective")
                        ),
                        isCognate = true
                    ),
                    PhraseEntry(
                        id = "p1_1_5",
                        levelId = 1,
                        lessonId = "l1_1",
                        category = "Greetings",
                        arabicTashkeel = "صَبَاحْ الْخَيْرْ، شْنُّو جَوَّكْ؟",
                        arabicPlain = "صباح الخير، شنو جوك؟",
                        transliteration = "Sabaah il-kheyr, shnu jaww-ak?",
                        somali = "Subax wanaagsan, jawigaagu sidee yahay?",
                        literalMeaning = "Morning of goodness, what is your vibe/mood?",
                        teacherTip = "'Shnu jaww-ak?' waa jumlad dhallinyarada iyo bulshada Tripoli aad u adeegsadaan maalin kasta!",
                        tokens = listOf(
                            WordToken("صباح", "sabaah", "subax", "time greeting"),
                            WordToken("الخير", "il-kheyr", "wanaagsan", "goodness"),
                            WordToken("شنو", "shnu", "sidee/maxaa", "what"),
                            WordToken("جوك", "jaww-ak", "jawigaaga", "mood + your")
                        ),
                        replyArabic = "صَبَاحْ النُّورْ، مَاشْيَهْ الْحَمْدُ للهِ",
                        replyPlain = "صباح النور، ماشية الحمد لله",
                        replyTranslit = "Sabaah in-nuur, maashya alhamdulillah",
                        replySomali = "Subax nuur leh, si fiican bay u socotaa alxamdulillaah",
                        fushaContrast = "Fusha: صَبَاحُ الْخَيْرِ  →  Tripoli: صَبَاحْ الْخَيْرْ، شِنْ جَوِّكْ؟"
                    )
                )
            ),
            Lesson(
                id = "l2_1",
                levelId = 1,
                order = 3,
                titleSomali = "Suuqa & Iibsiga (Shopping)",
                titleArabic = "السوق والسعر",
                description = "Weydii qiimaha, gorgortan si saaxiibtinimo ah, oo iibso waxyaabaha muhiimka ah.",
                teacherIntro = "U fiirso 'suug' (سوق) iyo 'gaddaash' (قداش) — labaduba xarafka ق waxay u dhawaaqaan 'G' adag sida Soomaaliga!",
                phrases = listOf(
                    PhraseEntry(
                        id = "p2_1_1",
                        levelId = 1,
                        lessonId = "l2_1",
                        category = "Shopping",
                        arabicTashkeel = "بْقَدَّاشْ هَذَا يَا خُوْيَا؟",
                        arabicPlain = "بقداش هذا يا خويا؟",
                        transliteration = "B-gaddaash haadha yaa khuuya?",
                        somali = "Walaalow kani waa imisa?",
                        literalMeaning = "For how much is this, oh my brother?",
                        teacherTip = "Ku darista 'yaa khuuya' (walaalow) waxay furtaa jawi diirran iyo qiime fiican suuqa.",
                        tokens = listOf(
                            WordToken("بقداش", "b-gaddaash", "waa imisa", "for how much"),
                            WordToken("هذا", "haadha", "kani", "this"),
                            WordToken("يا خويا", "yaa khuuya", "walaalow", "friendly address")
                        ),
                        replyArabic = "عَلَى خَاطْرَكْ، نْحْسِبْهَالَكْ بْعِشْرِينْ",
                        replyPlain = "على خاطرك، نحسبهالك بعشرين",
                        replyTranslit = "‘Ala khaatr-ak, nhsib-haa-lak b-‘ishriin",
                        replySomali = "Adiga dartaa, labaatan baan kuugu xisaabinayaa",
                        fushaContrast = "Fusha: بِكَمْ هَذَا؟  →  Tripoli: بْقَدَّاشْ هَذَا؟"
                    ),
                    PhraseEntry(
                        id = "p2_1_2",
                        levelId = 1,
                        lessonId = "l2_1",
                        category = "Shopping",
                        arabicTashkeel = "غَالِي هَلْبَا، نَقِّصْلِي شْوَيَّهْ",
                        arabicPlain = "غالي هلبا، نقصلي شوية",
                        transliteration = "Ghaali halba, naggis-li shwayya",
                        somali = "Aad buu qaali u yahay, wax yar iga dhim",
                        literalMeaning = "Expensive very much, lower for me a little",
                        teacherTip = "'Halba' (هلبا) waa erayga ugu caansan Galbeedka Liibiya ee 'aad / badan'. 'Ghaali' waa 'qaali'!",
                        tokens = listOf(
                            WordToken("غالي", "ghaali", "qaali", "expensive"),
                            WordToken("هلبا", "halba", "aad / badan", "Tripoli 'very'"),
                            WordToken("نقصلي", "naggis-li", "iga dhim", "reduce for me"),
                            WordToken("شوية", "shwayya", "wax yar", "a little")
                        ),
                        isCognate = true
                    ),
                    PhraseEntry(
                        id = "p2_1_3",
                        levelId = 1,
                        lessonId = "l2_1",
                        category = "Shopping",
                        arabicTashkeel = "مَا عَنْدِيْشْ فَكَّهْ، خُذْ خَمْسِينْ",
                        arabicPlain = "ما عنديش فكة، خذ خمسين",
                        transliteration = "Ma ‘andiish fakka, khud khamsiin",
                        somali = "Sarrif ma haysto, qaado konton",
                        literalMeaning = "I don't have small change, take fifty",
                        teacherTip = "'Fakka' waa sarrifka yar. Xasuusnoow xeerka diidmada 'ma ...-sh' ee ku duuban '‘andi'.",
                        tokens = listOf(
                            WordToken("ما عنديش", "ma ‘andiish", "ma haysto", "I don't have"),
                            WordToken("فكة", "fakka", "sarrif", "small change"),
                            WordToken("خذ", "khud", "qaado", "take"),
                            WordToken("خمسين", "khamsiin", "konton", "50")
                        )
                    ),
                    PhraseEntry(
                        id = "p2_1_4",
                        levelId = 1,
                        lessonId = "l2_1",
                        category = "Shopping",
                        arabicTashkeel = "نِبِّي كِيْلُو طَمَاطِمْ وَخُبْزَهْ",
                        arabicPlain = "نبي كيلو طماطم وخبزه",
                        transliteration = "Nibbi kiilo tamaatim w-khubza",
                        somali = "Waxaan rabaa kiilo yaanyo iyo rooti",
                        literalMeaning = "I want a kilo of tomatoes and a bread",
                        teacherTip = "'Nibbi' (نبي) waa 'waan rabaa' ee Tripoli — mid ka mid ah erayada ugu muhiimsan maalin kasta!",
                        tokens = listOf(
                            WordToken("نبي", "nibbi", "waan rabaa", "Tripoli 'I want'"),
                            WordToken("كيلو", "kiilo", "kiilo", "kilo"),
                            WordToken("طماطم", "tamaatim", "yaanyo", "tomatoes"),
                            WordToken("وخبزه", "w-khubza", "iyo rooti", "and bread")
                        )
                    ),
                    PhraseEntry(
                        id = "p2_1_5",
                        levelId = 1,
                        lessonId = "l2_1",
                        category = "Shopping",
                        arabicTashkeel = "السُّوقْ قْرِيبْ مِن هْنِيْ",
                        arabicPlain = "السوق قريب من هني",
                        transliteration = "Is-suug gariib min hni",
                        somali = "Suuqu wuu u dhow yahay halkaan",
                        literalMeaning = "The market is near from here",
                        teacherTip = "Labo 'G' oo adag hal jumlad gudaheed: 'suug' (suuqa) iyo 'gariib' (dhow). 'Hni' waa 'halkaan'.",
                        tokens = listOf(
                            WordToken("السوق", "is-suug", "suuqa", "market"),
                            WordToken("قريب", "gariib", "dhow", "near"),
                            WordToken("من هني", "min hni", "halkaan", "from here")
                        ),
                        isCognate = true
                    )
                )
            ),
            Lesson(
                id = "l2_3",
                levelId = 1,
                order = 4,
                titleSomali = "Taksiga & Jihada (Taxis)",
                titleArabic = "التاكسي والاتجاهات",
                description = "U sheeg darawalka halka aad rabto, weydii waddada, oo ku hadal sida qof Tripoli jooga.",
                teacherIntro = "Darawallada Liibiya waxay jecel yihiin tilmaamo kooban: 'dughri' (toos), 'yamiin' (midig), 'yasaar' (bidix), 'waggif' (jooji).",
                phrases = listOf(
                    PhraseEntry(
                        id = "p2_3_1",
                        levelId = 1,
                        lessonId = "l2_3",
                        category = "Directions",
                        arabicTashkeel = "اِمْشِي دُغْرِي، بَعْدَيْنْ عَالْيَمِينْ",
                        arabicPlain = "امشي دغري، بعدين عاليمين",
                        transliteration = "Imshi dughri, ba‘deyn ‘al-yamiin",
                        somali = "Toos u soco, kaddib midig u leexo",
                        literalMeaning = "Go straight, afterwards on the right",
                        teacherTip = "'Dughri' (دغري) waa erayga caalamiga ah ee Tripoli looga adeegsado 'toos u soco'. 'Yamiin' (midig) / 'yasaar' (bidix).",
                        tokens = listOf(
                            WordToken("امشي", "imshi", "soco", "go"),
                            WordToken("دغري", "dughri", "toos", "straight"),
                            WordToken("بعدين", "ba‘deyn", "kaddib", "then"),
                            WordToken("عاليمين", "‘al-yamiin", "midig", "to the right")
                        )
                    ),
                    PhraseEntry(
                        id = "p2_3_2",
                        levelId = 1,
                        lessonId = "l2_3",
                        category = "Directions",
                        arabicTashkeel = "وَقِّفْ هْنِيْ بَارَكَ اللهُ فِيْكْ",
                        arabicPlain = "وقف هني بارك الله فيك",
                        transliteration = "Waggif hni baarakallahu fiik",
                        somali = "Halkaan ku jooji, mahadsanid",
                        literalMeaning = "Stop here, may God bless you",
                        teacherTip = "Xarafka ق ee labanlaabmay 'waggif' wuxuu noqdaa 'GG' adag! Aad bay muhiim u tahay markaad taksi ka degayso.",
                        tokens = listOf(
                            WordToken("وقف", "waggif", "jooji", "stop (command)"),
                            WordToken("هني", "hni", "halkaan", "here"),
                            WordToken("بارك الله فيك", "baarakallahu fiik", "mahadsanid", "thank you")
                        )
                    ),
                    PhraseEntry(
                        id = "p2_3_3",
                        levelId = 1,
                        lessonId = "l2_3",
                        category = "Directions",
                        arabicTashkeel = "وَيْنْ الطَّرِيقْ لِوُسْطْ الْبَلَادْ؟",
                        arabicPlain = "وين الطريق لوسط البلاد؟",
                        transliteration = "Weyn it-tariig li-wast il-bilaad?",
                        somali = "Aaway wadada tagta bartamaha magaalada?",
                        literalMeaning = "Where is the road to the center of town?",
                        teacherTip = "'Weyn' (وين) waa 'aaway/xaggee'. 'Tariig' wuxuu ku dhammaadaa dhawaaq 'G' oo adag.",
                        tokens = listOf(
                            WordToken("وين", "weyn", "aaway", "where"),
                            WordToken("الطريق", "it-tariig", "wadada", "the road"),
                            WordToken("لوسط البلاد", "li-wast il-bilaad", "bartamaha magaalada", "to downtown")
                        )
                    ),
                    PhraseEntry(
                        id = "p2_3_4",
                        levelId = 1,
                        lessonId = "l2_3",
                        category = "Weather",
                        arabicTashkeel = "الْجَوْ الْيَوْمْ سَاخِنْ هَلْبَا",
                        arabicPlain = "الجو اليوم ساخن هلبا",
                        transliteration = "Il-jaww il-yoom saakhin halba",
                        somali = "Hawada maanta aad bay u kulushahay",
                        literalMeaning = "The weather today is very hot",
                        teacherTip = "U beddel 'saakhin' (kulul) 'baard' (qabow) ama 'samh' (qurux badan/fiican) maalin kasta!",
                        tokens = listOf(
                            WordToken("الجو", "il-jaww", "hawada/jawiga", "weather"),
                            WordToken("اليوم", "il-yoom", "maanta", "today"),
                            WordToken("ساخن", "saakhin", "kulul", "hot"),
                            WordToken("هلبا", "halba", "aad", "very")
                        ),
                        isCognate = true
                    ),
                    PhraseEntry(
                        id = "p2_3_5",
                        levelId = 1,
                        lessonId = "l2_3",
                        category = "Colors",
                        arabicTashkeel = "نِبِّي اللَّوْنْ الْأَزْرَقْ وَلَّا الْأَبْيَضْ",
                        arabicPlain = "نبي اللون الأزرق ولا الأبيض",
                        transliteration = "Nibbi il-loon il-azrag walla l-abyad",
                        somali = "Waxaan rabaa midabka buluugga ama caddaanka",
                        literalMeaning = "I want the blue color or the white",
                        teacherTip = "'Walla' (ولا) waa 'ama' ee Tripoli. U fiirso 'azrag' (buluug) oo mar kale leh 'G' adag!",
                        tokens = listOf(
                            WordToken("نبي", "nibbi", "waan rabaa", "I want"),
                            WordToken("اللون", "il-loon", "midabka", "color"),
                            WordToken("الأزرق", "il-azrag", "buluug", "blue"),
                            WordToken("ولا", "walla", "ama", "or"),
                            WordToken("الأبيض", "il-abyad", "cad", "white")
                        )
                    )
                )
            ),
            Lesson(
                id = "l2_2",
                levelId = 1,
                order = 5,
                titleSomali = "Maqaaxida & Shaaha (Teashops)",
                titleArabic = "المقهى والشاهي",
                description = "Ka dalbo shaaha Liibiya ee xumbada leh, cuntada, iyo qaxwada maqaaxiyaha.",
                teacherIntro = "Shaaha Liibiya ('shaahi') wuxuu leeyahay xumbo ('raghwa') iyo reexaan ama lawz. Maqaaxiyaha waa meesha ugu fiican ee lagula sheekaysto dadka!",
                phrases = listOf(
                    PhraseEntry(
                        id = "p2_2_1",
                        levelId = 1,
                        lessonId = "l2_2",
                        category = "Food & Tea",
                        arabicTashkeel = "أَعْطِيْنِي طَاسَةْ شَاهِي بَالنَّعْنَاعْ",
                        arabicPlain = "أعطيني طاسة شاهي بالنعناع",
                        transliteration = "A‘tiini taasat shaahi bin-na‘naa‘",
                        somali = "I sii koob shaah ah oo reexaan leh",
                        literalMeaning = "Give me a glass of tea with mint",
                        teacherTip = "Liibiya koobka shaaha waxaa lagu yiraahdaa 'taasa' (طاسة), shaahuna waa 'shaahi' — aad ugu dhow Soomaaliga 'shaah'!",
                        tokens = listOf(
                            WordToken("أعطيني", "a‘tiini", "i sii", "give me"),
                            WordToken("طاسة", "taasat", "koob", "glass/cup"),
                            WordToken("شاهي", "shaahi", "shaah", "tea"),
                            WordToken("بالنعناع", "bin-na‘naa‘", "reexaan leh", "with mint")
                        ),
                        isCognate = true
                    ),
                    PhraseEntry(
                        id = "p2_2_2",
                        levelId = 1,
                        lessonId = "l2_2",
                        category = "Food & Tea",
                        arabicTashkeel = "الأَكْلْ حِلُوْ هَلْبَا، يَعْطِيْكْ الصَّحَّهْ",
                        arabicPlain = "الأكل حلو هلبا، يعطيك الصحة",
                        transliteration = "Il-akil hilu halba, ya‘tiik is-sahha",
                        somali = "Cuntadu aad bay u macaan tahay, caafimaad Alle ha ku siiyo",
                        literalMeaning = "The food is very sweet/delicious, may He give you health",
                        teacherTip = "'Ya‘tiik is-sahha' waa mahadnaqa dahabiga ah cunto ama caawimo kasta kaddib gudaha Tripoli!",
                        tokens = listOf(
                            WordToken("الأكل", "il-akil", "cuntada", "food"),
                            WordToken("حلو", "hilu", "macaan", "delicious/sweet"),
                            WordToken("هلبا", "halba", "aad", "very"),
                            WordToken("يعطيك الصحة", "ya‘tiik is-sahha", "caafimaad hel", "thank you blessing")
                        )
                    ),
                    PhraseEntry(
                        id = "p2_2_3",
                        levelId = 1,
                        lessonId = "l2_2",
                        category = "Food & Tea",
                        arabicTashkeel = "أَنِي جِيعَانْ وَعَطْشَانْ",
                        arabicPlain = "أني جيعان وعطشان",
                        transliteration = "Ani jii‘aan w-‘atshaan",
                        somali = "Waan gaajaysanahay oo waan harraadsanahay",
                        literalMeaning = "I am hungry and thirsty",
                        teacherTip = "Isku-xir fudud oo cad! Dumarka waxay ku daraan '-a': 'jii‘aana w-‘atshaana'.",
                        tokens = listOf(
                            WordToken("أني", "ani", "aniga", "I"),
                            WordToken("جيعان", "jii‘aan", "gaajaysan", "hungry"),
                            WordToken("وعطشان", "w-‘atshaan", "iyo harraadsan", "and thirsty")
                        )
                    ),
                    PhraseEntry(
                        id = "p2_2_4",
                        levelId = 1,
                        lessonId = "l2_2",
                        category = "Food & Tea",
                        arabicTashkeel = "بْلَا سُكَّرْ بَالَّلهِ عَلَيْكْ",
                        arabicPlain = "بلا سكر بالله عليك",
                        transliteration = "Blaa sukkar ballaahi ‘aleyk",
                        somali = "Sonkor la'aan fadlan (Ilaahay baan kugu dhaariyay)",
                        literalMeaning = "Without sugar, by God upon you",
                        teacherTip = "'Ballaahi ‘aleyk' (بالله عليك) waa qaabka dhabta ah ee Tripoli ee 'fadlan' — dadku aad bay ugu adeegsadaan maqaaxiyaha!",
                        tokens = listOf(
                            WordToken("بلا", "blaa", "la'aan", "without"),
                            WordToken("سكر", "sukkar", "sonkor", "sugar"),
                            WordToken("بالله عليك", "ballaahi ‘aleyk", "fadlan", "Tripoli 'please'")
                        ),
                        isCognate = true,
                        replyArabic = "حَاضِرْ، عَلَى عَيْنِي وَرَاسِي!",
                        replyPlain = "حاضر، على عيني وراسي!",
                        replyTranslit = "Haadir, ‘ala ‘eyni w-raasi!",
                        replySomali = "Waa yahay, si farxad leh (ishayda iyo madaxayga)",
                        fushaContrast = "Fusha: مِنْ فَضْلِكَ  →  Tripoli: بَالَّلهِ عَلَيْكْ / مِنْ فَضْلَكْ"
                    ),
                    PhraseEntry(
                        id = "p2_2_5",
                        levelId = 1,
                        lessonId = "l2_2",
                        category = "Food & Tea",
                        arabicTashkeel = "شَرَبْنَا قَهْوَهْ مْعَا بَعْضْ",
                        arabicPlain = "شربنا قهوه معا بعض",
                        transliteration = "Sharabna gahwa m‘aa ba‘d",
                        somali = "Qaxwo ayaan wada cabnay",
                        literalMeaning = "We drank coffee together",
                        teacherTip = "U fiirso ق oo ku jira 'gahwa' (قهوة) inuu u dhawaaqo 'G' adag, Soomaaliguna u yaqaan 'qaxwo'.",
                        tokens = listOf(
                            WordToken("شربنا", "sharabna", "waan cabnay", "we drank"),
                            WordToken("قهوه", "gahwa", "qaxwo", "coffee"),
                            WordToken("معا بعض", "m‘aa ba‘d", "wada jir", "together")
                        ),
                        isCognate = true
                    )
                )
            )
        )
    ),
    LevelInfo(
        id = 2,
        titleSomali = "Xushmadda, Tirada & Qoyska",
        titleArabic = "التعارف والأرقام والعيلة",
        difficultyLabel = "Elementary",
        summary = "Is-barashada, erayada xushmadda, tirada Tripoli, saacadda, iyo qoyskaaga.",
        lessons = listOf(
            Lesson(
                id = "l1_2",
                levelId = 2,
                order = 1,
                titleSomali = "Magaca & Erayada Xushmadda",
                titleArabic = "الاسم والأدب",
                description = "Naftaada si xushmad leh u bar dadka una mahadceli qaabka Liibiya.",
                teacherIntro = "Mahadnaqa Liibiya wuxuu badanaa xambaarsan yahay duco: 'baaraka Allahu fiik' iyo 'ya‘tiik is-sahha'!",
                phrases = listOf(
                    PhraseEntry(
                        id = "p1_2_1",
                        levelId = 2,
                        lessonId = "l1_2",
                        category = "Politeness",
                        arabicTashkeel = "أَنِي اسْمِي أَحْمَدْ، وَانْتَ؟",
                        arabicPlain = "أني اسمي أحمد، وانت؟",
                        transliteration = "Ani ismi Ahmed, w-inta?",
                        somali = "Magacaygu waa Axmed, adiguna?",
                        literalMeaning = "I, my name is Ahmed, and you?",
                        teacherTip = "Dadka Tripoli waxay yiraahdaan 'ani' (أني) halka carabiga rasmiga ah laga yiraahdo 'ana'.",
                        tokens = listOf(
                            WordToken("أني", "ani", "aniga", "Tripoli 'I'"),
                            WordToken("اسمي", "ismi", "magacaygu", "name + my"),
                            WordToken("أحمد", "Ahmed", "Axmed", "name"),
                            WordToken("وانت", "w-inta", "adiguna", "and you (m)")
                        )
                    ),
                    PhraseEntry(
                        id = "p1_2_2",
                        levelId = 2,
                        lessonId = "l1_2",
                        category = "Politeness",
                        arabicTashkeel = "أَنِي مِن الصُّومَالْ",
                        arabicPlain = "أني من الصومال",
                        transliteration = "Ani min is-Soomaal",
                        somali = "Waxaan ka imid Soomaaliya",
                        literalMeaning = "I am from Somalia",
                        teacherTip = "Jumlad cad oo sharaf leh! Waxaad kaloo ku dari kartaa 'wa farihaan b-shuft-ak' (waan ku farxay kulankaaga).",
                        tokens = listOf(
                            WordToken("أني", "ani", "aniga", "Tripoli 'I'"),
                            WordToken("من", "min", "ka", "from"),
                            WordToken("الصومال", "is-Soomaal", "Soomaaliya", "country")
                        ),
                        isCognate = true
                    ),
                    PhraseEntry(
                        id = "p1_2_3",
                        levelId = 2,
                        lessonId = "l1_2",
                        category = "Politeness",
                        arabicTashkeel = "تْشَرَّفْنَا بِيْكْ",
                        arabicPlain = "تشرفنا بيك",
                        transliteration = "Tsharrafna biik",
                        somali = "Sharaf bay ii tahay barashadaadu",
                        literalMeaning = "We are honored by you",
                        teacherTip = "Soomaaliguna wuxuu isticmaalaa 'sharaf'! Dheh markaad ogaato magaca qofka.",
                        tokens = listOf(
                            WordToken("تشرفنا", "tsharrafna", "sharaf baan helnay", "we were honored"),
                            WordToken("بيك", "biik", "adiga", "with/by you")
                        ),
                        isCognate = true
                    ),
                    PhraseEntry(
                        id = "p1_2_4",
                        levelId = 2,
                        lessonId = "l1_2",
                        category = "Politeness",
                        arabicTashkeel = "بَارَكَ اللهُ فِيْكْ",
                        arabicPlain = "بارك الله فيك",
                        transliteration = "Baarakallahu fiik",
                        somali = "Mahadsanid / Allaah ha ku barakeeyo",
                        literalMeaning = "May God bless you",
                        teacherTip = "Tripoli gudaheeda, 'baarakallahu fiik' ama 'sahheet' (صحيت) waa ka badan yihiin 'shukran'.",
                        tokens = listOf(
                            WordToken("بارك", "baarak", "barakeeyo", "bless"),
                            WordToken("الله", "Allahu", "Allaah", "God"),
                            WordToken("فيك", "fiik", "adiga", "in you")
                        ),
                        isCognate = true,
                        replyArabic = "وَفِيْكْ بَارَكَ اللهُ، مَا بَيْنَا!",
                        replyPlain = "وفيك بارك الله، ما بينا!",
                        replyTranslit = "Wa fiik baarakallahu, ma beyna!",
                        replySomali = "Adigana Allaah ha ku barakeeyo, wax dhib ah ma jiraan!",
                        fushaContrast = "Tripoli also loves: صَحِّيْتْ (sahheet!) → reply: سَلَّمْكْ"
                    ),
                    PhraseEntry(
                        id = "p1_2_5",
                        levelId = 2,
                        lessonId = "l1_2",
                        category = "Politeness",
                        arabicTashkeel = "سَامِحْنِي، مَا نْعْرِفْشْ",
                        arabicPlain = "سامحني، ما نعرفش",
                        transliteration = "Saamih-ni, ma na‘rif-sh",
                        somali = "Iga raali noqo, ma aqaan",
                        literalMeaning = "Forgive me, I don't know",
                        teacherTip = "Fiiri diidmada Tripoli: 'ma' horay + '-sh' gadaal! 'Saamih' waa 'saamax' ee Soomaaliga.",
                        tokens = listOf(
                            WordToken("سامحني", "saamih-ni", "i saamax", "forgive me"),
                            WordToken("ما", "ma", "ma", "negation start"),
                            WordToken("نعرفش", "na‘rif-sh", "aqaan", "I know + -sh")
                        ),
                        isCognate = true,
                        replyArabic = "وَلَا يْهِمَّكْ، عَادِي يَا خُوْيَا",
                        replyPlain = "ولا يهمك، عادي يا خويا",
                        replyTranslit = "Wala yihimm-ak, ‘aadi yaa khuuya",
                        replySomali = "Waxba ha ka welwelin, waa caadi walaalow",
                        fushaContrast = "Fusha: لاَ أَعْرِفُ  →  Tripoli: مَا نْعْرِفْشْ (ma na‘rif-sh)"
                    )
                )
            ),
            Lesson(
                id = "l1_3",
                levelId = 2,
                order = 2,
                titleSomali = "Tirada, Waqtiga & Qoyska",
                titleArabic = "الأرقام والوقت والعيلة",
                description = "Tirada muhiimka ah, sheegidda saacadda, iyo ka hadalka qoyska.",
                teacherIntro = "U dhegayso xarafka ق ee Tripoli: 'wagt' (waqti) wuxuu u dhawaaqaa 'G' — sida Soomaaliga!",
                phrases = listOf(
                    PhraseEntry(
                        id = "p1_3_1",
                        levelId = 2,
                        lessonId = "l1_3",
                        category = "Numbers",
                        arabicTashkeel = "وَاحِدْ، زُوْزْ، تْلَاتَهْ، أَرْبَعَهْ، خَمْسَهْ",
                        arabicPlain = "واحد، زوز، تلاته، أربعه، خمسه",
                        transliteration = "Waahid, zooz, tlaata, arba‘a, khamsa",
                        somali = "Kow, labo, saddex, afar, shan",
                        literalMeaning = "One, two, three, four, five",
                        teacherTip = "Tripoli waxay u tiriyaan 'zooz' (زوز) 'labo', iyo 'tlaata' 'saddex'!",
                        tokens = listOf(
                            WordToken("واحد", "waahid", "kow", "1"),
                            WordToken("زوز", "zooz", "labo", "Tripoli '2'"),
                            WordToken("تلاته", "tlaata", "saddex", "3"),
                            WordToken("أربعه", "arba‘a", "afar", "4"),
                            WordToken("خمسه", "khamsa", "shan", "5")
                        )
                    ),
                    PhraseEntry(
                        id = "p1_3_2",
                        levelId = 2,
                        lessonId = "l1_3",
                        category = "Time",
                        arabicTashkeel = "السَّاعَهْ قَدَّاشْ تَوَّا؟",
                        arabicPlain = "الساعة قداش توا؟",
                        transliteration = "Is-saa‘a gaddaash tawwa?",
                        somali = "Saacaddu waa imisa hadda?",
                        literalMeaning = "The hour how much now?",
                        teacherTip = "Ku dhawaaq ق ee 'gaddaash' sidii 'G' adag! 'Tawwa' (توا) waa 'hadda' ee Tripoli.",
                        tokens = listOf(
                            WordToken("الساعة", "is-saa‘a", "saacaddu", "the hour"),
                            WordToken("قداش", "gaddaash", "imisa", "how much"),
                            WordToken("توا", "tawwa", "hadda", "Tripoli 'now'")
                        ),
                        isCognate = true
                    ),
                    PhraseEntry(
                        id = "p1_3_3",
                        levelId = 2,
                        lessonId = "l1_3",
                        category = "Family",
                        arabicTashkeel = "عَنْدِي خُوْ وَأُخْتْ",
                        arabicPlain = "عندي خو وأخت",
                        transliteration = "‘Andi khu w-ukht",
                        somali = "Waxaan leeyahay walaal wiil iyo walaal gabar",
                        literalMeaning = "With me is a brother and a sister",
                        teacherTip = "'‘Andi' (عندي) waa sida Tripoli loogu yiraahdo 'waan leeyahay / haystaa'.",
                        tokens = listOf(
                            WordToken("عندي", "‘andi", "waxaan leeyahay", "I have"),
                            WordToken("خو", "khu", "walaal wiil", "brother"),
                            WordToken("وأخت", "w-ukht", "iyo walaal gabar", "and sister")
                        )
                    ),
                    PhraseEntry(
                        id = "p1_3_4",
                        levelId = 2,
                        lessonId = "l1_3",
                        category = "Family",
                        arabicTashkeel = "عَيْلْتِي فَي الْحَوْشْ",
                        arabicPlain = "عيلتي في الحوش",
                        transliteration = "‘Eyl-ti fi l-hoosh",
                        somali = "Qoyskaygu guriga ayuu joogaa",
                        literalMeaning = "My family is in the house",
                        teacherTip = "Liibiya gudaha, 'al-hoosh' (الحوش) waa 'guri' — eray aad u caan ah maalin kasta!",
                        tokens = listOf(
                            WordToken("عيلتي", "‘eyl-ti", "qoyskayga", "family + my"),
                            WordToken("في", "fi", "dhexda/ku", "in"),
                            WordToken("الحوش", "il-hoosh", "guriga", "Libyan 'house'")
                        )
                    ),
                    PhraseEntry(
                        id = "p1_3_5",
                        levelId = 2,
                        lessonId = "l1_3",
                        category = "Time",
                        arabicTashkeel = "غُدْوَا صُبْحْ بِإِذْنِ اللهِ",
                        arabicPlain = "غدوا صبح بإذن الله",
                        transliteration = "Ghudwa subh b-idhnillah",
                        somali = "Berri subax, haddii Allaah idmo",
                        literalMeaning = "Tomorrow morning by God's permission",
                        teacherTip = "'Subh' waa 'subax' ee Soomaaliga, 'ghudwa' na waa erayga dhabta ah ee Tripoli ee 'berri'.",
                        tokens = listOf(
                            WordToken("غدوا", "ghudwa", "berri", "Libyan 'tomorrow'"),
                            WordToken("صبح", "subh", "subax", "morning"),
                            WordToken("بإذن الله", "b-idhnillah", "bi-idnillaah", "God willing")
                        ),
                        isCognate = true
                    )
                )
            )
        )
    ),
    LevelInfo(
        id = 3,
        titleSomali = "Wadahadal & Naxwe",
        titleArabic = "المحادثة والقواعد",
        difficultyLabel = "Intermediate",
        summary = "Everyday Tripoli verbs, future prefix, question words, negations, and phone calls.",
        lessons = listOf(
            Lesson(
                id = "l3_1",
                levelId = 3,
                order = 1,
                titleSomali = "Ficilada & Mustaqbalka",
                titleArabic = "الأفعال والمستقبل",
                description = "Master the n- / t- / y- prefixes and future b- marker in Tripoli.",
                teacherIntro = "Western Libyan verbs are super clean: 'n-' = I, 'n-...-u' = we, 'b-' in front = future ('will').",
                phrases = listOf(
                    PhraseEntry(
                        id = "p3_1_1",
                        levelId = 3,
                        lessonId = "l3_1",
                        category = "Grammar",
                        arabicTashkeel = "أَنِي نِمْشِي، نَحْنَ نِمْشُو",
                        arabicPlain = "أني نمشي، نحن نمشو",
                        transliteration = "Ani nimshi, nahna nimshu",
                        somali = "Anigu waan tagaa, annaguna waan tagnaa",
                        literalMeaning = "I go, we go",
                        teacherTip = "Golden Maghrebi/Tripoli rule: 'n-' for 'I' and 'n-...-u' for 'we'. No need to guess!",
                        tokens = listOf(
                            WordToken("نمشي", "nimshi", "waan tagaa", "I go"),
                            WordToken("نحن", "nahna", "annaga", "we"),
                            WordToken("نمشو", "nimshu", "waan tagnaa", "we go")
                        )
                    ),
                    PhraseEntry(
                        id = "p3_1_2",
                        levelId = 3,
                        lessonId = "l3_1",
                        category = "Grammar",
                        arabicTashkeel = "غُدْوَا بِنْمْشِي لِطْرَابُلْسْ",
                        arabicPlain = "غدوا بنمشي لطرابلس",
                        transliteration = "Ghudwa b-nimshi l-Taraabulus",
                        somali = "Berri waxaan aadi doonaa Tripoli",
                        literalMeaning = "Tomorrow I will go to Tripoli",
                        teacherTip = "Just attach 'b-' in front of any present verb to make it future: 'nimshi' (I go) → 'b-nimshi' (I will go).",
                        tokens = listOf(
                            WordToken("غدوا", "ghudwa", "berri", "tomorrow"),
                            WordToken("بنمشي", "b-nimshi", "waan aadi doonaa", "will + I go"),
                            WordToken("لطرابلس", "l-Taraabulus", "Tripoli", "to Tripoli")
                        )
                    ),
                    PhraseEntry(
                        id = "p3_1_3",
                        levelId = 3,
                        lessonId = "l3_1",
                        category = "Grammar",
                        arabicTashkeel = "نِفْهَمْ شْوَيَّهْ لِيْبِي",
                        arabicPlain = "نفهم شوية ليبي",
                        transliteration = "Nifham shwayya Liibi",
                        somali = "Wax yar oo Liibiyaan ah waan fahmaa",
                        literalMeaning = "I understand a little Libyan",
                        teacherTip = "'Nifham' sounds straight from Somali 'faham'! Say this proudly when chatting with locals.",
                        tokens = listOf(
                            WordToken("نفهم", "nifham", "waan fahmaa", "I understand"),
                            WordToken("شوية", "shwayya", "wax yar", "a little"),
                            WordToken("ليبي", "Liibi", "Liibiyaan", "Libyan Arabic")
                        ),
                        isCognate = true
                    ),
                    PhraseEntry(
                        id = "p3_1_4",
                        levelId = 3,
                        lessonId = "l3_1",
                        category = "Grammar",
                        arabicTashkeel = "بِنْقُوْلَّكْ حَاجَهْ مُهِمَّهْ",
                        arabicPlain = "بنقولك حاجه مهمه",
                        transliteration = "B-nguul-lak haaja muhimma",
                        somali = "Wax muhiim ah ayaan kuu sheegi doonaa",
                        literalMeaning = "I will tell you an important thing",
                        teacherTip = "Notice 'nguul' (قال) turns ق into hard Somali 'g'! And 'muhimma' matches Somali 'muhiim'.",
                        tokens = listOf(
                            WordToken("بنقولك", "b-nguul-lak", "waan kuu sheegayaa", "will tell you"),
                            WordToken("حاجه", "haaja", "wax/arrin", "thing"),
                            WordToken("مهمه", "muhimma", "muhiim", "important")
                        ),
                        isCognate = true
                    ),
                    PhraseEntry(
                        id = "p3_1_5",
                        levelId = 3,
                        lessonId = "l3_1",
                        category = "Grammar",
                        arabicTashkeel = "خَلِّيْنَا نْتْلَاقُوْ الْعَشِيَّهْ",
                        arabicPlain = "خلينا نتلاقو العشية",
                        transliteration = "Khalliina nitlaagu l-‘ashiyya",
                        somali = "Aynu galabta kulanno",
                        literalMeaning = "Let us meet in the late afternoon",
                        teacherTip = "'Khalliina' means 'let's'. 'Nitlaagu' = 'we meet' (hard 'g'!).",
                        tokens = listOf(
                            WordToken("خلينا", "khalliina", "aynu / aan", "let's"),
                            WordToken("نتلاقو", "nitlaagu", "kulanno", "we meet"),
                            WordToken("العشية", "il-‘ashiyya", "galabta", "late afternoon")
                        )
                    )
                )
            ),
            Lesson(
                id = "l3_2",
                levelId = 3,
                order = 2,
                titleSomali = "Su'aalaha & Diidmada",
                titleArabic = "الأسئلة والنفي",
                description = "Ask every key question and negate smoothly using ma ... -sh.",
                teacherIntro = "Memorize these 5 Tripoli question words: shnu (what), weyn (where), ‘alaash (why), imta (when), minu (who).",
                phrases = listOf(
                    PhraseEntry(
                        id = "p3_2_1",
                        levelId = 3,
                        lessonId = "l3_2",
                        category = "Questions",
                        arabicTashkeel = "عَلَاشْ مَا جِيْتِشْ أَمْسْ؟",
                        arabicPlain = "علاش ما جيتش أمس؟",
                        transliteration = "‘Alaash ma jiit-ish ams?",
                        somali = "Maxaad shalay u imaan weyday?",
                        literalMeaning = "Why didn't you come yesterday?",
                        teacherTip = "'‘Alaash' (علاش) means 'why' in Tripoli. Wrap 'ma ... -sh' around the past verb 'jiit' (came) to negate it!",
                        tokens = listOf(
                            WordToken("علاش", "‘alaash", "sababtee/maxaa", "Tripoli 'why'"),
                            WordToken("ما جيتش", "ma jiit-ish", "ma imaan", "didn't come"),
                            WordToken("أمس", "ams", "shalay", "yesterday")
                        )
                    ),
                    PhraseEntry(
                        id = "p3_2_2",
                        levelId = 3,
                        lessonId = "l3_2",
                        category = "Questions",
                        arabicTashkeel = "اِمْتَى بْتِطْلَعْ مِنَ الْحَوْشْ؟",
                        arabicPlain = "امتى بتطلع من الحوش؟",
                        transliteration = "Imta b-titla‘ min il-hoosh?",
                        somali = "Goorma ayaad guriga ka baxaysaa?",
                        literalMeaning = "When will you leave from the house?",
                        teacherTip = "'Imta' (امتى) is 'when'. Notice 'titla‘' literally means 'go up/exit'.",
                        tokens = listOf(
                            WordToken("امتى", "imta", "goorma", "when"),
                            WordToken("بتطلع", "b-titla‘", "baxaysaa", "will you exit"),
                            WordToken("من الحوش", "min il-hoosh", "guriga ka", "from the house")
                        )
                    ),
                    PhraseEntry(
                        id = "p3_2_3",
                        levelId = 3,
                        lessonId = "l3_2",
                        category = "Questions",
                        arabicTashkeel = "مِنُوْ الَّلِي قَالَّكْ هَكِّ؟",
                        arabicPlain = "منو اللي قالك هكي؟",
                        transliteration = "Minu illi gaal-lak hakki?",
                        somali = "Yaa sidaas kuu sheegay?",
                        literalMeaning = "Who is the one who told you like this?",
                        teacherTip = "'Minu' (منو) = who, 'gaal' (قال) = said, 'hakki' (هكي) = like this / this way.",
                        tokens = listOf(
                            WordToken("منو", "minu", "yaa", "who"),
                            WordToken("اللي", "illi", "oo/ka", "who/that"),
                            WordToken("قالك", "gaal-lak", "kuu sheegay", "told you"),
                            WordToken("هكي", "hakki", "sidaas", "like this")
                        )
                    ),
                    PhraseEntry(
                        id = "p3_2_4",
                        levelId = 3,
                        lessonId = "l3_2",
                        category = "Negation",
                        arabicTashkeel = "مَا نْفْهَمْشْ، عَاوِدْ بِشْوَيَّهْ",
                        arabicPlain = "ما نفهمش، عاود بشويه",
                        transliteration = "Ma nifham-sh, ‘aawid bi-shwayya",
                        somali = "Ma fahmin, si tartiib ah ugu celi",
                        literalMeaning = "I don't understand, repeat slowly",
                        teacherTip = "Your #1 lifesaver phrase in real conversations! People in Tripoli will gladly slow down for you.",
                        tokens = listOf(
                            WordToken("ما نفهمش", "ma nifham-sh", "ma fahmo", "I don't understand"),
                            WordToken("عاود", "‘aawid", "ku celi", "repeat"),
                            WordToken("بشويه", "bi-shwayya", "tartiib", "slowly")
                        )
                    ),
                    PhraseEntry(
                        id = "p3_2_5",
                        levelId = 3,
                        lessonId = "l3_2",
                        category = "Negation",
                        arabicTashkeel = "مَشْ مُشْكِلَهْ، عَادِيْ",
                        arabicPlain = "مش مشكلة، عادي",
                        transliteration = "Mush mushkila, ‘aadi",
                        somali = "Dhib malaha, waa caadi",
                        literalMeaning = "Not a problem, normal/fine",
                        teacherTip = "For nouns and adjectives (not verbs), use 'mush' (مش). Both 'mushkila' and '‘aadi' are Somali cognates!",
                        tokens = listOf(
                            WordToken("مش", "mush", "ma aha", "not (noun)"),
                            WordToken("مشكلة", "mushkila", "mushkilad/dhib", "problem"),
                            WordToken("عادي", "‘aadi", "caadi", "normal/fine")
                        ),
                        isCognate = true
                    )
                )
            ),
            Lesson(
                id = "l3_3",
                levelId = 3,
                order = 3,
                titleSomali = "Telefoonka & Ballamaha",
                titleArabic = "التلفون والمواعيد",
                description = "Call friends, arrange plans, and confirm timing smoothly.",
                teacherIntro = "Tripoli phone calls start warmly and check your signal and time before setting plans.",
                phrases = listOf(
                    PhraseEntry(
                        id = "p3_3_1",
                        levelId = 3,
                        lessonId = "l3_3",
                        category = "Phone",
                        arabicTashkeel = "أَلُو، تِسْمَعْ فِيَّا؟",
                        arabicPlain = "ألو، تسمع فيا؟",
                        transliteration = "Alo, tisma‘ fiyya?",
                        somali = "Alo, ma i maqlaysaa?",
                        literalMeaning = "Hello, do you hear me?",
                        teacherTip = "'Fiyya' literally means 'in me', used naturally with verbs of hearing/seeing in Libyan.",
                        tokens = listOf(
                            WordToken("ألو", "alo", "alo", "phone hello"),
                            WordToken("تسمع", "tisma‘", "maqlaysaa", "you hear"),
                            WordToken("فيا", "fiyya", "i / aniga", "me")
                        )
                    ),
                    PhraseEntry(
                        id = "p3_3_2",
                        levelId = 3,
                        lessonId = "l3_3",
                        category = "Phone",
                        arabicTashkeel = "أَنِي فَي الطَّرِيقْ، عَشْرَ دْقَايِقْ",
                        arabicPlain = "أني في الطريق، عشر دقايق",
                        transliteration = "Ani fi t-tariig, ‘ashra dgaayig",
                        somali = "Wadada ayaan ku jiraa, toban daqiiqo",
                        literalMeaning = "I am on the road, ten minutes",
                        teacherTip = "Look at those double hard-g sounds in 'dgaayig' (دقايق) — matches Somali 'daqiiqad'!",
                        tokens = listOf(
                            WordToken("في الطريق", "fi t-tariig", "wadada ku jira", "on the way"),
                            WordToken("عشر", "‘ashra", "toban", "ten"),
                            WordToken("دقايق", "dgaayig", "daqiiqo", "minutes")
                        ),
                        isCognate = true
                    ),
                    PhraseEntry(
                        id = "p3_3_3",
                        levelId = 3,
                        lessonId = "l3_3",
                        category = "Plans",
                        arabicTashkeel = "تَوَّا نْكَلِّمَكْ بَعْدْ شْوَيَّهْ",
                        arabicPlain = "توا نكلمك بعد شوية",
                        transliteration = "Tawwa nkallim-ak ba‘d shwayya",
                        somali = "Hadda kaddib wax yar ayaan kula soo hadli doonaa",
                        literalMeaning = "Soon I'll call/talk to you after a little",
                        teacherTip = "Using 'tawwa' before a verb adds a reassuring 'in just a bit / I'll handle it right away' tone.",
                        tokens = listOf(
                            WordToken("توا", "tawwa", "hadda/dhowaan", "soon/now"),
                            WordToken("نكلمك", "nkallim-ak", "kula hadlaa", "I talk to you"),
                            WordToken("بعد شوية", "ba‘d shwayya", "wax yar kaddib", "in a little while")
                        )
                    ),
                    PhraseEntry(
                        id = "p3_3_4",
                        levelId = 3,
                        lessonId = "l3_3",
                        category = "Plans",
                        arabicTashkeel = "عَنْدَكْ وَقْتْ اللَّيْلَهْ؟",
                        arabicPlain = "عندك وقت الليلة؟",
                        transliteration = "‘Andak wagt il-leyla?",
                        somali = "Caawa waqti ma haysataa?",
                        literalMeaning = "Do you have time tonight?",
                        teacherTip = "Very common invitation starter! Reply 'aywa, faadi' (yes, I'm free) or 'mashghuul shwayya' (a bit busy).",
                        tokens = listOf(
                            WordToken("عندك", "‘andak", "ma haysataa", "you have"),
                            WordToken("وقت", "wagt", "waqti", "time"),
                            WordToken("الليلة", "il-leyla", "caawa", "tonight")
                        ),
                        isCognate = true
                    ),
                    PhraseEntry(
                        id = "p3_3_5",
                        levelId = 3,
                        lessonId = "l3_3",
                        category = "Phone",
                        arabicTashkeel = "بَاهِي، نْشُوفَكْ عْلَى خَيْرْ",
                        arabicPlain = "باهي، نشوفك على خير",
                        transliteration = "Baahi, nshuuf-ak ‘ala kheyr",
                        somali = "Haye, wanaag baynu ku kulmi doonnaa",
                        literalMeaning = "Okay, I'll see you upon goodness",
                        teacherTip = "'Baahi' (باهي) is the quintessential Tripoli 'okay / sounds good / alright!'",
                        tokens = listOf(
                            WordToken("باهي", "baahi", "haye / wacan", "Tripoli 'okay'"),
                            WordToken("نشوفك", "nshuuf-ak", "waan ku arkaa", "I see you"),
                            WordToken("على خير", "‘ala kheyr", "wanaag ku", "in goodness")
                        ),
                        replyArabic = "تِلَاقُو عَلَى خَيْرْ، دِيرْ بَالَكْ!",
                        replyPlain = "تلاقو على خير، دير بالك!",
                        replyTranslit = "Tlaagu ‘ala kheyr, diir baal-ak!",
                        replySomali = "Wanaag baynu ku kulmi doonnaa, taxadar!",
                        fushaContrast = "Tripoli farewells almost always add: دِيرْ بَالَكْ (be careful!)"
                    )
                )
            )
        )
    )
)
