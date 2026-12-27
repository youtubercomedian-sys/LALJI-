package com.example.data

const val COINS_PER_INR = 100L
const val MIN_WITHDRAWAL_INR = 100L
const val MIN_WITHDRAWAL_COINS = COINS_PER_INR * MIN_WITHDRAWAL_INR // 10,000 coins = ₹100
const val ADMIN_EMAIL = "youtubercomedian@gmail.com"

data class TaskCatalogItem(
    val key: String,
    val category: String,
    val titleEn: String,
    val titleHi: String,
    val descEn: String,
    val descHi: String,
    val rulesEn: String,
    val rulesHi: String,
    val rewardCoins: Long,
)

data class RewardCatalogItem(
    val sku: String,
    val brand: String,
    val titleEn: String,
    val titleHi: String,
    val denominationInr: Long,
    val coinCost: Long,
)

data class QuizQuestionItem(
    val id: String,
    val questionEn: String,
    val questionHi: String,
    val optionsEn: List<String>,
    val optionsHi: List<String>,
    val correctIndex: Int,
    val explanationEn: String,
    val explanationHi: String,
)

data class WordPuzzleItem(
    val scrambled: String,
    val answer: String,
    val hintEn: String,
    val hintHi: String,
)

object AppCatalog {
    val tasks = listOf(
        TaskCatalogItem(
            key = "daily_checkin",
            category = "daily_login",
            titleEn = "Daily Check-In",
            titleHi = "दैनिक चेक-इन",
            descEn = "Open Magic Earn once every day to keep your streak active.",
            descHi = "अपनी स्ट्रीक बनाए रखने के लिए रोज़ एक बार चेक-इन करें।",
            rulesEn = "1 claim per UTC day. Queued for server verification.",
            rulesHi = "प्रतिदिन 1 बार। सर्वर सत्यापन के बाद वॉलेट में जुड़ता है।",
            rewardCoins = 15L,
        ),
        TaskCatalogItem(
            key = "gk_quiz_daily",
            category = "quiz",
            titleEn = "Complete GK Quiz",
            titleHi = "सामान्य ज्ञान क्विज़ खेलें",
            descEn = "Score at least 3/5 correct answers in today's GK quiz.",
            descHi = "आज की क्विज़ में कम से कम 3 सही उत्तर दें।",
            rulesEn = "Pure knowledge skill quiz. No entry fee or betting.",
            rulesHi = "पूरी तरह कौशल आधारित क्विज़। कोई शुल्क या सट्टा नहीं।",
            rewardCoins = 25L,
        ),
        TaskCatalogItem(
            key = "number_guess_win",
            category = "game_reward",
            titleEn = "Number Guessing Win",
            titleHi = "संख्या अनुमान जीतें",
            descEn = "Find the secret number between 1 and 50 in 6 tries.",
            descHi = "6 कोशिशों में 1 से 50 के बीच छुपी संख्या खोजें।",
            rulesEn = "Logic-based mini game using high/low hints.",
            rulesHi = "हाई/लो संकेत वाला लॉजिक गेम। प्रतिदिन 1 सत्यापित इनाम।",
            rewardCoins = 20L,
        ),
        TaskCatalogItem(
            key = "memory_match_win",
            category = "game_reward",
            titleEn = "Memory Match",
            titleHi = "मेमोरी मैच पूरा करें",
            descEn = "Match all 6 hidden icon pairs on the board.",
            descHi = "बोर्ड पर सभी 6 समान जोड़े खोजें।",
            rulesEn = "No time penalty. Builds focus and recall skill.",
            rulesHi = "बिना किसी जोखिम के एकाग्रता बढ़ाने वाला गेम।",
            rewardCoins = 20L,
        ),
        TaskCatalogItem(
            key = "sliding_puzzle_win",
            category = "puzzle_reward",
            titleEn = "3x3 Number Puzzle",
            titleHi = "3×3 पहेली सुलझाएं",
            descEn = "Arrange tiles 1 to 8 in order with the blank at bottom-right.",
            descHi = "टाइल 1 से 8 को सही क्रम में जमाएं।",
            rulesEn = "Always solvable board guaranteed by server shuffle.",
            rulesHi = "हमेशा हल होने वाली पहेली। कोई इन-ऐप शुल्क नहीं।",
            rewardCoins = 30L,
        ),
        TaskCatalogItem(
            key = "word_challenge_win",
            category = "word_challenge",
            titleEn = "Word Challenge",
            titleHi = "शब्द चुनौती",
            descEn = "Unscramble 3 bonus vocabulary words.",
            descHi = "3 उलझे हुए शब्दों को सही करें।",
            rulesEn = "Unlimited retries with bilingual hints.",
            rulesHi = "हिंदी व अंग्रेज़ी संकेतों के साथ पुनः प्रयास उपलब्ध।",
            rewardCoins = 20L,
        ),
        TaskCatalogItem(
            key = "daily_challenge_win",
            category = "daily_challenge",
            titleEn = "Daily Math Challenge",
            titleHi = "दैनिक गणित चुनौती",
            descEn = "Solve 3 quick mental arithmetic prompts.",
            descHi = "3 आसान मानसिक गणित प्रश्न हल करें।",
            rulesEn = "Skill-only challenge. 1 reward entry per day.",
            rulesHi = "केवल कौशल आधारित चुनौती। प्रतिदिन 1 इनाम।",
            rewardCoins = 35L,
        ),
        TaskCatalogItem(
            key = "referral_invite",
            category = "referral_bonus",
            titleEn = "Invite a Verified Friend",
            titleHi = "मित्र को आमंत्रित करें",
            descEn = "Share your referral code with genuine new users.",
            descHi = "नए मित्रों के साथ अपना रेफरल कोड साझा करें।",
            rulesEn = "Reward unlocks only after friend completes 3 verified tasks.",
            rulesHi = "इनाम तभी मिलेगा जब मित्र 3 सत्यापित टास्क पूरे करे।",
            rewardCoins = 50L,
        ),
    )

    val rewards = listOf(
        RewardCatalogItem(
            sku = "AMZN_INR_100",
            brand = "Amazon Pay",
            titleEn = "Amazon Pay Gift Card ₹100",
            titleHi = "अमेज़न पे गिफ्ट कार्ड ₹100",
            denominationInr = 100L,
            coinCost = 10_000L,
        ),
        RewardCatalogItem(
            sku = "GPLAY_INR_100",
            brand = "Google Play",
            titleEn = "Google Play Redeem Code ₹100",
            titleHi = "गूगल प्ले रिडीम कोड ₹100",
            denominationInr = 100L,
            coinCost = 10_000L,
        ),
        RewardCatalogItem(
            sku = "FLPKT_INR_250",
            brand = "Flipkart",
            titleEn = "Flipkart E-Gift Voucher ₹250",
            titleHi = "फ्लिपकार्ट ई-गिफ्ट वाउचर ₹250",
            denominationInr = 250L,
            coinCost = 25_000L,
        ),
        RewardCatalogItem(
            sku = "AMZN_INR_500",
            brand = "Amazon Pay",
            titleEn = "Amazon Pay Gift Card ₹500",
            titleHi = "अमेज़न पे गिफ्ट कार्ड ₹500",
            denominationInr = 500L,
            coinCost = 50_000L,
        ),
    )

    val quizQuestions = listOf(
        QuizQuestionItem(
            id = "q1",
            questionEn = "Which city is known as the Pink City of India?",
            questionHi = "भारत का 'गुलाबी शहर' किस शहर को कहा जाता है?",
            optionsEn = listOf("Jaipur", "Udaipur", "Jodhpur", "Bhopal"),
            optionsHi = listOf("जयपुर", "उदयपुर", "जोधपुर", "भोपाल"),
            correctIndex = 0,
            explanationEn = "Jaipur was painted terracotta pink in 1876 to welcome visitors.",
            explanationHi = "जयपुर की ऐतिहासिक इमारतों के गुलाबी रंग के कारण इसे गुलाबी शहर कहते हैं।",
        ),
        QuizQuestionItem(
            id = "q2",
            questionEn = "What is the chemical symbol for Gold?",
            questionHi = "सोने (Gold) का रासायनिक प्रतीक क्या है?",
            optionsEn = listOf("Ag", "Au", "Gd", "Go"),
            optionsHi = listOf("Ag", "Au", "Gd", "Go"),
            correctIndex = 1,
            explanationEn = "Au comes from the Latin word 'aurum', meaning shining dawn.",
            explanationHi = "Au लैटिन शब्द 'aurum' से लिया गया है।",
        ),
        QuizQuestionItem(
            id = "q3",
            questionEn = "Which planet is closest to the Sun?",
            questionHi = "सूर्य के सबसे नज़दीक कौन-सा ग्रह है?",
            optionsEn = listOf("Venus", "Mars", "Mercury", "Earth"),
            optionsHi = listOf("शुक्र", "मंगल", "बुध", "पृथ्वी"),
            correctIndex = 2,
            explanationEn = "Mercury orbits closest to the Sun, taking 88 Earth days.",
            explanationHi = "बुध सूर्य के सबसे करीब है और 88 दिनों में एक चक्कर पूरा करता है।",
        ),
        QuizQuestionItem(
            id = "q4",
            questionEn = "Who wrote the Indian National Anthem?",
            questionHi = "भारत के राष्ट्रगान 'जन गण मन' के रचयिता कौन हैं?",
            optionsEn = listOf("Bankim Chandra", "Rabindranath Tagore", "Sarojini Naidu", "Premchand"),
            optionsHi = listOf("बंकिम चंद्र", "रबींद्रनाथ टैगोर", "सरोजिनी नायडू", "प्रेमचंद"),
            correctIndex = 1,
            explanationEn = "Rabindranath Tagore composed 'Jana Gana Mana'.",
            explanationHi = "रबींद्रनाथ टैगोर ने राष्ट्रगान की रचना की थी।",
        ),
        QuizQuestionItem(
            id = "q5",
            questionEn = "How many states are there in India currently?",
            questionHi = "वर्तमान में भारत में कुल कितने राज्य हैं?",
            optionsEn = listOf("27", "28", "29", "30"),
            optionsHi = listOf("27", "28", "29", "30"),
            correctIndex = 1,
            explanationEn = "India has 28 states and 8 union territories.",
            explanationHi = "भारत में 28 राज्य और 8 केंद्र शासित प्रदेश हैं।",
        ),
        QuizQuestionItem(
            id = "q6",
            questionEn = "Which gas do plants absorb during photosynthesis?",
            questionHi = "प्रकाश संश्लेषण में पौधे कौन-सी गैस अवशोषित करते हैं?",
            optionsEn = listOf("Oxygen", "Nitrogen", "Carbon Dioxide", "Hydrogen"),
            optionsHi = listOf("ऑक्सीजन", "नाइट्रोजन", "कार्बन डाइऑक्साइड", "हाइड्रोजन"),
            correctIndex = 2,
            explanationEn = "Plants use sunlight, water, and CO₂ to make glucose and oxygen.",
            explanationHi = "पौधे CO₂ लेकर ऑक्सीजन छोड़ते हैं।",
        ),
    )

    val wordPuzzles = listOf(
        WordPuzzleItem("DROIDNA", "ANDROID", "Mobile OS powering this app", "इस ऐप का मोबाइल ऑपरेटिंग सिस्टम"),
        WordPuzzleItem("WREDAR", "REWARD", "Earned through completing skill tasks", "टास्क पूरा करने पर मिलने वाला इनाम"),
        WordPuzzleItem("LPPZUE", "PUZZLE", "A brain-teasing game of order", "दिमाग तेज़ करने वाला खेल"),
        WordPuzzleItem("TELWAL", "WALLET", "Where your Magic Coins are tracked", "जहाँ आपके कॉइन दिखाई देते हैं"),
    )
}

fun L(isHindi: Boolean, hi: String, en: String): String = if (isHindi) hi else en
