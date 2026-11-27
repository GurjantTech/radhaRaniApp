package com.radharani.app.ui.screens.jaap

/** One word of a mantra with its pronunciation and meaning. */
data class MantraWord(val devanagari: String, val roman: String, val meaning: String)

/** Benefit shown as an emoji tile. */
data class MantraBenefit(val emoji: String, val title: String, val text: String)

/** Detailed, child-friendly explanation of a mantra. */
data class MantraInfo(
    /** e.g. "Shloka · Shrimad Bhagavatam 10.73.16" */
    val source: String,
    val words: List<MantraWord>,
    val fullMeaning: String,
    val benefits: List<MantraBenefit>,
    val howToChant: List<String>,
    val storyTitle: String,
    val story: String,
)

val MantraInfos: Map<String, MantraInfo> = mapOf(
    "radhe" to MantraInfo(
        source = "Naam Jaap · The greeting of Braj",
        words = listOf(
            MantraWord("राधे", "Radhe", "O Radha! — lovingly calling Shri Radha Rani, the beloved of Shri Krishna"),
            MantraWord("राधे", "Radhe", "Said twice, like calling someone you love with your whole heart"),
        ),
        fullMeaning = "\"Radhe Radhe\" simply means \"O Radha, O Radha!\" Shri Radha Rani is the queen of Vrindavan and the purest form of love for Krishna. " +
            "Her name itself comes from \"aradhana\" — loving worship. In Vrindavan and Barsana people greet each other with \"Radhe Radhe\" instead of hello, " +
            "remembering that the same love lives in every heart.",
        benefits = listOf(
            MantraBenefit("💗", "Fills the heart with love", "Saying Her name reminds us to be kind and gentle."),
            MantraBenefit("😌", "Brings calm", "Slow, soft chanting settles a busy or worried mind."),
            MantraBenefit("🙏", "Brings us closer to Krishna", "Krishna is happiest when Radha's name is sung."),
            MantraBenefit("🤝", "Spreads joy", "Greeting others with \"Radhe Radhe\" spreads good feelings."),
        ),
        howToChant = listOf(
            "Sit comfortably and take three slow breaths.",
            "Say \"Radhe Radhe\" softly, or sing it like a little song.",
            "Tap the mala once for every \"Radhe Radhe\".",
            "You can chant it anytime — waking up, before sleep, or when greeting someone.",
        ),
        storyTitle = "Why Braj says \"Radhe Radhe\"",
        story = "In Barsana, Radha Rani's village, and in Vrindavan, devotees believe Krishna Himself loves to hear Radha's name. " +
            "So instead of \"hello\", shopkeepers, children and sadhus all say \"Radhe Radhe!\" to each other. " +
            "It is said that whoever calls Radha's name with love, Krishna comes running to listen.",
    ),
    "krishnaya" to MantraInfo(
        source = "Shloka · Shrimad Bhagavatam 10.73.16",
        words = listOf(
            MantraWord("ॐ", "Om", "The sacred sound that begins prayers"),
            MantraWord("कृष्णाय", "Krishnaya", "To Shri Krishna, the all-attractive Lord"),
            MantraWord("वासुदेवाय", "Vasudevaya", "To the son of Vasudeva, who lives in every heart"),
            MantraWord("हरये", "Haraye", "To Hari, who takes away our sorrows"),
            MantraWord("परमात्मने", "Paramatmane", "To the Supreme Soul"),
            MantraWord("प्रणत", "Pranata", "Of those who bow down to Him"),
            MantraWord("क्लेश-नाशाय", "Klesha-nashaya", "To the one who destroys troubles"),
            MantraWord("गोविन्दाय", "Govindaya", "To Govinda — protector of cows and giver of joy"),
            MantraWord("नमो नमः", "Namo Namah", "I bow to You again and again"),
        ),
        fullMeaning = "\"Om, I bow again and again to Shri Krishna — the son of Vasudeva, Hari who takes away sorrow, the Supreme Soul within all — " +
            "to Govinda, who removes the troubles of everyone who bows to Him.\" It is a prayer of thankfulness and surrender: " +
            "whatever difficulty we face, Krishna is there to help.",
        benefits = listOf(
            MantraBenefit("🛡️", "Takes away fear", "A prayer for courage when things feel hard."),
            MantraBenefit("🌈", "Removes troubles", "\"Klesha-nashaya\" — He who ends our difficulties."),
            MantraBenefit("🧘", "Focus & peace", "The steady rhythm helps the mind become quiet."),
            MantraBenefit("💐", "Gratitude", "Teaches us to say thank you to God every day."),
        ),
        howToChant = listOf(
            "Fold your hands and sit straight.",
            "Chant slowly, one line at a time, until you know it by heart.",
            "Tap the mala once after each full shloka.",
            "Chant especially in the morning or when you feel worried.",
        ),
        storyTitle = "The prayer of the freed kings",
        story = "King Jarasandha had locked thousands of kings in his prison. When Krishna, with Bhima and Arjuna, defeated Jarasandha, " +
            "the kings were set free. Full of gratitude, they bowed to Krishna and sang this very prayer — " +
            "\"Krishnaya Vasudevaya Haraye Paramatmane…\" — thanking Him for ending their suffering.",
    ),
    "mahamantra" to MantraInfo(
        source = "Maha Mantra · Kali-Santarana Upanishad",
        words = listOf(
            MantraWord("हरे", "Hare", "O Radha! — Krishna's divine energy of love"),
            MantraWord("कृष्ण", "Krishna", "O Krishna! — the all-attractive Lord"),
            MantraWord("राम", "Rama", "O Rama! — the source of all joy"),
        ),
        fullMeaning = "The Maha Mantra (\"great mantra\") is made of just three holy names — Hare, Krishna and Rama — repeated sixteen times. " +
            "It is like a child calling out: \"O Radha, O Krishna, please let me serve You with love.\" " +
            "The Upanishad says it is the easiest way to feel close to God in this age.",
        benefits = listOf(
            MantraBenefit("🎶", "Joyful kirtan", "Sing it together with family, music and claps."),
            MantraBenefit("✨", "Cleans the heart", "Like a mirror being wiped, the heart becomes bright."),
            MantraBenefit("😊", "Happiness", "\"Rama\" means joy — chanting brings a smile."),
            MantraBenefit("👨‍👩‍👧", "Brings family together", "Easy for everyone, from grandparents to little kids."),
        ),
        howToChant = listOf(
            "Say every word clearly: Ha-re Krish-na, Ha-re Ra-ma.",
            "One full mantra (all 16 names) = one tap on the mala.",
            "108 taps make one round — many devotees do a few rounds every day.",
            "Chant aloud, softly, or sing it in kirtan — all are good.",
        ),
        storyTitle = "Chaitanya Mahaprabhu's gift",
        story = "About 500 years ago in Bengal, Shri Chaitanya Mahaprabhu danced through the streets singing \"Hare Krishna\" with everyone — " +
            "rich and poor, young and old. He taught that God's names are for all, and that singing them together fills the world with joy. " +
            "Today this mantra is sung in every corner of the world.",
    ),
    "vasudevaya" to MantraInfo(
        source = "Dvadashakshari Mantra · Shrimad Bhagavatam 4.8.54",
        words = listOf(
            MantraWord("ॐ", "Om", "The sacred sound"),
            MantraWord("नमो", "Namo", "I bow down"),
            MantraWord("भगवते", "Bhagavate", "To Bhagavan, the Lord full of all goodness"),
            MantraWord("वासुदेवाय", "Vasudevaya", "To Vasudeva — Krishna, who lives in everyone"),
        ),
        fullMeaning = "\"Om, I bow to Bhagavan Vasudeva.\" It has twelve syllables, so it is called the Dvadashakshari mantra. " +
            "It reminds us that Krishna lives in every heart — in ours, in our friends, even in animals and plants — so we should respect everyone.",
        benefits = listOf(
            MantraBenefit("🎯", "Determination", "Helps us stick to good goals, just like Dhruva."),
            MantraBenefit("🌟", "Inner strength", "Builds patience and a brave heart."),
            MantraBenefit("🌍", "Respect for all", "God is in everyone, so we treat all with kindness."),
            MantraBenefit("🕊️", "Peaceful mind", "A short mantra that is easy to repeat with full attention."),
        ),
        howToChant = listOf(
            "Sit quietly, eyes gently closed.",
            "Chant: Om · Na-mo · Bha-ga-va-te · Vaa-su-de-vaa-ya.",
            "Tap the mala once for each mantra.",
            "Morning time, after a bath, is a lovely time for this mantra.",
        ),
        storyTitle = "Little Dhruva's prayer",
        story = "Five-year-old Prince Dhruva was hurt when his stepmother would not let him sit on his father's lap. " +
            "He went to the forest to find God. Sage Narada taught him \"Om Namo Bhagavate Vasudevaya\". " +
            "Dhruva chanted with so much love and determination that Lord Vishnu appeared before him, and he became the shining Pole Star (Dhruva Tara).",
    ),
    "sharanam" to MantraInfo(
        source = "Ashtakshar Mantra · Pushti Marg (Shri Vallabhacharya)",
        words = listOf(
            MantraWord("श्री", "Shri", "Holy, beautiful and full of blessings"),
            MantraWord("कृष्णः", "Krishnah", "Shri Krishna"),
            MantraWord("शरणं", "Sharanam", "Shelter, safe place, protection"),
            MantraWord("मम", "Mama", "My / mine"),
        ),
        fullMeaning = "\"Shri Krishna is my shelter.\" Just as a little child runs into a parent's arms when scared, " +
            "this mantra says: whatever happens, I am safe with Krishna. It has eight syllables, so it is called the Ashtakshar mantra.",
        benefits = listOf(
            MantraBenefit("🤗", "Feeling safe", "Perfect to chant when you feel scared or alone."),
            MantraBenefit("💪", "Confidence", "Krishna is always with me — I can do it!"),
            MantraBenefit("😴", "Peaceful sleep", "A gentle mantra to say before bedtime."),
            MantraBenefit("❤️", "Trust & love", "Grows a loving friendship with Krishna."),
        ),
        howToChant = listOf(
            "Say it slowly: Shri Krish-nah Sha-ra-nam Ma-ma.",
            "Feel that Krishna is holding your hand.",
            "Tap the mala once for each mantra.",
            "Chant it anytime — especially before exams, journeys or sleep.",
        ),
        storyTitle = "A mantra of shelter",
        story = "Shri Vallabhacharya, a great saint of the Pushti Marg tradition, gave this mantra to his followers as the heart of bhakti. " +
            "He taught that we don't need to be perfect to reach Krishna — we only need to trust Him like a child trusts its mother. " +
            "Families following this path chant \"Shri Krishnah Sharanam Mama\" every day.",
    ),
)
