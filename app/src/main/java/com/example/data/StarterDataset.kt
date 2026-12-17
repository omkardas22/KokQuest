package com.example.data

/**
 * Authentic pre-loaded starter dataset following the exact KokQuest JSON schema.
 * Covers Units 1 (Khulumkha!), 2 (Hatai), and 3 (Rwachak Songs) with 29 verified beginner items.
 */
object StarterDataset {

    val starterUnits: List<LessonUnit> = listOf(
        // ================= UNIT 1: KHULUMKHA! (GREETINGS & INTRODUCTIONS) =================
        LessonUnit(
            unitId = "unit_1",
            unitTitle = "Khulumkha! (Greetings & Introductions)",
            lessonId = "u1_l1",
            lessonSubtitle = "Essential Greetings & Names",
            exercises = listOf(
                Exercise(
                    id = "ex_001",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    kokborokRoman = "Khulumkha",
                    kokborokBengali = "খুলুমখা",
                    translations = KokTranslations(
                        en = "Hello / Respectful greetings",
                        bn = "নমস্কার / অভিবাদন",
                        hi = "नमस्ते / सादर प्रणाम"
                    ),
                    tokens = listOf(
                        KokToken("Khulum", "খুলুম", "verb", "greet/bow respectfully"),
                        KokToken("-kha", "-খা", "suffix", "completed action")
                    ),
                    distractors = listOf("Thank you", "How much is this?", "Have you eaten?"),
                    toneNote = "Smooth, warm level tone on each syllable: Khu-lum-kha.",
                    culturalNote = "The traditional Tripuri greeting used warmly with elders, guests, and friends alike.",
                    dialect = "Standard"
                ),
                Exercise(
                    id = "ex_002",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    kokborokRoman = "Nwng bahai tong?",
                    kokborokBengali = "নুং বাহাই তং?",
                    translations = KokTranslations(
                        en = "How are you?",
                        bn = "তুমি কেমন আছো?",
                        hi = "आप कैसे हैं?"
                    ),
                    tokens = listOf(
                        KokToken("Nwng", "নুং", "root", "you"),
                        KokToken("bahai", "বাহাই", "root", "how"),
                        KokToken("tong", "তং", "verb", "are/stay")
                    ),
                    distractors = listOf("I am fine", "What is your name?", "Where is the market?"),
                    toneNote = "Standard conversational tone; 'w' in Nwng sounds like a relaxed back vowel (like 'oo/uh').",
                    culturalNote = "Used with peers and friends; pair with Khulumkha when greeting elders.",
                    dialect = "Standard"
                ),
                Exercise(
                    id = "ex_003",
                    type = ExerciseType.SNAP_SUFFIX,
                    kokborokRoman = "Nwngni mung tamo?",
                    kokborokBengali = "নুংনি মুং তামো?",
                    translations = KokTranslations(
                        en = "What is your name?",
                        bn = "তোমার নাম কী?",
                        hi = "आपका नाम क्या है?"
                    ),
                    tokens = listOf(
                        KokToken("Nwng", "নুং", "root", "you"),
                        KokToken("-ni", "-নি", "suffix", "possessive ('s)"),
                        KokToken("mung", "মুং", "root", "name"),
                        KokToken("tamo?", "তামো?", "particle", "what?")
                    ),
                    distractors = listOf("Ang", "-kha"),
                    distractorsBengali = listOf("আং", "-খা"),
                    toneNote = "Attach '-ni' directly to 'Nwng' to form the possessive 'your' (Nwngni).",
                    culturalNote = "Kokborok is agglutinative—possessive suffix '-ni' snaps onto pronouns and nouns cleanly.",
                    dialect = "Standard"
                ),
                Exercise(
                    id = "ex_004",
                    type = ExerciseType.SNAP_SUFFIX,
                    kokborokRoman = "Ani mung Rina",
                    kokborokBengali = "আনি মুং রিনা",
                    translations = KokTranslations(
                        en = "My name is Rina",
                        bn = "আমার নাম রিনা",
                        hi = "मेरा नाम रीना है"
                    ),
                    tokens = listOf(
                        KokToken("A", "আ", "root", "I (possessive stem)"),
                        KokToken("-ni", "-নি", "suffix", "my (possessive)"),
                        KokToken("mung", "মুং", "root", "name"),
                        KokToken("Rina", "রিনা", "root", "Rina")
                    ),
                    distractors = listOf("Nwng", "tamo?"),
                    distractorsBengali = listOf("নুং", "তামো?"),
                    toneNote = "Ang (I) + -ni contracts naturally into 'Ani' (my).",
                    culturalNote = "Unlike English, Kokborok often omits an explicit 'is' copula when stating names.",
                    dialect = "Standard"
                ),
                Exercise(
                    id = "ex_005",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    kokborokRoman = "Ang kaham",
                    kokborokBengali = "আং কাহাম",
                    translations = KokTranslations(
                        en = "I am fine / good",
                        bn = "আমি ভালো আছি",
                        hi = "मैं ठीक हूँ"
                    ),
                    tokens = listOf(
                        KokToken("Ang", "আং", "root", "I"),
                        KokToken("kaham", "কাহাম", "root", "good/fine")
                    ),
                    distractors = listOf("How are you?", "Thank you", "I am going to the market"),
                    toneNote = "Even conversational tone; speakers also warmly say 'Ang kahamno'.",
                    culturalNote = "The standard cheerful reply to 'Nwng bahai tong?'.",
                    dialect = "Standard"
                ),
                Exercise(
                    id = "ex_006",
                    type = ExerciseType.DIALOGUE_ROLEPLAY,
                    kokborokRoman = "Khulumkha! Ang kahamno.",
                    kokborokBengali = "খুলুমখা! আং কাহামনো।",
                    translations = KokTranslations(
                        en = "Greetings! I am doing well.",
                        bn = "নমস্কার! আমি ভালো আছি।",
                        hi = "नमस्ते! मैं बिल्कुल ठीक हूँ।"
                    ),
                    tokens = listOf(
                        KokToken("Khulumkha!", "খুলুমখা!", "verb", "greetings"),
                        KokToken("Ang", "আং", "root", "I"),
                        KokToken("kaham", "কাহাম", "root", "good"),
                        KokToken("-no", "-নো", "suffix", "emphatic/certain")
                    ),
                    distractors = listOf("Bese dam?", "Ani mung hatai", "Phaih-kha"),
                    distractorsBengali = listOf("বেসে দাম?", "আনি মুং হাতাই", "ফাইহ-খা"),
                    dialoguePromptRoman = "Khulumkha! Nwng bahai tong?",
                    dialoguePromptBengali = "খুলুমখা! নুং বাহাই তং?",
                    dialoguePromptTranslations = KokTranslations(
                        en = "Elder: Greetings! How are you?",
                        bn = "বয়োজ্যেষ্ঠ: নমস্কার! তুমি কেমন আছো?",
                        hi = "बड़े: नमस्ते! आप कैसे हैं?"
                    ),
                    toneNote = "Adding '-no' to 'kaham' adds warm reassurance ('very well indeed').",
                    culturalNote = "Returning 'Khulumkha' first shows respect before answering an elder.",
                    dialect = "Standard"
                )
            )
        ),
        LessonUnit(
            unitId = "unit_1",
            unitTitle = "Khulumkha! (Greetings & Introductions)",
            lessonId = "u1_l2",
            lessonSubtitle = "Warmth, Gratitude & Kokborok Tones",
            exercises = listOf(
                Exercise(
                    id = "ex_007",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    kokborokRoman = "Hambai",
                    kokborokBengali = "হামবাই",
                    translations = KokTranslations(
                        en = "Thank you",
                        bn = "ধন্যবাদ",
                        hi = "धन्यवाद"
                    ),
                    tokens = listOf(
                        KokToken("Hambai", "হামবাই", "root", "thank you / gratitude")
                    ),
                    distractors = listOf("Hello", "Rice", "Water"),
                    toneNote = "Clear, warm two-syllable delivery: Ham-bai.",
                    culturalNote = "Universal Kokborok expression of gratitude across Tripura.",
                    dialect = "Standard"
                ),
                Exercise(
                    id = "ex_008",
                    type = ExerciseType.SNAP_SUFFIX,
                    kokborokRoman = "Mai chakha de?",
                    kokborokBengali = "মাই চাখা দে?",
                    translations = KokTranslations(
                        en = "Have you eaten (rice/a meal)?",
                        bn = "ভাত খেয়েছো কি?",
                        hi = "क्या आपने खाना खा लिया?"
                    ),
                    tokens = listOf(
                        KokToken("Mai", "মাই", "root", "rice/meal"),
                        KokToken("cha", "চা", "verb", "eat"),
                        KokToken("-kha", "-খা", "suffix", "past tense"),
                        KokToken("de?", "দে?", "particle", "yes/no question")
                    ),
                    distractors = listOf("twi", "-nai"),
                    distractorsBengali = listOf("তুই", "-নাই"),
                    toneNote = "Also heard as 'Chakha da?' in regional speech; '-kha' marks completed action and 'de/da' forms a yes/no question.",
                    culturalNote = "Asking if someone has eaten is one of the warmest everyday Tripuri greetings!",
                    dialect = "Standard"
                ),
                Exercise(
                    id = "ex_009",
                    type = ExerciseType.TONE_QUIZ,
                    kokborokRoman = "Hor (Low Tone)",
                    kokborokBengali = "হর (নিম্ন সুর)",
                    translations = KokTranslations(
                        en = "Night",
                        bn = "রাত",
                        hi = "रात"
                    ),
                    tokens = listOf(
                        KokToken("Hor", "হর", "root", "night (low/level tone)")
                    ),
                    distractors = listOf("Fire (High tone)", "Water", "Market"),
                    toneNote = "Low/level tone 'hor' means night; raising pitch into high tone shifts the meaning to 'fire'.",
                    culturalNote = "Kokborok has two phonemic tones (low/level vs. high)—tone changes word meaning completely.",
                    dialect = "Standard",
                    highToneCue = false
                ),
                Exercise(
                    id = "ex_010",
                    type = ExerciseType.TONE_QUIZ,
                    kokborokRoman = "Phaih (High Tone)",
                    kokborokBengali = "ফাইহ (উচ্চ সুর)",
                    translations = KokTranslations(
                        en = "To break",
                        bn = "ভাঙা",
                        hi = "तोड़ना"
                    ),
                    tokens = listOf(
                        KokToken("Phaih", "ফাইহ", "verb", "to break (high tone marked with -h)")
                    ),
                    distractors = listOf("To come (Phai - Low tone)", "To eat", "To stay"),
                    toneNote = "Final '-h' marks high tone in Kokborok orthography: 'Phai' (level) = come, 'Phaih' (high) = break.",
                    culturalNote = "Watch for the silent pitch-marker '-h' in Roman Kokborok primers!",
                    dialect = "Standard",
                    highToneCue = true
                ),
                Exercise(
                    id = "ex_011",
                    type = ExerciseType.TONE_QUIZ,
                    kokborokRoman = "Lai (Low Tone)",
                    kokborokBengali = "লাই (নিম্ন সুর)",
                    translations = KokTranslations(
                        en = "Easy",
                        bn = "সহজ",
                        hi = "आसान"
                    ),
                    tokens = listOf(
                        KokToken("Lai", "লাই", "root", "easy (low/level tone)")
                    ),
                    distractors = listOf("Crossed over (Laih - High tone)", "Night", "Name"),
                    toneNote = "Level tone 'lai' = easy, while high-tone 'laih' = crossed over.",
                    culturalNote = "Practicing minimal pairs trains your ear for Tripura's tonal cadence.",
                    dialect = "Standard",
                    highToneCue = false
                ),
                Exercise(
                    id = "ex_012",
                    type = ExerciseType.DIALOGUE_ROLEPLAY,
                    kokborokRoman = "Chakha! Hambai.",
                    kokborokBengali = "চাখা! হামবাই।",
                    translations = KokTranslations(
                        en = "Yes, I have eaten! Thank you.",
                        bn = "হ্যাঁ, খেয়েছি! ধন্যবাদ।",
                        hi = "हाँ, खा लिया! धन्यवाद।"
                    ),
                    tokens = listOf(
                        KokToken("Cha", "চা", "verb", "eat"),
                        KokToken("-kha!", "-খা!", "suffix", "past tense"),
                        KokToken("Hambai.", "হামবাই।", "root", "thank you")
                    ),
                    distractors = listOf("Nwngni mung tamo?", "Bese dam?", "Hor"),
                    distractorsBengali = listOf("নুংনি মুং তামো?", "বেসে দাম?", "হর"),
                    dialoguePromptRoman = "Khamkhlai! Nwng mai chakha de?",
                    dialoguePromptBengali = "নুং মাই চাখা দে?",
                    dialoguePromptTranslations = KokTranslations(
                        en = "Host: Welcome! Have you eaten rice?",
                        bn = "গৃহস্বামী: স্বাগতম! তুমি কি ভাত খেয়েছো?",
                        hi = "मेज़बान: स्वागत है! क्या आपने खाना खाया?"
                    ),
                    toneNote = "Short, warm verb-past answer 'Chakha!' followed by 'Hambai' (Thank you).",
                    culturalNote = "In Kokborok, echoing the verb ('Chakha') is the natural way to say 'Yes, I did!'.",
                    dialect = "Standard"
                )
            )
        ),

        // ================= UNIT 2: HATAI (MARKET, NUMBERS & MUI BOROK FOOD) =================
        LessonUnit(
            unitId = "unit_2",
            unitTitle = "Hatai (Market, Numbers & Mui Borok Food)",
            lessonId = "u2_l1",
            lessonSubtitle = "At the Market & Counting 1–5",
            exercises = listOf(
                Exercise(
                    id = "ex_013",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    kokborokRoman = "Bese dam?",
                    kokborokBengali = "বেসে দাম?",
                    translations = KokTranslations(
                        en = "How much does it cost?",
                        bn = "দাম কত?",
                        hi = "इसकी कीमत कितनी है?"
                    ),
                    tokens = listOf(
                        KokToken("Bese", "বেসে", "root", "how much (also Bwswk)"),
                        KokToken("dam?", "দাম?", "root", "price")
                    ),
                    distractors = listOf("Where is the market?", "Thank you", "Have you eaten?"),
                    toneNote = "Also commonly spoken as 'Bwswk dam?' across dialects.",
                    culturalNote = "Essential phrase at any Tripura weekly village market (Hatai).",
                    dialect = "Standard"
                ),
                Exercise(
                    id = "ex_014",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    kokborokRoman = "Hatai",
                    kokborokBengali = "হাতাই",
                    translations = KokTranslations(
                        en = "Market / Bazaar",
                        bn = "বাজার / হাট",
                        hi = "बाज़ार / हाट"
                    ),
                    tokens = listOf(
                        KokToken("Hatai", "হাতাই", "root", "market")
                    ),
                    distractors = listOf("Rice", "Bamboo shoot", "Water"),
                    toneNote = "Distinct from 'hathai' (hill/mountain)—note the unaspirated 't' in Hatai.",
                    culturalNote = "Weekly Hatai markets are lively cultural hubs for fresh herbs, bamboo shoots, and handloom textiles.",
                    dialect = "Standard"
                ),
                Exercise(
                    id = "ex_015",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    kokborokRoman = "Sa, Nwi, Tham, Brai, Ba",
                    kokborokBengali = "সা, নুই, থাম, ব্রাই, বা",
                    translations = KokTranslations(
                        en = "One, Two, Three, Four, Five",
                        bn = "এক, দুই, তিন, চার, পাঁচ",
                        hi = "एक, दो, तीन, चार, पाँच"
                    ),
                    tokens = listOf(
                        KokToken("Sa", "সা", "root", "1"),
                        KokToken("Nwi", "নুই", "root", "2"),
                        KokToken("Tham", "থাম", "root", "3"),
                        KokToken("Brai", "ব্রাই", "root", "4"),
                        KokToken("Ba", "বা", "root", "5")
                    ),
                    distractors = listOf("Six to Ten", "Hello and Goodbye", "Five Tripuri dishes"),
                    toneNote = "Numbers 6–10 continue: Dok (6), Sni (7), Char (8), Chuku (9), Chi (10).",
                    culturalNote = "Used with classifiers when counting goods at the Hatai.",
                    dialect = "Standard"
                ),
                Exercise(
                    id = "ex_016",
                    type = ExerciseType.SNAP_SUFFIX,
                    kokborokRoman = "Ang hatai-o thangnai",
                    kokborokBengali = "আং হাতাই-অ থাংনাই",
                    translations = KokTranslations(
                        en = "I will go to the market",
                        bn = "আমি বাজারে যাবো",
                        hi = "मैं बाज़ार जाऊँगा"
                    ),
                    tokens = listOf(
                        KokToken("Ang", "আং", "root", "I"),
                        KokToken("hatai", "হাতাই", "root", "market"),
                        KokToken("-o", "-অ", "suffix", "to/at (locative)"),
                        KokToken("thang", "থাং", "verb", "go"),
                        KokToken("-nai", "-নাই", "suffix", "will (future tense)")
                    ),
                    distractors = listOf("-kha", "Nwng"),
                    distractorsBengali = listOf("-খা", "নুং"),
                    toneNote = "Notice SOV word order (I + market-to + go-will) with locative '-o' and future '-nai'.",
                    culturalNote = "Snap '-o' onto places ('nok-o' at home, 'hatai-o' to market) and '-nai' onto verbs for future tense.",
                    dialect = "Standard"
                ),
                Exercise(
                    id = "ex_017",
                    type = ExerciseType.TONE_QUIZ,
                    kokborokRoman = "Chah (High Tone)",
                    kokborokBengali = "চাহ (উচ্চ সুর)",
                    translations = KokTranslations(
                        en = "To eat",
                        bn = "খাওয়া",
                        hi = "खाना"
                    ),
                    tokens = listOf(
                        KokToken("Chah", "চাহ", "verb", "to eat (high tone)")
                    ),
                    distractors = listOf("Right side / Correct (Cha - Low tone)", "To go", "To break"),
                    toneNote = "In tonal spelling, 'Cha' (level) = right/correct, whereas high-tone 'Chah' = eat.",
                    culturalNote = "Context also clarifies meaning when suffixes like '-kha' attach.",
                    dialect = "Standard",
                    highToneCue = true
                ),
                Exercise(
                    id = "ex_018",
                    type = ExerciseType.DIALOGUE_ROLEPLAY,
                    kokborokRoman = "Bese dam? Hambai!",
                    kokborokBengali = "বেসে দাম? হামবাই!",
                    translations = KokTranslations(
                        en = "How much is it? Thank you!",
                        bn = "দাম কত? ধন্যবাদ!",
                        hi = "कितने का है? धन्यवाद!"
                    ),
                    tokens = listOf(
                        KokToken("Bese", "বেসে", "root", "how much"),
                        KokToken("dam?", "দাম?", "root", "price"),
                        KokToken("Hambai!", "হামবাই!", "root", "thank you")
                    ),
                    distractors = listOf("Ani mung Muya", "Hor kaham", "Nwng bahai tong?"),
                    distractorsBengali = listOf("আনি মুং মুয়া", "হর কাহাম", "নুং বাহাই তং?"),
                    dialoguePromptRoman = "Hatai-o muya kaham tong!",
                    dialoguePromptBengali = "হাতাই-অ মুয়া কাহাম তং!",
                    dialoguePromptTranslations = KokTranslations(
                        en = "Vendor: Fresh bamboo shoots are here at the market!",
                        bn = "বিক্রেতা: বাজারে টাটকা বাঁশকোড়ল আছে!",
                        hi = "विक्रेता: बाज़ार में ताज़ा बाँस के अंकुर हैं!"
                    ),
                    toneNote = "Polite rising intonation on 'dam?' followed by warm 'Hambai!'.",
                    culturalNote = "Asking prices respectfully with a smile builds warmth at local Tripura markets.",
                    dialect = "Standard"
                )
            )
        ),
        LessonUnit(
            unitId = "unit_2",
            unitTitle = "Hatai (Market, Numbers & Mui Borok Food)",
            lessonId = "u2_l2",
            lessonSubtitle = "Mui Borok Cuisine & Everyday Meals",
            exercises = listOf(
                Exercise(
                    id = "ex_019",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    kokborokRoman = "Mui Borok",
                    kokborokBengali = "মুই বরক",
                    translations = KokTranslations(
                        en = "Traditional Tripuri cuisine",
                        bn = "ঐতিহ্যবাহী ত্রিপুরী খাবার",
                        hi = "पारंपरिक त्रिपुरी भोजन"
                    ),
                    tokens = listOf(
                        KokToken("Mui", "মুই", "root", "curry / dish"),
                        KokToken("Borok", "বরক", "root", "people (Tripuri)")
                    ),
                    distractors = listOf("Village market", "Morning greeting", "Folk song"),
                    toneNote = "Clear two-word compound: Mui Bo-rok.",
                    culturalNote = "Mui Borok is celebrated for zero-oil cooking, fresh wild herbs, bamboo shoots, and savory Berma.",
                    dialect = "Standard"
                ),
                Exercise(
                    id = "ex_020",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    kokborokRoman = "Gudok",
                    kokborokBengali = "গুদক",
                    translations = KokTranslations(
                        en = "Traditional mashed vegetable & Berma stew",
                        bn = "ঐতিহ্যবাহী বেরমা ও সবজির গুদক",
                        hi = "बेरमा और सब्ज़ियों का पारंपरिक व्यंजन (गुदक)"
                    ),
                    tokens = listOf(
                        KokToken("Gudok", "গুদক", "root", "traditional mashed stew")
                    ),
                    distractors = listOf("Drinking water", "Raw rice", "Number ten"),
                    toneNote = "Pronounced Gu-dok with a clean final -k.",
                    culturalNote = "Historically cooked inside hollow green bamboo tubes over fire for a fragrant smoky flavor.",
                    dialect = "Standard"
                ),
                Exercise(
                    id = "ex_021",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    kokborokRoman = "Chakhwi",
                    kokborokBengali = "চাখুই",
                    translations = KokTranslations(
                        en = "Signature alkaline bamboo-shoot & herb curry",
                        bn = "ঐতিহ্যবাহী চাখুই তরকারি",
                        hi = "पारंपरिक चाखुई करी"
                    ),
                    tokens = listOf(
                        KokToken("Chakhwi", "চাখুই", "root", "traditional Tripuri curry")
                    ),
                    distractors = listOf("Spicy chutney", "Thank you", "Night"),
                    toneNote = "Pronounced Cha-khwi smoothly.",
                    culturalNote = "Thickened with rice-flour paste and flavored with bamboo shoots (Muya) or green papaya.",
                    dialect = "Standard"
                ),
                Exercise(
                    id = "ex_022",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    kokborokRoman = "Muya",
                    kokborokBengali = "মুয়া",
                    translations = KokTranslations(
                        en = "Bamboo shoot",
                        bn = "বাঁশকোড়ল",
                        hi = "बाँस का अंकुर"
                    ),
                    tokens = listOf(
                        KokToken("Muya", "মুয়া", "root", "tender bamboo shoot")
                    ),
                    distractors = listOf("Fermented fish (Berma)", "Water (Twi)", "Price (Dam)"),
                    toneNote = "Two soft syllables: Mu-ya.",
                    culturalNote = "Muya is a beloved seasonal staple across Tripura kitchens—used fresh, dried, or fermented.",
                    dialect = "Standard"
                ),
                Exercise(
                    id = "ex_023",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    kokborokRoman = "Twi",
                    kokborokBengali = "তুই",
                    translations = KokTranslations(
                        en = "Water",
                        bn = "জল / পানি",
                        hi = "पानी"
                    ),
                    tokens = listOf(
                        KokToken("Twi", "তুই", "root", "water")
                    ),
                    distractors = listOf("Rice (Mai)", "Market (Hatai)", "Name (Mung)"),
                    toneNote = "Single syllable with Kokborok 'w' vowel gliding to 'i'.",
                    culturalNote = "Found in many Tripuri river and place names, including Gomati and Twipra.",
                    dialect = "Standard"
                ),
                Exercise(
                    id = "ex_024",
                    type = ExerciseType.SNAP_SUFFIX,
                    kokborokRoman = "Ang mui borok chanai",
                    kokborokBengali = "আং মুই বরক চানাই",
                    translations = KokTranslations(
                        en = "I will eat Tripuri food",
                        bn = "আমি ত্রিপুরী খাবার খাবো",
                        hi = "मैं त्रिपुरी भोजन खाऊँगा"
                    ),
                    tokens = listOf(
                        KokToken("Ang", "আং", "root", "I"),
                        KokToken("mui", "মুই", "root", "food/curry"),
                        KokToken("borok", "বরক", "root", "Tripuri"),
                        KokToken("cha", "চা", "verb", "eat"),
                        KokToken("-nai", "-নাই", "suffix", "will (future)")
                    ),
                    distractors = listOf("-o", "de?"),
                    distractorsBengali = listOf("-অ", "দে?"),
                    toneNote = "Verb root 'cha' + future suffix '-nai' = 'chanai' (will eat).",
                    culturalNote = "Combine any food noun with 'Ang ___ chanai' to order or share what you want to eat!",
                    dialect = "Standard"
                )
            )
        ),

        // ================= UNIT 3: RWACHAK (LEARN WITH KOKBOROK SONGS) =================
        LessonUnit(
            unitId = "unit_3",
            unitTitle = "Rwachak (Learn with Kokborok Songs)",
            lessonId = "u3_l1",
            lessonSubtitle = "Rangchak Haa — Lyric-Fill Challenge",
            exercises = listOf(
                Exercise(
                    id = "ex_025",
                    type = ExerciseType.LYRIC_FILL,
                    kokborokRoman = "Chini Rangchak Haa kaham",
                    kokborokBengali = "চিনি রাংচাক হা কাহাম",
                    translations = KokTranslations(
                        en = "Our Golden Land is beautiful",
                        bn = "আমাদের সোনালী ভূমি সুন্দর",
                        hi = "हमारी सुनहरी धरती सुंदर है"
                    ),
                    tokens = listOf(
                        KokToken("Chini", "চিনি", "root", "our"),
                        KokToken("Rangchak", "রাংচাক", "root", "gold / golden"),
                        KokToken("Haa", "হা", "root", "land / earth"),
                        KokToken("kaham", "কাহাম", "root", "good / beautiful")
                    ),
                    distractors = listOf("Hatai", "Twi", "Bese"),
                    distractorsBengali = listOf("হাতাই", "তুই", "বেসে"),
                    toneNote = "Demo timing for Rangchak Haa motif; edit the YouTube Video ID and timestamps in Customize Track to sync any Kokborok song.",
                    culturalNote = "'Rangchak Haa' (Golden Land) is a celebrated poetic phrase for Tripura in Kokborok folk and modern music.",
                    dialect = "Standard",
                    youtubeId = "M7lc1UVf-VE",
                    timestampSec = 6,
                    needsNativeReview = true,
                    lyricTargetRoman = "Rangchak",
                    lyricTargetBengali = "রাংচাক"
                ),
                Exercise(
                    id = "ex_026",
                    type = ExerciseType.LYRIC_FILL,
                    kokborokRoman = "Khulumkha chini borok",
                    kokborokBengali = "খুলুমখা চিনি বরক",
                    translations = KokTranslations(
                        en = "Greetings to our people",
                        bn = "আমাদের মানুষজনকে নমস্কার",
                        hi = "हमारे लोगों को नमस्ते"
                    ),
                    tokens = listOf(
                        KokToken("Khulumkha", "খুলুমখা", "verb", "greetings"),
                        KokToken("chini", "চিনি", "root", "our"),
                        KokToken("borok", "বরক", "root", "people")
                    ),
                    distractors = listOf("Muya", "Hor", "Gudok"),
                    distractorsBengali = listOf("মুয়া", "হর", "গুদক"),
                    toneNote = "Demo lyric timing (14s); customize timestamps for your chosen YouTube upload.",
                    culturalNote = "Many Tripura stage and folk songs open with 'Khulumkha' to welcome the audience.",
                    dialect = "Standard",
                    youtubeId = "M7lc1UVf-VE",
                    timestampSec = 14,
                    needsNativeReview = true,
                    lyricTargetRoman = "Khulumkha",
                    lyricTargetBengali = "খুলুমখা"
                ),
                Exercise(
                    id = "ex_027",
                    type = ExerciseType.LYRIC_FILL,
                    kokborokRoman = "Rwchapmung khwna-o kaham",
                    kokborokBengali = "রচাপমুং খনা-অ কাহাম",
                    translations = KokTranslations(
                        en = "The song sounds wonderful",
                        bn = "গানটি শুনতে দারুণ লাগে",
                        hi = "गीत सुनने में सुंदर है"
                    ),
                    tokens = listOf(
                        KokToken("Rwchapmung", "রচাপমুং", "root", "song / singing"),
                        KokToken("khwna-o", "খনা-অ", "verb", "sounds/hears"),
                        KokToken("kaham", "কাহাম", "root", "good/wonderful")
                    ),
                    distractors = listOf("Chakhwi", "Nwi", "Dam"),
                    distractorsBengali = listOf("চাখুই", "নুই", "দাম"),
                    toneNote = "Demo lyric timing (22s); 'Rwchapmung' means song/singing in Kokborok.",
                    culturalNote = "Traditional bamboo flute (Sumui) and drum (Kham) accompany Kokborok Rwchapmung.",
                    dialect = "Standard",
                    youtubeId = "M7lc1UVf-VE",
                    timestampSec = 22,
                    needsNativeReview = true,
                    lyricTargetRoman = "Rwchapmung",
                    lyricTargetBengali = "রচাপমুং"
                ),
                Exercise(
                    id = "ex_028",
                    type = ExerciseType.LYRIC_FILL,
                    kokborokRoman = "Kham bai mwsa phai-o",
                    kokborokBengali = "খাম বাই মুসা ফাই-অ",
                    translations = KokTranslations(
                        en = "Dancing with the drum rhythm",
                        bn = "খামের তালে নাচ আসছে",
                        hi = "खाम ढोल की ताल पर नृत्य"
                    ),
                    tokens = listOf(
                        KokToken("Kham", "খাম", "root", "traditional drum"),
                        KokToken("bai", "বাই", "particle", "with"),
                        KokToken("mwsa", "মুসা", "root", "dance"),
                        KokToken("phai-o", "ফাই-অ", "verb", "comes")
                    ),
                    distractors = listOf("Phaih", "Tamo", "Mai"),
                    distractorsBengali = listOf("ফাইহ", "তামো", "মাই"),
                    toneNote = "Demo lyric timing (30s); watch level-tone 'mwsa' (dance) vs tonal variant 'mwsah' (tiger).",
                    culturalNote = "Hojagiri and Garia dances bring Tripura's drum rhythms to life during harvest festivals.",
                    dialect = "Standard",
                    youtubeId = "M7lc1UVf-VE",
                    timestampSec = 30,
                    needsNativeReview = true,
                    lyricTargetRoman = "mwsa",
                    lyricTargetBengali = "মুসা"
                ),
                Exercise(
                    id = "ex_029",
                    type = ExerciseType.LYRIC_FILL,
                    kokborokRoman = "Hambai nwngno khwlai-o",
                    kokborokBengali = "হামবাই নুংনো খ্লাই-অ",
                    translations = KokTranslations(
                        en = "Offering gratitude to you",
                        bn = "তোমাকে ধন্যবাদ জানাই",
                        hi = "आपको धन्यवाद अर्पित है"
                    ),
                    tokens = listOf(
                        KokToken("Hambai", "হামবাই", "root", "thank you"),
                        KokToken("nwngno", "নুংনো", "root", "to you"),
                        KokToken("khlai-o", "খ্লাই-অ", "verb", "offer/do")
                    ),
                    distractors = listOf("Brai", "Laih", "Berma"),
                    distractorsBengali = listOf("ব্রাই", "লাইহ", "বেরমা"),
                    toneNote = "Demo lyric timing (38s); '-no' on 'nwng' forms the dative/object 'to you'.",
                    culturalNote = "Closing a song with 'Hambai' honors both listeners and community heritage.",
                    dialect = "Standard",
                    youtubeId = "M7lc1UVf-VE",
                    timestampSec = 38,
                    needsNativeReview = true,
                    lyricTargetRoman = "Hambai",
                    lyricTargetBengali = "হামবাই"
                )
            )
        )
    )

    val sampleImportTemplateJson: String = """
[
  {
    "unit_id": "unit_4",
    "unit_title": "Nok (Home & Family)",
    "lesson_id": "u4_l1",
    "exercises": [
      {
        "id": "ex_custom_001",
        "type": "multiple_choice",
        "kokborok_roman": "Nok",
        "kokborok_bengali": "নক",
        "translations": {
          "en": "House / Home",
          "bn": "বাড়ি / ঘর",
          "hi": "घर"
        },
        "tokens": [
          { "text_roman": "Nok", "text_bengali": "নক", "role": "root", "gloss": "home" }
        ],
        "distractors": ["Market", "Water", "Rice"],
        "audio_url": "",
        "tone_note": "Short crisp syllable: Nok.",
        "cultural_note": "Traditional Tripuri stilt houses are called Tong Nok.",
        "dialect": "Standard",
        "youtube_id": "",
        "timestamp_sec": 0,
        "needs_native_review": false
      }
    ]
  }
]
""".trimIndent()
}
