package com.example.domain

import androidx.compose.ui.graphics.Color
import com.example.data.UserProfile
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralRose
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.VioletPrism

enum class Difficulty(val labelEn: String, val labelHi: String, val xpMultiplier: Int) {
    EASY("Easy", "आसान", 1),
    MEDIUM("Medium", "मध्यम", 2),
    HARD("Hard", "कठिन", 3)
}

enum class QuestionSource(val labelEn: String, val labelHi: String) {
    VERIFIED_BANK("Verified Practice Bank", "सत्यापित अभ्यास बैंक"),
    GENERATED_PRACTICE("Generated Practice", "स्वतः निर्मित प्रश्न"),
    TEACHER_CUSTOM("Teacher Custom", "शिक्षक द्वारा निर्मित")
}

enum class GameMode(val labelEn: String, val labelHi: String) {
    LEARN("Learning Mode", "सीखने का मोड"),
    PRACTICE("Practice Mode", "अभ्यास मोड"),
    CHALLENGE("Challenge Mode", "चुनौती मोड"),
    EXAM("Exam Mode", "परीक्षा मोड"),
    PUZZLE("Puzzle Mode", "पहेली मोड"),
    DAILY("Daily Challenge", "दैनिक चुनौती"),
    DUEL("1v1 Local Duel", "1v1 मुकाबला")
}

enum class ClassTier(
    val titleEn: String,
    val titleHi: String,
    val range: IntRange,
    val subtitleEn: String,
    val subtitleHi: String
) {
    BASIC("Class 1 – 5", "कक्षा 1 – 5", 1..5, "Basic Arithmetic", "मूल अंकगणित"),
    INTERMEDIATE("Class 6 – 8", "कक्षा 6 – 8", 6..8, "Intermediate Maths", "माध्यमिक गणित"),
    SECONDARY("Class 9 – 10", "कक्षा 9 – 10", 9..10, "Secondary & Board", "उच्च माध्यमिक"),
    ADVANCED("Class 11 – 12", "कक्षा 11 – 12", 11..12, "Advanced Maths", "उच्च गणित");

    companion object {
        fun forClass(classLevel: Int): ClassTier =
            entries.firstOrNull { classLevel in it.range } ?: BASIC
    }
}

enum class MathTopic(
    val id: String,
    val symbol: String,
    val titleEn: String,
    val titleHi: String,
    val descEn: String,
    val descHi: String,
    val isCoreArithmetic: Boolean,
    val minClass: Int,
    val accent: Color
) {
    ADDITION(
        id = "addition",
        symbol = "+",
        titleEn = "Addition",
        titleHi = "जोड़",
        descEn = "Combine numbers, carry-over sums & mental addition",
        descHi = "संख्याओं का जोड़, हासिल और मानसिक गणना",
        isCoreArithmetic = true,
        minClass = 1,
        accent = EmeraldMint
    ),
    SUBTRACTION(
        id = "subtraction",
        symbol = "−",
        titleEn = "Subtraction",
        titleHi = "घटाव",
        descEn = "Find differences, borrowing & inverse checks",
        descHi = "अंतर निकालना, उधार और जांच विधि",
        isCoreArithmetic = true,
        minClass = 1,
        accent = CoralRose
    ),
    MULTIPLICATION(
        id = "multiplication",
        symbol = "×",
        titleEn = "Multiplication",
        titleHi = "गुणा",
        descEn = "Repeated addition, products & fast multi-digit rules",
        descHi = "पुनरावृत्त जोड़, गुणनफल और तेज़ नियम",
        isCoreArithmetic = true,
        minClass = 1,
        accent = CobaltPrimary
    ),
    DIVISION(
        id = "division",
        symbol = "÷",
        titleEn = "Division",
        titleHi = "भाग",
        descEn = "Equal sharing, quotients & clean divisibility",
        descHi = "समान विभाजन, भागफल और विभाज्यता",
        isCoreArithmetic = true,
        minClass = 2,
        accent = AmberGold
    ),
    TABLES_MIX(
        id = "tables",
        symbol = "∑",
        titleEn = "Tables & Mixed",
        titleHi = "पहाड़े और मिश्रित",
        descEn = "Times tables 2–20, BODMAS & quick mental drills",
        descHi = "2 से 20 तक पहाड़े, BODMAS और अभ्यास",
        isCoreArithmetic = true,
        minClass = 1,
        accent = VioletPrism
    ),
    FRACTIONS_PERCENT(
        id = "fractions",
        symbol = "%",
        titleEn = "Fractions & %",
        titleHi = "भिन्न और प्रतिशत",
        descEn = "Decimals, percentages & equivalent fractions",
        descHi = "दशमलव, प्रतिशत और समतुल्य भिन्न",
        isCoreArithmetic = false,
        minClass = 4,
        accent = SkyCyan
    ),
    ALGEBRA(
        id = "algebra",
        symbol = "x",
        titleEn = "Algebra",
        titleHi = "बीजगणित",
        descEn = "Linear equations, expressions, polynomials & roots",
        descHi = "रैखिक समीकरण, व्यंजक, बहुपद और मूल",
        isCoreArithmetic = false,
        minClass = 6,
        accent = VioletPrism
    ),
    GEOMETRY(
        id = "geometry",
        symbol = "△",
        titleEn = "Geometry",
        titleHi = "ज्यामिति",
        descEn = "Angles, triangles, area, perimeter & volume",
        descHi = "कोण, त्रिभुज, क्षेत्रफल, परिमाप और आयतन",
        isCoreArithmetic = false,
        minClass = 6,
        accent = EmeraldMint
    ),
    ADVANCED(
        id = "advanced",
        symbol = "π",
        titleEn = "Trig & Calculus",
        titleHi = "त्रिकोणमिति व कलन",
        descEn = "AP series, probability, trigonometry & derivatives",
        descHi = "समांतर श्रेढ़ी, प्रायिकता, त्रिकोणमिति और अवकलन",
        isCoreArithmetic = false,
        minClass = 9,
        accent = CobaltPrimary
    );

    companion object {
        val coreFive = listOf(ADDITION, SUBTRACTION, MULTIPLICATION, DIVISION, TABLES_MIX)
        fun fromId(id: String): MathTopic = entries.firstOrNull { it.id == id } ?: ADDITION
    }
}

data class MathQuestion(
    val id: String,
    val topic: MathTopic,
    val classLevel: Int,
    val difficulty: Difficulty,
    val questionEn: String,
    val questionHi: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanationEn: String,
    val explanationHi: String,
    val hintEn: String = "",
    val hintHi: String = "",
    val source: QuestionSource = QuestionSource.GENERATED_PRACTICE
) {
    val correctAnswer: String get() = options[correctIndex]
    fun text(lang: String): String = if (lang == "hi") questionHi else questionEn
    fun explanation(lang: String): String = if (lang == "hi") explanationHi else explanationEn
    fun hint(lang: String): String = if (lang == "hi") hintHi else hintEn
}

data class ChallengeLevelDef(
    val number: Int,
    val nameEn: String,
    val nameHi: String,
    val zoneEn: String,
    val zoneHi: String,
    val topics: List<MathTopic>,
    val difficulty: Difficulty,
    val questionCount: Int,
    val secondsPerQuestion: Int,
    val rewardXp: Int,
    val rewardCoins: Int,
    val recommendedClass: Int
)

object ChallengeLevelCatalog {
    val levels: List<ChallengeLevelDef> = listOf(
        ChallengeLevelDef(1, "Number Gate", "संख्या द्वार", "Sunlit Courtyard", "सूर्य प्रांगण", listOf(MathTopic.ADDITION), Difficulty.EASY, 6, 25, 60, 20, 2),
        ChallengeLevelDef(2, "Sum Bridge", "योग सेतु", "Sunlit Courtyard", "सूर्य प्रांगण", listOf(MathTopic.ADDITION, MathTopic.SUBTRACTION), Difficulty.EASY, 7, 24, 75, 25, 3),
        ChallengeLevelDef(3, "Minus Vault", "घटाव कक्ष", "Sunlit Courtyard", "सूर्य प्रांगण", listOf(MathTopic.SUBTRACTION), Difficulty.MEDIUM, 7, 22, 90, 30, 4),
        ChallengeLevelDef(4, "Times Tower", "गुणा मीनार", "Crystal Classroom", "क्रिस्टल कक्षा", listOf(MathTopic.MULTIPLICATION), Difficulty.EASY, 8, 22, 100, 35, 4),
        ChallengeLevelDef(5, "Table Garden", "पहाड़ा उद्यान", "Crystal Classroom", "क्रिस्टल कक्षा", listOf(MathTopic.TABLES_MIX), Difficulty.MEDIUM, 8, 20, 120, 40, 5),
        ChallengeLevelDef(6, "Split Chamber", "विभाजन कक्ष", "Crystal Classroom", "क्रिस्टल कक्षा", listOf(MathTopic.DIVISION), Difficulty.MEDIUM, 8, 20, 135, 45, 5),
        ChallengeLevelDef(7, "Arithmetic Hall", "अंकगणित सभा", "Indigo Observatory", "नील वेधशाला", MathTopic.coreFive, Difficulty.MEDIUM, 10, 18, 160, 55, 6),
        ChallengeLevelDef(8, "Percent Prism", "प्रतिशत प्रिज्म", "Indigo Observatory", "नील वेधशाला", listOf(MathTopic.FRACTIONS_PERCENT, MathTopic.DIVISION), Difficulty.MEDIUM, 10, 20, 180, 60, 7),
        ChallengeLevelDef(9, "Algebra Forge", "बीजगणित केंद्र", "Indigo Observatory", "नील वेधशाला", listOf(MathTopic.ALGEBRA), Difficulty.MEDIUM, 10, 22, 210, 70, 8),
        ChallengeLevelDef(10, "Geo Arena", "ज्यामिति अखाड़ा", "Grandmaster Spire", "महागुरु शिखर", listOf(MathTopic.GEOMETRY, MathTopic.ALGEBRA), Difficulty.HARD, 10, 22, 240, 85, 9),
        ChallengeLevelDef(11, "Speed Blitz", "गति तूफ़ान", "Grandmaster Spire", "महागुरु शिखर", MathTopic.coreFive, Difficulty.HARD, 12, 15, 280, 100, 10),
        ChallengeLevelDef(12, "Grandmaster Spire", "महागुरु शिखर", "Grandmaster Spire", "महागुरु शिखर", MathTopic.entries, Difficulty.HARD, 12, 20, 350, 150, 11)
    )
}

data class AchievementDef(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val descEn: String,
    val descHi: String,
    val iconGlyph: String,
    val unlocked: Boolean,
    val progressText: String
)

object AchievementEvaluator {
    fun evaluate(user: UserProfile, completedExams: Int): List<AchievementDef> = listOf(
        AchievementDef(
            "first_steps", "First Steps", "पहला कदम",
            "Answer 10 questions", "10 प्रश्न हल करें",
            "10", user.totalAnswered >= 10, "${minOf(user.totalAnswered, 10)}/10"
        ),
        AchievementDef(
            "century_solver", "Century Solver", "शतक विजेता",
            "Answer 100 questions", "100 प्रश्न हल करें",
            "100", user.totalAnswered >= 100, "${minOf(user.totalAnswered, 100)}/100"
        ),
        AchievementDef(
            "streak_spark", "Streak Spark", "लगातार चमत्कार",
            "Reach a streak of 5", "5 की स्ट्रीक बनाएं",
            "5×", user.bestStreak >= 5, "${minOf(user.bestStreak, 5)}/5"
        ),
        AchievementDef(
            "sharp_mind", "Sharp Mind", "तेज़ दिमाग",
            "80%+ accuracy (20+ Qs)", "80%+ सटीकता (20+ प्रश्न)",
            "80%", user.totalAnswered >= 20 && user.accuracyPercent >= 80, "${user.accuracyPercent}%"
        ),
        AchievementDef(
            "star_hunter", "Star Collector", "तारा संग्राहक",
            "Earn 12 challenge stars", "12 चुनौती सितारे जीतें",
            "★", user.totalStars >= 12, "${minOf(user.totalStars, 12)}/12"
        ),
        AchievementDef(
            "daily_hero", "Daily Hero", "दैनिक नायक",
            "Complete a Daily Challenge", "दैनिक चुनौती पूरी करें",
            "☀", user.dailyCompletedCount >= 1, "${minOf(user.dailyCompletedCount, 1)}/1"
        ),
        AchievementDef(
            "exam_scholar", "Exam Scholar", "परीक्षा विद्वान",
            "Finish 3 sessions", "3 सत्र पूरे करें",
            "🎓", completedExams >= 3, "${minOf(completedExams, 3)}/3"
        ),
        AchievementDef(
            "coin_vault", "Gold Vault", "स्वर्ण भंडार",
            "Collect 250 Academy coins", "250 सिक्के इकट्ठा करें",
            "🪙", user.coins >= 250, "${minOf(user.coins, 250)}/250"
        )
    )
}

data class ConceptLesson(
    val topic: MathTopic,
    val ruleTitleEn: String,
    val ruleTitleHi: String,
    val formula: String,
    val stepsEn: List<String>,
    val stepsHi: List<String>,
    val tipEn: String,
    val tipHi: String
)

object ConceptLessonCatalog {
    fun forTopic(topic: MathTopic): ConceptLesson = when (topic) {
        MathTopic.ADDITION -> ConceptLesson(
            topic, "Break & Carry Method", "तोड़कर व हासिल विधि",
            "47 + 36 = (40 + 30) + (7 + 6) = 70 + 13 = 83",
            listOf("Split each number into tens and ones.", "Add the ones: 7 + 6 = 13 (keep 3, carry 1 ten).", "Add the tens plus carried 1: 4 + 3 + 1 = 8 -> 83."),
            listOf("प्रत्येक संख्या को दहाई और इकाई में बाँटें।", "इकाई जोड़ें: 7 + 6 = 13 (3 रखें, 1 हासिल)।", "दहाई और हासिल जोड़ें: 4 + 3 + 1 = 8 -> 83।"),
            "Tip: Order does not change the sum (a + b = b + a).",
            "सुझाव: क्रम बदलने से योग नहीं बदलता (a + b = b + a)।"
        )
        MathTopic.SUBTRACTION -> ConceptLesson(
            topic, "Borrow & Check Rule", "उधार और जांच नियम",
            "82 − 37 = 45   (Check: 45 + 37 = 82)",
            listOf("Compare ones digits: 2 < 7, so borrow 1 ten from 8 (now 7).", "Subtract ones: 12 − 7 = 5.", "Subtract tens: 7 − 3 = 4 -> 45. Verify by adding back!"),
            listOf("इकाई देखें: 2 < 7, इसलिए 8 से 1 दहाई उधार लें (अब 7)।", "इकाई घटाएं: 12 − 7 = 5।", "दहाई घटाएं: 7 − 3 = 4 -> 45। जोड़कर उत्तर जांचें!"),
            "Tip: Always check subtraction with addition: result + subtrahend = minuend.",
            "सुझाव: हमेशा जोड़ से जांचें: उत्तर + घटाई संख्या = बड़ी संख्या।"
        )
        MathTopic.MULTIPLICATION -> ConceptLesson(
            topic, "Distributive Fast Multiply", "वितरण द्वारा तेज़ गुणा",
            "14 × 6 = (10 × 6) + (4 × 6) = 60 + 24 = 84",
            listOf("Split the larger number into friendly parts (10 + 4).", "Multiply each part by 6: 60 and 24.", "Add the partial products: 60 + 24 = 84."),
            listOf("बड़ी संख्या को आसान भागों में तोड़ें (10 + 4)।", "दोनों भागों को 6 से गुणा करें: 60 और 24।", "दोनों गुणनफल जोड़ें: 60 + 24 = 84।"),
            "Tip: Multiplying by 5 is the same as multiplying by 10 and halving!",
            "सुझाव: 5 से गुणा करने के लिए 10 से गुणा करके आधा कर दें!"
        )
        MathTopic.DIVISION -> ConceptLesson(
            topic, "Inverse of Multiplication", "गुणा की विपरीत क्रिया",
            "96 ÷ 8 = 12   because   12 × 8 = 96",
            listOf("Divide the tens: 8 goes into 9 once (1 × 8 = 8, remainder 1).", "Bring down 6 to make 16.", "8 goes into 16 twice (2 × 8 = 16). Quotient = 12!"),
            listOf("दहाई में भाग दें: 9 में 8 एक बार जाता है (शेष 1)।", "6 नीचे उतारें -> 16 बनेगा।", "16 में 8 दो बार जाता है। भागफल = 12!"),
            "Tip: Dividend = Divisor × Quotient + Remainder.",
            "सुझाव: भाज्य = भाजक × भागफल + शेषफल।"
        )
        MathTopic.TABLES_MIX -> ConceptLesson(
            topic, "BODMAS Order of Operations", "BODMAS संक्रिया क्रम",
            "8 + 4 × 3 = 8 + 12 = 20  (NOT 36!)",
            listOf("B – Brackets, O – Orders (powers).", "D/M – Division & Multiplication from left to right.", "A/S – Addition & Subtraction last."),
            listOf("B – कोष्ठक, O – घात।", "D/M – भाग और गुणा (बाएँ से दाएँ)।", "A/S – जोड़ और घटाव सबसे अंत में।"),
            "Tip: Always multiply or divide before adding or subtracting.",
            "सुझाव: जोड़-घटाव से पहले हमेशा गुणा या भाग करें।"
        )
        MathTopic.FRACTIONS_PERCENT -> ConceptLesson(
            topic, "Percent Means Per 100", "प्रतिशत = प्रति 100",
            "25% of 80 = (25 / 100) × 80 = 1/4 × 80 = 20",
            listOf("Convert percentage to fraction by dividing by 100.", "Simplify common benchmark fractions (25% = 1/4, 50% = 1/2).", "Multiply by the whole value."),
            listOf("प्रतिशत को 100 से भाग देकर भिन्न बनाएं।", "सरल भिन्न याद रखें (25% = 1/4, 50% = 1/2)।", "कुल संख्या से गुणा करें।"),
            "Tip: 10% of any number simply moves the decimal one place left!",
            "सुझाव: किसी संख्या का 10% निकालने के लिए दशमलव एक स्थान बाएँ खिसकाएँ!"
        )
        MathTopic.ALGEBRA -> ConceptLesson(
            topic, "Balancing Linear Equations", "समीकरण संतुलन विधि",
            "3x + 5 = 20  ⇒  3x = 15  ⇒  x = 5",
            listOf("Perform the exact same operation on both sides of '='.", "Subtract 5 from both sides: 3x = 15.", "Divide both sides by 3: x = 5."),
            listOf("'=' के दोनों पक्षों में समान संक्रिया करें।", "दोनों पक्षों से 5 घटाएं: 3x = 15।", "दोनों पक्षों को 3 से भाग दें: x = 5।"),
            "Tip: Substitute x back into the original equation to verify!",
            "सुझाव: उत्तर की जांच के लिए x का मान वापस समीकरण में रखें!"
        )
        MathTopic.GEOMETRY -> ConceptLesson(
            topic, "Core Shape Formulas", "मुख्य आकृति सूत्र",
            "Triangle angles sum = 180° | Rect Area = l × w",
            listOf("Perimeter is the total distance around a shape.", "Area counts the square units inside a 2D shape.", "The interior angles of every triangle add up to 180°."),
            listOf("परिमाप आकृति के चारों ओर की कुल लंबाई है।", "क्षेत्रफल 2D आकृति के अंदर के वर्ग मात्रक हैं।", "किसी भी त्रिभुज के तीनों कोणों का योग 180° होता है।"),
            "Tip: Write units clearly (cm for perimeter, cm² for area, cm³ for volume).",
            "सुझाव: मात्रक हमेशा ध्यान से देखें (cm, cm², cm³)।"
        )
        MathTopic.ADVANCED -> ConceptLesson(
            topic, "AP Series & Power Rule", "समांतर श्रेढ़ी व अवकलन",
            "aₙ = a + (n − 1)d   |   d/dx (xⁿ) = n·xⁿ⁻¹",
            listOf("In an Arithmetic Progression, the common difference d stays constant.", "Standard trig values: sin 30° = 1/2, cos 60° = 1/2, tan 45° = 1.", "Power rule derivative brings the exponent down and subtracts 1."),
            listOf("समांतर श्रेढ़ी में सार्व अंतर d हमेशा समान रहता है।", "मुख्य मान: sin 30° = 1/2, cos 60° = 1/2, tan 45° = 1।", "अवकलन में घात आगे आती है और 1 कम हो जाती है।"),
            "Tip: Check probability answers — valid values always lie between 0 and 1.",
            "सुझाव: प्रायिकता का मान हमेशा 0 और 1 के बीच होता है।"
        )
    }
}
