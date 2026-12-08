package com.example.domain

/**
 * Curated, 100% mathematically verified 100-question Fundamental Arithmetic practice bank
 * (20 questions each across Addition, Subtraction, Multiplication, Division, and Tables/Mixed).
 * Answers are computed directly from exact integer/BODMAS expressions so zero typos are possible.
 */
object VerifiedArithmeticBank {

    val questions: List<MathQuestion> by lazy {
        buildAddition20() +
            buildSubtraction20() +
            buildMultiplication20() +
            buildDivision20() +
            buildTablesMixed20()
    }

    private fun makeIntQuestion(
        id: String,
        topic: MathTopic,
        classLevel: Int,
        difficulty: Difficulty,
        qEn: String,
        qHi: String,
        answer: Int,
        distractors: List<Int>,
        expEn: String,
        expHi: String,
        hintEn: String,
        hintHi: String,
        slotShift: Int
    ): MathQuestion {
        val uniqueWrong = distractors.filter { it != answer && it >= 0 }.distinct().toMutableList()
        var step = 1
        while (uniqueWrong.size < 3) {
            val cand = answer + step * (if (step % 2 == 0) 2 else 1)
            if (cand != answer && cand !in uniqueWrong) uniqueWrong.add(cand)
            step++
        }
        val wrong3 = uniqueWrong.take(3)
        val correctIdx = ((slotShift % 4) + 4) % 4
        val options = MutableList(4) { "" }
        var w = 0
        for (i in 0..3) {
            options[i] = if (i == correctIdx) answer.toString() else wrong3[w++].toString()
        }
        return MathQuestion(
            id = id,
            topic = topic,
            classLevel = classLevel,
            difficulty = difficulty,
            questionEn = qEn,
            questionHi = qHi,
            options = options,
            correctIndex = correctIdx,
            explanationEn = expEn,
            explanationHi = expHi,
            hintEn = hintEn,
            hintHi = hintHi,
            source = QuestionSource.VERIFIED_BANK
        )
    }

    private fun buildAddition20(): List<MathQuestion> {
        val pairs = listOf(
            7 to 5, 9 to 8, 14 to 9, 18 to 7, 25 to 14,
            36 to 23, 47 to 36, 58 to 29, 64 to 38, 75 to 47,
            89 to 54, 125 to 64, 148 to 135, 236 to 179, 345 to 268,
            412 to 389, 567 to 248, 694 to 318, 785 to 456, 999 to 247
        )
        return pairs.mapIndexed { idx, (a, b) ->
            val sum = a + b
            val diff = when {
                idx < 7 -> Difficulty.EASY
                idx < 14 -> Difficulty.MEDIUM
                else -> Difficulty.HARD
            }
            val cls = (idx / 4) + 1
            makeIntQuestion(
                id = "vb_add_${idx + 1}",
                topic = MathTopic.ADDITION,
                classLevel = cls,
                difficulty = diff,
                qEn = "What is $a + $b?",
                qHi = "$a + $b कितना होगा?",
                answer = sum,
                distractors = listOf(sum + 10, sum - 1, sum + 2, sum - 10, sum + 1),
                expEn = "Add place by place: $a + $b = $sum. Check: $sum − $b = $a.",
                expHi = "स्थानीय मान के अनुसार जोड़ें: $a + $b = $sum। जांच: $sum − $b = $a।",
                hintEn = "Try adding the ones first: ${a % 10} + ${b % 10} = ${(a % 10) + (b % 10)}.",
                hintHi = "पहले इकाई जोड़ें: ${a % 10} + ${b % 10} = ${(a % 10) + (b % 10)}।",
                slotShift = idx * 3 + 1
            )
        }
    }

    private fun buildSubtraction20(): List<MathQuestion> {
        val pairs = listOf(
            15 to 6, 19 to 8, 28 to 13, 34 to 17, 45 to 19,
            52 to 27, 63 to 28, 74 to 39, 82 to 37, 95 to 48,
            100 to 37, 134 to 58, 180 to 94, 245 to 128, 312 to 147,
            405 to 168, 520 to 275, 643 to 389, 800 to 463, 954 to 578
        )
        return pairs.mapIndexed { idx, (a, b) ->
            val ans = a - b
            val diff = when {
                idx < 7 -> Difficulty.EASY
                idx < 14 -> Difficulty.MEDIUM
                else -> Difficulty.HARD
            }
            val cls = (idx / 4) + 1
            makeIntQuestion(
                id = "vb_sub_${idx + 1}",
                topic = MathTopic.SUBTRACTION,
                classLevel = cls,
                difficulty = diff,
                qEn = "Calculate: $a − $b",
                qHi = "हल करें: $a − $b",
                answer = ans,
                distractors = listOf(ans + 10, ans - 2, ans + 1, ans - 10, ans + 9),
                expEn = "Subtract $b from $a to get $ans. Check: $ans + $b = $a.",
                expHi = "$a में से $b घटाने पर $ans मिलता है। जांच: $ans + $b = $a।",
                hintEn = "Think: what number added to $b makes $a?",
                hintHi = "सोचें: $b में क्या जोड़ें कि $a बन जाए?",
                slotShift = idx * 2 + 3
            )
        }
    }

    private fun buildMultiplication20(): List<MathQuestion> {
        val pairs = listOf(
            4 to 3, 6 to 5, 7 to 4, 8 to 6, 9 to 5,
            7 to 8, 9 to 7, 12 to 4, 11 to 8, 13 to 5,
            14 to 6, 15 to 7, 16 to 8, 18 to 6, 19 to 7,
            24 to 6, 25 to 8, 32 to 7, 45 to 6, 36 to 12
        )
        return pairs.mapIndexed { idx, (a, b) ->
            val prod = a * b
            val diff = when {
                idx < 7 -> Difficulty.EASY
                idx < 14 -> Difficulty.MEDIUM
                else -> Difficulty.HARD
            }
            val cls = (idx / 4) + 1
            val tens = (a / 10) * 10
            val ones = a % 10
            val splitExpEn = if (tens > 0 && ones > 0) {
                "Split $a = $tens + $ones: ($tens × $b) + ($ones × $b) = ${tens * b} + ${ones * b} = $prod."
            } else {
                "$a repeated $b times equals $prod."
            }
            val splitExpHi = if (tens > 0 && ones > 0) {
                "$a = $tens + $ones में तोड़ें: ($tens × $b) + ($ones × $b) = ${tens * b} + ${ones * b} = $prod।"
            } else {
                "$a को $b बार जोड़ने पर $prod प्राप्त होता है।"
            }
            makeIntQuestion(
                id = "vb_mul_${idx + 1}",
                topic = MathTopic.MULTIPLICATION,
                classLevel = cls,
                difficulty = diff,
                qEn = "Find the product: $a × $b",
                qHi = "गुणनफल ज्ञात करें: $a × $b",
                answer = prod,
                distractors = listOf(prod + b, prod - b, prod + a, prod + 2),
                expEn = splitExpEn,
                expHi = splitExpHi,
                hintEn = "Remember $a × ${b - 1} = ${a * (b - 1)}, then add $a.",
                hintHi = "याद रखें $a × ${b - 1} = ${a * (b - 1)}, फिर $a जोड़ें।",
                slotShift = idx + 2
            )
        }
    }

    private fun buildDivision20(): List<MathQuestion> {
        // (quotient, divisor) -> dividend = quotient * divisor (always exact!)
        val pairs = listOf(
            4 to 2, 5 to 3, 6 to 4, 7 to 3, 8 to 4,
            9 to 5, 7 to 6, 8 to 7, 9 to 6, 11 to 5,
            12 to 6, 12 to 8, 13 to 7, 14 to 6, 15 to 8,
            16 to 9, 18 to 7, 21 to 6, 24 to 8, 25 to 9
        )
        return pairs.mapIndexed { idx, (q, d) ->
            val dividend = q * d
            val diff = when {
                idx < 7 -> Difficulty.EASY
                idx < 14 -> Difficulty.MEDIUM
                else -> Difficulty.HARD
            }
            val cls = (idx / 4) + 2
            makeIntQuestion(
                id = "vb_div_${idx + 1}",
                topic = MathTopic.DIVISION,
                classLevel = cls,
                difficulty = diff,
                qEn = "What is $dividend ÷ $d?",
                qHi = "$dividend ÷ $d कितना होगा?",
                answer = q,
                distractors = listOf(q + 1, q - 1, q + 2, q + 3),
                expEn = "$dividend ÷ $d = $q because $q × $d = $dividend.",
                expHi = "$dividend ÷ $d = $q क्योंकि $q × $d = $dividend।",
                hintEn = "Use the $d times table to reach $dividend.",
                hintHi = "$dividend तक पहुँचने के लिए $d का पहाड़ा पढ़ें।",
                slotShift = idx * 3
            )
        }
    }

    private fun buildTablesMixed20(): List<MathQuestion> {
        data class MixSpec(val a: Int, val b: Int, val c: Int, val isSub: Boolean)
        val tableItems = listOf(
            7 to 9, 8 to 8, 9 to 9, 12 to 7, 12 to 9,
            13 to 6, 14 to 7, 15 to 6, 16 to 7, 17 to 5
        ).mapIndexed { idx, (a, b) ->
            val ans = a * b
            makeIntQuestion(
                id = "vb_tab_${idx + 1}",
                topic = MathTopic.TABLES_MIX,
                classLevel = (idx / 3) + 2,
                difficulty = if (idx < 4) Difficulty.EASY else Difficulty.MEDIUM,
                qEn = "Times Table: $a × $b = ?",
                qHi = "पहाड़ा: $a × $b = ?",
                answer = ans,
                distractors = listOf(ans + a, ans - a, ans + b, ans + 4),
                expEn = "From the $a times table: $a × $b = $ans.",
                expHi = "$a के पहाड़े से: $a × $b = $ans।",
                hintEn = "Count up by $a from $a × ${b - 1} = ${a * (b - 1)}.",
                hintHi = "$a × ${b - 1} = ${a * (b - 1)} में $a जोड़ें।",
                slotShift = idx
            )
        }

        val bodmasSpecs = listOf(
            MixSpec(6, 3, 4, false),
            MixSpec(10, 2, 5, false),
            MixSpec(8, 4, 3, false),
            MixSpec(25, 3, 6, true),
            MixSpec(40, 4, 7, true),
            MixSpec(15, 6, 4, false),
            MixSpec(50, 5, 8, true),
            MixSpec(18, 7, 3, false),
            MixSpec(72, 6, 9, true),
            MixSpec(24, 8, 5, false)
        ).mapIndexed { idx, s ->
            val prod = s.b * s.c
            val ans = if (s.isSub) s.a - prod else s.a + prod
            val sign = if (s.isSub) "−" else "+"
            val wrongOrder = if (s.isSub) (s.a - s.b) * s.c else (s.a + s.b) * s.c
            makeIntQuestion(
                id = "vb_mix_${idx + 11}",
                topic = MathTopic.TABLES_MIX,
                classLevel = (idx / 2) + 4,
                difficulty = if (idx < 4) Difficulty.MEDIUM else Difficulty.HARD,
                qEn = "Using BODMAS, solve: ${s.a} $sign ${s.b} × ${s.c}",
                qHi = "BODMAS से हल करें: ${s.a} $sign ${s.b} × ${s.c}",
                answer = ans,
                distractors = listOf(wrongOrder, ans + 3, ans - 2, ans + s.c),
                expEn = "Multiply first (BODMAS): ${s.b} × ${s.c} = $prod. Then ${s.a} $sign $prod = $ans.",
                expHi = "BODMAS से पहले गुणा करें: ${s.b} × ${s.c} = $prod। फिर ${s.a} $sign $prod = $ans।",
                hintEn = "Do ${s.b} × ${s.c} before $sign.",
                hintHi = "$sign से पहले ${s.b} × ${s.c} करें।",
                slotShift = idx + 1
            )
        }
        return tableItems + bodmasSpecs
    }
}
