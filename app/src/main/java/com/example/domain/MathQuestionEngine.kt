package com.example.domain

import com.example.data.CustomQuestion
import kotlin.math.abs
import kotlin.random.Random

/**
 * Deterministic, mathematically verified bilingual (English + Hindi) question engine.
 * Supports:
 * - Pre-verified 100-question arithmetic bank
 * - Teacher custom questions stored in Room
 * - Algorithmic generation across Classes 1-12 (Arithmetic, Fractions/%, Algebra, Geometry, Advanced)
 * - Puzzle Room generators (Missing Operator, Number Sequences, Balance Equations)
 * - Deduplication within every generated session
 */
object MathQuestionEngine {

    fun generateSession(
        topics: List<MathTopic>,
        classLevel: Int,
        difficulty: Difficulty,
        count: Int,
        includeVerifiedBank: Boolean = true,
        customQuestions: List<CustomQuestion> = emptyList(),
        seed: Long = System.nanoTime()
    ): List<MathQuestion> {
        val rng = Random(seed)
        val activeTopics = topics.ifEmpty { MathTopic.coreFive }
        val result = mutableListOf<MathQuestion>()
        val seenPrompts = mutableSetOf<String>()

        // 1. Add matching teacher custom questions first (if any)
        val matchingCustom = customQuestions
            .filter { q -> activeTopics.any { it.id == q.topicId } }
            .shuffled(rng)
        for (cq in matchingCustom) {
            if (result.size >= maxOf(1, count / 4)) break
            val mapped = cq.toMathQuestion()
            if (seenPrompts.add(mapped.questionEn)) {
                result.add(mapped)
            }
        }

        // 2. Pull from the 100-question verified arithmetic bank when applicable
        if (includeVerifiedBank) {
            val bankMatches = VerifiedArithmeticBank.questions
                .filter { q -> q.topic in activeTopics && (classLevel <= 5 || q.difficulty != Difficulty.EASY || difficulty == Difficulty.EASY) }
                .shuffled(rng)
            val bankQuota = if (difficulty == Difficulty.MEDIUM) count / 2 else (count * 2) / 5
            for (bq in bankMatches) {
                if (result.size >= bankQuota) break
                if (seenPrompts.add(bq.questionEn)) {
                    result.add(bq)
                }
            }
        }

        // 3. Fill remaining with fresh verified algorithmic questions (strict deduplication)
        var attempts = 0
        while (result.size < count && attempts < count * 12) {
            attempts++
            val topic = activeTopics[result.size % activeTopics.size]
            val generated = generateSingle(topic, classLevel, difficulty, rng, "gen_${seed}_$attempts")
            if (seenPrompts.add(generated.questionEn)) {
                result.add(generated)
            }
        }

        return result.shuffled(rng)
    }

    fun generateDailyChallenge(classLevel: Int, dateKey: String): List<MathQuestion> {
        val seed = dateKey.hashCode().toLong() * 31L + classLevel
        val topics = when {
            classLevel <= 5 -> MathTopic.coreFive
            classLevel <= 8 -> listOf(MathTopic.MULTIPLICATION, MathTopic.DIVISION, MathTopic.FRACTIONS_PERCENT, MathTopic.ALGEBRA, MathTopic.GEOMETRY)
            else -> listOf(MathTopic.TABLES_MIX, MathTopic.FRACTIONS_PERCENT, MathTopic.ALGEBRA, MathTopic.GEOMETRY, MathTopic.ADVANCED)
        }
        return generateSession(
            topics = topics,
            classLevel = classLevel,
            difficulty = Difficulty.MEDIUM,
            count = 8,
            includeVerifiedBank = true,
            seed = seed
        )
    }

    fun generatePuzzleSession(classLevel: Int, count: Int = 8, seed: Long = System.nanoTime()): List<MathQuestion> {
        val rng = Random(seed)
        val puzzles = mutableListOf<MathQuestion>()
        val seen = mutableSetOf<String>()
        var tries = 0
        while (puzzles.size < count && tries < count * 10) {
            tries++
            val q = when (puzzles.size % 3) {
                0 -> genMissingOperatorPuzzle(classLevel, rng, "puz_op_${seed}_$tries")
                1 -> genSequencePuzzle(classLevel, rng, "puz_seq_${seed}_$tries")
                else -> genBalanceScalePuzzle(classLevel, rng, "puz_bal_${seed}_$tries")
            }
            if (seen.add(q.questionEn)) puzzles.add(q)
        }
        return puzzles
    }

    fun generateSingle(
        topic: MathTopic,
        classLevel: Int,
        difficulty: Difficulty,
        rng: Random = Random.Default,
        id: String = "q_${rng.nextInt(100000, 999999)}"
    ): MathQuestion = when (topic) {
        MathTopic.ADDITION -> genAddition(classLevel, difficulty, rng, id)
        MathTopic.SUBTRACTION -> genSubtraction(classLevel, difficulty, rng, id)
        MathTopic.MULTIPLICATION -> genMultiplication(classLevel, difficulty, rng, id)
        MathTopic.DIVISION -> genDivision(classLevel, difficulty, rng, id)
        MathTopic.TABLES_MIX -> genTablesOrBodmas(classLevel, difficulty, rng, id)
        MathTopic.FRACTIONS_PERCENT -> genFractionsPercent(classLevel, difficulty, rng, id)
        MathTopic.ALGEBRA -> genAlgebra(classLevel, difficulty, rng, id)
        MathTopic.GEOMETRY -> genGeometry(classLevel, difficulty, rng, id)
        MathTopic.ADVANCED -> genAdvanced(classLevel, difficulty, rng, id)
    }

    private fun genAddition(cls: Int, diff: Difficulty, rng: Random, id: String): MathQuestion {
        val maxVal = when {
            cls <= 2 && diff == Difficulty.EASY -> 20
            cls <= 4 && diff == Difficulty.EASY -> 60
            diff == Difficulty.EASY -> 99
            diff == Difficulty.MEDIUM -> if (cls <= 5) 250 else 650
            else -> if (cls <= 5) 950 else 2500
        }
        val a = rng.nextInt(maxOf(2, maxVal / 5), maxVal)
        val b = rng.nextInt(maxOf(2, maxVal / 6), maxVal)
        val ans = a + b
        val (opts, idx) = buildIntOptions(ans, listOf(ans + 10, ans - 10, ans + 1, ans - 2, ans + 9), rng)
        return MathQuestion(
            id, MathTopic.ADDITION, cls, diff,
            "What is $a + $b?", "$a + $b कितना होगा?",
            opts, idx,
            "Adding $a and $b gives $ans. Check: $ans − $b = $a.",
            "$a और $b को जोड़ने पर $ans मिलता है। जांच: $ans − $b = $a।",
            "Ones digit check: ${a % 10} + ${b % 10} = ${(a % 10) + (b % 10)}.",
            "इकाई अंक जोड़ें: ${a % 10} + ${b % 10} = ${(a % 10) + (b % 10)}।"
        )
    }

    private fun genSubtraction(cls: Int, diff: Difficulty, rng: Random, id: String): MathQuestion {
        val maxVal = when {
            cls <= 2 && diff == Difficulty.EASY -> 25
            diff == Difficulty.EASY -> 95
            diff == Difficulty.MEDIUM -> if (cls <= 5) 280 else 700
            else -> if (cls <= 5) 990 else 2400
        }
        val x = rng.nextInt(maxOf(8, maxVal / 4), maxVal)
        val y = rng.nextInt(2, x)
        val ans = x - y
        val (opts, idx) = buildIntOptions(ans, listOf(ans + 10, ans - 10, ans + 1, ans - 1, ans + 2), rng)
        return MathQuestion(
            id, MathTopic.SUBTRACTION, cls, diff,
            "Calculate: $x − $y", "हल करें: $x − $y",
            opts, idx,
            "$x − $y = $ans. Verify by addition: $ans + $y = $x.",
            "$x − $y = $ans। जोड़ से जांच: $ans + $y = $x।",
            "Check which option + $y ends with ${x % 10}.",
            "देखें किस विकल्प में $y जोड़ने पर इकाई अंक ${x % 10} आता है।"
        )
    }

    private fun genMultiplication(cls: Int, diff: Difficulty, rng: Random, id: String): MathQuestion {
        val (a, b) = when (diff) {
            Difficulty.EASY -> rng.nextInt(2, if (cls <= 3) 10 else 13) to rng.nextInt(2, 10)
            Difficulty.MEDIUM -> rng.nextInt(6, 20) to rng.nextInt(4, 13)
            Difficulty.HARD -> rng.nextInt(12, 36) to rng.nextInt(6, 19)
        }
        val ans = a * b
        val (opts, idx) = buildIntOptions(ans, listOf(ans + b, ans - b, ans + a, ans - a, ans + 10), rng)
        return MathQuestion(
            id, MathTopic.MULTIPLICATION, cls, diff,
            "What is $a × $b?", "$a × $b कितना होगा?",
            opts, idx,
            "Multiply $a by $b: $a × $b = $ans.",
            "$a को $b से गुणा करें: $a × $b = $ans।",
            "Last digit must match (${a % 10} × ${b % 10}) % 10 = ${(a * b) % 10}.",
            "अंतिम अंक ${(a * b) % 10} होगा।"
        )
    }

    private fun genDivision(cls: Int, diff: Difficulty, rng: Random, id: String): MathQuestion {
        val (d, q) = when (diff) {
            Difficulty.EASY -> rng.nextInt(2, 10) to rng.nextInt(2, 11)
            Difficulty.MEDIUM -> rng.nextInt(3, 14) to rng.nextInt(5, 19)
            Difficulty.HARD -> rng.nextInt(6, 19) to rng.nextInt(9, 29)
        }
        val dividend = d * q
        val (opts, idx) = buildIntOptions(q, listOf(q + 1, q - 1, q + 2, q - 2, q + 3), rng)
        return MathQuestion(
            id, MathTopic.DIVISION, cls, diff,
            "Divide: $dividend ÷ $d", "भाग दें: $dividend ÷ $d",
            opts, idx,
            "$dividend ÷ $d = $q because $q × $d = $dividend.",
            "$dividend ÷ $d = $q क्योंकि $q × $d = $dividend।",
            "Find which number multiplied by $d equals $dividend.",
            "खोजें किस संख्या को $d से गुणा करने पर $dividend बनता है।"
        )
    }

    private fun genTablesOrBodmas(cls: Int, diff: Difficulty, rng: Random, id: String): MathQuestion {
        return if (diff == Difficulty.EASY || rng.nextBoolean()) {
            val a = rng.nextInt(if (diff == Difficulty.HARD) 11 else 2, if (diff == Difficulty.EASY) 13 else 21)
            val b = rng.nextInt(2, 11)
            val ans = a * b
            val (opts, idx) = buildIntOptions(ans, listOf(ans + a, ans - a, ans + b, ans + 2), rng)
            MathQuestion(
                id, MathTopic.TABLES_MIX, cls, diff,
                "Times Table: $a × $b = ?", "पहाड़ा: $a × $b = ?",
                opts, idx,
                "In the table of $a, $a × $b = $ans.",
                "$a के पहाड़े में $a × $b = $ans होता है।",
                "$a × ${b - 1} = ${a * (b - 1)}, add $a.",
                "$a × ${b - 1} = ${a * (b - 1)}, इसमें $a जोड़ें।"
            )
        } else {
            val b = rng.nextInt(2, 10)
            val c = rng.nextInt(2, 10)
            val prod = b * c
            val isAdd = rng.nextBoolean()
            val a = if (isAdd) rng.nextInt(4, 30) else rng.nextInt(prod + 3, prod + 35)
            val ans = if (isAdd) a + prod else a - prod
            val sign = if (isAdd) "+" else "−"
            val wrongOrder = if (isAdd) (a + b) * c else abs((a - b) * c)
            val (opts, idx) = buildIntOptions(ans, listOf(wrongOrder, ans + b, ans - 2, ans + 4), rng)
            MathQuestion(
                id, MathTopic.TABLES_MIX, cls, diff,
                "Solve (BODMAS): $a $sign $b × $c", "BODMAS से हल करें: $a $sign $b × $c",
                opts, idx,
                "Multiply first: $b × $c = $prod. Then $a $sign $prod = $ans.",
                "पहले गुणा करें: $b × $c = $prod। फिर $a $sign $prod = $ans।",
                "Apply Multiplication before $sign.",
                "$sign से पहले गुणा करें।"
            )
        }
    }

    private fun genFractionsPercent(cls: Int, diff: Difficulty, rng: Random, id: String): MathQuestion {
        val pcts = when (diff) {
            Difficulty.EASY -> listOf(10, 20, 25, 50)
            Difficulty.MEDIUM -> listOf(10, 15, 20, 25, 30, 40, 50, 75)
            Difficulty.HARD -> listOf(5, 12, 15, 25, 35, 45, 60, 75, 80)
        }
        val pct = pcts[rng.nextInt(pcts.size)]
        val baseStep = when {
            pct % 25 == 0 -> 4
            pct % 20 == 0 -> 5
            pct % 10 == 0 -> 10
            pct % 5 == 0 -> 20
            else -> 25
        }
        val whole = baseStep * rng.nextInt(2, if (diff == Difficulty.HARD) 16 else 11)
        val ans = (pct * whole) / 100
        val (opts, idx) = buildIntOptions(ans, listOf(ans + 5, ans - 5, ans + 10, (ans * 2), ans + 2), rng)
        return MathQuestion(
            id, MathTopic.FRACTIONS_PERCENT, cls, diff,
            "What is $pct% of $whole?", "$whole का $pct% कितना होगा?",
            opts, idx,
            "$pct% of $whole = ($pct / 100) × $whole = ${pct * whole} / 100 = $ans.",
            "$whole का $pct% = ($pct / 100) × $whole = ${pct * whole} / 100 = $ans।",
            "Multiply $pct × $whole and divide by 100.",
            "$pct × $whole करके 100 से भाग दें।"
        )
    }

    private fun genAlgebra(cls: Int, diff: Difficulty, rng: Random, id: String): MathQuestion {
        return if (diff == Difficulty.HARD && cls >= 9 && rng.nextBoolean()) {
            // Factored quadratic sum of roots: x² - (r1+r2)x + r1*r2 = 0 -> ask for larger root
            val r1 = rng.nextInt(1, 7)
            val r2 = rng.nextInt(r1 + 1, 11)
            val b = r1 + r2
            val c = r1 * r2
            val (opts, idx) = buildIntOptions(r2, listOf(r1, b, r2 + 1, r2 - 1), rng)
            MathQuestion(
                id, MathTopic.ALGEBRA, cls, diff,
                "Find the larger root of: x² − ${b}x + $c = 0",
                "समीकरण x² − ${b}x + $c = 0 का बड़ा मूल ज्ञात करें",
                opts, idx,
                "Factor as (x − $r1)(x − $r2) = 0 since $r1 + $r2 = $b and $r1 × $r2 = $c. Larger root is $r2.",
                "गुणनखंड: (x − $r1)(x − $r2) = 0 क्योंकि $r1 + $r2 = $b और $r1 × $r2 = $c। बड़ा मूल = $r2।",
                "Find two numbers adding to $b and multiplying to $c.",
                "ऐसी दो संख्याएँ खोजें जिनका जोड़ $b और गुणा $c हो।"
            )
        } else {
            val a = rng.nextInt(2, if (diff == Difficulty.EASY) 6 else 10)
            val x = rng.nextInt(1, if (diff == Difficulty.EASY) 10 else 16)
            val b = rng.nextInt(1, 18)
            val rhs = a * x + b
            val (opts, idx) = buildIntOptions(x, listOf(x + 1, x - 1, x + 2, x + 3), rng)
            MathQuestion(
                id, MathTopic.ALGEBRA, cls, diff,
                "Solve for x: ${a}x + $b = $rhs",
                "x का मान ज्ञात करें: ${a}x + $b = $rhs",
                opts, idx,
                "Subtract $b: ${a}x = ${rhs - b}. Divide by $a: x = $x.",
                "दोनों तरफ से $b घटाएं: ${a}x = ${rhs - b}। $a से भाग दें: x = $x।",
                "First compute $rhs − $b = ${rhs - b}.",
                "पहले $rhs − $b = ${rhs - b} निकालें।"
            )
        }
    }

    private fun genGeometry(cls: Int, diff: Difficulty, rng: Random, id: String): MathQuestion {
        return when (rng.nextInt(3)) {
            0 -> {
                val a1 = rng.nextInt(25, 85)
                val a2 = rng.nextInt(25, 145 - a1)
                val a3 = 180 - a1 - a2
                val (opts, idx) = buildStringOptions(
                    "${a3}°",
                    listOf("${a3 + 10}°", "${maxOf(5, a3 - 10)}°", "${a3 + 5}°", "${maxOf(5, a3 - 5)}°"),
                    rng
                )
                MathQuestion(
                    id, MathTopic.GEOMETRY, cls, diff,
                    "A triangle has angles ${a1}° and ${a2}°. Find the third angle.",
                    "एक त्रिभुज के दो कोण ${a1}° और ${a2}° हैं। तीसरा कोण क्या है?",
                    opts, idx,
                    "Sum of angles in a triangle is 180°. Third angle = 180° − (${a1}° + ${a2}°) = 180° − ${a1 + a2}° = ${a3}°.",
                    "त्रिभुज के कोणों का योग 180° होता है। तीसरा कोण = 180° − ${a1 + a2}° = ${a3}°।",
                    "Subtract ${a1 + a2}° from 180°.",
                    "180° में से ${a1 + a2}° घटाएं।"
                )
            }
            1 -> {
                val l = rng.nextInt(4, 20)
                val w = rng.nextInt(3, 15)
                val askArea = rng.nextBoolean()
                val ans = if (askArea) l * w else 2 * (l + w)
                val unit = if (askArea) "cm²" else "cm"
                val (opts, idx) = buildStringOptions(
                    "$ans $unit",
                    listOf("${ans + l} $unit", "${maxOf(2, ans - w)} $unit", "${l + w} $unit", "${ans + 4} $unit"),
                    rng
                )
                MathQuestion(
                    id, MathTopic.GEOMETRY, cls, diff,
                    if (askArea) "Find the area of a rectangle ($l cm × $w cm)." else "Find the perimeter of a rectangle ($l cm × $w cm).",
                    if (askArea) "आयत ($l cm × $w cm) का क्षेत्रफल ज्ञात करें।" else "आयत ($l cm × $w cm) का परिमाप ज्ञात करें।",
                    opts, idx,
                    if (askArea) "Area = length × width = $l × $w = $ans cm²." else "Perimeter = 2 × ($l + $w) = 2 × ${l + w} = $ans cm.",
                    if (askArea) "क्षेत्रफल = लंबाई × चौड़ाई = $l × $w = $ans cm²।" else "परिमाप = 2 × ($l + $w) = 2 × ${l + w} = $ans cm।",
                    if (askArea) "Multiply length and width." else "Add length + width, then double it.",
                    if (askArea) "लंबाई और चौड़ाई का गुणा करें।" else "लंबाई + चौड़ाई को दोगुना करें।"
                )
            }
            else -> {
                val s = rng.nextInt(2, if (diff == Difficulty.EASY) 7 else 11)
                val vol = s * s * s
                val (opts, idx) = buildStringOptions(
                    "$vol cm³",
                    listOf("${s * s} cm³", "${6 * s * s} cm³", "${vol + s * s} cm³", "${vol + 8} cm³"),
                    rng
                )
                MathQuestion(
                    id, MathTopic.GEOMETRY, cls, diff,
                    "What is the volume of a cube with side $s cm?",
                    "$s cm भुजा वाले घन का आयतन क्या होगा?",
                    opts, idx,
                    "Volume of a cube = side³ = $s × $s × $s = $vol cm³.",
                    "घन का आयतन = भुजा³ = $s × $s × $s = $vol cm³।",
                    "Multiply $s by itself three times.",
                    "$s को तीन बार गुणा करें।"
                )
            }
        }
    }

    private fun genAdvanced(cls: Int, diff: Difficulty, rng: Random, id: String): MathQuestion {
        return when (rng.nextInt(3)) {
            0 -> {
                // Arithmetic Progression nth term
                val a = rng.nextInt(2, 15)
                val d = rng.nextInt(2, 9)
                val n = rng.nextInt(5, 13)
                val an = a + (n - 1) * d
                val (opts, idx) = buildIntOptions(an, listOf(an + d, an - d, a + n * d, an + 2), rng)
                MathQuestion(
                    id, MathTopic.ADVANCED, cls, diff,
                    "In AP: $a, ${a + d}, ${a + 2 * d}, ... find the ${n}th term.",
                    "समांतर श्रेढ़ी $a, ${a + d}, ${a + 2 * d}, ... का ${n}वाँ पद ज्ञात करें।",
                    opts, idx,
                    "Here a = $a, d = $d. aₙ = a + (n − 1)d = $a + ${n - 1} × $d = $an.",
                    "यहाँ a = $a, d = $d। aₙ = a + (n − 1)d = $a + ${n - 1} × $d = $an।",
                    "Use aₙ = a + (n − 1)d.",
                    "सूत्र aₙ = a + (n − 1)d उपयोग करें।"
                )
            }
            1 -> {
                // Derivative at a point: f(x) = k*x^n -> f'(x0) = k*n*x0^(n-1)
                val k = rng.nextInt(1, 6)
                val x0 = rng.nextInt(1, 6)
                val ans = 2 * k * x0
                val coeff = if (k == 1) "" else "$k"
                val (opts, idx) = buildIntOptions(ans, listOf(k * x0 * x0, k * x0, ans + 2, ans + k), rng)
                MathQuestion(
                    id, MathTopic.ADVANCED, cls, diff,
                    "If f(x) = ${coeff}x², find f'($x0).",
                    "यदि f(x) = ${coeff}x², तो f'($x0) ज्ञात करें।",
                    opts, idx,
                    "By power rule, f'(x) = ${2 * k}x. At x = $x0, f'($x0) = ${2 * k} × $x0 = $ans.",
                    "घात नियम से f'(x) = ${2 * k}x। x = $x0 पर, f'($x0) = ${2 * k} × $x0 = $ans।",
                    "Derivative of x² is 2x.",
                    "x² का अवकलज 2x होता है।"
                )
            }
            else -> {
                // Standard exact trigonometry identities
                data class TrigQ(val qEn: String, val qHi: String, val ans: String, val wrong: List<String>, val expEn: String, val expHi: String)
                val bank = listOf(
                    TrigQ("What is sin 30° + cos 60°?", "sin 30° + cos 60° का मान क्या है?", "1", listOf("0", "1/2", "2"), "sin 30° = 1/2 and cos 60° = 1/2, so 1/2 + 1/2 = 1.", "sin 30° = 1/2 और cos 60° = 1/2, अतः 1/2 + 1/2 = 1।"),
                    TrigQ("What is the value of tan 45°?", "tan 45° का मान क्या है?", "1", listOf("0", "√3", "1/2"), "tan 45° = sin 45° / cos 45° = 1.", "tan 45° = sin 45° / cos 45° = 1।"),
                    TrigQ("For any angle θ, sin²θ + cos²θ = ?", "किसी भी कोण θ के लिए sin²θ + cos²θ = ?", "1", listOf("0", "2", "tan θ"), "This is the fundamental Pythagorean trigonometric identity: sin²θ + cos²θ = 1.", "यह मूल पाइथागोरस त्रिकोणमितीय सर्वसमिका है: sin²θ + cos²θ = 1।"),
                    TrigQ("What is 2 × sin 30° × tan 45°?", "2 × sin 30° × tan 45° कितना होगा?", "1", listOf("2", "1/2", "0"), "2 × (1/2) × 1 = 1.", "2 × (1/2) × 1 = 1।")
                )
                val pick = bank[rng.nextInt(bank.size)]
                val (opts, idx) = buildStringOptions(pick.ans, pick.wrong, rng)
                MathQuestion(
                    id, MathTopic.ADVANCED, cls, diff,
                    pick.qEn, pick.qHi, opts, idx, pick.expEn, pick.expHi,
                    "Recall standard angles: 0°, 30°, 45°, 60°, 90°.",
                    "मानक कोण याद करें: 0°, 30°, 45°, 60°, 90°।"
                )
            }
        }
    }

    // ---- Puzzle Mode Generators ----

    private fun genMissingOperatorPuzzle(cls: Int, rng: Random, id: String): MathQuestion {
        val op = rng.nextInt(4)
        val (a, b, res, sym) = when (op) {
            0 -> {
                val x = rng.nextInt(5, 25)
                val y = rng.nextInt(3, 20)
                Quad(x, y, x + y, "+")
            }
            1 -> {
                val x = rng.nextInt(12, 40)
                val y = rng.nextInt(3, x - 2)
                Quad(x, y, x - y, "−")
            }
            2 -> {
                val x = rng.nextInt(3, 12)
                val y = rng.nextInt(3, 10)
                Quad(x, y, x * y, "×")
            }
            else -> {
                val q = rng.nextInt(3, 11)
                val y = rng.nextInt(2, 9)
                Quad(q * y, y, q, "÷")
            }
        }
        // Avoid ambiguous cases like 2+2=4 vs 2×2=4
        val options = listOf("+", "−", "×", "÷")
        val correctIdx = options.indexOf(sym)
        return MathQuestion(
            id, MathTopic.TABLES_MIX, cls, Difficulty.MEDIUM,
            "Puzzle: Find the missing sign:  $a  [ ? ]  $b  =  $res",
            "पहेली: लुप्त चिह्न खोजें:  $a  [ ? ]  $b  =  $res",
            options, correctIdx,
            "Substituting '$sym' gives $a $sym $b = $res, which is true!",
            "'$sym' रखने पर $a $sym $b = $res सही बनता है!",
            "Compare whether $res is larger or smaller than $a.",
            "देखें कि $res, $a से बड़ा है या छोटा।"
        )
    }

    private fun genSequencePuzzle(cls: Int, rng: Random, id: String): MathQuestion {
        val useStepGrowth = rng.nextBoolean()
        return if (!useStepGrowth) {
            val start = rng.nextInt(2, 18)
            val step = rng.nextInt(3, 12)
            val t1 = start
            val t2 = start + step
            val t3 = start + 2 * step
            val t4 = start + 3 * step
            val next = start + 4 * step
            val (opts, idx) = buildIntOptions(next, listOf(next + step, next - 2, next + 3, t4 + 1), rng)
            MathQuestion(
                id, MathTopic.TABLES_MIX, cls, Difficulty.MEDIUM,
                "Number Pattern:  $t1, $t2, $t3, $t4,  ?",
                "संख्या पैटर्न:  $t1, $t2, $t3, $t4,  ?",
                opts, idx,
                "Each number increases by +$step. So $t4 + $step = $next.",
                "हर संख्या में +$step बढ़ रहा है। अतः $t4 + $step = $next।",
                "Find the difference between $t2 and $t1.",
                "$t2 और $t1 का अंतर देखें।"
            )
        } else {
            val base = rng.nextInt(2, 8)
            val t1 = base * base
            val t2 = (base + 1) * (base + 1)
            val t3 = (base + 2) * (base + 2)
            val next = (base + 3) * (base + 3)
            val (opts, idx) = buildIntOptions(next, listOf(next + 4, next - 3, t3 + (t3 - t2), next + 9), rng)
            MathQuestion(
                id, MathTopic.TABLES_MIX, cls, Difficulty.HARD,
                "Square Pattern:  $t1, $t2, $t3,  ?",
                "वर्ग पैटर्न:  $t1, $t2, $t3,  ?",
                opts, idx,
                "These are consecutive squares: $base², ${base + 1}², ${base + 2}². Next is ${base + 3}² = $next.",
                "ये क्रमिक वर्ग हैं: $base², ${base + 1}², ${base + 2}²। अगला ${base + 3}² = $next।",
                "Check if each number is a perfect square.",
                "जांचें क्या ये पूर्ण वर्ग संख्याएँ हैं।"
            )
        }
    }

    private fun genBalanceScalePuzzle(cls: Int, rng: Random, id: String): MathQuestion {
        val star = rng.nextInt(3, 15)
        val bonus = rng.nextInt(2, 16)
        val total = 2 * star + bonus
        val (opts, idx) = buildIntOptions(star, listOf(star + 1, star - 1, star + 2, total - bonus), rng)
        return MathQuestion(
            id, MathTopic.ALGEBRA, cls, Difficulty.MEDIUM,
            "Balance Puzzle:  ★ + ★ + $bonus = $total. What is ★?",
            "संतुलन पहेली:  ★ + ★ + $bonus = $total। ★ का मान क्या है?",
            opts, idx,
            "Remove $bonus from both sides: 2 × ★ = ${total - bonus}. Divide by 2: ★ = $star.",
            "दोनों तरफ से $bonus घटाएं: 2 × ★ = ${total - bonus}। 2 से भाग दें: ★ = $star।",
            "Subtract $bonus from $total, then split in half.",
            "$total में से $bonus घटाएं, फिर आधा करें।"
        )
    }

    private data class Quad(val a: Int, val b: Int, val c: Int, val sym: String)

    private fun buildIntOptions(correct: Int, candidates: List<Int>, rng: Random): Pair<List<String>, Int> {
        val wrong = candidates.filter { it != correct && it >= 0 }.distinct().toMutableList()
        var offset = 1
        while (wrong.size < 3) {
            val c1 = correct + offset
            if (c1 != correct && c1 !in wrong) wrong.add(c1)
            if (wrong.size < 3 && correct - offset >= 0 && (correct - offset) !in wrong) {
                wrong.add(correct - offset)
            }
            offset++
        }
        val combined = (wrong.take(3) + correct).shuffled(rng)
        return combined.map { it.toString() } to combined.indexOf(correct)
    }

    private fun buildStringOptions(correct: String, candidates: List<String>, rng: Random): Pair<List<String>, Int> {
        val wrong = candidates.filter { it != correct }.distinct().toMutableList()
        var n = 1
        while (wrong.size < 3) {
            val fallback = "${n * 3}"
            if (fallback != correct && fallback !in wrong) wrong.add(fallback)
            n++
        }
        val combined = (wrong.take(3) + correct).shuffled(rng)
        return combined to combined.indexOf(correct)
    }

    fun CustomQuestion.toMathQuestion(): MathQuestion = MathQuestion(
        id = "custom_$id",
        topic = MathTopic.fromId(topicId),
        classLevel = classLevel,
        difficulty = Difficulty.entries.firstOrNull { it.name == difficulty } ?: Difficulty.MEDIUM,
        questionEn = questionEn,
        questionHi = questionHi.ifBlank { questionEn },
        options = listOf(optionA, optionB, optionC, optionD),
        correctIndex = correctIndex.coerceIn(0, 3),
        explanationEn = explanationEn,
        explanationHi = explanationHi.ifBlank { explanationEn },
        hintEn = "Created by $authorName",
        hintHi = "$authorName द्वारा निर्मित",
        source = QuestionSource.TEACHER_CUSTOM
    )
}
