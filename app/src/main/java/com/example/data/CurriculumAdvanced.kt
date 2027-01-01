package com.example.data

import com.example.model.Lesson
import com.example.model.LevelInfo
import com.example.model.PhraseEntry
import com.example.model.WordToken

internal val tripoliLevels4to5: List<LevelInfo> = listOf(
    LevelInfo(
        id = 4,
        titleSomali = "Dhaqanka & Magaalada",
        titleArabic = "الشارع والثقافة",
        difficultyLabel = "Upper-Int.",
        summary = "Authentic Tripoli street fillers, work & housing, pharmacy/health, and warm hospitality.",
        lessons = listOf(
            Lesson(
                id = "l4_1",
                levelId = 4,
                order = 1,
                titleSomali = "Erayada Caanka ah ee Tripoli",
                titleArabic = "كلمات طرابلسية مشهورة",
                description = "Sound like a local using everyday Libyan fillers and reactions.",
                teacherIntro = "These 5 words make your Arabic instantly recognizable as Tripoli/Western Libyan!",
                phrases = listOf(
                    PhraseEntry(
                        id = "p4_1_1",
                        levelId = 4,
                        lessonId = "l4_1",
                        category = "Tripoli Slang",
                        arabicTashkeel = "زَعْمَا صَحّ هَالْكَلَامْ؟",
                        arabicPlain = "زعما صح هالكلام؟",
                        transliteration = "Za‘ma sahh hal-kalaam?",
                        somali = "Tolow warkaasi run miyuu yahay?",
                        literalMeaning = "I wonder, is this talk true?",
                        teacherTip = "'Za‘ma' (زعما) carries curiosity or gentle doubt — like Somali 'tolow / malaha / run miyaa?'",
                        tokens = listOf(
                            WordToken("زعما", "za‘ma", "tolow / run miyaa", "wonder filler"),
                            WordToken("صح", "sahh", "run/sax", "true/correct"),
                            WordToken("هالكلام", "hal-kalaam", "hadalkaan", "this talk")
                        )
                    ),
                    PhraseEntry(
                        id = "p4_1_2",
                        levelId = 4,
                        lessonId = "l4_1",
                        category = "Tripoli Slang",
                        arabicTashkeel = "بَاهِيْ بَاهِيْ، فَاهِمَكْ",
                        arabicPlain = "باهي باهي، فاهمك",
                        transliteration = "Baahi baahi, faahm-ak",
                        somali = "Haye haye, waan ku fahamsanahay",
                        literalMeaning = "Okay okay, understanding you",
                        teacherTip = "Repeating 'baahi baahi' shows warm agreement and reassures the speaker you are following closely.",
                        tokens = listOf(
                            WordToken("باهي باهي", "baahi baahi", "haye haye", "emphatic okay"),
                            WordToken("فاهملك", "faahm-ak", "ku fahamsan", "understanding you")
                        )
                    ),
                    PhraseEntry(
                        id = "p4_1_3",
                        levelId = 4,
                        lessonId = "l4_1",
                        category = "Tripoli Slang",
                        arabicTashkeel = "فُوتْ الْمَوْضُوعْ خَلَاصْ",
                        arabicPlain = "فوت الموضوع خلاص",
                        transliteration = "Fuut il-mawduu‘ khalaas",
                        somali = "Mawduuca iska daa, way dhammaatay",
                        literalMeaning = "Pass the topic, finished",
                        teacherTip = "'Fuut' (فوت) means 'skip it / let it go'. 'Khalaas' (خلاص) closes the matter cleanly.",
                        tokens = listOf(
                            WordToken("فوت", "fuut", "iska dhaaf", "let pass/skip"),
                            WordToken("الموضوع", "il-mawduu‘", "mawduuca", "the topic"),
                            WordToken("خلاص", "khalaas", "waa dhammaatay", "done/enough")
                        )
                    ),
                    PhraseEntry(
                        id = "p4_1_4",
                        levelId = 4,
                        lessonId = "l4_1",
                        category = "Tripoli Slang",
                        arabicTashkeel = "غَيْرْ قُولِّي الصَّرَاحَهْ",
                        arabicPlain = "غير قولي الصراحة",
                        transliteration = "Gheer guul-li is-saraaha",
                        somali = "Runta uun ii sheeg",
                        literalMeaning = "Just tell me the honesty",
                        teacherTip = "Tripoli speakers love starting soft requests with 'gheer' (غير) meaning 'just/simply'.",
                        tokens = listOf(
                            WordToken("غير", "gheer", "uun / kaliya", "just/simply"),
                            WordToken("قولي", "guul-li", "ii sheeg", "tell me"),
                            WordToken("الصراحة", "is-saraaha", "runta", "honesty")
                        )
                    ),
                    PhraseEntry(
                        id = "p4_1_5",
                        levelId = 4,
                        lessonId = "l4_1",
                        category = "Tripoli Slang",
                        arabicTashkeel = "يَا رَاجِلْ، مَا تْخَمِّمْشْ",
                        arabicPlain = "يا راجل، ما تخممش",
                        transliteration = "Yaa raajil, ma tkhammim-sh",
                        somali = "War ninyahow, ha welwelin",
                        literalMeaning = "Oh man, do not overthink/worry",
                        teacherTip = "'T-khammim' (تخمم) is a classic Maghrebi/Libyan verb meaning 'to worry / think deeply'.",
                        tokens = listOf(
                            WordToken("يا راجل", "yaa raajil", "ninyahow", "friendly address"),
                            WordToken("ما تخممش", "ma tkhammim-sh", "ha welwelin", "don't worry")
                        )
                    )
                )
            ),
            Lesson(
                id = "l4_2",
                levelId = 4,
                order = 2,
                titleSomali = "Shaqada & Guriga",
                titleArabic = "الشغل والسكن",
                description = "Talk about work hours, renting apartments, and daily responsibilities.",
                teacherIntro = "These practical phrases help students, workers, and newcomers handle real life smoothly in Tripoli.",
                phrases = listOf(
                    PhraseEntry(
                        id = "p4_2_1",
                        levelId = 4,
                        lessonId = "l4_2",
                        category = "Work & Home",
                        arabicTashkeel = "أَنِي نْخْدِمْ فَي شَرِكَهْ",
                        arabicPlain = "أني نخدم في شركه",
                        transliteration = "Ani nikhdim fi sharika",
                        somali = "Waxaan ka shaqeeyaa shirkad",
                        literalMeaning = "I work in a company",
                        teacherTip = "Western Libya uses 'nikhdim' (نخدم) for 'I work'. Somali shares 'shirkad' (company)!",
                        tokens = listOf(
                            WordToken("نخدم", "nikhdim", "waan shaqeeyaa", "Libyan 'I work'"),
                            WordToken("في", "fi", "dhexda/ka", "in"),
                            WordToken("شركه", "sharika", "shirkad", "company")
                        ),
                        isCognate = true
                    ),
                    PhraseEntry(
                        id = "p4_2_2",
                        levelId = 4,
                        lessonId = "l4_2",
                        category = "Work & Home",
                        arabicTashkeel = "نْدَوِّرْ عْلَى شُقَّهْ لِلْإِيْجَارْ",
                        arabicPlain = "ندور على شقه للإيجار",
                        transliteration = "Ndawwir ‘ala shugga lil-iijaar",
                        somali = "Waxaan raadinayaa guri kiro ah",
                        literalMeaning = "I am looking for an apartment for rent",
                        teacherTip = "'Ndawwir ‘ala' = 'I search for'. Double ق in 'shugga' (apartment) is a crisp hard 'g'!",
                        tokens = listOf(
                            WordToken("ندور على", "ndawwir ‘ala", "waan raadinayaa", "I look for"),
                            WordToken("شقه", "shugga", "guri/qolal", "apartment"),
                            WordToken("للإيجار", "lil-iijaar", "kiro ah", "for rent")
                        )
                    ),
                    PhraseEntry(
                        id = "p4_2_3",
                        levelId = 4,
                        lessonId = "l4_2",
                        category = "Work & Home",
                        arabicTashkeel = "الْإِيْجَارْ قَدَّاشْ فَي الشَّهَرْ؟",
                        arabicPlain = "الإيجار قداش في الشهر؟",
                        transliteration = "Il-iijaar gaddaash fi sh-shahar?",
                        somali = "Kiradu waa imisa bishii?",
                        literalMeaning = "The rent how much in the month?",
                        teacherTip = "Ask this before signing or moving in. Add 'shamil id-daww w-il-mayya?' (including electricity and water?).",
                        tokens = listOf(
                            WordToken("الإيجار", "il-iijaar", "kirada", "rent"),
                            WordToken("قداش", "gaddaash", "imisa", "how much"),
                            WordToken("في الشهر", "fi sh-shahar", "bishii", "per month")
                        )
                    ),
                    PhraseEntry(
                        id = "p4_2_4",
                        levelId = 4,
                        lessonId = "l4_2",
                        category = "Work & Home",
                        arabicTashkeel = "عَنْدِي مَوْعِدْ غُدْوَا الصُّبْحْ",
                        arabicPlain = "عندي موعد غدوا الصبح",
                        transliteration = "‘Andi maw‘id ghudwa s-subh",
                        somali = "Berri subax ballan ayaan leeyahay",
                        literalMeaning = "I have an appointment tomorrow morning",
                        teacherTip = "Always use 'ghudwa' (غدوا) for 'tomorrow' in authentic Tripoli speech — that instantly marks you as speaking true Libyan, not Egyptian!",
                        tokens = listOf(
                            WordToken("عندي", "‘andi", "waxaan leeyahay", "I have"),
                            WordToken("موعد", "maw‘id", "ballan", "appointment"),
                            WordToken("غدوا الصبح", "ghudwa s-subh", "berri subax", "Libyan 'tomorrow morning'")
                        ),
                        fushaContrast = "Fusha: غَداً  →  Tripoli: غُدْوَا (ghudwa)"
                    ),
                    PhraseEntry(
                        id = "p4_2_5",
                        levelId = 4,
                        lessonId = "l4_2",
                        category = "Work & Home",
                        arabicTashkeel = "مُعَلِّم، تْقْدِرْ تْسَاعِدْنِي شْوَيَّهْ؟",
                        arabicPlain = "معلم، تقدر تساعدني شوية؟",
                        transliteration = "M‘allim, tigdir tsaa‘id-ni shwayya?",
                        somali = "Macallin/Xirfadle, wax yar ma i caawin kartaa?",
                        literalMeaning = "Master/craftsman, can you help me a little?",
                        teacherTip = "In Tripoli, 'm‘allim' is a respectful word for a skilled worker, boss, or shop master — just like Somali 'macallin'!",
                        tokens = listOf(
                            WordToken("معلم", "m‘allim", "macallin/xirfadle", "master/teacher"),
                            WordToken("تقدر", "tigdir", "ma kartaa", "can you"),
                            WordToken("تساعدني", "tsaa‘id-ni", "i caawisaa", "help me")
                        ),
                        isCognate = true
                    )
                )
            ),
            Lesson(
                id = "l4_3",
                levelId = 4,
                order = 3,
                titleSomali = "Caafimaadka & Martigelinta",
                titleArabic = "الصحة والضيافة",
                description = "Describe symptoms at a pharmacy and respond warmly as a guest.",
                teacherIntro = "Notice how deeply Tripoli culture honors guests and wishes speedy recovery ('laa baas ‘aleyk').",
                phrases = listOf(
                    PhraseEntry(
                        id = "p4_3_1",
                        levelId = 4,
                        lessonId = "l4_3",
                        category = "Health",
                        arabicTashkeel = "رَاسِي يُوجَعْ فِيَّا هَلْبَا",
                        arabicPlain = "راسي يوجع فيا هلبا",
                        transliteration = "Raasi yuuja‘ fiyya halba",
                        somali = "Madaxa ayaa aad ii xanuunaya",
                        literalMeaning = "My head hurts in me a lot",
                        teacherTip = "Swap 'raasi' (my head) with 'batni' (my stomach) or 'dhahri' (my back) anytime at a clinic.",
                        tokens = listOf(
                            WordToken("راسي", "raasi", "madaxayga", "my head"),
                            WordToken("يوجع فيا", "yuuja‘ fiyya", "ii xanuunaya", "hurts me"),
                            WordToken("هلبا", "halba", "aad", "very much")
                        )
                    ),
                    PhraseEntry(
                        id = "p4_3_2",
                        levelId = 4,
                        lessonId = "l4_3",
                        category = "Health",
                        arabicTashkeel = "وَيْنْ أَقْرَبْ صَيْدَلِيَّهْ هْنِيْ؟",
                        arabicPlain = "وين أقرب صيدلية هني؟",
                        transliteration = "Weyn agrab saydaliyya hni?",
                        somali = "Aaway farmashiyaha ugu dhow halkaan?",
                        literalMeaning = "Where is the nearest pharmacy here?",
                        teacherTip = "Pronounce ق in 'agrab' (nearest) as hard Somali 'g'.",
                        tokens = listOf(
                            WordToken("وين", "weyn", "aaway", "where"),
                            WordToken("أقرب", "agrab", "ugu dhow", "nearest"),
                            WordToken("صيدلية", "saydaliyya", "farmashiye", "pharmacy")
                        )
                    ),
                    PhraseEntry(
                        id = "p4_3_3",
                        levelId = 4,
                        lessonId = "l4_3",
                        category = "Hospitality",
                        arabicTashkeel = "لَا بَاسْ عَلَيْكْ، سَلَامْتَكْ",
                        arabicPlain = "لا باس عليك، سلامتك",
                        transliteration = "Laa baas ‘aleyk, salaamt-ak",
                        somali = "Wax dhib ah ma jiraan, Allaha ku caafiyo",
                        literalMeaning = "No harm upon you, your safety/health",
                        teacherTip = "Said whenever someone is sick, tired, or slips. Reply with 'Allah ysallm-ak' (May God keep you safe).",
                        tokens = listOf(
                            WordToken("لا باس عليك", "laa baas ‘aleyk", "caafimaad hel", "get well soon"),
                            WordToken("سلامتك", "salaamt-ak", "badbaadadaada", "your wellness")
                        ),
                        isCognate = true
                    ),
                    PhraseEntry(
                        id = "p4_3_4",
                        levelId = 4,
                        lessonId = "l4_3",
                        category = "Hospitality",
                        arabicTashkeel = "تْفَضَّلْ، الْحَوْشْ حَوْشَكْ",
                        arabicPlain = "تفضل، الحوش حوشك",
                        transliteration = "Tfaddal, il-hoosh hoosh-ak",
                        somali = "Soo dhawoow, gurigu waa gurigaagii",
                        literalMeaning = "Please enter, the house is your house",
                        teacherTip = "Classic Tripoli hospitality — guests are welcomed like family right at the door.",
                        tokens = listOf(
                            WordToken("تفضل", "tfaddal", "soo dhawoow", "welcome/go ahead"),
                            WordToken("الحوش حوشك", "il-hoosh hoosh-ak", "gurigu waa gurigaaga", "make yourself home")
                        )
                    ),
                    PhraseEntry(
                        id = "p4_3_5",
                        levelId = 4,
                        lessonId = "l4_3",
                        category = "Hospitality",
                        arabicTashkeel = "مَا فِيْشْ تَكْلِيفْ، كُلْنَا خُوْتْ",
                        arabicPlain = "ما فيش تكليف، كلنا خوت",
                        transliteration = "Ma fiish takliif, kul-na khuut",
                        somali = "Ha xishoonin, dhammaanteen walaalo ayaan nahay",
                        literalMeaning = "There is no formality/burden, we are all brothers",
                        teacherTip = "'Khuut' (خوت) is the Libyan plural of 'brother' (family/siblings).",
                        tokens = listOf(
                            WordToken("ما فيش", "ma fiish", "ma jiro", "there is no"),
                            WordToken("تكليف", "takliif", "culays/xishood", "formality"),
                            WordToken("كلنا خوت", "kul-na khuut", "dhammaanteen walaalo", "we're all family")
                        ),
                        replyArabic = "رَبِّي يْخَلِّيْكْ، صَحِّيْتْ هَلْبَا!",
                        replyPlain = "ربي يخليك، صحيت هلبا!",
                        replyTranslit = "Rabbi ykhalliik, sahheet halba!",
                        replySomali = "Rabbi ha ku daayo, aad baad u mahadsan tahay!"
                    )
                )
            ),
            Lesson(
                id = "l4_4",
                levelId = 4,
                order = 4,
                titleSomali = "Sida Dadka Tripoli U Wada Hadlaan",
                titleArabic = "هدرزة طرابلس اليومية",
                description = "Authentic street compliments, checking in on friends, warnings, and real Libyan banter.",
                teacherIntro = "Libyans call casual friendly chat 'hadarza' (هدرزة)! Master these phrases to sound completely natural in cafés, shops, and family homes.",
                phrases = listOf(
                    PhraseEntry(
                        id = "p4_4_1",
                        levelId = 4,
                        lessonId = "l4_4",
                        category = "Tripoli Chat",
                        arabicTashkeel = "مْنَوِّرْ يَا غَالِي!",
                        arabicPlain = "منور يا غالي!",
                        transliteration = "Mnawwir yaa ghaali!",
                        somali = "Waad na iftiimisay walaalow qaali ah!",
                        literalMeaning = "You are illuminating/shining, oh dear one!",
                        teacherTip = "One of the #1 warmest Tripoli words! Use it when greeting a friend, thanking a helper, or praising someone.",
                        tokens = listOf(
                            WordToken("منور", "mnawwir", "iftiin/wanaag", "Tripoli warm praise"),
                            WordToken("يا غالي", "yaa ghaali", "qaali yahow", "dear friend")
                        ),
                        isCognate = true,
                        replyArabic = "بْنُوْرَكْ يَا خُوْيَا!",
                        replyPlain = "بنورك يا خويا!",
                        replyTranslit = "B-nuur-ak yaa khuuya!",
                        replySomali = "Iftiinkaaga weeye walaalow!"
                    ),
                    PhraseEntry(
                        id = "p4_4_2",
                        levelId = 4,
                        lessonId = "l4_4",
                        category = "Tripoli Chat",
                        arabicTashkeel = "خَيْرَكْ؟ شِنْ صَايِرْ؟",
                        arabicPlain = "خيرك؟ شن صاير؟",
                        transliteration = "Kheyr-ak? Shin saayir?",
                        somali = "Maxaa kugu dhacay? Maxaa jira?",
                        literalMeaning = "What's your well-being? What's happening?",
                        teacherTip = "Whenever a friend looks tired, surprised, or quiet, Tripoli speakers immediately ask 'kheyrak?' (خيرك؟).",
                        tokens = listOf(
                            WordToken("خيرك", "kheyr-ak", "maxaa kugu dhacay", "what's wrong?"),
                            WordToken("شن صاير", "shin saayir", "maxaa dhacay", "what's happening")
                        ),
                        replyArabic = "مَا فِي شَيْ، غَيْرْ تَعْبَانْ شْوَيَّهْ",
                        replyPlain = "ما في شي، غير تعبان شوية",
                        replyTranslit = "Ma fi shay, gheer ta‘baan shwayya",
                        replySomali = "Waxba ma jiraan, xoogaa baan daalanahay uun"
                    ),
                    PhraseEntry(
                        id = "p4_4_3",
                        levelId = 4,
                        lessonId = "l4_4",
                        category = "Tripoli Chat",
                        arabicTashkeel = "دِيرْ بَالَكْ عْلَى رُوْحَكْ!",
                        arabicPlain = "دير بالك على روحك!",
                        transliteration = "Diir baal-ak ‘ala ruuh-ak!",
                        somali = "Naftaada u taxadar / is ilaali!",
                        literalMeaning = "Put your mind upon your soul!",
                        teacherTip = "'Diir' (دير = do/make) is a HUGE Western Libyan verb! People say 'diir baalak' every time you leave.",
                        tokens = listOf(
                            WordToken("دير بالك", "diir baal-ak", "taxadar", "be careful"),
                            WordToken("على روحك", "‘ala ruuh-ak", "naftaada", "for yourself")
                        ),
                        replyArabic = "حَاضِرْ، وْانْتَ كَذَلِكْ!",
                        replyPlain = "حاضر، وانت كذلك!",
                        replyTranslit = "Haadir, w-inta kadhaalik!",
                        replySomali = "Waa yahay, adiguna sidoo kale!",
                        fushaContrast = "Fusha: اِنْتَبِهْ لِنَفْسِكَ  →  Tripoli: دِيرْ بَالَكْ عْلَى رُوْحَكْ"
                    ),
                    PhraseEntry(
                        id = "p4_4_4",
                        levelId = 4,
                        lessonId = "l4_4",
                        category = "Tripoli Chat",
                        arabicTashkeel = "شْنُّو نْدِيرُ تَوَّا تَوَّا؟",
                        arabicPlain = "شنو نديرو توا توا؟",
                        transliteration = "Shnu ndiiru tawwa tawwa?",
                        somali = "Maxaan samaynaynaa hadda isla markiiba?",
                        literalMeaning = "What do we do right now now?",
                        teacherTip = "Doubling 'tawwa tawwa' adds urgency — meaning 'right this very second!'.",
                        tokens = listOf(
                            WordToken("شنو", "shnu", "maxaan", "what"),
                            WordToken("نديرو", "ndiiru", "samaynaa", "we do/make"),
                            WordToken("توا توا", "tawwa tawwa", "isla hadda", "right now")
                        ),
                        fushaContrast = "Fusha: مَاذَا نَفْعَلُ الْآنَ؟  →  Tripoli: شْنُّو نْدِيرُ تَوَّا؟"
                    ),
                    PhraseEntry(
                        id = "p4_4_5",
                        levelId = 4,
                        lessonId = "l4_4",
                        category = "Tripoli Chat",
                        arabicTashkeel = "خَلِّيْهَا عَلَيَّ، مَا تْدَوِّرْشْ!",
                        arabicPlain = "خليها علي، ما تدورش!",
                        transliteration = "Khalli-ha ‘alayya, ma tdawwir-sh!",
                        somali = "Aniga ii daa, ha ka welwelin!",
                        literalMeaning = "Leave it on me, don't search/bother!",
                        teacherTip = "True Tripoli generosity! Said when a friend insists on paying for tea or stresses over a small problem.",
                        tokens = listOf(
                            WordToken("خليها علي", "khalli-ha ‘alayya", "aniga ii daa", "on me / I got it"),
                            WordToken("ما تدورش", "ma tdawwir-sh", "ha ka welwelin", "don't worry/mind")
                        ),
                        replyArabic = "مَا تْقَصِّرْشْ، صَحِّيْتْ!",
                        replyPlain = "ما تقصرش، صحيت!",
                        replyTranslit = "Ma tgassir-sh, sahheet!",
                        replySomali = "Waxba kama gaabin, mahadsanid!"
                    ),
                    PhraseEntry(
                        id = "p4_4_6",
                        levelId = 4,
                        lessonId = "l4_4",
                        category = "Tripoli Chat",
                        arabicTashkeel = "تَعَالَ هْنِيْ وَلَّا اِسْتَنَّى غَادِيْ",
                        arabicPlain = "تعال هني ولا استنى غادي",
                        transliteration = "Ta‘aala hni walla istanna ghaadi",
                        somali = "Halkaan kaalay ama halkaas (meeshaas fog) ku sug",
                        literalMeaning = "Come here or wait over there",
                        teacherTip = "Two pure Libyan location words you will hear 50 times a day: 'hni' (هني = here) and 'ghaadi' (غادي = over there)!",
                        tokens = listOf(
                            WordToken("تعال هني", "ta‘aala hni", "halkaan kaalay", "come here"),
                            WordToken("استنى", "istanna", "sug", "wait"),
                            WordToken("غادي", "ghaadi", "meeshaas", "over there")
                        ),
                        fushaContrast = "Fusha: هُنَا / هُنَاكَ  →  Tripoli: هْنِي / غَادِي"
                    )
                )
            )
        )
    ),
    LevelInfo(
        id = 5,
        titleSomali = "Heerka Sare & Maahmaahyada",
        titleArabic = "الإتقان والأمثال",
        difficultyLabel = "Advanced",
        summary = "Authentic Tripoli proverbs, fast-speech contractions, debate expressions, and subtle wisdom.",
        lessons = listOf(
            Lesson(
                id = "l5_1",
                levelId = 5,
                order = 1,
                titleSomali = "Maahmaahyada Liibiya",
                titleArabic = "أمثال ليبية",
                description = "Wisdom passed through generations in Tripoli courtyards and cafés.",
                teacherIntro = "Using even one Libyan proverb correctly earns huge admiration and smiles from native speakers!",
                phrases = listOf(
                    PhraseEntry(
                        id = "p5_1_1",
                        levelId = 5,
                        lessonId = "l5_1",
                        category = "Proverbs",
                        arabicTashkeel = "الصَّبْرْ مِفْتَاحْ الْفَرَجْ",
                        arabicPlain = "الصبر مفتاح الفرج",
                        transliteration = "Is-sabr miftaah il-faraj",
                        somali = "Sabirku waa furaha farajka (guusha)",
                        literalMeaning = "Patience is the key to relief",
                        teacherTip = "Deeply shared proverb in both Libyan and Somali wisdom traditions!",
                        tokens = listOf(
                            WordToken("الصبر", "is-sabr", "sabirka", "patience"),
                            WordToken("مفتاح", "miftaah", "furaha", "key"),
                            WordToken("الفرج", "il-faraj", "farajka", "relief")
                        ),
                        isCognate = true
                    ),
                    PhraseEntry(
                        id = "p5_1_2",
                        levelId = 5,
                        lessonId = "l5_1",
                        category = "Proverbs",
                        arabicTashkeel = "الْجَارْ قَبْلْ الدَّارْ",
                        arabicPlain = "الجار قبل الدار",
                        transliteration = "Il-jaar gabl id-daar",
                        somali = "Deriska ka hor guriga",
                        literalMeaning = "The neighbor before the house",
                        teacherTip = "Libyan proverb teaching that good neighbors matter even more than the building itself.",
                        tokens = listOf(
                            WordToken("الجار", "il-jaar", "deriska", "neighbor"),
                            WordToken("قبل", "gabl", "ka hor", "before"),
                            WordToken("الدار", "id-daar", "guriga", "the house")
                        ),
                        isCognate = true
                    ),
                    PhraseEntry(
                        id = "p5_1_3",
                        levelId = 5,
                        lessonId = "l5_1",
                        category = "Proverbs",
                        arabicTashkeel = "الَّلِي فَاتْ مَاتْ",
                        arabicPlain = "اللي فات مات",
                        transliteration = "Illi faat maat",
                        somali = "Wixii tagay waa dhamaadeen",
                        literalMeaning = "What has passed has died",
                        teacherTip = "Short, rhythmic, and unforgettable! Said to encourage someone to move on forward.",
                        tokens = listOf(
                            WordToken("اللي", "illi", "wixii", "that which"),
                            WordToken("فات", "faat", "tagay", "passed"),
                            WordToken("مات", "maat", "dhintay/dhammaaday", "died")
                        )
                    ),
                    PhraseEntry(
                        id = "p5_1_4",
                        levelId = 5,
                        lessonId = "l5_1",
                        category = "Proverbs",
                        arabicTashkeel = "الْكَلِمَهْ الطَّيِّبَهْ صَدَقَهْ",
                        arabicPlain = "الكلمة الطيبة صدقة",
                        transliteration = "Il-kalima t-tayyiba sadaga",
                        somali = "Erayga wanaagsan waa sadaqo",
                        literalMeaning = "A kind word is charity",
                        teacherTip = "Pronounce 'sadaga' with Tripoli hard 'g'. Timeless cultural etiquette in both countries.",
                        tokens = listOf(
                            WordToken("الكلمة", "il-kalima", "erayga", "word"),
                            WordToken("الطيبة", "it-tayyiba", "wanaagsan", "kind/good"),
                            WordToken("صدقة", "sadaga", "sadaqo", "charity")
                        ),
                        isCognate = true
                    ),
                    PhraseEntry(
                        id = "p5_1_5",
                        levelId = 5,
                        lessonId = "l5_1",
                        category = "Proverbs",
                        arabicTashkeel = "مَدّ رِجْلَيْكْ عْلَى قَدّ لْحَافَكْ",
                        arabicPlain = "مد رجليك على قد لحافك",
                        transliteration = "Midd rijleyk ‘ala gadd lhaaf-ak",
                        somali = "Lugahaaga u fidi inta go'aagu le'eg yahay",
                        literalMeaning = "Stretch your legs to the measure of your blanket",
                        teacherTip = "Meaning: live within your means! Notice 'gadd' uses hard Tripoli 'g'.",
                        tokens = listOf(
                            WordToken("مد", "midd", "fidi", "stretch"),
                            WordToken("رجليك", "rijleyk", "lugahaaga", "your legs"),
                            WordToken("على قد", "‘ala gadd", "inta le'eg", "according to"),
                            WordToken("لحافك", "lhaaf-ak", "go'aaga", "your blanket")
                        )
                    )
                )
            ),
            Lesson(
                id = "l5_2",
                levelId = 5,
                order = 2,
                titleSomali = "Hadalka Degdegga & Doodda",
                titleArabic = "الكلام السريع والنقاش",
                description = "Fast-speech Tripoli contractions and respectful ways to share opinions.",
                teacherIntro = "In real cafés, Tripolitans merge words quickly. Recognizing these contractions unlocks native listening!",
                phrases = listOf(
                    PhraseEntry(
                        id = "p5_2_1",
                        levelId = 5,
                        lessonId = "l5_2",
                        category = "Fast Speech",
                        arabicTashkeel = "شْحَالْكْ؟ = شْنُو حَالَكْ؟",
                        arabicPlain = "شحالك؟",
                        transliteration = "Sh-haal-ak?",
                        somali = "Sidee tahay? (qaab gaaban oo degdeg ah)",
                        literalMeaning = "Fast merge of 'shnu haalak?'",
                        teacherTip = "In rapid street talk, 'shnu haalak' melts straight into 'sh-haalak?'. Listening practice trains your ear!",
                        tokens = listOf(
                            WordToken("شـ", "sh-", "sidee/maxaa", "contracted shnu"),
                            WordToken("حالك", "haal-ak", "xaalkaaga", "your condition")
                        )
                    ),
                    PhraseEntry(
                        id = "p5_2_2",
                        levelId = 5,
                        lessonId = "l5_2",
                        category = "Debate",
                        arabicTashkeel = "فَي رَأْيِي أَنَّ الْمَوْضُوعْ يَبِّي صَبْرْ",
                        arabicPlain = "في رأيي أن الموضوع يبي صبر",
                        transliteration = "Fi ra’yi in il-mawduu‘ yibbi sabr",
                        somali = "Aragtidayda, arrintani sabir bay u baahan tahay",
                        literalMeaning = "In my opinion, the subject needs patience",
                        teacherTip = "Notice 'yibbi' (wants/needs) is used naturally for situations as well as people!",
                        tokens = listOf(
                            WordToken("في رأيي", "fi ra’yi", "aragtidayda", "in my opinion"),
                            WordToken("الموضوع", "il-mawduu‘", "arrinta", "topic"),
                            WordToken("يبي", "yibbi", "u baahan yahay", "needs/wants"),
                            WordToken("صبر", "sabr", "sabir", "patience")
                        ),
                        isCognate = true
                    ),
                    PhraseEntry(
                        id = "p5_2_3",
                        levelId = 5,
                        lessonId = "l5_2",
                        category = "Debate",
                        arabicTashkeel = "عَنْدَكْ حَقّ، لَكِنْ اسْمَعْنِي شْوَيَّهْ",
                        arabicPlain = "عندك حق، لكن اسمعني شوية",
                        transliteration = "‘Andak hagg, laakin isma‘-ni shwayya",
                        somali = "Xaq baad u leedahay, laakiin wax yar i dhageyso",
                        literalMeaning = "You have right, but listen to me a little",
                        teacherTip = "Polite disagreement in true Tripoli style using 'laakin' (لكن — Somali 'laakiin'!). Hard 'g' in 'hagg'.",
                        tokens = listOf(
                            WordToken("عندك حق", "‘andak hagg", "xaq baad leedahay", "you're right"),
                            WordToken("لكن", "laakin", "laakiin", "but"),
                            WordToken("اسمعني", "isma‘-ni", "i dhageyso", "listen to me")
                        ),
                        isCognate = true
                    ),
                    PhraseEntry(
                        id = "p5_2_4",
                        levelId = 5,
                        lessonId = "l5_2",
                        category = "Fast Speech",
                        arabicTashkeel = "مَا قَتْلَكْشْ؟ قَدَّاشْ مَرَّهْ قِلْتْ!",
                        arabicPlain = "ما قتلكش؟ قداش مرة قلت!",
                        transliteration = "Ma gut-lak-sh? Gaddaash marra gult!",
                        somali = "Miyanan kuu sheegin? Imisa jeer baan iri!",
                        literalMeaning = "Didn't I tell you? How many times did I say!",
                        teacherTip = "In fast Tripoli speech, 'gult-lak' (I told you) shrinks to 'gut-lak'. Listen for the rhythm!",
                        tokens = listOf(
                            WordToken("ما قتلكش", "ma gut-lak-sh", "miyanan kuu sheegin", "didn't I tell you"),
                            WordToken("قداش مرة", "gaddaash marra", "imisa jeer", "how many times")
                        )
                    ),
                    PhraseEntry(
                        id = "p5_2_5",
                        levelId = 5,
                        lessonId = "l5_2",
                        category = "Debate",
                        arabicTashkeel = "بِالْعَكْسْ، الْفِكْرَهْ هَذِي مُمتَازَهْ",
                        arabicPlain = "بالعكس، الفكره هذي ممتازه",
                        transliteration = "Bil-‘aks, il-fikra haadhi mumtaaza",
                        somali = "Lidkeeda, fikraddani way fiican tahay (heer sare)",
                        literalMeaning = "On the contrary, this idea is excellent",
                        teacherTip = "Somali shares both 'fikrad' (idea) and 'caksi' (opposite)! Effortless advanced expression.",
                        tokens = listOf(
                            WordToken("بالعكس", "bil-‘aks", "lidkeeda", "on the contrary"),
                            WordToken("الفكره", "il-fikra", "fikradda", "idea"),
                            WordToken("ممتازه", "mumtaaza", "heer sare", "excellent")
                        ),
                        isCognate = true
                    )
                )
            ),
            Lesson(
                id = "l5_3",
                levelId = 5,
                order = 3,
                titleSomali = "Sheeko & Ducooyin Qurux badan",
                titleArabic = "القصص والأدعية الجميلة",
                description = "Tell stories smoothly and master Tripoli's poetic blessings.",
                teacherIntro = "Tripoli conversations sparkle with heartfelt prayers and storytelling transitions.",
                phrases = listOf(
                    PhraseEntry(
                        id = "p5_3_1",
                        levelId = 5,
                        lessonId = "l5_3",
                        category = "Storytelling",
                        arabicTashkeel = "مَرَّهْ مَرَّهْ، كُنَّا مْقَعْمِزِينْ عَالْبَحَرْ",
                        arabicPlain = "مرة مرة، كنا مقعمزين عالبحر",
                        transliteration = "Marra marra, kunna mga‘miziin ‘al-bahar",
                        somali = "Mar mar, waxaan fadhini jirnay xeebta badda",
                        literalMeaning = "Once in a while, we were sitting by the sea",
                        teacherTip = "'Mga‘miziin' (sitting) is a beloved distinctly Libyan verb from root ق-ع-م-ز — pure Tripoli flavor!",
                        tokens = listOf(
                            WordToken("مرة مرة", "marra marra", "mar mar", "sometimes"),
                            WordToken("كنا", "kunna", "waan ahayn", "we were"),
                            WordToken("مقعمزين", "mga‘miziin", "fadhinaa", "Libyan 'sitting'"),
                            WordToken("عالبحر", "‘al-bahar", "badda agteeda", "by the sea")
                        )
                    ),
                    PhraseEntry(
                        id = "p5_3_2",
                        levelId = 5,
                        lessonId = "l5_3",
                        category = "Storytelling",
                        arabicTashkeel = "وَمِنْهَا، صَارَتْ قِصَّهْ طْوِيلَهْ",
                        arabicPlain = "ومنها، صارت قصة طويلة",
                        transliteration = "Wa min-ha, saarat gissa twiila",
                        somali = "Halkaasna waxaa ka dhashay sheeko dheer",
                        literalMeaning = "And from it, it became a long story",
                        teacherTip = "'Saarat' means 'happened/became' and 'gissa' (story) uses the signature hard 'g' — cognate of Somali 'qiso'!",
                        tokens = listOf(
                            WordToken("ومنها", "wa min-ha", "halkaasna", "and from that"),
                            WordToken("صارت", "saarat", "waxay noqotay", "happened"),
                            WordToken("قصة طويلة", "gissa twiila", "qiso/sheeko dheer", "long story")
                        ),
                        isCognate = true
                    ),
                    PhraseEntry(
                        id = "p5_3_3",
                        levelId = 5,
                        lessonId = "l5_3",
                        category = "Blessings",
                        arabicTashkeel = "رَبِّي يْخَلِّيْكْ وَيْسَلِّمْكْ",
                        arabicPlain = "ربي يخليك ويسلمك",
                        transliteration = "Rabbi ykhalliik wa ysallm-ak",
                        somali = "Rabbi ha ku daayo oo ha ku badbaadiyo",
                        literalMeaning = "May my Lord preserve you and keep you safe",
                        teacherTip = "One of the warmest blessings you can offer elders, hosts, and close friends in Libya.",
                        tokens = listOf(
                            WordToken("ربي", "Rabbi", "Rabbigay", "my Lord"),
                            WordToken("يخليك", "ykhalliik", "ha ku xafido", "keep you"),
                            WordToken("ويسلمك", "wa ysallm-ak", "ha ku badbaadiyo", "keep you safe")
                        )
                    ),
                    PhraseEntry(
                        id = "p5_3_4",
                        levelId = 5,
                        lessonId = "l5_3",
                        category = "Blessings",
                        arabicTashkeel = "بَالْتَّوْفِيقْ فَي حَيَاتَكْ كُلَّهَا",
                        arabicPlain = "بالتوفيق في حياتك كلها",
                        transliteration = "Bit-tawfiig fi hayaat-ak kul-ha",
                        somali = "Guul ayaan kuu rajaynayaa noloshaada oo dhan",
                        literalMeaning = "With success in your whole life",
                        teacherTip = "Matches Somali 'tawfiiq' (divine success) and 'nolo' — beautiful farewell blessing!",
                        tokens = listOf(
                            WordToken("بالتوفيق", "bit-tawfiig", "tawfiiq/guul", "with success"),
                            WordToken("في حياتك", "fi hayaat-ak", "noloshaada", "in your life"),
                            WordToken("كلها", "kul-ha", "oo dhan", "all of it")
                        ),
                        isCognate = true
                    ),
                    PhraseEntry(
                        id = "p5_3_5",
                        levelId = 5,
                        lessonId = "l5_3",
                        category = "Blessings",
                        arabicTashkeel = "طَرِيقَكْ زَيْنَهْ وَتْوْصَلْ بِالسَّلَامَهْ",
                        arabicPlain = "طريقك زينة وتوصل بالسلامة",
                        transliteration = "Tariig-ak zeyna w-tuusal bis-salaama",
                        somali = "Waddo wanaagsan, nabad baad ku gaari doontaa",
                        literalMeaning = "Your road is lovely and may you arrive safely",
                        teacherTip = "'Zeyn / zeyna' means 'good/lovely' in Tripoli. Heartfelt send-off before any journey!",
                        tokens = listOf(
                            WordToken("طريقك زينة", "tariig-ak zeyna", "waddo wacan", "safe/good journey"),
                            WordToken("وتوصل بالسلامة", "w-tuusal bis-salaama", "nabad ku gaar", "arrive in peace")
                        ),
                        isCognate = true
                    )
                )
            )
        )
    )
)
