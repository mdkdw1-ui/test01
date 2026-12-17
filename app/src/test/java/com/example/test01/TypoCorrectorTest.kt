package com.example.test01

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TypoCorrectorTest {

    @Test
    fun normalizeJamoRecombinesObservedSplitInput() {
        assertEquals("정리", TypoCorrector.normalizeJamo("ㅈㅓㅇ리"))
        assertEquals("할까", TypoCorrector.normalizeJamo("ㅎㅏㄹ까"))
        assertEquals("내려", TypoCorrector.normalizeJamo("ㄴㅐ려"))
        assertEquals("정리했어", TypoCorrector.normalizeJamo("ㅈㅓㅇ리해ㅆ어"))
        assertEquals("있나", TypoCorrector.normalizeJamo("ㅇㅣㅆ나"))
    }

    @Test
    fun autoOnlyFixesSplitJamoButKeepsCorrectWords() {
        assertEquals(
            "정리",
            TypoCorrector.correctWithPresses(
                "ㅈㅓㅇ리", listOf("ㅈ", "ㅓ", "ㅇ", "ㄹ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "정리",
            TypoCorrector.correctWithPresses(
                "정리", listOf("ㅈ", "ㅓ", "ㅇ", "ㄹ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
    }

    @Test
    fun trailingJamoTrimmedOnlyOnFinalCommit() {
        val presses = listOf("ㅇ", "ㅕ", "ㄴ", "ㄱ", "ㅕ", "ㄹ", "ㅇ")
        assertEquals(
            "연결ㅇ",
            TypoCorrector.correctWithPresses("연결ㅇ", presses, autoOnly = true, final = false)
        )
        assertEquals(
            "연결",
            TypoCorrector.correctWithPresses("연결ㅇ", presses, autoOnly = true, final = true)
        )
        // ㅋㅋ 같은 낱자만 있는 입력은 그대로 둡니다.
        assertEquals(
            "ㅋㅋ",
            TypoCorrector.correctWithPresses(
                "ㅋㅋ", listOf("ㅋ", "ㅋ"), autoOnly = true, final = true
            )
        )
    }

    @Test
    fun doubleConsonantReinterpretedOnlyWhenDictWord() {
        // 같은 자음 두 번은 받침+초성으로도 읽힙니다. 하꾜 -> 학교
        assertEquals(
            "학교",
            TypoCorrector.correctWithPresses(
                "하꾜", listOf("ㅎ", "ㅏ", "ㄱ", "ㄱ", "ㅛ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "닫다",
            TypoCorrector.correctWithPresses(
                "다따", listOf("ㄷ", "ㅏ", "ㄷ", "ㄷ", "ㅏ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "밖에",
            TypoCorrector.correctWithPresses(
                "바께", listOf("ㅂ", "ㅏ", "ㄱ", "ㄱ", "ㅔ"),
                autoOnly = true, final = true
            )
        )
        // 다른 해석이 사전에 없으면 쌍자음 그대로 둡니다.
        assertEquals(
            "오타때",
            TypoCorrector.correctWithPresses(
                "오타때", listOf("ㅇ", "ㅗ", "ㅌ", "ㅏ", "ㄷ", "ㄷ", "ㅐ"),
                autoOnly = true, final = true
            )
        )
        // 시프트로 친 쌍자음은 의도한 입력이라 건드리지 않습니다.
        assertEquals(
            "하꾜",
            TypoCorrector.correctWithPresses(
                "하꾜", listOf("ㅎ", "ㅏ", "ㄲ", "ㅛ"),
                autoOnly = true, final = true
            )
        )
    }

    @Test
    fun accidentalPunctContext() {
        assertTrue(TypoCorrector.isAccidentalPunctContext("에?"))
        assertTrue(TypoCorrector.isAccidentalPunctContext("다."))
        assertTrue(TypoCorrector.isAccidentalPunctContext("요!"))
        assertFalse(TypoCorrector.isAccidentalPunctContext("a?"))
        assertFalse(TypoCorrector.isAccidentalPunctContext("에 "))
        assertFalse(TypoCorrector.isAccidentalPunctContext("."))
        assertFalse(TypoCorrector.isAccidentalPunctContext(null))
    }

    @Test
    fun fuzzyEnglishOnlyWhenAllowed() {
        // 작은 영어 사전에서 거리 1인 단어로 바꾸는 것은 추천용으로만 쓰고,
        // 전체 교정에서는 하지 않습니다.
        assertEquals("work", TypoCorrector.correct("word"))
        assertEquals("word", TypoCorrector.correct("word", fuzzyEnglish = false))
        assertEquals("때문에", TypoCorrector.correct("때무네", fuzzyEnglish = false))
    }

    @Test
    fun aiCorrectionIsRejectedWhenItRewritesWords() {
        // 모델이 문장을 다듬어 다른 낱말로 바꾼 경우
        assertFalse(TypoCorrector.isSafeAiCorrection("개발중인데", "개발자인데"))
        assertFalse(TypoCorrector.isSafeAiCorrection("안녕", "안녕하세요"))
        assertFalse(TypoCorrector.isSafeAiCorrection("나", "자"))
        assertFalse(TypoCorrector.isSafeAiCorrection("text", "text."))
        assertFalse(TypoCorrector.isSafeAiCorrection("text", "text\n"))
        // 자모 한 글자 수준의 실제 오타 교정은 받아들입니다.
        assertTrue(TypoCorrector.isSafeAiCorrection("때무네", "때문에"))
        assertTrue(TypoCorrector.isSafeAiCorrection("할께", "할게"))
        assertTrue(TypoCorrector.isSafeAiCorrection("역활", "역할"))
        assertTrue(TypoCorrector.isSafeAiCorrection("됬다", "됐다"))
        assertTrue(TypoCorrector.isSafeAiCorrection("그대로", "그대로"))
    }

    @Test
    fun wholeTextCorrectionRejectsRewrite() {
        val original = "오늘 일정 정리할까"
        assertTrue(TypoCorrector.isSafeWholeTextCorrection(original, "오늘 일정 정리 할까"))
        assertFalse(
            TypoCorrector.isSafeWholeTextCorrection(
                original,
                "오늘의 모든 일정을 깔끔하게 정리해 보겠습니다. 추가로 말씀드릴 내용이 많습니다."
            )
        )
        assertFalse(TypoCorrector.isSafeWholeTextCorrection(original, "오늘\n일정"))
    }
}
