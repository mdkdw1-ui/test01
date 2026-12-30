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
    fun trailingJamoDoesNotBlockGeneralCorrection() {
        // 끝 낱자를 먼저 떼어 내면 슺·숮으로 잘려 수정 후보에
        // 도달하지 못합니다. 일반 교정을 먼저 봐야 합니다.
        assertEquals(
            "수정",
            TypoCorrector.correctWithPresses(
                "슺ㅇ", listOf("ㅅ", "ㅡ", "ㅈ", "ㅇ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "수정",
            TypoCorrector.correctWithPresses(
                "숮ㅇ", listOf("ㅅ", "ㅜ", "ㅈ", "ㅇ"),
                autoOnly = true, final = true
            )
        )
        // 떼어 낸 말이 사전에 있으면 그대로 자릅니다.
        assertEquals(
            "연결",
            TypoCorrector.correctWithPresses(
                "연결ㅇ",
                listOf("ㅇ", "ㅓ", "ㅓ", "ㄴ", "ㄱ", "ㅓ", "ㅓ", "ㄹ", "ㅇ"),
                autoOnly = true, final = true
            )
        )
        // ㅓ를 한 번만 눌러 ㅕ가 빠진 경우도 끼워 넣어 고칩니다.
        assertEquals(
            "명령",
            TypoCorrector.correctWithPresses(
                "명렁",
                listOf("ㅁ", "ㅓ", "ㅓ", "ㅇ", "ㄹ", "ㅓ", "ㅇ"),
                autoOnly = true, final = true
            )
        )
    }

    @Test
    fun adjacentVowelSwapFixesObservedTyposOnly() {
        // ㅡ와 ㅜ는 좌우로 붙어 있어 헷갈립니다. 스정 -> 수정
        assertEquals(
            "수정",
            TypoCorrector.correctWithPresses(
                "스정", listOf("ㅅ", "ㅡ", "ㅈ", "ㅓ", "ㅇ"),
                autoOnly = true, final = true
            )
        )
        // 빠진 ㅗ를 끼워 넣어 학인 -> 확인
        assertEquals(
            "확인",
            TypoCorrector.correctWithPresses(
                "학인", listOf("ㅎ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
        // 붙여 친 두 단어에 오타가 하나씩 있어도 고칩니다.
        assertEquals(
            "수정확인",
            TypoCorrector.correctWithPresses(
                "스정학인",
                listOf("ㅅ", "ㅡ", "ㅈ", "ㅓ", "ㅇ", "ㅎ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
        // 제대로 친 짧은 단어는 바뀌지 않습니다.
        // 전화 -> 전혀, 수장 -> 수정 같은 오교정 방지.
        assertEquals(
            "전화",
            TypoCorrector.correctWithPresses(
                "전화", listOf("ㅈ", "ㅓ", "ㄴ", "ㅎ", "ㅗ", "ㅏ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "수장",
            TypoCorrector.correctWithPresses(
                "수장", listOf("ㅅ", "ㅜ", "ㅈ", "ㅏ", "ㅇ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "수정",
            TypoCorrector.correctWithPresses(
                "수정", listOf("ㅅ", "ㅜ", "ㅈ", "ㅓ", "ㅇ"),
                autoOnly = true, final = true
            )
        )
        // 기존 일반 교정도 그대로 됩니다.
        assertEquals(
            "관련",
            TypoCorrector.correctWithPresses(
                "건련", listOf("ㄱ", "ㅓ", "ㄴ", "ㄹ", "ㅓ", "ㅓ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "자동으로",
            TypoCorrector.correctWithPresses(
                "자도으로",
                listOf("ㅈ", "ㅏ", "ㄷ", "ㅗ", "ㅇ", "ㅡ", "ㄹ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
    }

    @Test
    fun adjacentVowelStrayFixesServerCheckTypo() {
        // ㅏ/ㅓ를 두 번 헷갈리고 낱자가 섞인 경우입니다.
        assertEquals(
            "서버확인에서",
            TypoCorrector.correctWithPresses(
                "사바허ㅏㄱ인에서",
                listOf(
                    "ㅅ", "ㅏ", "ㅂ", "ㅏ", "ㅎ", "ㅓ", "ㅏ", "ㄱ",
                    "ㅇ", "ㅣ", "ㄴ", "ㅇ", "ㅔ", "ㅅ", "ㅓ"
                ),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "서버확인",
            TypoCorrector.correctWithPresses(
                "사바허ㅏㄱ인",
                listOf(
                    "ㅅ", "ㅏ", "ㅂ", "ㅏ", "ㅎ", "ㅓ", "ㅏ", "ㄱ",
                    "ㅇ", "ㅣ", "ㄴ"
                ),
                autoOnly = true, final = true
            )
        )
        // 제대로 친 말은 바뀌지 않습니다.
        assertEquals(
            "서버확인에서",
            TypoCorrector.correctWithPresses(
                "서버확인에서",
                listOf(
                    "ㅅ", "ㅓ", "ㅂ", "ㅓ", "ㅎ", "ㅏ", "ㄱ",
                    "ㅇ", "ㅣ", "ㄴ", "ㅇ", "ㅔ", "ㅅ", "ㅓ"
                ),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "오라클",
            TypoCorrector.correctWithPresses(
                "오라클", listOf("ㅇ", "ㅗ", "ㄹ", "ㅏ", "ㅋ", "ㅡ", "ㄹ"),
                autoOnly = true, final = true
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

    @Test
    fun wholeTextLocalKeepsPunctuationAndLineBreaks() {
        // 붙은 구두점과 줄바꿈 뒤 단어도 교정하고, 가구·네일처럼
        // 제대로 된 말은 바꾸지 않습니다.
        assertEquals(
            "때문에. 가구\n안 돼!",
            TypoCorrector.correctWholeTextLocal("때무네. 가구\n안되!")
        )
        assertEquals(
            "네일 아트",
            TypoCorrector.correctWholeTextLocal("네일 아트")
        )
        // 구두점 앞 빈칸만 지우고 마침표는 남깁니다.
        assertEquals("안녕.", TypoCorrector.fixAccidentalPunct("안녕 ."))
        assertEquals(
            "에 다음",
            TypoCorrector.fixAccidentalPunct("에?다음")
        )
    }

    @Test
    fun conversationTypos199() {
        // 2026-12-19 대화 오타입니다. ㅐ와 ㅔ는 붙은 키입니다.
        assertEquals(
            "노래",
            TypoCorrector.correctWithPresses(
                "노레", listOf("ㄴ", "ㅗ", "ㄹ", "ㅔ"),
                autoOnly = true, final = true
            )
        )
        // 앞뒤 낱자를 떼면 사전 단어가 됩니다.
        assertEquals(
            "아니",
            TypoCorrector.correctWithPresses(
                "ㅇ아니ㅇㄴ",
                listOf("ㅇ", "ㅇ", "ㅏ", "ㄴ", "ㅣ", "ㅇ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
        // 빠진 모음을 끼워 넣으면 사전 단어가 됩니다.
        assertEquals(
            "플레이",
            TypoCorrector.correctWithPresses(
                "ㅍㄹ레이", listOf("ㅍ", "ㄹ", "ㄹ", "ㅔ", "ㅇ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "재생하고",
            TypoCorrector.correctWithPresses(
                "재생ㅎ고",
                listOf("ㅈ", "ㅐ", "ㅅ", "ㅐ", "ㅇ", "ㅎ", "ㄱ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        // 같은 자음 두 번의 다른 해석이 사전 단어입니다.
        assertEquals(
            "액기스",
            TypoCorrector.correctWithPresses(
                "애끼스",
                listOf("ㅇ", "ㅐ", "ㄱ", "ㄱ", "ㅣ", "ㅅ", "ㅡ"),
                autoOnly = true, final = true
            )
        )
        // 제대로 친 말은 ㅐ/ㅔ 교환에 걸리지 않습니다.
        assertEquals(
            "근대",
            TypoCorrector.correctWithPresses(
                "근대", listOf("ㄱ", "ㅡ", "ㄴ", "ㄷ", "ㅐ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "네일",
            TypoCorrector.correctWithPresses(
                "네일", listOf("ㄴ", "ㅔ", "ㅇ", "ㅣ", "ㄹ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "노래",
            TypoCorrector.correctWithPresses(
                "노래", listOf("ㄴ", "ㅗ", "ㄹ", "ㅐ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "근데",
            TypoCorrector.correctWithPresses(
                "근데", listOf("ㄱ", "ㅡ", "ㄴ", "ㄷ", "ㅔ"),
                autoOnly = true, final = true
            )
        )
    }

    @Test
    fun conversationTypos200() {
        // 2026-12-19~20 대화 오타입니다.
        // ㅏ와 ㅣ는 붙은 키입니다.
        assertEquals(
            "시인성",
            TypoCorrector.correctWithPresses(
                "시안성", listOf("ㅅ", "ㅣ", "ㅇ", "ㅏ", "ㄴ", "ㅅ", "ㅓ", "ㅇ"),
                autoOnly = true, final = true
            )
        )
        // 빠진 ㅣ를 끼워 넣으면 사전 단어가 됩니다.
        assertEquals(
            "업그레이드",
            TypoCorrector.correctWithPresses(
                "업그렝드",
                listOf("ㅇ", "ㅓ", "ㅂ", "ㄱ", "ㅡ", "ㄹ", "ㅔ", "ㅇ", "ㄷ", "ㅡ"),
                autoOnly = true, final = true
            )
        )
        // 세 글자 말에서 받침 한 키만 옆 키를 눌렀습니다.
        assertEquals(
            "통합앱",
            TypoCorrector.correctWithPresses(
                "통핮앱",
                listOf("ㅌ", "ㅗ", "ㅇ", "ㅎ", "ㅏ", "ㅈ", "ㅇ", "ㅐ", "ㅂ"),
                autoOnly = true, final = true
            )
        )
        // 의존명사 수 띄어쓰기는 확정 순간에 고칩니다.
        assertEquals(
            "있을 수",
            TypoCorrector.correctWithPresses(
                "있을수",
                listOf("ㅇ", "ㅣ", "ㅅ", "ㅅ", "ㅇ", "ㅡ", "ㄹ", "ㅅ", "ㅜ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "할 수",
            TypoCorrector.correctWithPresses(
                "할수", listOf("ㅎ", "ㅏ", "ㄹ", "ㅅ", "ㅜ"),
                autoOnly = true, final = true
            )
        )
        // 빠진 ㅜ를 끼워 넣으면 사전 단어가 됩니다.
        assertEquals(
            "수정",
            TypoCorrector.correctWithPresses(
                "ㅅ정", listOf("ㅅ", "ㅈ", "ㅓ", "ㅇ"),
                autoOnly = true, final = true
            )
        )
        // 같은 자음 두 번의 다른 해석 + 한 글자 부사 띄어쓰기.
        assertEquals(
            "작게",
            TypoCorrector.correctWithPresses(
                "자께", listOf("ㅈ", "ㅏ", "ㄱ", "ㄱ", "ㅔ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "더 작게",
            TypoCorrector.correctWithPresses(
                "더자께", listOf("ㄷ", "ㅓ", "ㅈ", "ㅏ", "ㄱ", "ㄱ", "ㅔ"),
                autoOnly = true, final = true
            )
        )
        // 며누는 정상 어미가 아니라 면 조건형으로 확정합니다.
        assertEquals(
            "빨랐으면",
            TypoCorrector.correctWithPresses(
                "빨랐으며누",
                listOf(
                    "ㅂ", "ㅂ", "ㅏ", "ㄹ", "ㄹ", "ㅏ", "ㅅ", "ㅅ",
                    "ㅇ", "ㅡ", "ㅁ", "ㅓ", "ㅓ", "ㄴ", "ㅜ"
                ),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "하면",
            TypoCorrector.correctWithPresses(
                "하며누", listOf("ㅎ", "ㅏ", "ㅁ", "ㅓ", "ㅓ", "ㄴ", "ㅜ"),
                autoOnly = true, final = true
            )
        )
        // 며누를 고친 뒤에도 일반 교정이 이어집니다.
        assertEquals(
            "수정되면",
            TypoCorrector.correctWithPresses(
                "수장되며누",
                listOf(
                    "ㅅ", "ㅜ", "ㅈ", "ㅏ", "ㅇ", "ㄷ", "ㅗ", "ㅣ",
                    "ㅁ", "ㅓ", "ㅓ", "ㄴ", "ㅜ"
                ),
                autoOnly = true, final = true
            )
        )
        // 제대로 친 말은 바뀌지 않습니다. 차이는·속도가·
        // 재미만·거기로는 그 자체로 맞는 말이라 맥락 없이
        // 찾으면·속도만·소리로로 바꿀 수 없습니다.
        // 낭도 난·낮·밤 중 어느 쪽인지 맥락이 필요합니다.
        assertEquals(
            "차이는",
            TypoCorrector.correctWithPresses(
                "차이는", listOf("ㅊ", "ㅏ", "ㅇ", "ㅣ", "ㄴ", "ㅡ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "속도가",
            TypoCorrector.correctWithPresses(
                "속도가", listOf("ㅅ", "ㅗ", "ㄱ", "ㄷ", "ㅗ", "ㄱ", "ㅏ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "재미만",
            TypoCorrector.correctWithPresses(
                "재미만", listOf("ㅈ", "ㅐ", "ㅁ", "ㅣ", "ㅁ", "ㅏ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "거기로",
            TypoCorrector.correctWithPresses(
                "거기로", listOf("ㄱ", "ㅓ", "ㄱ", "ㅣ", "ㄹ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "낭",
            TypoCorrector.correctWithPresses(
                "낭", listOf("ㄴ", "ㅏ", "ㅇ"),
                autoOnly = true, final = true
            )
        )
        // 수가 명사의 일부인 말과 제대로 친 합성어는 그대로 둡니다.
        assertEquals(
            "실수",
            TypoCorrector.correctWithPresses(
                "실수", listOf("ㅅ", "ㅣ", "ㄹ", "ㅅ", "ㅜ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "필수",
            TypoCorrector.correctWithPresses(
                "필수", listOf("ㅍ", "ㅣ", "ㄹ", "ㅅ", "ㅜ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "더하기",
            TypoCorrector.correctWithPresses(
                "더하기", listOf("ㄷ", "ㅓ", "ㅎ", "ㅏ", "ㄱ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "시인성",
            TypoCorrector.correctWithPresses(
                "시인성", listOf("ㅅ", "ㅣ", "ㅇ", "ㅣ", "ㄴ", "ㅅ", "ㅓ", "ㅇ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "통합앱",
            TypoCorrector.correctWithPresses(
                "통합앱",
                listOf("ㅌ", "ㅗ", "ㅇ", "ㅎ", "ㅏ", "ㅂ", "ㅇ", "ㅐ", "ㅂ"),
                autoOnly = true, final = true
            )
        )
    }

    @Test
    fun aiSpacingOnlyCorrectionIsSafe() {
        // 띄어쓰기만 고친 결과는 자모 거리 0이라 예전 검사에서
        // 버려졌습니다.
        assertTrue(TypoCorrector.isSafeAiCorrection("할수", "할 수"))
        assertTrue(TypoCorrector.isSafeAiCorrection("것같아", "것 같아"))
        // 다른 낱말로 바꾸는 것은 여전히 거부합니다.
        assertFalse(TypoCorrector.isSafeAiCorrection("개발중인데", "개발자인데"))
    }

    @Test
    fun conversationTypos201() {
        // 2026-12-20 대화 오타입니다. 빠진 ㅔ를 끼워 넣으면
        // 사전 단어가 됩니다.
        assertEquals(
            "업그레이드",
            TypoCorrector.correctWithPresses(
                "업글이드",
                listOf("ㅇ", "ㅓ", "ㅂ", "ㄱ", "ㅡ", "ㄹ", "ㅇ", "ㅣ", "ㄷ", "ㅡ"),
                autoOnly = true, final = true
            )
        )
        // 제대로 친 말은 그대로 둡니다.
        assertEquals(
            "가능한가",
            TypoCorrector.correctWithPresses(
                "가능한가",
                listOf("ㄱ", "ㅏ", "ㄴ", "ㅡ", "ㅇ", "ㅎ", "ㅏ", "ㄴ", "ㄱ", "ㅏ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "있는",
            TypoCorrector.correctWithPresses(
                "있는", listOf("ㅇ", "ㅣ", "ㅆ", "ㄴ", "ㅡ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "전화",
            TypoCorrector.correctWithPresses(
                "전화", listOf("ㅈ", "ㅓ", "ㄴ", "ㅎ", "ㅗ", "ㅏ"),
                autoOnly = true, final = true
            )
        )
    }

    @Test
    fun conversationTypos202() {
        // 2026-12-20 대화 오타입니다.
        // 같은 자음 두 번의 다른 해석입니다. 야깐 -> 약간
        assertEquals(
            "약간",
            TypoCorrector.correctWithPresses(
                "야깐", listOf("ㅇ", "ㅏ", "ㅏ", "ㄱ", "ㄱ", "ㅏ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
        // 받침 한 키만 옆 키를 눌렀습니다. 가끈 -> 가끔
        assertEquals(
            "가끔",
            TypoCorrector.correctWithPresses(
                "가끈", listOf("ㄱ", "ㅏ", "ㄱ", "ㄱ", "ㅡ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
        // 쌍자음 첫 키가 빠졌습니다. 십힘 -> 씹힘
        assertEquals(
            "씹힘",
            TypoCorrector.correctWithPresses(
                "십힘", listOf("ㅅ", "ㅣ", "ㅂ", "ㅎ", "ㅣ", "ㅁ"),
                autoOnly = true, final = true
            )
        )
        // 제대로 친 말은 그대로 둡니다.
        assertEquals(
            "약간",
            TypoCorrector.correctWithPresses(
                "약간", listOf("ㅇ", "ㅏ", "ㄱ", "ㄱ", "ㅏ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "가끔",
            TypoCorrector.correctWithPresses(
                "가끔", listOf("ㄱ", "ㅏ", "ㄱ", "ㄱ", "ㅡ", "ㅁ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "씹힘",
            TypoCorrector.correctWithPresses(
                "씹힘", listOf("ㅅ", "ㅅ", "ㅣ", "ㅂ", "ㅎ", "ㅣ", "ㅁ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "전화",
            TypoCorrector.correctWithPresses(
                "전화", listOf("ㅈ", "ㅓ", "ㄴ", "ㅎ", "ㅗ", "ㅏ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "수장",
            TypoCorrector.correctWithPresses(
                "수장", listOf("ㅅ", "ㅜ", "ㅈ", "ㅏ", "ㅇ"),
                autoOnly = true, final = true
            )
        )
    }

    @Test
    fun conversationTypos203() {
        // 2026-12-20 대화 오타입니다.
        // 같은 자음 두 번의 다른 해석입니다. 부끅성 -> 북극성
        // (받침 ㄱ + 초성 ㄱ으로 다시 읽으면 사전 단어가 됩니다)
        assertEquals(
            "북극성",
            TypoCorrector.correctWithPresses(
                "부끅성",
                listOf("ㅂ", "ㅜ", "ㄱ", "ㄱ", "ㅡ", "ㄱ", "ㅅ", "ㅓ", "ㅇ"),
                autoOnly = true, final = true
            )
        )
        // ㅇ으로 시작하는 음절이 통째로 빠졌습니다.
        // 업그레드 -> 업그레이드 (ㅇㅣ가 빠짐)
        assertEquals(
            "업그레이드",
            TypoCorrector.correctWithPresses(
                "업그레드",
                listOf("ㅇ", "ㅓ", "ㅂ", "ㄱ", "ㅡ", "ㄹ", "ㅔ", "ㄷ", "ㅡ"),
                autoOnly = true, final = true
            )
        )
        // 제대로 친 말은 그대로 둡니다.
        assertEquals(
            "북극성",
            TypoCorrector.correctWithPresses(
                "북극성",
                listOf("ㅂ", "ㅜ", "ㄱ", "ㄱ", "ㅡ", "ㄱ", "ㅅ", "ㅓ", "ㅇ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "업그레이드",
            TypoCorrector.correctWithPresses(
                "업그레이드",
                listOf(
                    "ㅇ", "ㅓ", "ㅂ", "ㄱ", "ㅡ", "ㄹ", "ㅔ",
                    "ㅇ", "ㅣ", "ㄷ", "ㅡ"
                ),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "별자리",
            TypoCorrector.correctWithPresses(
                "별자리",
                listOf("ㅂ", "ㅓ", "ㅓ", "ㄹ", "ㅈ", "ㅏ", "ㄹ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
        // 두 글자 말은 음절 끼워 넣기를 보지 않습니다.
        assertEquals(
            "레드",
            TypoCorrector.correctWithPresses(
                "레드", listOf("ㄹ", "ㅔ", "ㄷ", "ㅡ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "전화",
            TypoCorrector.correctWithPresses(
                "전화", listOf("ㅈ", "ㅓ", "ㄴ", "ㅎ", "ㅗ", "ㅏ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "수장",
            TypoCorrector.correctWithPresses(
                "수장", listOf("ㅅ", "ㅜ", "ㅈ", "ㅏ", "ㅇ"),
                autoOnly = true, final = true
            )
        )
    }

    @Test
    fun conversationTypos204() {
        // 2026-12-20 대화 오타입니다.
        // 빠진 ㅡ를 끼워 넣으면 사전 단어가 됩니다.
        // ㅋㄹ라 -> 클라 (ㅋ 뒤에 ㅡ가 빠짐)
        assertEquals(
            "클라",
            TypoCorrector.correctWithPresses(
                "ㅋㄹ라", listOf("ㅋ", "ㄹ", "ㄹ", "ㅏ"),
                autoOnly = true, final = true
            )
        )
        // 앞에 낱자가 붙어 남은 경우입니다. 가운데 말이
        // 사전에 있으면 떼어 냅니다. ㄴ안됨 -> 안됨
        // (ㅚ는 ㅗ와 ㅣ를 차례로 누른 기록입니다)
        assertEquals(
            "안됨",
            TypoCorrector.correctWithPresses(
                "ㄴ안됨",
                listOf("ㄴ", "ㅇ", "ㅏ", "ㄴ", "ㄷ", "ㅗ", "ㅣ", "ㅁ"),
                autoOnly = true, final = true
            )
        )
        // 비슷한 경우도 같은 로직으로 고칩니다.
        assertEquals(
            "클라",
            TypoCorrector.correctWithPresses(
                "ㄱ클라", listOf("ㄱ", "ㅋ", "ㅡ", "ㄹ", "ㄹ", "ㅏ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "안됨",
            TypoCorrector.correctWithPresses(
                "ㅇ안됨",
                listOf("ㅇ", "ㅇ", "ㅏ", "ㄴ", "ㄷ", "ㅗ", "ㅣ", "ㅁ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "클립보드",
            TypoCorrector.correctWithPresses(
                "ㅋㄹ리뽀드",
                listOf("ㅋ", "ㄹ", "ㄹ", "ㅣ", "ㅂ", "ㅂ", "ㅗ", "ㄷ", "ㅡ"),
                autoOnly = true, final = true
            )
        )
        // 제대로 친 말은 그대로 둡니다. 안됨은 사전에 없어
        // 아니됨(아니+됨)으로 바뀌던 것도 함께 막습니다.
        assertEquals(
            "클라",
            TypoCorrector.correctWithPresses(
                "클라", listOf("ㅋ", "ㅡ", "ㄹ", "ㄹ", "ㅏ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "안됨",
            TypoCorrector.correctWithPresses(
                "안됨", listOf("ㅇ", "ㅏ", "ㄴ", "ㄷ", "ㅗ", "ㅣ", "ㅁ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "칼라",
            TypoCorrector.correctWithPresses(
                "칼라", listOf("ㅋ", "ㅏ", "ㄹ", "ㄹ", "ㅏ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "콜라",
            TypoCorrector.correctWithPresses(
                "콜라", listOf("ㅋ", "ㅗ", "ㄹ", "ㄹ", "ㅏ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "안",
            TypoCorrector.correctWithPresses(
                "안", listOf("ㅇ", "ㅏ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "됨",
            TypoCorrector.correctWithPresses(
                "됨", listOf("ㄷ", "ㅗ", "ㅣ", "ㅁ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "클라는",
            TypoCorrector.correctWithPresses(
                "클라는",
                listOf("ㅋ", "ㅡ", "ㄹ", "ㄹ", "ㅏ", "ㄴ", "ㅡ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "안됨을",
            TypoCorrector.correctWithPresses(
                "안됨을",
                listOf("ㅇ", "ㅏ", "ㄴ", "ㄷ", "ㅗ", "ㅣ", "ㅁ", "ㅇ", "ㅡ", "ㄹ"),
                autoOnly = true, final = true
            )
        )
    }

    @Test
    fun conversationTypos205() {
        // 제대로 친 흔한 말이 사전에 없어 자동 교체되던 것을 막습니다.
        // 안돼 -> 아니돼, 로그인 -> 로그안, 이메일 -> 이미알,
        // 식당 -> 시기랑, 가스 -> 갔어, 되는 -> 다시는,
        // 동영상 -> 될영상, 클라우드 -> 클라은,
        // 빌드해요 -> 바다해요처럼 바뀌었습니다.
        assertEquals(
            "안돼",
            TypoCorrector.correctWithPresses(
                "안돼", listOf("ㅇ", "ㅏ", "ㄴ", "ㄷ", "ㅗ", "ㅐ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "되는",
            TypoCorrector.correctWithPresses(
                "되는", listOf("ㄷ", "ㅗ", "ㅣ", "ㄴ", "ㅡ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "로그인",
            TypoCorrector.correctWithPresses(
                "로그인", listOf("ㄹ", "ㅗ", "ㄱ", "ㅡ", "ㅇ", "ㅣ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "이메일",
            TypoCorrector.correctWithPresses(
                "이메일", listOf("ㅇ", "ㅣ", "ㅁ", "ㅔ", "ㅇ", "ㅣ", "ㄹ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "식당",
            TypoCorrector.correctWithPresses(
                "식당", listOf("ㅅ", "ㅣ", "ㄱ", "ㄷ", "ㅏ", "ㅇ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "가스",
            TypoCorrector.correctWithPresses(
                "가스", listOf("ㄱ", "ㅏ", "ㅅ", "ㅡ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "동영상",
            TypoCorrector.correctWithPresses(
                "동영상", listOf("ㄷ", "ㅗ", "ㅇ", "ㅇ", "ㅓ", "ㅓ", "ㅇ", "ㅅ", "ㅏ", "ㅇ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "클라우드",
            TypoCorrector.correctWithPresses(
                "클라우드", listOf("ㅋ", "ㅡ", "ㄹ", "ㄹ", "ㅏ", "ㅇ", "ㅜ", "ㄷ", "ㅡ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "빌드해요",
            TypoCorrector.correctWithPresses(
                "빌드해요", listOf("ㅂ", "ㅣ", "ㄹ", "ㄷ", "ㅡ", "ㅎ", "ㅐ", "ㅇ", "ㅗ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "실행해요",
            TypoCorrector.correctWithPresses(
                "실행해요", listOf("ㅅ", "ㅣ", "ㄹ", "ㅎ", "ㅐ", "ㅇ", "ㅎ", "ㅐ", "ㅇ", "ㅗ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "삭제해요",
            TypoCorrector.correctWithPresses(
                "삭제해요", listOf("ㅅ", "ㅏ", "ㄱ", "ㅈ", "ㅔ", "ㅎ", "ㅐ", "ㅇ", "ㅗ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "추가해요",
            TypoCorrector.correctWithPresses(
                "추가해요", listOf("ㅊ", "ㅜ", "ㄱ", "ㅏ", "ㅎ", "ㅐ", "ㅇ", "ㅗ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "선택해요",
            TypoCorrector.correctWithPresses(
                "선택해요", listOf("ㅅ", "ㅓ", "ㄴ", "ㅌ", "ㅐ", "ㄱ", "ㅎ", "ㅐ", "ㅇ", "ㅗ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "클릭해요",
            TypoCorrector.correctWithPresses(
                "클릭해요", listOf("ㅋ", "ㅡ", "ㄹ", "ㄹ", "ㅣ", "ㄱ", "ㅎ", "ㅐ", "ㅇ", "ㅗ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "로그인해",
            TypoCorrector.correctWithPresses(
                "로그인해", listOf("ㄹ", "ㅗ", "ㄱ", "ㅡ", "ㅇ", "ㅣ", "ㄴ", "ㅎ", "ㅐ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "안돼요",
            TypoCorrector.correctWithPresses(
                "안돼요", listOf("ㅇ", "ㅏ", "ㄴ", "ㄷ", "ㅗ", "ㅐ", "ㅇ", "ㅗ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "이메일을",
            TypoCorrector.correctWithPresses(
                "이메일을", listOf("ㅇ", "ㅣ", "ㅁ", "ㅔ", "ㅇ", "ㅣ", "ㄹ", "ㅇ", "ㅡ", "ㄹ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "로그인을",
            TypoCorrector.correctWithPresses(
                "로그인을", listOf("ㄹ", "ㅗ", "ㄱ", "ㅡ", "ㅇ", "ㅣ", "ㄴ", "ㅇ", "ㅡ", "ㄹ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "식당에서",
            TypoCorrector.correctWithPresses(
                "식당에서", listOf("ㅅ", "ㅣ", "ㄱ", "ㄷ", "ㅏ", "ㅇ", "ㅇ", "ㅔ", "ㅅ", "ㅓ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "가스가",
            TypoCorrector.correctWithPresses(
                "가스가", listOf("ㄱ", "ㅏ", "ㅅ", "ㅡ", "ㄱ", "ㅏ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "동영상을",
            TypoCorrector.correctWithPresses(
                "동영상을", listOf("ㄷ", "ㅗ", "ㅇ", "ㅇ", "ㅓ", "ㅓ", "ㅇ", "ㅅ", "ㅏ", "ㅇ", "ㅇ", "ㅡ", "ㄹ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "클라우드는",
            TypoCorrector.correctWithPresses(
                "클라우드는", listOf("ㅋ", "ㅡ", "ㄹ", "ㄹ", "ㅏ", "ㅇ", "ㅜ", "ㄷ", "ㅡ", "ㄴ", "ㅡ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
        // 첫 음절 모음이 빠진 입력은 낱자 떼어 내기·키 빼기보다
        // 빠진 모음 후보를 먼저 봅니다. ㅋ보드 -> 코드,
        // ㅇㄴ됨 -> 됨으로 잘못 고치던 것을 막습니다.
        assertEquals(
            "키보드",
            TypoCorrector.correctWithPresses(
                "ㅋ보드", listOf("ㅋ", "ㅂ", "ㅗ", "ㄷ", "ㅡ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "안됨",
            TypoCorrector.correctWithPresses(
                "ㅇㄴ됨", listOf("ㅇ", "ㄴ", "ㄷ", "ㅗ", "ㅣ", "ㅁ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "확인해",
            TypoCorrector.correctWithPresses(
                "확인헤", listOf("ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ", "ㅎ", "ㅔ"),
                autoOnly = true, final = true
            )
        )
        // 검색·설치·복사·업로드 어간과 충전기도 그대로 둡니다.
        assertEquals(
            "충전기",
            TypoCorrector.correctWithPresses(
                "충전기", listOf("ㅊ", "ㅜ", "ㅇ", "ㅈ", "ㅓ", "ㄴ", "ㄱ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "검색해요",
            TypoCorrector.correctWithPresses(
                "검색해요", listOf("ㄱ", "ㅓ", "ㅁ", "ㅅ", "ㅐ", "ㄱ", "ㅎ", "ㅐ", "ㅇ", "ㅗ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "설치해요",
            TypoCorrector.correctWithPresses(
                "설치해요", listOf("ㅅ", "ㅓ", "ㄹ", "ㅊ", "ㅣ", "ㅎ", "ㅐ", "ㅇ", "ㅗ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "복사해요",
            TypoCorrector.correctWithPresses(
                "복사해요", listOf("ㅂ", "ㅗ", "ㄱ", "ㅅ", "ㅏ", "ㅎ", "ㅐ", "ㅇ", "ㅗ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "업로드를",
            TypoCorrector.correctWithPresses(
                "업로드를", listOf("ㅇ", "ㅓ", "ㅂ", "ㄹ", "ㅗ", "ㄷ", "ㅡ", "ㄹ", "ㅡ", "ㄹ"),
                autoOnly = true, final = true
            )
        )
        // 앞뒤 ㅋㅋ는 웃음 표현이라 떼어 내지 않습니다.
        assertEquals(
            "클랔ㅋ",
            TypoCorrector.correctWithPresses(
                "클랔ㅋ", listOf("ㅋ", "ㅡ", "ㄹ", "ㄹ", "ㅏ", "ㅋ", "ㅋ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "수정ㅋㅋ",
            TypoCorrector.correctWithPresses(
                "수정ㅋㅋ", listOf("ㅅ", "ㅜ", "ㅈ", "ㅓ", "ㅇ", "ㅋ", "ㅋ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "ㅋㅋ클라",
            TypoCorrector.correctWithPresses(
                "ㅋㅋ클라", listOf("ㅋ", "ㅋ", "ㅋ", "ㅡ", "ㄹ", "ㄹ", "ㅏ"),
                autoOnly = true, final = true
            )
        )
    }

    @Test
    fun commonWordsAndRecentTyposAfter205() {
        // 흔한 말 1527개 형태 검사에서 제대로 쳤는데 바뀌던
        // 말과, 최근 대화 오타 래줘·두ㅏ쪽입니다.
        assertEquals(
            "해줘",
            TypoCorrector.correctWithPresses(
                "래줘", listOf("ㄹ", "ㅐ", "ㅈ", "ㅜ", "ㅓ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "뒤쪽",
            TypoCorrector.correctWithPresses(
                "두ㅏ쪽", listOf("ㄷ", "ㅜ", "ㅏ", "ㅈ", "ㅈ", "ㅗ", "ㄱ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "날씨",
            TypoCorrector.correctWithPresses(
                "낤시", listOf("ㄴ", "ㅏ", "ㄹ", "ㅅ", "ㅅ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "약국",
            TypoCorrector.correctWithPresses(
                "야꾹", listOf("ㅇ", "ㅏ", "ㅏ", "ㄱ", "ㄱ", "ㅜ", "ㄱ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "칫솔",
            TypoCorrector.correctWithPresses(
                "치쏠", listOf("ㅊ", "ㅣ", "ㅅ", "ㅅ", "ㅗ", "ㄹ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "세탁기",
            TypoCorrector.correctWithPresses(
                "세타끼", listOf("ㅅ", "ㅔ", "ㅌ", "ㅏ", "ㄱ", "ㄱ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "글쎄",
            TypoCorrector.correctWithPresses(
                "긄세", listOf("ㄱ", "ㅡ", "ㄹ", "ㅅ", "ㅅ", "ㅔ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "진짜요",
            TypoCorrector.correctWithPresses(
                "짅자요", listOf("ㅈ", "ㅣ", "ㄴ", "ㅈ", "ㅈ", "ㅏ", "ㅇ", "ㅗ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "답변해요",
            TypoCorrector.correctWithPresses(
                "다뼌해요", listOf("ㄷ", "ㅏ", "ㅂ", "ㅂ", "ㅓ", "ㅓ", "ㄴ", "ㅎ", "ㅐ", "ㅇ", "ㅗ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "하늘",
            TypoCorrector.correctWithPresses(
                "하늘", listOf("ㅎ", "ㅏ", "ㄴ", "ㅡ", "ㄹ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "주말",
            TypoCorrector.correctWithPresses(
                "주말", listOf("ㅈ", "ㅜ", "ㅁ", "ㅏ", "ㄹ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "문자은",
            TypoCorrector.correctWithPresses(
                "문자은", listOf("ㅁ", "ㅜ", "ㄴ", "ㅈ", "ㅏ", "ㅇ", "ㅡ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "카드은",
            TypoCorrector.correctWithPresses(
                "카드은", listOf("ㅋ", "ㅏ", "ㄷ", "ㅡ", "ㅇ", "ㅡ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "블로그",
            TypoCorrector.correctWithPresses(
                "블로그", listOf("ㅂ", "ㅡ", "ㄹ", "ㄹ", "ㅗ", "ㄱ", "ㅡ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "말해요",
            TypoCorrector.correctWithPresses(
                "말해요", listOf("ㅁ", "ㅏ", "ㄹ", "ㅎ", "ㅐ", "ㅇ", "ㅗ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "설명해요",
            TypoCorrector.correctWithPresses(
                "설명해요", listOf("ㅅ", "ㅓ", "ㄹ", "ㅁ", "ㅓ", "ㅓ", "ㅇ", "ㅎ", "ㅐ", "ㅇ", "ㅗ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "축하합니다",
            TypoCorrector.correctWithPresses(
                "축하합니다", listOf("ㅊ", "ㅜ", "ㄱ", "ㅎ", "ㅏ", "ㅎ", "ㅏ", "ㅂ", "ㄴ", "ㅣ", "ㄷ", "ㅏ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "할인",
            TypoCorrector.correctWithPresses(
                "할인", listOf("ㅎ", "ㅏ", "ㄹ", "ㅇ", "ㅣ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "사요",
            TypoCorrector.correctWithPresses(
                "사요", listOf("ㅅ", "ㅏ", "ㅇ", "ㅗ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "보여주세요",
            TypoCorrector.correctWithPresses(
                "보여주세요", listOf("ㅂ", "ㅗ", "ㅇ", "ㅓ", "ㅓ", "ㅈ", "ㅜ", "ㅅ", "ㅔ", "ㅇ", "ㅗ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "채소",
            TypoCorrector.correctWithPresses(
                "채소", listOf("ㅊ", "ㅐ", "ㅅ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "오후",
            TypoCorrector.correctWithPresses(
                "오후", listOf("ㅇ", "ㅗ", "ㅎ", "ㅜ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "학생입니다",
            TypoCorrector.correctWithPresses(
                "학생입니다", listOf("ㅎ", "ㅏ", "ㄱ", "ㅅ", "ㅐ", "ㅇ", "ㅇ", "ㅣ", "ㅂ", "ㄴ", "ㅣ", "ㄷ", "ㅏ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "처음입니다",
            TypoCorrector.correctWithPresses(
                "처음입니다", listOf("ㅊ", "ㅓ", "ㅇ", "ㅡ", "ㅁ", "ㅇ", "ㅣ", "ㅂ", "ㄴ", "ㅣ", "ㄷ", "ㅏ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "가줘",
            TypoCorrector.correctWithPresses(
                "가줘", listOf("ㄱ", "ㅏ", "ㅈ", "ㅜ", "ㅓ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "모여줘",
            TypoCorrector.correctWithPresses(
                "모여줘", listOf("ㅁ", "ㅗ", "ㅇ", "ㅓ", "ㅓ", "ㅈ", "ㅜ", "ㅓ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "값싸다",
            TypoCorrector.correctWithPresses(
                "값싸다", listOf("ㄱ", "ㅏ", "ㅂ", "ㅅ", "ㅅ", "ㅅ", "ㅏ", "ㄷ", "ㅏ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "수정확인",
            TypoCorrector.correctWithPresses(
                "스정학인", listOf("ㅅ", "ㅡ", "ㅈ", "ㅓ", "ㅇ", "ㅎ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
    }

    @Test
    fun conversationTypos207() {
        // 2.06 전달 이후 대화 오타입니다.
        // 라디오 공간. 작두 연결나이 끊긴다고ㅜ하고.
        // 백그라운드 때는 ㄱ듢김이 있어
        assertEquals(
            "자주",
            TypoCorrector.correctWithPresses(
                "작두", listOf("ㅈ", "ㅏ", "ㄱ", "ㄷ", "ㅜ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "연결이",
            TypoCorrector.correctWithPresses(
                "연결나이", listOf("ㅇ", "ㅓ", "ㅓ", "ㄴ", "ㄱ", "ㅓ", "ㅓ", "ㄹ", "ㄴ", "ㅏ", "ㅇ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "끊긴다고 하고",
            TypoCorrector.correctWithPresses(
                "끊긴다고ㅜ하고", listOf("ㄱ", "ㄱ", "ㅡ", "ㄴ", "ㅎ", "ㄱ", "ㅣ", "ㄴ", "ㄷ", "ㅏ", "ㄱ", "ㅗ", "ㅜ", "ㅎ", "ㅏ", "ㄱ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "끊긴다고",
            TypoCorrector.correctWithPresses(
                "끊긴다고ㅜ", listOf("ㄱ", "ㄱ", "ㅡ", "ㄴ", "ㅎ", "ㄱ", "ㅣ", "ㄴ", "ㄷ", "ㅏ", "ㄱ", "ㅗ", "ㅜ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "끊김",
            TypoCorrector.correctWithPresses(
                "ㄱ듢김", listOf("ㄱ", "ㄷ", "ㅡ", "ㄴ", "ㅎ", "ㄱ", "ㅣ", "ㅁ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "라디오",
            TypoCorrector.correctWithPresses(
                "라디오", listOf("ㄹ", "ㅏ", "ㄷ", "ㅣ", "ㅇ", "ㅗ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "공간",
            TypoCorrector.correctWithPresses(
                "공간", listOf("ㄱ", "ㅗ", "ㅇ", "ㄱ", "ㅏ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "자주",
            TypoCorrector.correctWithPresses(
                "자주", listOf("ㅈ", "ㅏ", "ㅈ", "ㅜ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "연결이",
            TypoCorrector.correctWithPresses(
                "연결이", listOf("ㅇ", "ㅓ", "ㅓ", "ㄴ", "ㄱ", "ㅓ", "ㅓ", "ㄹ", "ㅇ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "끊긴다고",
            TypoCorrector.correctWithPresses(
                "끊긴다고", listOf("ㄱ", "ㄱ", "ㅡ", "ㄴ", "ㅎ", "ㄱ", "ㅣ", "ㄴ", "ㄷ", "ㅏ", "ㄱ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "하고",
            TypoCorrector.correctWithPresses(
                "하고", listOf("ㅎ", "ㅏ", "ㄱ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "백그라운드",
            TypoCorrector.correctWithPresses(
                "백그라운드", listOf("ㅂ", "ㅐ", "ㄱ", "ㄱ", "ㅡ", "ㄹ", "ㅏ", "ㅇ", "ㅜ", "ㄴ", "ㄷ", "ㅡ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "때는",
            TypoCorrector.correctWithPresses(
                "때는", listOf("ㄷ", "ㄷ", "ㅐ", "ㄴ", "ㅡ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "끊김이",
            TypoCorrector.correctWithPresses(
                "끊김이", listOf("ㄱ", "ㄱ", "ㅡ", "ㄴ", "ㅎ", "ㄱ", "ㅣ", "ㅁ", "ㅇ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "있어",
            TypoCorrector.correctWithPresses(
                "있어", listOf("ㅇ", "ㅣ", "ㅅ", "ㅅ", "ㅇ", "ㅓ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "끊김",
            TypoCorrector.correctWithPresses(
                "끊김", listOf("ㄱ", "ㄱ", "ㅡ", "ㄴ", "ㅎ", "ㄱ", "ㅣ", "ㅁ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "전화",
            TypoCorrector.correctWithPresses(
                "전화", listOf("ㅈ", "ㅓ", "ㄴ", "ㅎ", "ㅗ", "ㅏ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "수장",
            TypoCorrector.correctWithPresses(
                "수장", listOf("ㅅ", "ㅜ", "ㅈ", "ㅏ", "ㅇ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "시장",
            TypoCorrector.correctWithPresses(
                "시장", listOf("ㅅ", "ㅣ", "ㅈ", "ㅏ", "ㅇ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "가구",
            TypoCorrector.correctWithPresses(
                "가구", listOf("ㄱ", "ㅏ", "ㄱ", "ㅜ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "고리",
            TypoCorrector.correctWithPresses(
                "고리", listOf("ㄱ", "ㅗ", "ㄹ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "같은것도",
            TypoCorrector.correctWithPresses(
                "같은것도", listOf("ㄱ", "ㅏ", "ㅌ", "ㅡ", "ㄴ", "ㄱ", "ㅓ", "ㅅ", "ㄷ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "수정확인",
            TypoCorrector.correctWithPresses(
                "수정확인", listOf("ㅅ", "ㅜ", "ㅈ", "ㅓ", "ㅇ", "ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "학교나이",
            TypoCorrector.correctWithPresses(
                "학교나이", listOf("ㅎ", "ㅏ", "ㄱ", "ㄱ", "ㅗ", "ㅗ", "ㄴ", "ㅏ", "ㅇ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "친구나이",
            TypoCorrector.correctWithPresses(
                "친구나이", listOf("ㅊ", "ㅣ", "ㄴ", "ㄱ", "ㅜ", "ㄴ", "ㅏ", "ㅇ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "뒤쪽",
            TypoCorrector.correctWithPresses(
                "두ㅏ쪽", listOf("ㄷ", "ㅜ", "ㅏ", "ㅈ", "ㅈ", "ㅗ", "ㄱ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "가줘",
            TypoCorrector.correctWithPresses(
                "가줘", listOf("ㄱ", "ㅏ", "ㅈ", "ㅜ", "ㅓ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "모여줘",
            TypoCorrector.correctWithPresses(
                "모여줘", listOf("ㅁ", "ㅗ", "ㅇ", "ㅓ", "ㅓ", "ㅈ", "ㅜ", "ㅓ"),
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
        assertEquals(
            "심리",
            TypoCorrector.correctWithPresses(
                "심리", listOf("ㅅ", "ㅣ", "ㅁ", "ㄹ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "우리",
            TypoCorrector.correctWithPresses(
                "우리", listOf("ㅇ", "ㅜ", "ㄹ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "일반",
            TypoCorrector.correctWithPresses(
                "일반", listOf("ㅇ", "ㅣ", "ㄹ", "ㅂ", "ㅏ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "자리",
            TypoCorrector.correctWithPresses(
                "자리", listOf("ㅈ", "ㅏ", "ㄹ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "볼이",
            TypoCorrector.correctWithPresses(
                "볼이", listOf("ㅂ", "ㅗ", "ㄹ", "ㅇ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "길이",
            TypoCorrector.correctWithPresses(
                "길이", listOf("ㄱ", "ㅣ", "ㄹ", "ㅇ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "봄이",
            TypoCorrector.correctWithPresses(
                "봄이", listOf("ㅂ", "ㅗ", "ㅁ", "ㅇ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
    }
    @Test
    fun conversationTypos208() {
        // 2.07 전달 전후 대화 오타입니다.
        // 응암효성 해링턴 플레이수, 캡처 이제도 자도으로ㅜ해줘
        // 이제도는 이제+도로 제대로 친 말일 수 있어
        // 이것도로 바꾸지 않습니다.
        assertEquals(
            "플레이스",
            TypoCorrector.correctWithPresses(
                "플레이수", listOf("ㅍ", "ㅡ", "ㄹ", "ㄹ", "ㅔ", "ㅇ", "ㅣ", "ㅅ", "ㅜ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "자동으로",
            TypoCorrector.correctWithPresses(
                "자도으로ㅜ", listOf("ㅈ", "ㅏ", "ㄷ", "ㅗ", "ㅇ", "ㅡ", "ㄹ", "ㅗ", "ㅜ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "자동으로 해줘",
            TypoCorrector.correctWithPresses(
                "자도으로ㅜ해줘", listOf("ㅈ", "ㅏ", "ㄷ", "ㅗ", "ㅇ", "ㅡ", "ㄹ", "ㅗ", "ㅜ", "ㅎ", "ㅐ", "ㅈ", "ㅜ", "ㅓ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "자동으로",
            TypoCorrector.correctWithPresses(
                "자도으로", listOf("ㅈ", "ㅏ", "ㄷ", "ㅗ", "ㅇ", "ㅡ", "ㄹ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "플레이스",
            TypoCorrector.correctWithPresses(
                "플레이스", listOf("ㅍ", "ㅡ", "ㄹ", "ㄹ", "ㅔ", "ㅇ", "ㅣ", "ㅅ", "ㅡ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "플레이스를",
            TypoCorrector.correctWithPresses(
                "플레이스를", listOf("ㅍ", "ㅡ", "ㄹ", "ㄹ", "ㅔ", "ㅇ", "ㅣ", "ㅅ", "ㅡ", "ㄹ", "ㅡ", "ㄹ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "이것도",
            TypoCorrector.correctWithPresses(
                "이것도", listOf("ㅇ", "ㅣ", "ㄱ", "ㅓ", "ㅅ", "ㄷ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "이것에서",
            TypoCorrector.correctWithPresses(
                "이것에서", listOf("ㅇ", "ㅣ", "ㄱ", "ㅓ", "ㅅ", "ㅇ", "ㅔ", "ㅅ", "ㅓ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "이것도해줘",
            TypoCorrector.correctWithPresses(
                "이것도해줘", listOf("ㅇ", "ㅣ", "ㄱ", "ㅓ", "ㅅ", "ㄷ", "ㅗ", "ㅎ", "ㅐ", "ㅈ", "ㅜ", "ㅓ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "응암에서",
            TypoCorrector.correctWithPresses(
                "응암에서", listOf("ㅇ", "ㅡ", "ㅇ", "ㅇ", "ㅏ", "ㅁ", "ㅇ", "ㅔ", "ㅅ", "ㅓ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "응암",
            TypoCorrector.correctWithPresses(
                "응암", listOf("ㅇ", "ㅡ", "ㅇ", "ㅇ", "ㅏ", "ㅁ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "캡처",
            TypoCorrector.correctWithPresses(
                "캡처", listOf("ㅋ", "ㅐ", "ㅂ", "ㅊ", "ㅓ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "이제도",
            TypoCorrector.correctWithPresses(
                "이제도", listOf("ㅇ", "ㅣ", "ㅈ", "ㅔ", "ㄷ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "자동으로",
            TypoCorrector.correctWithPresses(
                "자동으로", listOf("ㅈ", "ㅏ", "ㄷ", "ㅗ", "ㅇ", "ㅇ", "ㅡ", "ㄹ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "해줘",
            TypoCorrector.correctWithPresses(
                "해줘", listOf("ㅎ", "ㅐ", "ㅈ", "ㅜ", "ㅓ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "이제",
            TypoCorrector.correctWithPresses(
                "이제", listOf("ㅇ", "ㅣ", "ㅈ", "ㅔ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "해링턴",
            TypoCorrector.correctWithPresses(
                "해링턴", listOf("ㅎ", "ㅐ", "ㄹ", "ㅣ", "ㅇ", "ㅌ", "ㅓ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "자동으로 해줘",
            TypoCorrector.correctWithPresses(
                "자동으로ㅜ해줘", listOf("ㅈ", "ㅏ", "ㄷ", "ㅗ", "ㅇ", "ㅇ", "ㅡ", "ㄹ", "ㅗ", "ㅜ", "ㅎ", "ㅐ", "ㅈ", "ㅜ", "ㅓ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "같은것도",
            TypoCorrector.correctWithPresses(
                "같은것도", listOf("ㄱ", "ㅏ", "ㅌ", "ㅇ", "ㅡ", "ㄴ", "ㄱ", "ㅓ", "ㅅ", "ㄷ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "수정확인",
            TypoCorrector.correctWithPresses(
                "수정확인", listOf("ㅅ", "ㅜ", "ㅈ", "ㅓ", "ㅇ", "ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "서버확인에서",
            TypoCorrector.correctWithPresses(
                "사바허ㅏㄱ인에서", listOf("ㅅ", "ㅏ", "ㅂ", "ㅏ", "ㅎ", "ㅓ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ", "ㅇ", "ㅔ", "ㅅ", "ㅓ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "뒤쪽",
            TypoCorrector.correctWithPresses(
                "두ㅏ쪽", listOf("ㄷ", "ㅜ", "ㅏ", "ㅈ", "ㅈ", "ㅗ", "ㄱ"),
                autoOnly = true, final = true
            )
        )
    }

    @org.junit.Test
    fun conversationTypos209() {
        assertEquals("서버쪽", TypoCorrector.correctWithPresses("거버쪽", listOf("ㄱ","ㅓ","ㅂ","ㅓ","ㅈ","ㅈ","ㅗ","ㄱ"), autoOnly=true, final=true))
        assertEquals("서버쪽", TypoCorrector.correctWithPresses("서버쪽", listOf("ㅅ","ㅓ","ㅂ","ㅓ","ㅈ","ㅈ","ㅗ","ㄱ"), autoOnly=true, final=true))
        assertEquals("수장", TypoCorrector.correctWithPresses("수장", listOf("ㅅ","ㅜ","ㅈ","ㅏ","ㅇ"), autoOnly=true, final=true))
        assertEquals("수정해줘", TypoCorrector.correctWithPresses("수장해줘", listOf("ㅅ","ㅜ","ㅈ","ㅏ","ㅇ","ㅎ","ㅐ","ㅈ","ㅜ","ㅓ"), autoOnly=true, final=true))
    }

    @Test
    fun conversationTypos210() {
        // 2026-12-22 대화 오타입니다. 거게다가는 거기에다가와
        // 같은 뜻인 거기다가로 고쳐지고, 더그게는 더+그게로
        // 제대로 친 말일 수 있어 그대로 둡니다.
        assertEquals(
            "일부공개",
            TypoCorrector.correctWithPresses(
                "일브공개", listOf("ㅇ", "ㅣ", "ㄹ", "ㅂ", "ㅡ", "ㄱ", "ㅗ", "ㅇ", "ㄱ", "ㅐ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "여행동영상",
            TypoCorrector.correctWithPresses(
                "여해으동영상", listOf("ㅇ", "ㅓ", "ㅓ", "ㅎ", "ㅐ", "ㅇ", "ㅡ", "ㄷ", "ㅗ", "ㅇ", "ㅇ", "ㅓ", "ㅓ", "ㅇ", "ㅅ", "ㅏ", "ㅇ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "만들려고",
            TypoCorrector.correctWithPresses(
                "난들려고", listOf("ㄴ", "ㅏ", "ㄴ", "ㄷ", "ㅡ", "ㄹ", "ㄹ", "ㅓ", "ㅓ", "ㄱ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "기본틀",
            TypoCorrector.correctWithPresses(
                "가보누틀", listOf("ㄱ", "ㅏ", "ㅂ", "ㅗ", "ㄴ", "ㅜ", "ㅌ", "ㅡ", "ㄹ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "거기다가",
            TypoCorrector.correctWithPresses(
                "거게다가", listOf("ㄱ", "ㅓ", "ㄱ", "ㅔ", "ㄷ", "ㅏ", "ㄱ", "ㅏ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "있었으면",
            TypoCorrector.correctWithPresses(
                "있었으년", listOf("ㅇ", "ㅣ", "ㅆ", "ㅇ", "ㅓ", "ㅆ", "ㅇ", "ㅡ", "ㄴ", "ㅓ", "ㅓ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "명령어",
            TypoCorrector.correctWithPresses(
                "녕령어", listOf("ㄴ", "ㅓ", "ㅓ", "ㅇ", "ㄹ", "ㅓ", "ㅓ", "ㅇ", "ㅇ", "ㅓ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "그것도",
            TypoCorrector.correctWithPresses(
                "거것도", listOf("ㄱ", "ㅓ", "ㄱ", "ㅓ", "ㅅ", "ㄷ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "로그인하면",
            TypoCorrector.correctWithPresses(
                "로그이느하면", listOf("ㄹ", "ㅗ", "ㄱ", "ㅡ", "ㅇ", "ㅣ", "ㄴ", "ㅡ", "ㅎ", "ㅏ", "ㅁ", "ㅓ", "ㅓ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "스튜디오 없이",
            TypoCorrector.correctWithPresses(
                "스튜디오ㅜ없이", listOf("ㅅ", "ㅡ", "ㅌ", "ㅜ", "ㅜ", "ㄷ", "ㅣ", "ㅇ", "ㅗ", "ㅜ", "ㅇ", "ㅓ", "ㅂ", "ㅅ", "ㅇ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "추가를",
            TypoCorrector.correctWithPresses(
                "추가르루", listOf("ㅊ", "ㅜ", "ㄱ", "ㅏ", "ㄹ", "ㅡ", "ㄹ", "ㅜ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "가져올까요",
            TypoCorrector.correctWithPresses(
                "가져옭가요", listOf("ㄱ", "ㅏ", "ㅈ", "ㅓ", "ㅓ", "ㅇ", "ㅗ", "ㄹ", "ㄱ", "ㄱ", "ㅏ", "ㅇ", "ㅗ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "유튜브의 내",
            TypoCorrector.correctWithPresses(
                "유튜브의ㅜ내", listOf("ㅇ", "ㅜ", "ㅜ", "ㅌ", "ㅜ", "ㅜ", "ㅂ", "ㅡ", "ㅇ", "ㅡ", "ㅣ", "ㅜ", "ㄴ", "ㅐ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "더그게",
            TypoCorrector.correctWithPresses(
                "더그게", listOf("ㄷ", "ㅓ", "ㄱ", "ㅡ", "ㄱ", "ㅔ"),
                autoOnly = true, final = true
            )
        )
        // 제대로 친 말은 그대로 둡니다.
        assertEquals(
            "일부공개",
            TypoCorrector.correctWithPresses(
                "일부공개", listOf("ㅇ", "ㅣ", "ㄹ", "ㅂ", "ㅜ", "ㄱ", "ㅗ", "ㅇ", "ㄱ", "ㅐ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "여행동영상",
            TypoCorrector.correctWithPresses(
                "여행동영상", listOf("ㅇ", "ㅓ", "ㅓ", "ㅎ", "ㅐ", "ㅇ", "ㄷ", "ㅗ", "ㅇ", "ㅇ", "ㅓ", "ㅓ", "ㅇ", "ㅅ", "ㅏ", "ㅇ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "만들려고",
            TypoCorrector.correctWithPresses(
                "만들려고", listOf("ㅁ", "ㅏ", "ㄴ", "ㄷ", "ㅡ", "ㄹ", "ㄹ", "ㅓ", "ㅓ", "ㄱ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "기본틀",
            TypoCorrector.correctWithPresses(
                "기본틀", listOf("ㄱ", "ㅣ", "ㅂ", "ㅗ", "ㄴ", "ㅌ", "ㅡ", "ㄹ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "거기에다가",
            TypoCorrector.correctWithPresses(
                "거기에다가", listOf("ㄱ", "ㅓ", "ㄱ", "ㅣ", "ㅇ", "ㅔ", "ㄷ", "ㅏ", "ㄱ", "ㅏ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "거기다가",
            TypoCorrector.correctWithPresses(
                "거기다가", listOf("ㄱ", "ㅓ", "ㄱ", "ㅣ", "ㄷ", "ㅏ", "ㄱ", "ㅏ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "있었으면",
            TypoCorrector.correctWithPresses(
                "있었으면", listOf("ㅇ", "ㅣ", "ㅆ", "ㅇ", "ㅓ", "ㅆ", "ㅇ", "ㅡ", "ㅁ", "ㅓ", "ㅓ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "명령어",
            TypoCorrector.correctWithPresses(
                "명령어", listOf("ㅁ", "ㅓ", "ㅓ", "ㅇ", "ㄹ", "ㅓ", "ㅓ", "ㅇ", "ㅇ", "ㅓ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "그것도",
            TypoCorrector.correctWithPresses(
                "그것도", listOf("ㄱ", "ㅡ", "ㄱ", "ㅓ", "ㅅ", "ㄷ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "로그인하면",
            TypoCorrector.correctWithPresses(
                "로그인하면", listOf("ㄹ", "ㅗ", "ㄱ", "ㅡ", "ㅇ", "ㅣ", "ㄴ", "ㅎ", "ㅏ", "ㅁ", "ㅓ", "ㅓ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "뜨게",
            TypoCorrector.correctWithPresses(
                "뜨게", listOf("ㄸ", "ㅡ", "ㄱ", "ㅔ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "스튜디오",
            TypoCorrector.correctWithPresses(
                "스튜디오", listOf("ㅅ", "ㅡ", "ㅌ", "ㅜ", "ㅜ", "ㄷ", "ㅣ", "ㅇ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "추가를",
            TypoCorrector.correctWithPresses(
                "추가를", listOf("ㅊ", "ㅜ", "ㄱ", "ㅏ", "ㄹ", "ㅡ", "ㄹ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "가져올까요",
            TypoCorrector.correctWithPresses(
                "가져올까요", listOf("ㄱ", "ㅏ", "ㅈ", "ㅓ", "ㅓ", "ㅇ", "ㅗ", "ㄹ", "ㄲ", "ㅏ", "ㅇ", "ㅗ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "유튜브의",
            TypoCorrector.correctWithPresses(
                "유튜브의", listOf("ㅇ", "ㅜ", "ㅜ", "ㅌ", "ㅜ", "ㅜ", "ㅂ", "ㅡ", "ㅇ", "ㅡ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "모여줘",
            TypoCorrector.correctWithPresses(
                "모여줘", listOf("ㅁ", "ㅗ", "ㅇ", "ㅓ", "ㅓ", "ㅈ", "ㅜ", "ㅓ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "보여줘",
            TypoCorrector.correctWithPresses(
                "보여줘", listOf("ㅂ", "ㅗ", "ㅇ", "ㅓ", "ㅓ", "ㅈ", "ㅜ", "ㅓ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "서버쪽",
            TypoCorrector.correctWithPresses(
                "서버쪽", listOf("ㅅ", "ㅓ", "ㅂ", "ㅓ", "ㅉ", "ㅗ", "ㄱ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "수장",
            TypoCorrector.correctWithPresses(
                "수장", listOf("ㅅ", "ㅜ", "ㅈ", "ㅏ", "ㅇ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "있었는데",
            TypoCorrector.correctWithPresses(
                "있었는데", listOf("ㅇ", "ㅣ", "ㅆ", "ㅇ", "ㅓ", "ㅆ", "ㄴ", "ㅡ", "ㄴ", "ㄷ", "ㅔ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "있었어요",
            TypoCorrector.correctWithPresses(
                "있었어요", listOf("ㅇ", "ㅣ", "ㅆ", "ㅇ", "ㅓ", "ㅆ", "ㅇ", "ㅓ", "ㅇ", "ㅗ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "그게다가",
            TypoCorrector.correctWithPresses(
                "그게다가", listOf("ㄱ", "ㅡ", "ㄱ", "ㅔ", "ㄷ", "ㅏ", "ㄱ", "ㅏ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "플레이스",
            TypoCorrector.correctWithPresses(
                "플레이스", listOf("ㅍ", "ㅡ", "ㄹ", "ㄹ", "ㅔ", "ㅇ", "ㅣ", "ㅅ", "ㅡ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "이것도",
            TypoCorrector.correctWithPresses(
                "이것도", listOf("ㅇ", "ㅣ", "ㄱ", "ㅓ", "ㅅ", "ㄷ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "자동으로",
            TypoCorrector.correctWithPresses(
                "자동으로", listOf("ㅈ", "ㅏ", "ㄷ", "ㅗ", "ㅇ", "ㅇ", "ㅡ", "ㄹ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
    }


    @Test
    fun conversationTypos211() {
        // 2026-12-22 20:31 대화 오타입니다. 즐여줘는
        // ㅜ 대신 옆 키 ㅡ를 누른 것이고, ㄷㄹ릴은
        // 첫 음절 모음 ㅡ가 빠진 것입니다. 즐겨는
        // 즐기다의 활용형이라 줄여로 바뀌면 안 됩니다.
        assertEquals(
            "줄여줘",
            TypoCorrector.correctWithPresses(
                "즐여줘", listOf("ㅈ", "ㅡ", "ㄹ", "ㅇ", "ㅓ", "ㅓ", "ㅈ", "ㅜ", "ㅓ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "들릴",
            TypoCorrector.correctWithPresses(
                "ㄷㄹ릴", listOf("ㄷ", "ㄹ", "ㄹ", "ㅣ", "ㄹ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "줄여",
            TypoCorrector.correctWithPresses(
                "즐여", listOf("ㅈ", "ㅡ", "ㄹ", "ㅇ", "ㅓ", "ㅓ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "들리",
            TypoCorrector.correctWithPresses(
                "ㄷㄹ리", listOf("ㄷ", "ㄹ", "ㄹ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
        // 제대로 친 말은 그대로 둡니다. 줄여·들릴은
        // 2.10에서 줄에서·들리로 바뀌던 말입니다.
        assertEquals(
            "줄여줘",
            TypoCorrector.correctWithPresses(
                "줄여줘", listOf("ㅈ", "ㅜ", "ㄹ", "ㅇ", "ㅓ", "ㅓ", "ㅈ", "ㅜ", "ㅓ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "들릴",
            TypoCorrector.correctWithPresses(
                "들릴", listOf("ㄷ", "ㅡ", "ㄹ", "ㄹ", "ㅣ", "ㄹ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "줄여",
            TypoCorrector.correctWithPresses(
                "줄여", listOf("ㅈ", "ㅜ", "ㄹ", "ㅇ", "ㅓ", "ㅓ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "들리",
            TypoCorrector.correctWithPresses(
                "들리", listOf("ㄷ", "ㅡ", "ㄹ", "ㄹ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "즐겨",
            TypoCorrector.correctWithPresses(
                "즐겨", listOf("ㅈ", "ㅡ", "ㄹ", "ㄱ", "ㅓ", "ㅓ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "즐겨줘",
            TypoCorrector.correctWithPresses(
                "즐겨줘", listOf("ㅈ", "ㅡ", "ㄹ", "ㄱ", "ㅓ", "ㅓ", "ㅈ", "ㅜ", "ㅓ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "줄여요",
            TypoCorrector.correctWithPresses(
                "줄여요", listOf("ㅈ", "ㅜ", "ㄹ", "ㅇ", "ㅓ", "ㅓ", "ㅇ", "ㅗ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "즐겨요",
            TypoCorrector.correctWithPresses(
                "즐겨요", listOf("ㅈ", "ㅡ", "ㄹ", "ㄱ", "ㅓ", "ㅓ", "ㅇ", "ㅗ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "줄여서",
            TypoCorrector.correctWithPresses(
                "줄여서", listOf("ㅈ", "ㅜ", "ㄹ", "ㅇ", "ㅓ", "ㅓ", "ㅅ", "ㅓ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "즐겨서",
            TypoCorrector.correctWithPresses(
                "즐겨서", listOf("ㅈ", "ㅡ", "ㄹ", "ㄱ", "ㅓ", "ㅓ", "ㅅ", "ㅓ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "즐거운",
            TypoCorrector.correctWithPresses(
                "즐거운", listOf("ㅈ", "ㅡ", "ㄹ", "ㄱ", "ㅓ", "ㅇ", "ㅜ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "들릴정도",
            TypoCorrector.correctWithPresses(
                "들릴정도", listOf("ㄷ", "ㅡ", "ㄹ", "ㄹ", "ㅣ", "ㄹ", "ㅈ", "ㅓ", "ㅇ", "ㄷ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "줄여줘요",
            TypoCorrector.correctWithPresses(
                "줄여줘요", listOf("ㅈ", "ㅜ", "ㄹ", "ㅇ", "ㅓ", "ㅓ", "ㅈ", "ㅜ", "ㅓ", "ㅇ", "ㅗ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "소리",
            TypoCorrector.correctWithPresses(
                "소리", listOf("ㅅ", "ㅗ", "ㄹ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "정도",
            TypoCorrector.correctWithPresses(
                "정도", listOf("ㅈ", "ㅓ", "ㅇ", "ㄷ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "거의",
            TypoCorrector.correctWithPresses(
                "거의", listOf("ㄱ", "ㅓ", "ㅇ", "ㅡ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "나만",
            TypoCorrector.correctWithPresses(
                "나만", listOf("ㄴ", "ㅏ", "ㅁ", "ㅏ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
    }

    @Test
    fun conversationTypos212() {
        // 2026-12-22 23:38 이후 대화 오타입니다.
        // 나한테ㅡ들릴랑말랑은 스페이스 옆 ㅡ가 낀 것이고,
        // 거ㅜ이ㅆㄴㄴ지는 스페이스 옆 ㅜ가 끼고 뒷말
        // 있는지의 ㅡ가 빠진 것입니다. 업그레이드확인·
        // 더작게는 띄어쓰기만 문제라 자동 수정하지 않고,
        // 확은 확인으로 자동 완성하지 않고 추천 줄
        // 완성 후보로만 보여줍니다.
        assertEquals(
            "나한테 들릴랑말랑",
            TypoCorrector.correctWithPresses(
                "나한테ㅡ들릴랑말랑", listOf("ㄴ", "ㅏ", "ㅎ", "ㅏ", "ㄴ", "ㅌ", "ㅔ", "ㅡ", "ㄷ", "ㅡ", "ㄹ", "ㄹ", "ㅣ", "ㄹ", "ㄹ", "ㅏ", "ㅇ", "ㅁ", "ㅏ", "ㄹ", "ㄹ", "ㅏ", "ㅇ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "거 있는지",
            TypoCorrector.correctWithPresses(
                "거ㅜ이ㅆㄴㄴ지", listOf("ㄱ", "ㅓ", "ㅜ", "ㅇ", "ㅣ", "ㅆ", "ㄴ", "ㄴ", "ㅈ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "거 없는지",
            TypoCorrector.correctWithPresses(
                "거ㅜ없ㄴㄴ지", listOf("ㄱ", "ㅓ", "ㅜ", "ㅇ", "ㅓ", "ㅂ", "ㅅ", "ㄴ", "ㄴ", "ㅈ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "확인 수정",
            TypoCorrector.correctWithPresses(
                "확인ㅡ수정", listOf("ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ", "ㅡ", "ㅅ", "ㅜ", "ㅈ", "ㅓ", "ㅇ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "수정 확인",
            TypoCorrector.correctWithPresses(
                "수정ㅜ확인", listOf("ㅅ", "ㅜ", "ㅈ", "ㅓ", "ㅇ", "ㅜ", "ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "업그레이드확인",
            TypoCorrector.correctWithPresses(
                "업그레이드확인", listOf("ㅇ", "ㅓ", "ㅂ", "ㄱ", "ㅡ", "ㄹ", "ㅔ", "ㅇ", "ㅣ", "ㄷ", "ㅡ", "ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "더작게",
            TypoCorrector.correctWithPresses(
                "더작게", listOf("ㄷ", "ㅓ", "ㅈ", "ㅏ", "ㄱ", "ㄱ", "ㅔ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "확",
            TypoCorrector.correctWithPresses(
                "확", listOf("ㅎ", "ㅗ", "ㅏ", "ㄱ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "나한테",
            TypoCorrector.correctWithPresses(
                "나한테", listOf("ㄴ", "ㅏ", "ㅎ", "ㅏ", "ㄴ", "ㅌ", "ㅔ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "너한테",
            TypoCorrector.correctWithPresses(
                "너한테", listOf("ㄴ", "ㅓ", "ㅎ", "ㅏ", "ㄴ", "ㅌ", "ㅔ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "저한테",
            TypoCorrector.correctWithPresses(
                "저한테", listOf("ㅈ", "ㅓ", "ㅎ", "ㅏ", "ㄴ", "ㅌ", "ㅔ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "네한테",
            TypoCorrector.correctWithPresses(
                "네한테", listOf("ㄴ", "ㅔ", "ㅎ", "ㅏ", "ㄴ", "ㅌ", "ㅔ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "나에게",
            TypoCorrector.correctWithPresses(
                "나에게", listOf("ㄴ", "ㅏ", "ㅇ", "ㅔ", "ㄱ", "ㅔ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "너에게",
            TypoCorrector.correctWithPresses(
                "너에게", listOf("ㄴ", "ㅓ", "ㅇ", "ㅔ", "ㄱ", "ㅔ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "저에게",
            TypoCorrector.correctWithPresses(
                "저에게", listOf("ㅈ", "ㅓ", "ㅇ", "ㅔ", "ㄱ", "ㅔ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "있는지",
            TypoCorrector.correctWithPresses(
                "있는지", listOf("ㅇ", "ㅣ", "ㅆ", "ㄴ", "ㅡ", "ㄴ", "ㅈ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "없는지",
            TypoCorrector.correctWithPresses(
                "없는지", listOf("ㅇ", "ㅓ", "ㅂ", "ㅅ", "ㄴ", "ㅡ", "ㄴ", "ㅈ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "오는지",
            TypoCorrector.correctWithPresses(
                "오는지", listOf("ㅇ", "ㅗ", "ㄴ", "ㅡ", "ㄴ", "ㅈ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "아는지",
            TypoCorrector.correctWithPresses(
                "아는지", listOf("ㅇ", "ㅏ", "ㄴ", "ㅡ", "ㄴ", "ㅈ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "있든지",
            TypoCorrector.correctWithPresses(
                "있든지", listOf("ㅇ", "ㅣ", "ㅆ", "ㄷ", "ㅡ", "ㄴ", "ㅈ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "오든지",
            TypoCorrector.correctWithPresses(
                "오든지", listOf("ㅇ", "ㅗ", "ㄷ", "ㅡ", "ㄴ", "ㅈ", "ㅣ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "들릴랑말랑",
            TypoCorrector.correctWithPresses(
                "들릴랑말랑", listOf("ㄷ", "ㅡ", "ㄹ", "ㄹ", "ㅣ", "ㄹ", "ㄹ", "ㅏ", "ㅇ", "ㅁ", "ㅏ", "ㄹ", "ㄹ", "ㅏ", "ㅇ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "뒤쪽",
            TypoCorrector.correctWithPresses(
                "두ㅏ쪽", listOf("ㄷ", "ㅜ", "ㅏ", "ㅉ", "ㅗ", "ㄱ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "정도가",
            TypoCorrector.correctWithPresses(
                "정도가", listOf("ㅈ", "ㅓ", "ㅇ", "ㄷ", "ㅗ", "ㄱ", "ㅏ"),
                autoOnly = true, final = true
            )
        )
        assertEquals(
            "없는지해요",
            TypoCorrector.correctWithPresses(
                "없는지해요", listOf("ㅇ", "ㅓ", "ㅂ", "ㅅ", "ㄴ", "ㅡ", "ㄴ", "ㅈ", "ㅣ", "ㅎ", "ㅐ", "ㅇ", "ㅗ", "ㅗ"),
                autoOnly = true, final = true
            )
        )
        assertTrue(TypoCorrector.completions("확").contains("확인"))
    }


    @Test
    fun conversationTypos213() {
        // 2026-12-23 대화 오타입니다. "이앱 만들리 명려어"
        // (의도: 이 앱 만들 명령어)에서 명려어는 ㅇ 받침 뒤
        // ㅇ 초성이 이어지는 자리에서 ㅇ가 한 번 빠진
        // 것이고, 만들리는 활용형일 수 있어 자동 교체하지
        // 않고 추천 줄 후보로만 만들을 보여줍니다.
        // 이앱은 띄어쓰기만 문제라 자동 분리하지 않습니다.
        assertEquals(
            "명령어",
            TypoCorrector.correctWithPresses(
                "명려어", listOf("ㅁ", "ㅓ", "ㅓ", "ㅇ", "ㄹ", "ㅓ", "ㅓ", "ㅇ", "ㅓ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "명령어를",
            TypoCorrector.correctWithPresses(
                "명려어를", listOf("ㅁ", "ㅓ", "ㅓ", "ㅇ", "ㄹ", "ㅓ", "ㅓ", "ㅇ", "ㅓ", "ㄹ", "ㅡ", "ㄹ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "명령어해줘",
            TypoCorrector.correctWithPresses(
                "명려어해줘", listOf("ㅁ", "ㅓ", "ㅓ", "ㅇ", "ㄹ", "ㅓ", "ㅓ", "ㅇ", "ㅓ", "ㅎ", "ㅐ", "ㅈ", "ㅜ", "ㅓ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "명령어",
            TypoCorrector.correctWithPresses(
                "명려어", listOf("ㅁ", "ㅓ", "ㅓ", "ㅇ", "ㄹ", "ㅓ", "ㅓ", "ㅇ", "ㅓ")
            )
        )
        assertEquals(
            "만들",
            TypoCorrector.correctWithPresses(
                "만들리", listOf("ㅁ", "ㅏ", "ㄴ", "ㄷ", "ㅡ", "ㄹ", "ㄹ", "ㅣ")
            )
        )
        assertEquals(
            "만들리",
            TypoCorrector.correctWithPresses(
                "만들리", listOf("ㅁ", "ㅏ", "ㄴ", "ㄷ", "ㅡ", "ㄹ", "ㄹ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "이앱",
            TypoCorrector.correctWithPresses(
                "이앱", listOf("ㅇ", "ㅣ", "ㅇ", "ㅐ", "ㅂ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "명령어",
            TypoCorrector.correctWithPresses(
                "명령어", listOf("ㅁ", "ㅓ", "ㅓ", "ㅇ", "ㄹ", "ㅓ", "ㅓ", "ㅇ", "ㅇ", "ㅓ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "만들",
            TypoCorrector.correctWithPresses(
                "만들", listOf("ㅁ", "ㅏ", "ㄴ", "ㄷ", "ㅡ", "ㄹ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "명령",
            TypoCorrector.correctWithPresses(
                "명령", listOf("ㅁ", "ㅓ", "ㅓ", "ㅇ", "ㄹ", "ㅓ", "ㅓ", "ㅇ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "만들리라",
            TypoCorrector.correctWithPresses(
                "만들리라", listOf("ㅁ", "ㅏ", "ㄴ", "ㄷ", "ㅡ", "ㄹ", "ㄹ", "ㅣ", "ㄹ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "만들리면",
            TypoCorrector.correctWithPresses(
                "만들리면", listOf("ㅁ", "ㅏ", "ㄴ", "ㄷ", "ㅡ", "ㄹ", "ㄹ", "ㅣ", "ㅁ", "ㅓ", "ㅓ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "만들리니",
            TypoCorrector.correctWithPresses(
                "만들리니", listOf("ㅁ", "ㅏ", "ㄴ", "ㄷ", "ㅡ", "ㄹ", "ㄹ", "ㅣ", "ㄴ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "만들리요",
            TypoCorrector.correctWithPresses(
                "만들리요", listOf("ㅁ", "ㅏ", "ㄴ", "ㄷ", "ㅡ", "ㄹ", "ㄹ", "ㅣ", "ㅇ", "ㅗ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "들리",
            TypoCorrector.correctWithPresses(
                "들리", listOf("ㄷ", "ㅡ", "ㄹ", "ㄹ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "알리",
            TypoCorrector.correctWithPresses(
                "알리", listOf("ㅇ", "ㅏ", "ㄹ", "ㄹ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "서인",
            TypoCorrector.correctWithPresses(
                "서인", listOf("ㅅ", "ㅓ", "ㅇ", "ㅣ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "업그레이드확인",
            TypoCorrector.correctWithPresses(
                "업그레이드확인", listOf("ㅇ", "ㅓ", "ㅂ", "ㄱ", "ㅡ", "ㄹ", "ㅔ", "ㅇ", "ㅣ", "ㄷ", "ㅡ", "ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "더작게",
            TypoCorrector.correctWithPresses(
                "더작게", listOf("ㄷ", "ㅓ", "ㅈ", "ㅏ", "ㄱ", "ㄱ", "ㅔ"), autoOnly = true, final = true
            )
        )
    }

    @Test
    fun conversationTypos214() {
        // 2026-12-23 대화 오타입니다. 서며우불일치(서명
        // 불일치)·면세저무(면세점)는 모음 키가 더 눌려
        // 받침이 풀린 것이고, 가깍(각각)은 같은 자음 두
        // 번의 다른 해석이며, 내여기을(내역을)·
        // 확인이하는(확인하는)은 나눠지는 말로 보호에
        // 걸리던 것이고, 확안(확인)은 ㅏ 대신 옆 키 ㅣ,
        // ㄴ지(인지)는 앞 음절이 빠진 것입니다.
        // 로5인해서처럼 숫자가 섞인 말과, 띄어쓰기 없이
        // 길게 붙여 친 면세저무로그이느가능하게는 자동
        // 교체하지 않습니다. 제대로 친 서명·내역·각각·
        // 확인하는·가능하게 등이 바뀌지 않는 것도 함께
        // 봅니다.
        assertEquals(
            "서명불일치",
            TypoCorrector.correctWithPresses(
                "서며우불일치", listOf("ㅅ", "ㅓ", "ㅁ", "ㅓ", "ㅓ", "ㅇ", "ㅜ", "ㅂ", "ㅜ", "ㄹ", "ㅇ", "ㅣ", "ㄹ", "ㅊ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "확인",
            TypoCorrector.correctWithPresses(
                "확안", listOf("ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅏ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "내역을",
            TypoCorrector.correctWithPresses(
                "내여기을", listOf("ㄴ", "ㅐ", "ㅇ", "ㅓ", "ㅓ", "ㄱ", "ㅣ", "ㅇ", "ㅡ", "ㄹ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "확인하는",
            TypoCorrector.correctWithPresses(
                "확인이하는", listOf("ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ", "ㅇ", "ㅣ", "ㅎ", "ㅏ", "ㄴ", "ㅡ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "각각",
            TypoCorrector.correctWithPresses(
                "가깍", listOf("ㄱ", "ㅏ", "ㄱ", "ㄱ", "ㅏ", "ㄱ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "면세점",
            TypoCorrector.correctWithPresses(
                "면세저무", listOf("ㅁ", "ㅓ", "ㅓ", "ㄴ", "ㅅ", "ㅔ", "ㅈ", "ㅓ", "ㅁ", "ㅜ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "인지",
            TypoCorrector.correctWithPresses(
                "ㄴ지", listOf("ㄴ", "ㅈ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "내역을",
            TypoCorrector.correctWithPresses(
                "내여기을", listOf("ㄴ", "ㅐ", "ㅇ", "ㅓ", "ㅓ", "ㄱ", "ㅣ", "ㅇ", "ㅡ", "ㄹ")
            )
        )
        assertEquals(
            "확인하는",
            TypoCorrector.correctWithPresses(
                "확인이하는", listOf("ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ", "ㅇ", "ㅣ", "ㅎ", "ㅏ", "ㄴ", "ㅡ", "ㄴ")
            )
        )
        assertEquals(
            "확인",
            TypoCorrector.correctWithPresses(
                "확안", listOf("ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅏ", "ㄴ")
            )
        )
        assertEquals(
            "인지",
            TypoCorrector.correctWithPresses(
                "ㄴ지", listOf("ㄴ", "ㅈ", "ㅣ")
            )
        )
        assertEquals(
            "로5인해서",
            TypoCorrector.correctWithPresses(
                "로5인해서", listOf("ㄹ", "ㅗ", "5", "ㅇ", "ㅣ", "ㄴ", "ㅎ", "ㅐ", "ㅅ", "ㅓ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "면세저무로그이느가능하게",
            TypoCorrector.correctWithPresses(
                "면세저무로그이느가능하게", listOf("ㅁ", "ㅓ", "ㅓ", "ㄴ", "ㅅ", "ㅔ", "ㅈ", "ㅓ", "ㅁ", "ㅜ", "ㄹ", "ㅗ", "ㄱ", "ㅡ", "ㅇ", "ㅣ", "ㄴ", "ㅡ", "ㄱ", "ㅏ", "ㄴ", "ㅡ", "ㅇ", "ㅎ", "ㅏ", "ㄱ", "ㅔ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "서명",
            TypoCorrector.correctWithPresses(
                "서명", listOf("ㅅ", "ㅓ", "ㅁ", "ㅓ", "ㅓ", "ㅇ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "불일치",
            TypoCorrector.correctWithPresses(
                "불일치", listOf("ㅂ", "ㅜ", "ㄹ", "ㅇ", "ㅣ", "ㄹ", "ㅊ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "서명불일치",
            TypoCorrector.correctWithPresses(
                "서명불일치", listOf("ㅅ", "ㅓ", "ㅁ", "ㅓ", "ㅓ", "ㅇ", "ㅂ", "ㅜ", "ㄹ", "ㅇ", "ㅣ", "ㄹ", "ㅊ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "확인",
            TypoCorrector.correctWithPresses(
                "확인", listOf("ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "내역",
            TypoCorrector.correctWithPresses(
                "내역", listOf("ㄴ", "ㅐ", "ㅇ", "ㅓ", "ㅓ", "ㄱ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "내역을",
            TypoCorrector.correctWithPresses(
                "내역을", listOf("ㄴ", "ㅐ", "ㅇ", "ㅓ", "ㅓ", "ㄱ", "ㅇ", "ㅡ", "ㄹ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "로그인해서",
            TypoCorrector.correctWithPresses(
                "로그인해서", listOf("ㄹ", "ㅗ", "ㄱ", "ㅡ", "ㅇ", "ㅣ", "ㄴ", "ㅎ", "ㅐ", "ㅅ", "ㅓ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "확인하는",
            TypoCorrector.correctWithPresses(
                "확인하는", listOf("ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ", "ㅎ", "ㅏ", "ㄴ", "ㅡ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "각각",
            TypoCorrector.correctWithPresses(
                "각각", listOf("ㄱ", "ㅏ", "ㄱ", "ㄱ", "ㅏ", "ㄱ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "면세점",
            TypoCorrector.correctWithPresses(
                "면세점", listOf("ㅁ", "ㅓ", "ㅓ", "ㄴ", "ㅅ", "ㅔ", "ㅈ", "ㅓ", "ㅁ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "가능하게",
            TypoCorrector.correctWithPresses(
                "가능하게", listOf("ㄱ", "ㅏ", "ㄴ", "ㅡ", "ㅇ", "ㅎ", "ㅏ", "ㄱ", "ㅔ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "몇명인지",
            TypoCorrector.correctWithPresses(
                "몇명인지", listOf("ㅁ", "ㅓ", "ㅓ", "ㅊ", "ㅁ", "ㅓ", "ㅓ", "ㅇ", "ㅇ", "ㅣ", "ㄴ", "ㅈ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "구매",
            TypoCorrector.correctWithPresses(
                "구매", listOf("ㄱ", "ㅜ", "ㅁ", "ㅐ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "관리",
            TypoCorrector.correctWithPresses(
                "관리", listOf("ㄱ", "ㅗ", "ㅏ", "ㄴ", "ㄹ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "다르다가",
            TypoCorrector.correctWithPresses(
                "다르다가", listOf("ㄷ", "ㅏ", "ㄹ", "ㅡ", "ㄷ", "ㅏ", "ㄱ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "아니에서",
            TypoCorrector.correctWithPresses(
                "아니에서", listOf("ㅇ", "ㅏ", "ㄴ", "ㅣ", "ㅇ", "ㅔ", "ㅅ", "ㅓ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "가능으로",
            TypoCorrector.correctWithPresses(
                "가능으로", listOf("ㄱ", "ㅏ", "ㄴ", "ㅡ", "ㅇ", "ㅇ", "ㅡ", "ㄹ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "사람이하는",
            TypoCorrector.correctWithPresses(
                "사람이하는", listOf("ㅅ", "ㅏ", "ㄹ", "ㅏ", "ㅁ", "ㅇ", "ㅣ", "ㅎ", "ㅏ", "ㄴ", "ㅡ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "확인이",
            TypoCorrector.correctWithPresses(
                "확인이", listOf("ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ", "ㅇ", "ㅣ"), autoOnly = true, final = true
            )
        )
    }

    @Test
    fun conversationTypos215() {
        // 2026-12-23 저녁 대화 오타입니다. 정보ㅜ자루나오게
        // (정보 잘 나오게)·표시ㅡ안하기·db화ㅜ하는은 스페이스
        // 대신 옆 키 ㅜ·ㅡ가 눌린 것이고, 오라이누·오라이느
        // (온라인)는 ㄴ 받침이 밀린 것이며, 폰ㅇ에서·자동ㅇ로·
        // 수동ㅇ로는 낱자 ㅇ가 끼거나 ㅡ가 빠진 것이고,
        // 면세푸무(면세품)·자루나오게(잘나오게)·태부눌러야
        // (탭눌러야)는 받침 뒤에 ㅜ가 더 눌린 것이며,
        // 가겨오면(가져오면)은 자음 키를 두 칸 옆으로
        // 잘못 누른 것입니다. 태부는 두 글자만으로는
        // 하루·마루·자루 같은 제대로 친 말과 헷갈려
        // 그대로 두고, 오라이느노프라이느태부눌어야는
        // 키 기록 30개로 제한(24개)을 넘어 그대로 둡니다.
        assertEquals(
            "정보 잘나오게",
            TypoCorrector.correctWithPresses(
                "정보ㅜ자루나오게", listOf("ㅈ", "ㅓ", "ㅇ", "ㅂ", "ㅗ", "ㅜ", "ㅈ", "ㅏ", "ㄹ", "ㅜ", "ㄴ", "ㅏ", "ㅇ", "ㅗ", "ㄱ", "ㅔ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "정보 잘",
            TypoCorrector.correctWithPresses(
                "정보ㅜ자루", listOf("ㅈ", "ㅓ", "ㅇ", "ㅂ", "ㅗ", "ㅜ", "ㅈ", "ㅏ", "ㄹ", "ㅜ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "잘나오게",
            TypoCorrector.correctWithPresses(
                "자루나오게", listOf("ㅈ", "ㅏ", "ㄹ", "ㅜ", "ㄴ", "ㅏ", "ㅇ", "ㅗ", "ㄱ", "ㅔ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "온라인오프라인도",
            TypoCorrector.correctWithPresses(
                "오라이누오프라인도", listOf("ㅇ", "ㅗ", "ㄹ", "ㅏ", "ㅇ", "ㅣ", "ㄴ", "ㅜ", "ㅇ", "ㅗ", "ㅍ", "ㅡ", "ㄹ", "ㅏ", "ㅇ", "ㅣ", "ㄴ", "ㄷ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "온라인",
            TypoCorrector.correctWithPresses(
                "오라이누", listOf("ㅇ", "ㅗ", "ㄹ", "ㅏ", "ㅇ", "ㅣ", "ㄴ", "ㅜ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "온라인",
            TypoCorrector.correctWithPresses(
                "오라이느", listOf("ㅇ", "ㅗ", "ㄹ", "ㅏ", "ㅇ", "ㅣ", "ㄴ", "ㅡ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "오프라인",
            TypoCorrector.correctWithPresses(
                "노프라이느", listOf("ㄴ", "ㅗ", "ㅍ", "ㅡ", "ㄹ", "ㅏ", "ㅇ", "ㅣ", "ㄴ", "ㅡ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "표시 안하기",
            TypoCorrector.correctWithPresses(
                "표시ㅡ안하기", listOf("ㅍ", "ㅗ", "ㅗ", "ㅅ", "ㅣ", "ㅡ", "ㅇ", "ㅏ", "ㄴ", "ㅎ", "ㅏ", "ㄱ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "db화 하는",
            TypoCorrector.correctWithPresses(
                "db화ㅜ하는", listOf("d", "b", "ㅎ", "ㅗ", "ㅏ", "ㅜ", "ㅎ", "ㅏ", "ㄴ", "ㅡ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "폰에서 자동으로",
            TypoCorrector.correctWithPresses(
                "폰ㅇ에서ㅜ자동ㅇ로", listOf("ㅍ", "ㅗ", "ㄴ", "ㅇ", "ㅇ", "ㅔ", "ㅅ", "ㅓ", "ㅜ", "ㅈ", "ㅏ", "ㄷ", "ㅗ", "ㅇ", "ㅇ", "ㄹ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "폰에서",
            TypoCorrector.correctWithPresses(
                "폰ㅇ에서", listOf("ㅍ", "ㅗ", "ㄴ", "ㅇ", "ㅇ", "ㅔ", "ㅅ", "ㅓ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "자동으로",
            TypoCorrector.correctWithPresses(
                "자동ㅇ로", listOf("ㅈ", "ㅏ", "ㄷ", "ㅗ", "ㅇ", "ㅇ", "ㄹ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "수동으로",
            TypoCorrector.correctWithPresses(
                "수동ㅇ로", listOf("ㅅ", "ㅜ", "ㄷ", "ㅗ", "ㅇ", "ㅇ", "ㄹ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "태부",
            TypoCorrector.correctWithPresses(
                "태부", listOf("ㅌ", "ㅐ", "ㅂ", "ㅜ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "탭눌러야",
            TypoCorrector.correctWithPresses(
                "태부눌러야", listOf("ㅌ", "ㅐ", "ㅂ", "ㅜ", "ㄴ", "ㅜ", "ㄹ", "ㄹ", "ㅓ", "ㅇ", "ㅏ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "눌러야",
            TypoCorrector.correctWithPresses(
                "눌어야", listOf("ㄴ", "ㅜ", "ㄹ", "ㅇ", "ㅓ", "ㅇ", "ㅏ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "오라이느노프라이느태부눌어야",
            TypoCorrector.correctWithPresses(
                "오라이느노프라이느태부눌어야", listOf("ㅇ", "ㅗ", "ㄹ", "ㅏ", "ㅇ", "ㅣ", "ㄴ", "ㅡ", "ㄴ", "ㅗ", "ㅍ", "ㅡ", "ㄹ", "ㅏ", "ㅇ", "ㅣ", "ㄴ", "ㅡ", "ㅌ", "ㅐ", "ㅂ", "ㅜ", "ㄴ", "ㅜ", "ㄹ", "ㅇ", "ㅓ", "ㅇ", "ㅏ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "면세품정보 가져오면",
            TypoCorrector.correctWithPresses(
                "면세푸무정보ㅜ가겨오면", listOf("ㅁ", "ㅓ", "ㅓ", "ㄴ", "ㅅ", "ㅔ", "ㅍ", "ㅜ", "ㅁ", "ㅜ", "ㅈ", "ㅓ", "ㅇ", "ㅂ", "ㅗ", "ㅜ", "ㄱ", "ㅏ", "ㄱ", "ㅓ", "ㅓ", "ㅇ", "ㅗ", "ㅁ", "ㅓ", "ㅓ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "면세품",
            TypoCorrector.correctWithPresses(
                "면세푸무", listOf("ㅁ", "ㅓ", "ㅓ", "ㄴ", "ㅅ", "ㅔ", "ㅍ", "ㅜ", "ㅁ", "ㅜ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "가져오면",
            TypoCorrector.correctWithPresses(
                "가겨오면", listOf("ㄱ", "ㅏ", "ㄱ", "ㅓ", "ㅓ", "ㅇ", "ㅗ", "ㅁ", "ㅓ", "ㅓ", "ㄴ"), autoOnly = true, final = true
            )
        )
        // 제대로 친 말은 바뀌지 않습니다.
        assertEquals(
            "정보",
            TypoCorrector.correctWithPresses(
                "정보", listOf("ㅈ", "ㅓ", "ㅇ", "ㅂ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "잘",
            TypoCorrector.correctWithPresses(
                "잘", listOf("ㅈ", "ㅏ", "ㄹ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "나오게",
            TypoCorrector.correctWithPresses(
                "나오게", listOf("ㄴ", "ㅏ", "ㅇ", "ㅗ", "ㄱ", "ㅔ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "온라인",
            TypoCorrector.correctWithPresses(
                "온라인", listOf("ㅇ", "ㅗ", "ㄴ", "ㄹ", "ㅏ", "ㅇ", "ㅣ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "오프라인",
            TypoCorrector.correctWithPresses(
                "오프라인", listOf("ㅇ", "ㅗ", "ㅍ", "ㅡ", "ㄹ", "ㅏ", "ㅇ", "ㅣ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "표시",
            TypoCorrector.correctWithPresses(
                "표시", listOf("ㅍ", "ㅗ", "ㅗ", "ㅅ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "안하기",
            TypoCorrector.correctWithPresses(
                "안하기", listOf("ㅇ", "ㅏ", "ㄴ", "ㅎ", "ㅏ", "ㄱ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "표시하기",
            TypoCorrector.correctWithPresses(
                "표시하기", listOf("ㅍ", "ㅗ", "ㅗ", "ㅅ", "ㅣ", "ㅎ", "ㅏ", "ㄱ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "정보하는",
            TypoCorrector.correctWithPresses(
                "정보하는", listOf("ㅈ", "ㅓ", "ㅇ", "ㅂ", "ㅗ", "ㅎ", "ㅏ", "ㄴ", "ㅡ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "폰에서",
            TypoCorrector.correctWithPresses(
                "폰에서", listOf("ㅍ", "ㅗ", "ㄴ", "ㅇ", "ㅔ", "ㅅ", "ㅓ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "수동으로",
            TypoCorrector.correctWithPresses(
                "수동으로", listOf("ㅅ", "ㅜ", "ㄷ", "ㅗ", "ㅇ", "ㅇ", "ㅡ", "ㄹ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "탭",
            TypoCorrector.correctWithPresses(
                "탭", listOf("ㅌ", "ㅐ", "ㅂ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "눌러야",
            TypoCorrector.correctWithPresses(
                "눌러야", listOf("ㄴ", "ㅜ", "ㄹ", "ㄹ", "ㅓ", "ㅇ", "ㅏ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "면세품",
            TypoCorrector.correctWithPresses(
                "면세품", listOf("ㅁ", "ㅓ", "ㅓ", "ㄴ", "ㅅ", "ㅔ", "ㅍ", "ㅜ", "ㅁ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "가져오면",
            TypoCorrector.correctWithPresses(
                "가져오면", listOf("ㄱ", "ㅏ", "ㅈ", "ㅓ", "ㅓ", "ㅇ", "ㅗ", "ㅁ", "ㅓ", "ㅓ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "하루",
            TypoCorrector.correctWithPresses(
                "하루", listOf("ㅎ", "ㅏ", "ㄹ", "ㅜ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "마루",
            TypoCorrector.correctWithPresses(
                "마루", listOf("ㅁ", "ㅏ", "ㄹ", "ㅜ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "자루",
            TypoCorrector.correctWithPresses(
                "자루", listOf("ㅈ", "ㅏ", "ㄹ", "ㅜ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "가구",
            TypoCorrector.correctWithPresses(
                "가구", listOf("ㄱ", "ㅏ", "ㄱ", "ㅜ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "탭을",
            TypoCorrector.correctWithPresses(
                "탭을", listOf("ㅌ", "ㅐ", "ㅂ", "ㅇ", "ㅡ", "ㄹ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "폰을",
            TypoCorrector.correctWithPresses(
                "폰을", listOf("ㅍ", "ㅗ", "ㄴ", "ㅇ", "ㅡ", "ㄹ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "탭이",
            TypoCorrector.correctWithPresses(
                "탭이", listOf("ㅌ", "ㅐ", "ㅂ", "ㅇ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "폰은",
            TypoCorrector.correctWithPresses(
                "폰은", listOf("ㅍ", "ㅗ", "ㄴ", "ㅇ", "ㅡ", "ㄴ"), autoOnly = true, final = true
            )
        )
    }

    @Test
    fun conversationTypos216() {
        // 2026-12-23 저녁 대화 오타입니다. 면서점은
        // 맞춤법성 한 키 교환이라 자동 교체하지 않고
        // 추천 줄 후보로만 보여줍니다. 이거루다(이걸로다
        // 의도인지 확실하지 않음)와 키 기록 28개인
        // 실제적으로느누오프라이누더(24개 제한 초과)는
        // 그대로 둡니다.
        assertEquals(
            "서버에서 로그인",
            TypoCorrector.correctWithPresses(
                "서버이서ㅜ록인", listOf("ㅅ", "ㅓ", "ㅂ", "ㅓ", "ㅇ", "ㅣ", "ㅅ", "ㅓ", "ㅜ", "ㄹ", "ㅗ", "ㄱ", "ㅇ", "ㅣ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "정보는웹에서 정보",
            TypoCorrector.correctWithPresses(
                "정보느누웹이서ㅜ정보", listOf("ㅈ", "ㅓ", "ㅇ", "ㅂ", "ㅗ", "ㄴ", "ㅡ", "ㄴ", "ㅜ", "ㅇ", "ㅜ", "ㅔ", "ㅂ", "ㅇ", "ㅣ", "ㅅ", "ㅓ", "ㅜ", "ㅈ", "ㅓ", "ㅇ", "ㅂ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "들리는게",
            TypoCorrector.correctWithPresses(
                "들리늦게", listOf("ㄷ", "ㅡ", "ㄹ", "ㄹ", "ㅣ", "ㄴ", "ㅡ", "ㅈ", "ㄱ", "ㅔ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "좋지 않나",
            TypoCorrector.correctWithPresses(
                "좋지ㅡ않나", listOf("ㅈ", "ㅗ", "ㅎ", "ㅈ", "ㅣ", "ㅡ", "ㅇ", "ㅏ", "ㄴ", "ㅎ", "ㄴ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "온라인없고",
            TypoCorrector.correctWithPresses(
                "오라이느없고", listOf("ㅇ", "ㅗ", "ㄹ", "ㅏ", "ㅇ", "ㅣ", "ㄴ", "ㅡ", "ㅇ", "ㅓ", "ㅂ", "ㅅ", "ㄱ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "오프라인들어가지 않았는데",
            TypoCorrector.correctWithPresses(
                "오프라이느들어가지ㅡ않아ㅆㄴㄴ데", listOf("ㅇ", "ㅗ", "ㅍ", "ㅡ", "ㄹ", "ㅏ", "ㅇ", "ㅣ", "ㄴ", "ㅡ", "ㄷ", "ㅡ", "ㄹ", "ㅇ", "ㅓ", "ㄱ", "ㅏ", "ㅈ", "ㅣ", "ㅡ", "ㅇ", "ㅏ", "ㄴ", "ㅎ", "ㅇ", "ㅏ", "ㅅ", "ㅅ", "ㄴ", "ㄴ", "ㄷ", "ㅔ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "나오는것도",
            TypoCorrector.correctWithPresses(
                "나온느느것도", listOf("ㄴ", "ㅏ", "ㅇ", "ㅗ", "ㄴ", "ㄴ", "ㅡ", "ㄴ", "ㅡ", "ㄱ", "ㅓ", "ㅅ", "ㄷ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "웹에서 정보",
            TypoCorrector.correctWithPresses(
                "웹이서ㅜ정보", listOf("ㅇ", "ㅜ", "ㅔ", "ㅂ", "ㅇ", "ㅣ", "ㅅ", "ㅓ", "ㅜ", "ㅈ", "ㅓ", "ㅇ", "ㅂ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "정보는서버에서 로그인",
            TypoCorrector.correctWithPresses(
                "정보느누서버이서ㅜ로그인", listOf("ㅈ", "ㅓ", "ㅇ", "ㅂ", "ㅗ", "ㄴ", "ㅡ", "ㄴ", "ㅜ", "ㅅ", "ㅓ", "ㅂ", "ㅓ", "ㅇ", "ㅣ", "ㅅ", "ㅓ", "ㅜ", "ㄹ", "ㅗ", "ㄱ", "ㅡ", "ㅇ", "ㅣ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "오프라인없고",
            TypoCorrector.correctWithPresses(
                "오프라이느없고", listOf("ㅇ", "ㅗ", "ㅍ", "ㅡ", "ㄹ", "ㅏ", "ㅇ", "ㅣ", "ㄴ", "ㅡ", "ㅇ", "ㅓ", "ㅂ", "ㅅ", "ㄱ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "면서점",
            TypoCorrector.correctWithPresses(
                "면서점", listOf("ㅁ", "ㅓ", "ㅓ", "ㄴ", "ㅅ", "ㅓ", "ㅈ", "ㅓ", "ㅁ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "이거루다",
            TypoCorrector.correctWithPresses(
                "이거루다", listOf("ㅇ", "ㅣ", "ㄱ", "ㅓ", "ㄹ", "ㅜ", "ㄷ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "실제적으로느누오프라이누더",
            TypoCorrector.correctWithPresses(
                "실제적으로느누오프라이누더", listOf("ㅅ", "ㅣ", "ㄹ", "ㅈ", "ㅔ", "ㅈ", "ㅓ", "ㄱ", "ㅇ", "ㅡ", "ㄹ", "ㅗ", "ㄴ", "ㅡ", "ㄴ", "ㅜ", "ㅇ", "ㅗ", "ㅍ", "ㅡ", "ㄹ", "ㅏ", "ㅇ", "ㅣ", "ㄴ", "ㅜ", "ㄷ", "ㅓ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "면세점",
            TypoCorrector.correctWithPresses(
                "면서점", listOf("ㅁ", "ㅓ", "ㅓ", "ㄴ", "ㅅ", "ㅓ", "ㅈ", "ㅓ", "ㅁ"), autoOnly = false, final = false
            )
        )
        assertEquals(
            "이거루다",
            TypoCorrector.correctWithPresses(
                "이거루다", listOf("ㅇ", "ㅣ", "ㄱ", "ㅓ", "ㄹ", "ㅜ", "ㄷ", "ㅏ"), autoOnly = false, final = false
            )
        )
        // 제대로 친 말은 바뀌지 않습니다.
        assertEquals(
            "면세점",
            TypoCorrector.correctWithPresses(
                "면세점", listOf("ㅁ", "ㅓ", "ㅓ", "ㄴ", "ㅅ", "ㅔ", "ㅈ", "ㅓ", "ㅁ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "서버에서",
            TypoCorrector.correctWithPresses(
                "서버에서", listOf("ㅅ", "ㅓ", "ㅂ", "ㅓ", "ㅇ", "ㅔ", "ㅅ", "ㅓ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "로그인",
            TypoCorrector.correctWithPresses(
                "로그인", listOf("ㄹ", "ㅗ", "ㄱ", "ㅡ", "ㅇ", "ㅣ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "정보는",
            TypoCorrector.correctWithPresses(
                "정보는", listOf("ㅈ", "ㅓ", "ㅇ", "ㅂ", "ㅗ", "ㄴ", "ㅡ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "웹에서",
            TypoCorrector.correctWithPresses(
                "웹에서", listOf("ㅇ", "ㅜ", "ㅔ", "ㅂ", "ㅇ", "ㅔ", "ㅅ", "ㅓ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "웹",
            TypoCorrector.correctWithPresses(
                "웹", listOf("ㅇ", "ㅜ", "ㅔ", "ㅂ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "들리는게",
            TypoCorrector.correctWithPresses(
                "들리는게", listOf("ㄷ", "ㅡ", "ㄹ", "ㄹ", "ㅣ", "ㄴ", "ㅡ", "ㄴ", "ㄱ", "ㅔ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "좋지",
            TypoCorrector.correctWithPresses(
                "좋지", listOf("ㅈ", "ㅗ", "ㅎ", "ㅈ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "않나",
            TypoCorrector.correctWithPresses(
                "않나", listOf("ㅇ", "ㅏ", "ㄴ", "ㅎ", "ㄴ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "좋지않나",
            TypoCorrector.correctWithPresses(
                "좋지않나", listOf("ㅈ", "ㅗ", "ㅎ", "ㅈ", "ㅣ", "ㅇ", "ㅏ", "ㄴ", "ㅎ", "ㄴ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "온라인없고",
            TypoCorrector.correctWithPresses(
                "온라인없고", listOf("ㅇ", "ㅗ", "ㄴ", "ㄹ", "ㅏ", "ㅇ", "ㅣ", "ㄴ", "ㅇ", "ㅓ", "ㅂ", "ㅅ", "ㄱ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "없고",
            TypoCorrector.correctWithPresses(
                "없고", listOf("ㅇ", "ㅓ", "ㅂ", "ㅅ", "ㄱ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "들어가지",
            TypoCorrector.correctWithPresses(
                "들어가지", listOf("ㄷ", "ㅡ", "ㄹ", "ㅇ", "ㅓ", "ㄱ", "ㅏ", "ㅈ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "않았는데",
            TypoCorrector.correctWithPresses(
                "않았는데", listOf("ㅇ", "ㅏ", "ㄴ", "ㅎ", "ㅇ", "ㅏ", "ㅆ", "ㄴ", "ㅡ", "ㄴ", "ㄷ", "ㅔ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "실제로는",
            TypoCorrector.correctWithPresses(
                "실제로는", listOf("ㅅ", "ㅣ", "ㄹ", "ㅈ", "ㅔ", "ㄹ", "ㅗ", "ㄴ", "ㅡ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "실제적으로",
            TypoCorrector.correctWithPresses(
                "실제적으로", listOf("ㅅ", "ㅣ", "ㄹ", "ㅈ", "ㅔ", "ㅈ", "ㅓ", "ㄱ", "ㅇ", "ㅡ", "ㄹ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "나오는",
            TypoCorrector.correctWithPresses(
                "나오는", listOf("ㄴ", "ㅏ", "ㅇ", "ㅗ", "ㄴ", "ㅡ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "나오는것도",
            TypoCorrector.correctWithPresses(
                "나오는것도", listOf("ㄴ", "ㅏ", "ㅇ", "ㅗ", "ㄴ", "ㅡ", "ㄴ", "ㄱ", "ㅓ", "ㅅ", "ㄷ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "하루",
            TypoCorrector.correctWithPresses(
                "하루", listOf("ㅎ", "ㅏ", "ㄹ", "ㅜ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "마루",
            TypoCorrector.correctWithPresses(
                "마루", listOf("ㅁ", "ㅏ", "ㄹ", "ㅜ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "자루",
            TypoCorrector.correctWithPresses(
                "자루", listOf("ㅈ", "ㅏ", "ㄹ", "ㅜ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "가구",
            TypoCorrector.correctWithPresses(
                "가구", listOf("ㄱ", "ㅏ", "ㄱ", "ㅜ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "탭을",
            TypoCorrector.correctWithPresses(
                "탭을", listOf("ㅌ", "ㅐ", "ㅂ", "ㅇ", "ㅡ", "ㄹ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "폰을",
            TypoCorrector.correctWithPresses(
                "폰을", listOf("ㅍ", "ㅗ", "ㄴ", "ㅇ", "ㅡ", "ㄹ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "늦게",
            TypoCorrector.correctWithPresses(
                "늦게", listOf("ㄴ", "ㅡ", "ㅈ", "ㄱ", "ㅔ"), autoOnly = true, final = true
            )
        )
    }

    @Test
    fun backspaceAdjacentVowel217() {
        assertEquals(
            "확인",
            TypoCorrector.correctWithPresses(
                "확이니", listOf("ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "확인",
            TypoCorrector.correctWithPresses(
                "확이나", listOf("ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "확인",
            TypoCorrector.correctWithPresses(
                "확이느", listOf("ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ", "ㅡ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "확인",
            TypoCorrector.correctWithPresses(
                "확이누", listOf("ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ", "ㅜ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "확인",
            TypoCorrector.correctWithPresses(
                "확이너", listOf("ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ", "ㅓ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "확인",
            TypoCorrector.correctWithPresses(
                "확이네", listOf("ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ", "ㅔ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "수정",
            TypoCorrector.correctWithPresses(
                "수저아", listOf("ㅅ", "ㅜ", "ㅈ", "ㅓ", "ㅇ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "수정",
            TypoCorrector.correctWithPresses(
                "수저으", listOf("ㅅ", "ㅜ", "ㅈ", "ㅓ", "ㅇ", "ㅡ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "수정",
            TypoCorrector.correctWithPresses(
                "수저우", listOf("ㅅ", "ㅜ", "ㅈ", "ㅓ", "ㅇ", "ㅜ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "수정",
            TypoCorrector.correctWithPresses(
                "수저어", listOf("ㅅ", "ㅜ", "ㅈ", "ㅓ", "ㅇ", "ㅓ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "서버",
            TypoCorrector.correctWithPresses(
                "서벼", listOf("ㅅ", "ㅓ", "ㅂ", "ㅓ", "ㅓ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "해서",
            TypoCorrector.correctWithPresses(
                "해셔", listOf("ㅎ", "ㅐ", "ㅅ", "ㅓ", "ㅓ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "정보",
            TypoCorrector.correctWithPresses(
                "정봐", listOf("ㅈ", "ㅓ", "ㅇ", "ㅂ", "ㅗ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "정보",
            TypoCorrector.correctWithPresses(
                "정뵈", listOf("ㅈ", "ㅓ", "ㅇ", "ㅂ", "ㅗ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "키보드",
            TypoCorrector.correctWithPresses(
                "키보듸", listOf("ㅋ", "ㅣ", "ㅂ", "ㅗ", "ㄷ", "ㅡ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "키보드",
            TypoCorrector.correctWithPresses(
                "키보드ㅏ", listOf("ㅋ", "ㅣ", "ㅂ", "ㅗ", "ㄷ", "ㅡ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "온라인",
            TypoCorrector.correctWithPresses(
                "온라이니", listOf("ㅇ", "ㅗ", "ㄴ", "ㄹ", "ㅏ", "ㅇ", "ㅣ", "ㄴ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "면세점",
            TypoCorrector.correctWithPresses(
                "면세저마", listOf("ㅁ", "ㅓ", "ㅓ", "ㄴ", "ㅅ", "ㅔ", "ㅈ", "ㅓ", "ㅁ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "로그인",
            TypoCorrector.correctWithPresses(
                "로그이니", listOf("ㄹ", "ㅗ", "ㄱ", "ㅡ", "ㅇ", "ㅣ", "ㄴ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "학교",
            TypoCorrector.correctWithPresses(
                "하꾜ㅡ", listOf("ㅎ", "ㅏ", "ㄱ", "ㄱ", "ㅗ", "ㅗ", "ㅡ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "학교",
            TypoCorrector.correctWithPresses(
                "하꾜ㅓ", listOf("ㅎ", "ㅏ", "ㄱ", "ㄱ", "ㅗ", "ㅗ", "ㅓ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "맞는",
            TypoCorrector.correctWithPresses(
                "맞느느", listOf("ㅁ", "ㅏ", "ㅈ", "ㄴ", "ㅡ", "ㄴ", "ㅡ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "맞는",
            TypoCorrector.correctWithPresses(
                "맞느니", listOf("ㅁ", "ㅏ", "ㅈ", "ㄴ", "ㅡ", "ㄴ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "한글",
            TypoCorrector.correctWithPresses(
                "한그라", listOf("ㅎ", "ㅏ", "ㄴ", "ㄱ", "ㅡ", "ㄹ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "여행이",
            TypoCorrector.correctWithPresses(
                "여해이", listOf("ㅇ", "ㅓ", "ㅓ", "ㅎ", "ㅐ", "ㅇ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "자동에",
            TypoCorrector.correctWithPresses(
                "자도에", listOf("ㅈ", "ㅏ", "ㄷ", "ㅗ", "ㅇ", "ㅔ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "확인",
            TypoCorrector.correctWithPresses(
                "확이늬", listOf("ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ", "ㅡ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "확인",
            TypoCorrector.correctWithPresses(
                "확이나ㅣ", listOf("ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ", "ㅏ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "온라인",
            TypoCorrector.correctWithPresses(
                "온라이늬", listOf("ㅇ", "ㅗ", "ㄴ", "ㄹ", "ㅏ", "ㅇ", "ㅣ", "ㄴ", "ㅡ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "키보드",
            TypoCorrector.correctWithPresses(
                "키보듸ㅡ", listOf("ㅋ", "ㅣ", "ㅂ", "ㅗ", "ㄷ", "ㅡ", "ㅣ", "ㅡ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "찾아줘",
            TypoCorrector.correctWithPresses(
                "찾아줘ㅣㅡ", listOf("ㅊ", "ㅏ", "ㅈ", "ㅇ", "ㅏ", "ㅈ", "ㅜ", "ㅓ", "ㅣ", "ㅡ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "학교",
            TypoCorrector.correctWithPresses(
                "하꾜ㅢ", listOf("ㅎ", "ㅏ", "ㄱ", "ㄱ", "ㅗ", "ㅗ", "ㅡ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "키보드",
            TypoCorrector.correctWithPresses(
                "키보디", listOf("ㅋ", "ㅣ", "ㅂ", "ㅗ", "ㄷ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "확인수정",
            TypoCorrector.correctWithPresses(
                "확이니수정", listOf("ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ", "ㅣ", "ㅅ", "ㅜ", "ㅈ", "ㅓ", "ㅇ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "수저의",
            TypoCorrector.correctWithPresses(
                "수저의", listOf("ㅅ", "ㅜ", "ㅈ", "ㅓ", "ㅇ", "ㅡ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "수저에",
            TypoCorrector.correctWithPresses(
                "수저에", listOf("ㅅ", "ㅜ", "ㅈ", "ㅓ", "ㅇ", "ㅔ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "수저",
            TypoCorrector.correctWithPresses(
                "수저", listOf("ㅅ", "ㅜ", "ㅈ", "ㅓ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "학교에",
            TypoCorrector.correctWithPresses(
                "학교에", listOf("ㅎ", "ㅏ", "ㄱ", "ㄱ", "ㅗ", "ㅗ", "ㅇ", "ㅔ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "학교의",
            TypoCorrector.correctWithPresses(
                "학교의", listOf("ㅎ", "ㅏ", "ㄱ", "ㄱ", "ㅗ", "ㅗ", "ㅇ", "ㅡ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "플레이스",
            TypoCorrector.correctWithPresses(
                "플레이스", listOf("ㅍ", "ㅡ", "ㄹ", "ㄹ", "ㅔ", "ㅇ", "ㅣ", "ㅅ", "ㅡ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "회의",
            TypoCorrector.correctWithPresses(
                "회의", listOf("ㅎ", "ㅗ", "ㅣ", "ㅇ", "ㅡ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "정비",
            TypoCorrector.correctWithPresses(
                "정비", listOf("ㅈ", "ㅓ", "ㅇ", "ㅂ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "서비",
            TypoCorrector.correctWithPresses(
                "서비", listOf("ㅅ", "ㅓ", "ㅂ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "정부",
            TypoCorrector.correctWithPresses(
                "정부", listOf("ㅈ", "ㅓ", "ㅇ", "ㅂ", "ㅜ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "서부",
            TypoCorrector.correctWithPresses(
                "서부", listOf("ㅅ", "ㅓ", "ㅂ", "ㅜ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "찾아줘",
            TypoCorrector.correctWithPresses(
                "찾아줘", listOf("ㅊ", "ㅏ", "ㅈ", "ㅇ", "ㅏ", "ㅈ", "ㅜ", "ㅓ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "가나",
            TypoCorrector.correctWithPresses(
                "가나", listOf("ㄱ", "ㅏ", "ㄴ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "확인하는",
            TypoCorrector.correctWithPresses(
                "확인하는", listOf("ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ", "ㅎ", "ㅏ", "ㄴ", "ㅡ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "가져오면",
            TypoCorrector.correctWithPresses(
                "가져오면", listOf("ㄱ", "ㅏ", "ㅈ", "ㅓ", "ㅓ", "ㅇ", "ㅗ", "ㅁ", "ㅓ", "ㅓ", "ㄴ"), autoOnly = true, final = true
            )
        )
        // 2.18: 사전 어간+동사 어미 형태(만들고·오타나면·
        // 조합해서·확인하지 등)는 제대로 친 말로 보호하고,
        // 끝에 낱자나 근처 모음이 더 눌린 경우(조합해서ㅜ·
        // 오타나며누)는 어미 형태까지 떼어 내 고칩니다.
        assertEquals(
            "오타나면",
            TypoCorrector.correctWithPresses(
                "오타나면", listOf("ㅇ", "ㅗ", "ㅌ", "ㅏ", "ㄴ", "ㅏ", "ㅁ", "ㅓ", "ㅓ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "조합해서",
            TypoCorrector.correctWithPresses(
                "조합해서", listOf("ㅈ", "ㅗ", "ㅎ", "ㅏ", "ㅂ", "ㅎ", "ㅐ", "ㅅ", "ㅓ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "만들고",
            TypoCorrector.correctWithPresses(
                "만들고", listOf("ㅁ", "ㅏ", "ㄴ", "ㄷ", "ㅡ", "ㄹ", "ㄱ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "폴더만들고",
            TypoCorrector.correctWithPresses(
                "폴더만들고", listOf("ㅍ", "ㅗ", "ㄹ", "ㄷ", "ㅓ", "ㅁ", "ㅏ", "ㄴ", "ㄷ", "ㅡ", "ㄹ", "ㄱ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "확인하지",
            TypoCorrector.correctWithPresses(
                "확인하지", listOf("ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ", "ㅎ", "ㅏ", "ㅈ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "만들면",
            TypoCorrector.correctWithPresses(
                "만들면", listOf("ㅁ", "ㅏ", "ㄴ", "ㄷ", "ㅡ", "ㄹ", "ㅁ", "ㅓ", "ㅓ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "만들지만",
            TypoCorrector.correctWithPresses(
                "만들지만", listOf("ㅁ", "ㅏ", "ㄴ", "ㄷ", "ㅡ", "ㄹ", "ㅈ", "ㅣ", "ㅁ", "ㅏ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "정보라고",
            TypoCorrector.correctWithPresses(
                "정보라고", listOf("ㅈ", "ㅓ", "ㅇ", "ㅂ", "ㅗ", "ㄹ", "ㅏ", "ㄱ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "확인하면서",
            TypoCorrector.correctWithPresses(
                "확인하면서", listOf("ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ", "ㅎ", "ㅏ", "ㅁ", "ㅓ", "ㅓ", "ㄴ", "ㅅ", "ㅓ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "확인하거나",
            TypoCorrector.correctWithPresses(
                "확인하거나", listOf("ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ", "ㅎ", "ㅏ", "ㄱ", "ㅓ", "ㄴ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "확인하네요",
            TypoCorrector.correctWithPresses(
                "확인하네요", listOf("ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ", "ㅎ", "ㅏ", "ㄴ", "ㅔ", "ㅇ", "ㅗ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "확인하죠",
            TypoCorrector.correctWithPresses(
                "확인하죠", listOf("ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ", "ㅎ", "ㅏ", "ㅈ", "ㅗ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "만들군요",
            TypoCorrector.correctWithPresses(
                "만들군요", listOf("ㅁ", "ㅏ", "ㄴ", "ㄷ", "ㅡ", "ㄹ", "ㄱ", "ㅜ", "ㄴ", "ㅇ", "ㅗ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "확인하라고",
            TypoCorrector.correctWithPresses(
                "확인하라고", listOf("ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ", "ㅎ", "ㅏ", "ㄹ", "ㅏ", "ㄱ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "만들라고",
            TypoCorrector.correctWithPresses(
                "만들라고", listOf("ㅁ", "ㅏ", "ㄴ", "ㄷ", "ㅡ", "ㄹ", "ㄹ", "ㅏ", "ㄱ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "확인하도록",
            TypoCorrector.correctWithPresses(
                "확인하도록", listOf("ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ", "ㅎ", "ㅏ", "ㄷ", "ㅗ", "ㄹ", "ㅗ", "ㄱ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "만들도록",
            TypoCorrector.correctWithPresses(
                "만들도록", listOf("ㅁ", "ㅏ", "ㄴ", "ㄷ", "ㅡ", "ㄹ", "ㄷ", "ㅗ", "ㄹ", "ㅗ", "ㄱ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "확인하세요",
            TypoCorrector.correctWithPresses(
                "확인하세요", listOf("ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ", "ㅎ", "ㅏ", "ㅅ", "ㅔ", "ㅇ", "ㅗ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "만들네",
            TypoCorrector.correctWithPresses(
                "만들네", listOf("ㅁ", "ㅏ", "ㄴ", "ㄷ", "ㅡ", "ㄹ", "ㄴ", "ㅔ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "확인하네",
            TypoCorrector.correctWithPresses(
                "확인하네", listOf("ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ", "ㅎ", "ㅏ", "ㄴ", "ㅔ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "정보네",
            TypoCorrector.correctWithPresses(
                "정보네", listOf("ㅈ", "ㅓ", "ㅇ", "ㅂ", "ㅗ", "ㄴ", "ㅔ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "확인하군",
            TypoCorrector.correctWithPresses(
                "확인하군", listOf("ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ", "ㅎ", "ㅏ", "ㄱ", "ㅜ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "만들까요",
            TypoCorrector.correctWithPresses(
                "만들까요", listOf("ㅁ", "ㅏ", "ㄴ", "ㄷ", "ㅡ", "ㄹ", "ㄲ", "ㅏ", "ㅇ", "ㅗ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "알려",
            TypoCorrector.correctWithPresses(
                "알려", listOf("ㅇ", "ㅏ", "ㄹ", "ㄹ", "ㅓ", "ㅓ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "알려줘",
            TypoCorrector.correctWithPresses(
                "알려줘", listOf("ㅇ", "ㅏ", "ㄹ", "ㄹ", "ㅓ", "ㅓ", "ㅈ", "ㅜ", "ㅓ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "조합으로",
            TypoCorrector.correctWithPresses(
                "조합으로", listOf("ㅈ", "ㅗ", "ㅎ", "ㅏ", "ㅂ", "ㅇ", "ㅡ", "ㄹ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "폴더를",
            TypoCorrector.correctWithPresses(
                "폴더를", listOf("ㅍ", "ㅗ", "ㄹ", "ㄷ", "ㅓ", "ㄹ", "ㅡ", "ㄹ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "조합을",
            TypoCorrector.correctWithPresses(
                "조합을", listOf("ㅈ", "ㅗ", "ㅎ", "ㅏ", "ㅂ", "ㅇ", "ㅡ", "ㄹ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "학교서",
            TypoCorrector.correctWithPresses(
                "학교서", listOf("ㅎ", "ㅏ", "ㄱ", "ㄱ", "ㅗ", "ㅗ", "ㅅ", "ㅓ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "정보서",
            TypoCorrector.correctWithPresses(
                "정보서", listOf("ㅈ", "ㅓ", "ㅇ", "ㅂ", "ㅗ", "ㅅ", "ㅓ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "카보그",
            TypoCorrector.correctWithPresses(
                "카보그", listOf("ㅋ", "ㅏ", "ㅂ", "ㅗ", "ㄱ", "ㅡ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "조합해서",
            TypoCorrector.correctWithPresses(
                "조합해서ㅜ", listOf("ㅈ", "ㅗ", "ㅎ", "ㅏ", "ㅂ", "ㅎ", "ㅐ", "ㅅ", "ㅓ", "ㅜ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "만들고",
            TypoCorrector.correctWithPresses(
                "만들고ㅜ", listOf("ㅁ", "ㅏ", "ㄴ", "ㄷ", "ㅡ", "ㄹ", "ㄱ", "ㅗ", "ㅜ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "오타나면",
            TypoCorrector.correctWithPresses(
                "오타나며누", listOf("ㅇ", "ㅗ", "ㅌ", "ㅏ", "ㄴ", "ㅏ", "ㅁ", "ㅓ", "ㅓ", "ㄴ", "ㅜ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "키보드에서",
            TypoCorrector.correctWithPresses(
                "카보그에서", listOf("ㅋ", "ㅏ", "ㅂ", "ㅗ", "ㄱ", "ㅡ", "ㅇ", "ㅔ", "ㅅ", "ㅓ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "것으로",
            TypoCorrector.correctWithPresses(
                "것으오ㅜ", listOf("ㄱ", "ㅓ", "ㅅ", "ㅇ", "ㅡ", "ㅇ", "ㅗ", "ㅜ"), autoOnly = true, final = true
            )
        )
    }

    @Test
    fun backspaceAndSpaceNearGuard219() {
        fun check(expected: String, vararg keys: String) {
            var word = ""
            val presses = keys.toList()
            for (k in presses) word = HangulComposer.append(word, k)
            assertEquals(
                expected,
                TypoCorrector.correctWithPresses(
                    word, presses, autoOnly = true, final = true
                )
            )
        }
        // 생기게ㅜ업그레이드 -> 생기게 업그레이드 (스페이스 옆 ㅜ·ㅡ·ㅠ·ㅢ)
        val ug = arrayOf("ㅇ", "ㅓ", "ㅂ", "ㄱ", "ㅡ", "ㄹ", "ㅔ", "ㅇ", "ㅣ", "ㄷ", "ㅡ")
        check("생기게 업그레이드", "ㅅ", "ㅐ", "ㅇ", "ㄱ", "ㅣ", "ㄱ", "ㅔ", "ㅜ", *ug)
        check("생기게 업그레이드", "ㅅ", "ㅐ", "ㅇ", "ㄱ", "ㅣ", "ㄱ", "ㅔ", "ㅡ", *ug)
        check("생기게 업그레이드", "ㅅ", "ㅐ", "ㅇ", "ㄱ", "ㅣ", "ㄱ", "ㅔ", "ㅜ", "ㅜ", *ug)
        check("생기게 업그레이드", "ㅅ", "ㅐ", "ㅇ", "ㄱ", "ㅣ", "ㄱ", "ㅔ", "ㅡ", "ㅣ", *ug)
        check(
            "생기게 했습니다",
            "ㅅ", "ㅐ", "ㅇ", "ㄱ", "ㅣ", "ㄱ", "ㅔ", "ㅜ",
            "ㅎ", "ㅐ", "ㅆ", "ㅅ", "ㅡ", "ㅂ", "ㄴ", "ㅣ", "ㄷ", "ㅏ"
        )
        check(
            "사용자 편의성",
            "ㅅ", "ㅏ", "ㅇ", "ㅗ", "ㅗ", "ㅇ", "ㅈ", "ㅏ", "ㅜ",
            "ㅍ", "ㅓ", "ㅓ", "ㄴ", "ㅇ", "ㅡ", "ㅣ", "ㅅ", "ㅓ", "ㅇ"
        )
        // 스페이스 ㅜ·ㅡ가 앞 음절 받침을 데려간 모양
        check("우선신세계", "ㅇ", "ㅜ", "ㅅ", "ㅓ", "ㄴ", "ㅜ", "ㅅ", "ㅣ", "ㄴ", "ㅅ", "ㅔ", "ㄱ", "ㅖ")
        check("우선신세계", "ㅇ", "ㅜ", "ㅅ", "ㅓ", "ㄴ", "ㅡ", "ㅅ", "ㅣ", "ㄴ", "ㅅ", "ㅔ", "ㄱ", "ㅖ")
        check("우선 신세계", "ㅇ", "ㅜ", "ㅅ", "ㅓ", "ㄴ", "ㅜ", "ㅜ", "ㅅ", "ㅣ", "ㄴ", "ㅅ", "ㅔ", "ㄱ", "ㅖ")
        check(
            "사전업데이트",
            "ㅅ", "ㅏ", "ㅈ", "ㅓ", "ㄴ", "ㅜ",
            "ㅇ", "ㅓ", "ㅂ", "ㄷ", "ㅔ", "ㅇ", "ㅣ", "ㅌ", "ㅡ"
        )
        check("적용업그레이드", "ㅈ", "ㅓ", "ㄱ", "ㅇ", "ㅗ", "ㅗ", "ㅇ", "ㅜ", *ug)
        check("확인수정", "ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ", "ㅜ", "ㅅ", "ㅜ", "ㅈ", "ㅓ", "ㅇ")
        check("연결확인", "ㅇ", "ㅓ", "ㅓ", "ㄴ", "ㄱ", "ㅓ", "ㅓ", "ㄹ", "ㅜ", "ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ")
        check("수정후 확인", "ㅅ", "ㅜ", "ㅈ", "ㅓ", "ㅇ", "ㅎ", "ㅜ", "ㅜ", "ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ")
        // 인접 자음(ㄷ↔ㅇ)·모음(ㅣ↔ㅔ)·첫 자음(ㅈ↔ㅂ) 교환
        check("업데이트", "ㅇ", "ㅓ", "ㅂ", "ㄷ", "ㅔ", "ㄷ", "ㅣ", "ㅌ", "ㅡ")
        check("면세점이라더", "ㅁ", "ㅓ", "ㅓ", "ㄴ", "ㅅ", "ㅣ", "ㅈ", "ㅓ", "ㅁ", "ㅇ", "ㅣ", "ㄹ", "ㅏ", "ㄷ", "ㅓ")
        check("봐야하면", "ㅈ", "ㅗ", "ㅏ", "ㅇ", "ㅏ", "ㅏ", "ㅎ", "ㅏ", "ㅁ", "ㅓ", "ㅓ", "ㄴ")
        // 겹받침 뒤 같은 자음 두 번: 줅게 -> 줄게
        check("줄게", "ㅈ", "ㅜ", "ㄹ", "ㄱ", "ㄱ", "ㅔ")
        check("어떻게", "ㅇ", "ㅓ", "ㄷ", "ㅓ", "ㅎ", "ㄱ", "ㅔ")
        check("온라인", "ㅇ", "ㅗ", "ㄹ", "ㅏ", "ㅇ", "ㅣ", "ㄴ")
        check("내역을", "ㄴ", "ㅐ", "ㅇ", "ㅓ", "ㅓ", "ㄱ", "ㅣ", "ㅇ", "ㅡ", "ㄹ")
        // 백스페이스 근처 모음 확장(ㅖ·ㅐ·ㅗ)과 밀린 ㄴ 받침
        check("확인", "ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ", "ㅔ", "ㅔ")
        check("확인", "ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ", "ㅐ")
        check("확인", "ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ", "ㅗ")
        check("우선", "ㅇ", "ㅜ", "ㅅ", "ㅓ", "ㄴ", "ㅜ")
    }

    @Test
    fun normalFormsProtected219() {
        fun check(expected: String, vararg keys: String) {
            var word = ""
            val presses = keys.toList()
            for (k in presses) word = HangulComposer.append(word, k)
            assertEquals(
                expected,
                TypoCorrector.correctWithPresses(
                    word, presses, autoOnly = true, final = true
                )
            )
        }
        // 과치환 방지: 제대로 친 말은 그대로
        check("생기게", "ㅅ", "ㅐ", "ㅇ", "ㄱ", "ㅣ", "ㄱ", "ㅔ")
        check("신세계", "ㅅ", "ㅣ", "ㄴ", "ㅅ", "ㅔ", "ㄱ", "ㅖ")
        check("적용", "ㅈ", "ㅓ", "ㄱ", "ㅇ", "ㅗ", "ㅗ", "ㅇ")
        check("됩니다", "ㄷ", "ㅗ", "ㅣ", "ㅂ", "ㄴ", "ㅣ", "ㄷ", "ㅏ")
        check("줄게", "ㅈ", "ㅜ", "ㄹ", "ㄱ", "ㅔ")
        check("봐야하면", "ㅂ", "ㅗ", "ㅏ", "ㅇ", "ㅏ", "ㅏ", "ㅎ", "ㅏ", "ㅁ", "ㅓ", "ㅓ", "ㄴ")
        check("면세점이라더", "ㅁ", "ㅓ", "ㅓ", "ㄴ", "ㅅ", "ㅔ", "ㅈ", "ㅓ", "ㅁ", "ㅇ", "ㅣ", "ㄹ", "ㅏ", "ㄷ", "ㅓ")
        // 사전 말 두 개·조사 형태·한 글자 받침과 다음 음절이 겹쳐도 유지
        check("가구", "ㄱ", "ㅏ", "ㄱ", "ㅜ")
        check("축구", "ㅊ", "ㅜ", "ㄱ", "ㄱ", "ㅜ")
        check("친구", "ㅊ", "ㅣ", "ㄴ", "ㄱ", "ㅜ")
        check("나무", "ㄴ", "ㅏ", "ㅁ", "ㅜ")
        check("고구마", "ㄱ", "ㅗ", "ㄱ", "ㅜ", "ㅁ", "ㅏ")
        check("매우", "ㅁ", "ㅐ", "ㅇ", "ㅜ")
        check("이유", "ㅇ", "ㅣ", "ㅇ", "ㅜ", "ㅜ")
        check("자주", "ㅈ", "ㅏ", "ㅈ", "ㅜ")
        check("주의", "ㅈ", "ㅜ", "ㅇ", "ㅡ", "ㅣ")
        check("한국", "ㅎ", "ㅏ", "ㄴ", "ㄱ", "ㅜ", "ㄱ")
        check("한두", "ㅎ", "ㅏ", "ㄴ", "ㄷ", "ㅜ")
        check("안주", "ㅇ", "ㅏ", "ㄴ", "ㅈ", "ㅜ")
        check("연결", "ㅇ", "ㅓ", "ㅓ", "ㄴ", "ㄱ", "ㅓ", "ㅓ", "ㄹ")
        check("확인", "ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ")
        check("수정", "ㅅ", "ㅜ", "ㅈ", "ㅓ", "ㅇ")
        check("친구들", "ㅊ", "ㅣ", "ㄴ", "ㄱ", "ㅜ", "ㄷ", "ㅡ", "ㄹ")
        // 받침 뒤 같은 자음 두 번(쌍자음 초성으로 합쳐진 입력)이 원래 말로 돌아옴
        check("있다", "ㅇ", "ㅣ", "ㅆ", "ㄷ", "ㅏ")
        check("없다", "ㅇ", "ㅓ", "ㅂ", "ㅅ", "ㄷ", "ㅏ")
        check("있었다", "ㅇ", "ㅣ", "ㅆ", "ㅇ", "ㅓ", "ㅆ", "ㄷ", "ㅏ")
        check("없었다", "ㅇ", "ㅓ", "ㅂ", "ㅅ", "ㅇ", "ㅓ", "ㅆ", "ㄷ", "ㅏ")
        check("받다", "ㅂ", "ㅏ", "ㄷ", "ㄷ", "ㅏ")
        check("먹고", "ㅁ", "ㅓ", "ㄱ", "ㄱ", "ㅗ")
        check("먹게", "ㅁ", "ㅓ", "ㄱ", "ㄱ", "ㅔ")
        check("죽고", "ㅈ", "ㅜ", "ㄱ", "ㄱ", "ㅗ")
        check("죽게", "ㅈ", "ㅜ", "ㄱ", "ㄱ", "ㅔ")
        check("학과", "ㅎ", "ㅏ", "ㄱ", "ㄱ", "ㅗ", "ㅏ")
        check("학기", "ㅎ", "ㅏ", "ㄱ", "ㄱ", "ㅣ")
        check("국기", "ㄱ", "ㅜ", "ㄱ", "ㄱ", "ㅣ")
        check("각국", "ㄱ", "ㅏ", "ㄱ", "ㄱ", "ㅜ", "ㄱ")
        check("식구", "ㅅ", "ㅣ", "ㄱ", "ㄱ", "ㅜ")
        check("식구들", "ㅅ", "ㅣ", "ㄱ", "ㄱ", "ㅜ", "ㄷ", "ㅡ", "ㄹ")
        check("식기", "ㅅ", "ㅣ", "ㄱ", "ㄱ", "ㅣ")
        check("목격", "ㅁ", "ㅗ", "ㄱ", "ㄱ", "ㅓ", "ㅓ", "ㄱ")
        check("직급", "ㅈ", "ㅣ", "ㄱ", "ㄱ", "ㅡ", "ㅂ")
        check("작가", "ㅈ", "ㅏ", "ㄱ", "ㄱ", "ㅏ")
        check("작고", "ㅈ", "ㅏ", "ㄱ", "ㄱ", "ㅗ")
        check("걷다", "ㄱ", "ㅓ", "ㄷ", "ㄷ", "ㅏ")
        check("믿다", "ㅁ", "ㅣ", "ㄷ", "ㄷ", "ㅏ")
        check("듣다", "ㄷ", "ㅡ", "ㄷ", "ㄷ", "ㅏ")
        check("얻다", "ㅇ", "ㅓ", "ㄷ", "ㄷ", "ㅏ")
        check("맞지", "ㅁ", "ㅏ", "ㅈ", "ㅈ", "ㅣ")
        check("찾지", "ㅊ", "ㅏ", "ㅈ", "ㅈ", "ㅣ")
        check("늦지", "ㄴ", "ㅡ", "ㅈ", "ㅈ", "ㅣ")
        check("낮지", "ㄴ", "ㅏ", "ㅈ", "ㅈ", "ㅣ")
        check("젖지", "ㅈ", "ㅓ", "ㅈ", "ㅈ", "ㅣ")
        check("잊지", "ㅇ", "ㅣ", "ㅈ", "ㅈ", "ㅣ")
        check("얻고", "ㅇ", "ㅓ", "ㄷ", "ㄱ", "ㅗ")
        check("얻지", "ㅇ", "ㅓ", "ㄷ", "ㅈ", "ㅣ")
        check("받고", "ㅂ", "ㅏ", "ㄷ", "ㄱ", "ㅗ")
        check("받게", "ㅂ", "ㅏ", "ㄷ", "ㄱ", "ㅔ")
        check("받지", "ㅂ", "ㅏ", "ㄷ", "ㅈ", "ㅣ")
        check("받아", "ㅂ", "ㅏ", "ㄷ", "ㅇ", "ㅏ")
        check("닫게", "ㄷ", "ㅏ", "ㄷ", "ㄱ", "ㅔ")
        check("듣지", "ㄷ", "ㅡ", "ㄷ", "ㅈ", "ㅣ")
        check("낮다", "ㄴ", "ㅏ", "ㅈ", "ㄷ", "ㅏ")
        check("잊다", "ㅇ", "ㅣ", "ㅈ", "ㄷ", "ㅏ")
        check("맑다", "ㅁ", "ㅏ", "ㄹ", "ㄱ", "ㄷ", "ㅏ")
        check("결과", "ㄱ", "ㅓ", "ㅓ", "ㄹ", "ㄱ", "ㅗ", "ㅏ")
        check("들어", "ㄷ", "ㅡ", "ㄹ", "ㅇ", "ㅓ")
        check("사용해", "ㅅ", "ㅏ", "ㅇ", "ㅗ", "ㅗ", "ㅇ", "ㅎ", "ㅐ")
        check("같으면", "ㄱ", "ㅏ", "ㅌ", "ㅇ", "ㅡ", "ㅁ", "ㅓ", "ㅓ", "ㄴ")
        check("국내", "ㄱ", "ㅜ", "ㄱ", "ㄴ", "ㅐ")
    }

    // ---- Issue #1: 터치 좌표 기반 인접 키(자음·모음) 교정 ----
    // touches는 pressHistory와 같은 길이이고, 누른 키 안의 터치 위치를
    // KeyGeometry 8칸 좌표계로 옮긴 값입니다. 좌표가 없는 자리는 null.

    @Test
    fun touchNearKeyBoundaryCorrectsConsonantTypos() {
        // ㅂ(0..1, 1..2)의 오른쪽 경계를 눌러 ㅈ 대신 ㅂ이 들어간 '수벙'
        val sujeongPresses = listOf("ㅅ", "ㅜ", "ㅂ", "ㅓ", "ㅇ")
        val sujeongTouches = listOf<Pair<Float, Float>?>(
            null, null, 0.96f to 1.5f, null, null
        )
        assertEquals(
            "수정",
            TypoCorrector.correctTouchOnly("수벙", sujeongPresses, sujeongTouches)
        )
        assertEquals(
            "수정",
            TypoCorrector.correctWithPresses(
                "수벙", sujeongPresses, autoOnly = true, final = true,
                touches = sujeongTouches
            )
        )
        // ㄷ(2..3, 1..2)의 아래 경계를 눌러 ㅇ 대신 ㄷ이 들어간 '뎐결'
        val yeongyeolPresses =
            listOf("ㄷ", "ㅕ", "ㄴ", "ㄱ", "ㅕ", "ㄹ")
        val yeongyeolTouches = listOf<Pair<Float, Float>?>(
            2.5f to 1.97f, null, null, null, null, null
        )
        assertEquals(
            "연결",
            TypoCorrector.correctTouchOnly(
                "뎐결", yeongyeolPresses, yeongyeolTouches
            )
        )
        assertEquals(
            "연결",
            TypoCorrector.correctWithPresses(
                "뎐결", yeongyeolPresses, autoOnly = true, final = true,
                touches = yeongyeolTouches
            )
        )
        // ㅋ(0.5..1.5, 3..4)의 오른쪽 경계를 눌러 ㅌ 대신 ㅋ이 들어간 '코큰'
        val tokenPresses = listOf("ㅋ", "ㅗ", "ㅋ", "ㅡ", "ㄴ")
        val tokenTouches = listOf<Pair<Float, Float>?>(
            1.45f to 3.5f, null, null, null, null
        )
        assertEquals(
            "토큰",
            TypoCorrector.correctTouchOnly("코큰", tokenPresses, tokenTouches)
        )
        // ㅇ(2..3, 2..3)의 왼쪽 경계를 눌러 ㄴ 대신 ㅇ이 들어간 '사징'
        val sajinPresses = listOf("ㅅ", "ㅏ", "ㅈ", "ㅣ", "ㅇ")
        val sajinTouches = listOf<Pair<Float, Float>?>(
            null, null, null, null, 2.05f to 2.5f
        )
        assertEquals(
            "사진",
            TypoCorrector.correctTouchOnly("사징", sajinPresses, sajinTouches)
        )
        // ㅅ(4..5, 1..2)의 왼쪽 경계를 눌러 받침 ㄱ 대신 ㅅ이 들어간 '가좃'
        val gajokPresses = listOf("ㄱ", "ㅏ", "ㅈ", "ㅗ", "ㅅ")
        val gajokTouches = listOf<Pair<Float, Float>?>(
            null, null, null, null, 4.05f to 1.5f
        )
        assertEquals(
            "가족",
            TypoCorrector.correctTouchOnly("가좃", gajokPresses, gajokTouches)
        )
        // 첫 자음 ㄱ/ㅅ 오타: '가람'의 ㄱ 오른쪽 끝을 누르면 ㅅ 후보 -> '사람'
        // (보통 단어라 shouldAutoCorrect 밖이므로 correctTouchOnly 경로)
        val garamPresses = listOf("ㄱ", "ㅏ", "ㄹ", "ㅏ", "ㅁ")
        val garamTouches = listOf<Pair<Float, Float>?>(
            3.97f to 1.5f, null, null, null, null
        )
        assertEquals(
            "사람",
            TypoCorrector.correctTouchOnly("가람", garamPresses, garamTouches)
        )
    }

    @Test
    fun touchNearKeyBoundaryCorrectsVowelTypos() {
        // ㅏ(6..7, 2..3)의 왼쪽 경계를 눌러 ㅓ 대신 ㅏ가 들어간 '수장'
        val presses = listOf("ㅅ", "ㅜ", "ㅈ", "ㅏ", "ㅇ")
        val touches = listOf<Pair<Float, Float>?>(
            null, null, null, 6.05f to 2.5f, null
        )
        assertEquals(
            "수정",
            TypoCorrector.correctTouchOnly("수장", presses, touches)
        )
        assertEquals(
            "수정",
            TypoCorrector.correctWithPresses(
                "수장", presses, autoOnly = true, final = true,
                touches = touches
            )
        )
        // 추천 줄 계산(autoOnly=false)에서도 같은 후보를 돌려줍니다.
        assertEquals(
            "수정",
            TypoCorrector.correctWithPresses(
                "수장", presses, autoOnly = false, final = false,
                touches = touches
            )
        )
    }

    @Test
    fun touchCorrectionIsConservative() {
        // 키 한가운데를 누르면 이웃 후보가 없어 그대로 둡니다.
        val subeongPresses = listOf("ㅅ", "ㅜ", "ㅂ", "ㅓ", "ㅇ")
        val centerTouches = listOf<Pair<Float, Float>?>(
            null, null, 0.5f to 1.5f, null, null
        )
        assertEquals(
            "수벙",
            TypoCorrector.correctTouchOnly("수벙", subeongPresses, centerTouches)
        )
        // 이미 사전에 있는 제대로 친 말은 키 경계를 눌러도 바뀌지 않습니다.
        // '시안'의 ㅏ 오른쪽 끝은 옆 ㅣ(시인)를 가리키지만 원래 말을 지킵니다.
        val sianPresses = listOf("ㅅ", "ㅣ", "ㅇ", "ㅏ", "ㄴ")
        val sianTouches = listOf<Pair<Float, Float>?>(
            null, null, null, 6.96f to 2.5f, null
        )
        assertEquals(
            "시안",
            TypoCorrector.correctTouchOnly("시안", sianPresses, sianTouches)
        )
        assertEquals(
            "시안",
            TypoCorrector.correctWithPresses(
                "시안", sianPresses, autoOnly = true, final = true,
                touches = sianTouches
            )
        )
        // 터치 좌표가 없으면 좌표 기반 교정은 하지 않습니다.
        assertEquals(
            "수벙",
            TypoCorrector.correctTouchOnly("수벙", subeongPresses, null)
        )
        // 좌표 길이가 키 기록과 다르면 무시합니다.
        assertEquals(
            "수벙",
            TypoCorrector.correctTouchOnly(
                "수벙", subeongPresses, listOf(0.96f to 1.5f)
            )
        )
    }

    @Test
    fun conversationTypos219() {
        // 2026-12-26 대화 오타: 맨트·무로ㅓ·버꿀건·앇는거야.
        // 맞춤법성 오타는 추천 줄에서만, 낱자 섞인
        // 무로ㅓ만 자동으로도 고칩니다. 제대로 친
        // 멘트·무료·바꿀건·있는거야·맨처음 등은 그대로입니다.
        assertEquals(
            "멘트",
            TypoCorrector.correctWithPresses(
                "맨트", listOf("ㅁ", "ㅐ", "ㄴ", "ㅌ", "ㅡ"), autoOnly = false, final = true
            )
        )
        assertEquals(
            "맨트",
            TypoCorrector.correctWithPresses(
                "맨트", listOf("ㅁ", "ㅐ", "ㄴ", "ㅌ", "ㅡ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "바꿀건",
            TypoCorrector.correctWithPresses(
                "버꿀건", listOf("ㅂ", "ㅓ", "ㄱ", "ㄱ", "ㅜ", "ㄹ", "ㄱ", "ㅓ", "ㄴ"), autoOnly = false, final = true
            )
        )
        assertEquals(
            "버꿀건",
            TypoCorrector.correctWithPresses(
                "버꿀건", listOf("ㅂ", "ㅓ", "ㄱ", "ㄱ", "ㅜ", "ㄹ", "ㄱ", "ㅓ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "있는거야",
            TypoCorrector.correctWithPresses(
                "앇는거야", listOf("ㅇ", "ㅏ", "ㄱ", "ㅅ", "ㄴ", "ㅡ", "ㄴ", "ㄱ", "ㅓ", "ㅇ", "ㅏ", "ㅏ"), autoOnly = false, final = true
            )
        )
        assertEquals(
            "앇는거야",
            TypoCorrector.correctWithPresses(
                "앇는거야", listOf("ㅇ", "ㅏ", "ㄱ", "ㅅ", "ㄴ", "ㅡ", "ㄴ", "ㄱ", "ㅓ", "ㅇ", "ㅏ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "무료",
            TypoCorrector.correctWithPresses(
                "무로ㅓ", listOf("ㅁ", "ㅜ", "ㄹ", "ㅗ", "ㅓ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "무료",
            TypoCorrector.correctWithPresses(
                "무로ㅓ", listOf("ㅁ", "ㅜ", "ㄹ", "ㅗ", "ㅓ"), autoOnly = false, final = true
            )
        )
        assertEquals(
            "멘트",
            TypoCorrector.correctWithPresses(
                "멘트", listOf("ㅁ", "ㅔ", "ㄴ", "ㅌ", "ㅡ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "멘트",
            TypoCorrector.correctWithPresses(
                "멘트", listOf("ㅁ", "ㅔ", "ㄴ", "ㅌ", "ㅡ"), autoOnly = false, final = true
            )
        )
        assertEquals(
            "무료",
            TypoCorrector.correctWithPresses(
                "무료", listOf("ㅁ", "ㅜ", "ㄹ", "ㅗ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "무료",
            TypoCorrector.correctWithPresses(
                "무료", listOf("ㅁ", "ㅜ", "ㄹ", "ㅗ", "ㅗ"), autoOnly = false, final = true
            )
        )
        assertEquals(
            "바꿀건",
            TypoCorrector.correctWithPresses(
                "바꿀건", listOf("ㅂ", "ㅏ", "ㄱ", "ㄱ", "ㅜ", "ㄹ", "ㄱ", "ㅓ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "바꿀건",
            TypoCorrector.correctWithPresses(
                "바꿀건", listOf("ㅂ", "ㅏ", "ㄱ", "ㄱ", "ㅜ", "ㄹ", "ㄱ", "ㅓ", "ㄴ"), autoOnly = false, final = true
            )
        )
        assertEquals(
            "있는거야",
            TypoCorrector.correctWithPresses(
                "있는거야", listOf("ㅇ", "ㅣ", "ㅅ", "ㅅ", "ㄴ", "ㅡ", "ㄴ", "ㄱ", "ㅓ", "ㅇ", "ㅏ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "있는거야",
            TypoCorrector.correctWithPresses(
                "있는거야", listOf("ㅇ", "ㅣ", "ㅅ", "ㅅ", "ㄴ", "ㅡ", "ㄴ", "ㄱ", "ㅓ", "ㅇ", "ㅏ", "ㅏ"), autoOnly = false, final = true
            )
        )
        assertEquals(
            "있는건",
            TypoCorrector.correctWithPresses(
                "있는건", listOf("ㅇ", "ㅣ", "ㅅ", "ㅅ", "ㄴ", "ㅡ", "ㄴ", "ㄱ", "ㅓ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "맨손",
            TypoCorrector.correctWithPresses(
                "맨손", listOf("ㅁ", "ㅐ", "ㄴ", "ㅅ", "ㅗ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "맨날",
            TypoCorrector.correctWithPresses(
                "맨날", listOf("ㅁ", "ㅐ", "ㄴ", "ㄴ", "ㅏ", "ㄹ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "맨처음",
            TypoCorrector.correctWithPresses(
                "맨처음", listOf("ㅁ", "ㅐ", "ㄴ", "ㅊ", "ㅓ", "ㅇ", "ㅡ", "ㅁ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "맨몸",
            TypoCorrector.correctWithPresses(
                "맨몸", listOf("ㅁ", "ㅐ", "ㄴ", "ㅁ", "ㅗ", "ㅁ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "맨입",
            TypoCorrector.correctWithPresses(
                "맨입", listOf("ㅁ", "ㅐ", "ㄴ", "ㅇ", "ㅣ", "ㅂ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "맨발",
            TypoCorrector.correctWithPresses(
                "맨발", listOf("ㅁ", "ㅐ", "ㄴ", "ㅂ", "ㅏ", "ㄹ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "무료로",
            TypoCorrector.correctWithPresses(
                "무료로", listOf("ㅁ", "ㅜ", "ㄹ", "ㅗ", "ㅗ", "ㄹ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "무료인",
            TypoCorrector.correctWithPresses(
                "무료인", listOf("ㅁ", "ㅜ", "ㄹ", "ㅗ", "ㅗ", "ㅇ", "ㅣ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "무료를",
            TypoCorrector.correctWithPresses(
                "무료를", listOf("ㅁ", "ㅜ", "ㄹ", "ㅗ", "ㅗ", "ㄹ", "ㅡ", "ㄹ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "무료입니다",
            TypoCorrector.correctWithPresses(
                "무료입니다", listOf("ㅁ", "ㅜ", "ㄹ", "ㅗ", "ㅗ", "ㅇ", "ㅣ", "ㅂ", "ㄴ", "ㅣ", "ㄷ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "멘트와",
            TypoCorrector.correctWithPresses(
                "멘트와", listOf("ㅁ", "ㅔ", "ㄴ", "ㅌ", "ㅡ", "ㅇ", "ㅗ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "멘트를",
            TypoCorrector.correctWithPresses(
                "멘트를", listOf("ㅁ", "ㅔ", "ㄴ", "ㅌ", "ㅡ", "ㄹ", "ㅡ", "ㄹ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "바꿀게",
            TypoCorrector.correctWithPresses(
                "바꿀게", listOf("ㅂ", "ㅏ", "ㄱ", "ㄱ", "ㅜ", "ㄹ", "ㄱ", "ㅔ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "바꿀까",
            TypoCorrector.correctWithPresses(
                "바꿀까", listOf("ㅂ", "ㅏ", "ㄱ", "ㄱ", "ㅜ", "ㄹ", "ㄱ", "ㄱ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "바꿀수",
            TypoCorrector.correctWithPresses(
                "바꿀수", listOf("ㅂ", "ㅏ", "ㄱ", "ㄱ", "ㅜ", "ㄹ", "ㅅ", "ㅜ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "없는거야",
            TypoCorrector.correctWithPresses(
                "없는거야", listOf("ㅇ", "ㅓ", "ㅂ", "ㅅ", "ㄴ", "ㅡ", "ㄴ", "ㄱ", "ㅓ", "ㅇ", "ㅏ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "없는건",
            TypoCorrector.correctWithPresses(
                "없는건", listOf("ㅇ", "ㅓ", "ㅂ", "ㅅ", "ㄴ", "ㅡ", "ㄴ", "ㄱ", "ㅓ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "무로",
            TypoCorrector.correctWithPresses(
                "무로", listOf("ㅁ", "ㅜ", "ㄹ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertTrue(TypoCorrector.completions("멘").contains("멘트"))
        assertTrue(TypoCorrector.completions("무").contains("무료"))
    }

    @Test
    fun conversationTypos222() {
        // 2026-12-27 대화 오타와 이전에 다음 빌드 대상으로
        // 기록된 산청하자·아려주고입니다. 낱자 섞임·옆 키·
        // 키 하나 더 눌림·받침 빠짐이라 자동 교정하고,
        // 제대로 친 말은 그대로 둡니다. 신청하자·점을은
        // 2.21에서 신청여자·저마을로 바뀌던 말입니다.
        assertEquals(
            "이거",
            TypoCorrector.correctWithPresses(
                "이거ㅜ", listOf("ㅇ", "ㅣ", "ㄱ", "ㅓ", "ㅜ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "적용하는것이",
            TypoCorrector.correctWithPresses(
                "적용하느느것이", listOf("ㅈ", "ㅓ", "ㄱ", "ㅇ", "ㅗ", "ㅗ", "ㅇ", "ㅎ", "ㅏ", "ㄴ", "ㅡ", "ㄴ", "ㅡ", "ㄱ", "ㅓ", "ㅅ", "ㅇ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "점을",
            TypoCorrector.correctWithPresses(
                "점으르", listOf("ㅈ", "ㅓ", "ㅁ", "ㅇ", "ㅡ", "ㄹ", "ㅡ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "어떻게 적용하면",
            TypoCorrector.correctWithPresses(
                "어떻게ㅡ적용하먼", listOf("ㅇ", "ㅓ", "ㄷ", "ㄷ", "ㅓ", "ㅎ", "ㄱ", "ㅔ", "ㅡ", "ㅈ", "ㅓ", "ㄱ", "ㅇ", "ㅗ", "ㅗ", "ㅇ", "ㅎ", "ㅏ", "ㅁ", "ㅓ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "신청하자",
            TypoCorrector.correctWithPresses(
                "산청하자", listOf("ㅅ", "ㅏ", "ㄴ", "ㅊ", "ㅓ", "ㅇ", "ㅎ", "ㅏ", "ㅈ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "알려주고",
            TypoCorrector.correctWithPresses(
                "아려주고", listOf("ㅇ", "ㅏ", "ㄹ", "ㅓ", "ㅓ", "ㅈ", "ㅜ", "ㄱ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "이거",
            TypoCorrector.correctWithPresses(
                "이거ㅜ", listOf("ㅇ", "ㅣ", "ㄱ", "ㅓ", "ㅜ"), autoOnly = false, final = true
            )
        )
        assertEquals(
            "어떻게 적용하면",
            TypoCorrector.correctWithPresses(
                "어떻게ㅡ적용하먼", listOf("ㅇ", "ㅓ", "ㄷ", "ㄷ", "ㅓ", "ㅎ", "ㄱ", "ㅔ", "ㅡ", "ㅈ", "ㅓ", "ㄱ", "ㅇ", "ㅗ", "ㅗ", "ㅇ", "ㅎ", "ㅏ", "ㅁ", "ㅓ", "ㄴ"), autoOnly = false, final = true
            )
        )
        assertEquals(
            "점을",
            TypoCorrector.correctWithPresses(
                "점으르", listOf("ㅈ", "ㅓ", "ㅁ", "ㅇ", "ㅡ", "ㄹ", "ㅡ"), autoOnly = false, final = true
            )
        )
        assertEquals(
            "오타",
            TypoCorrector.correctWithPresses(
                "오타", listOf("ㅇ", "ㅗ", "ㅌ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "없나",
            TypoCorrector.correctWithPresses(
                "없나", listOf("ㅇ", "ㅓ", "ㅂ", "ㅅ", "ㄴ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "적용하는",
            TypoCorrector.correctWithPresses(
                "적용하는", listOf("ㅈ", "ㅓ", "ㄱ", "ㅇ", "ㅗ", "ㅗ", "ㅇ", "ㅎ", "ㅏ", "ㄴ", "ㅡ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "어떻게",
            TypoCorrector.correctWithPresses(
                "어떻게", listOf("ㅇ", "ㅓ", "ㄷ", "ㄷ", "ㅓ", "ㅎ", "ㄱ", "ㅔ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "이거",
            TypoCorrector.correctWithPresses(
                "이거", listOf("ㅇ", "ㅣ", "ㄱ", "ㅓ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "점을",
            TypoCorrector.correctWithPresses(
                "점을", listOf("ㅈ", "ㅓ", "ㅁ", "ㅇ", "ㅡ", "ㄹ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "신청하자",
            TypoCorrector.correctWithPresses(
                "신청하자", listOf("ㅅ", "ㅣ", "ㄴ", "ㅊ", "ㅓ", "ㅇ", "ㅎ", "ㅏ", "ㅈ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "알려주고",
            TypoCorrector.correctWithPresses(
                "알려주고", listOf("ㅇ", "ㅏ", "ㄹ", "ㄹ", "ㅓ", "ㅓ", "ㅈ", "ㅜ", "ㄱ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "키보드에",
            TypoCorrector.correctWithPresses(
                "키보드에", listOf("ㅋ", "ㅣ", "ㅂ", "ㅗ", "ㄷ", "ㅡ", "ㅇ", "ㅔ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "생각해보고",
            TypoCorrector.correctWithPresses(
                "생각해보고", listOf("ㅅ", "ㅐ", "ㅇ", "ㄱ", "ㅏ", "ㄱ", "ㅎ", "ㅐ", "ㅂ", "ㅗ", "ㄱ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "얘기해줘",
            TypoCorrector.correctWithPresses(
                "얘기해줘", listOf("ㅇ", "ㅐ", "ㅐ", "ㄱ", "ㅣ", "ㅎ", "ㅐ", "ㅈ", "ㅜ", "ㅓ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "어떤",
            TypoCorrector.correctWithPresses(
                "어떤", listOf("ㅇ", "ㅓ", "ㄷ", "ㄷ", "ㅓ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "좋아진다",
            TypoCorrector.correctWithPresses(
                "좋아진다", listOf("ㅈ", "ㅗ", "ㅎ", "ㅇ", "ㅏ", "ㅈ", "ㅣ", "ㄴ", "ㄷ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "확인하자",
            TypoCorrector.correctWithPresses(
                "확인하자", listOf("ㅎ", "ㅗ", "ㅏ", "ㄱ", "ㅇ", "ㅣ", "ㄴ", "ㅎ", "ㅏ", "ㅈ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "이거도",
            TypoCorrector.correctWithPresses(
                "이거도", listOf("ㅇ", "ㅣ", "ㄱ", "ㅓ", "ㄷ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "저거는",
            TypoCorrector.correctWithPresses(
                "저거는", listOf("ㅈ", "ㅓ", "ㄱ", "ㅓ", "ㄴ", "ㅡ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "적용하는것이",
            TypoCorrector.correctWithPresses(
                "적용하는것이", listOf("ㅈ", "ㅓ", "ㄱ", "ㅇ", "ㅗ", "ㅗ", "ㅇ", "ㅎ", "ㅏ", "ㄴ", "ㅡ", "ㄴ", "ㄱ", "ㅓ", "ㅅ", "ㅇ", "ㅣ"), autoOnly = true, final = true
            )
        )
    }

    @Test
    fun conversationTypos225() {
        // 2026-12-28 대화 오타입니다. 하주거나는 ㅐ 대신
        // 아래 칸 ㅏ를 누른 옆 키 오타이고, 명려어는
        // 령의 ㅇ 받침이 빠진 입력이라 자동 교정합니다.
        // 해주거나·해주고·해주는처럼 제대로 친 보조용언
        // 형태는 해줘내·해죽고·해줘는으로 바뀌지 않게
        // 그대로 둡니다.
        assertEquals(
            "해주거나",
            TypoCorrector.correctWithPresses(
                "하주거나", listOf("ㅎ", "ㅏ", "ㅈ", "ㅜ", "ㄱ", "ㅓ", "ㄴ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "명령어",
            TypoCorrector.correctWithPresses(
                "명려어", listOf("ㅁ", "ㅓ", "ㅓ", "ㅇ", "ㄹ", "ㅓ", "ㅓ", "ㅇ", "ㅓ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "해주거나",
            TypoCorrector.correctWithPresses(
                "해주거나", listOf("ㅎ", "ㅐ", "ㅈ", "ㅜ", "ㄱ", "ㅓ", "ㄴ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "명령어",
            TypoCorrector.correctWithPresses(
                "명령어", listOf("ㅁ", "ㅓ", "ㅓ", "ㅇ", "ㄹ", "ㅓ", "ㅓ", "ㅇ", "ㅇ", "ㅓ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "해주고",
            TypoCorrector.correctWithPresses(
                "하주고", listOf("ㅎ", "ㅏ", "ㅈ", "ㅜ", "ㄱ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "해주는",
            TypoCorrector.correctWithPresses(
                "하주는", listOf("ㅎ", "ㅏ", "ㅈ", "ㅜ", "ㄴ", "ㅡ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "알려주거나",
            TypoCorrector.correctWithPresses(
                "아려주거나", listOf("ㅇ", "ㅏ", "ㄹ", "ㅓ", "ㅓ", "ㅈ", "ㅜ", "ㄱ", "ㅓ", "ㄴ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "해주고",
            TypoCorrector.correctWithPresses(
                "해주고", listOf("ㅎ", "ㅐ", "ㅈ", "ㅜ", "ㄱ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "해주는",
            TypoCorrector.correctWithPresses(
                "해주는", listOf("ㅎ", "ㅐ", "ㅈ", "ㅜ", "ㄴ", "ㅡ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "해주자",
            TypoCorrector.correctWithPresses(
                "해주자", listOf("ㅎ", "ㅐ", "ㅈ", "ㅜ", "ㅈ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "해주지",
            TypoCorrector.correctWithPresses(
                "해주지", listOf("ㅎ", "ㅐ", "ㅈ", "ㅜ", "ㅈ", "ㅣ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "해주네",
            TypoCorrector.correctWithPresses(
                "해주네", listOf("ㅎ", "ㅐ", "ㅈ", "ㅜ", "ㄴ", "ㅔ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "해주요",
            TypoCorrector.correctWithPresses(
                "해주요", listOf("ㅎ", "ㅐ", "ㅈ", "ㅜ", "ㅇ", "ㅗ", "ㅗ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "해주지만",
            TypoCorrector.correctWithPresses(
                "해주지만", listOf("ㅎ", "ㅐ", "ㅈ", "ㅜ", "ㅈ", "ㅣ", "ㅁ", "ㅏ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "해주게",
            TypoCorrector.correctWithPresses(
                "해주게", listOf("ㅎ", "ㅐ", "ㅈ", "ㅜ", "ㄱ", "ㅔ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "해주거든",
            TypoCorrector.correctWithPresses(
                "해주거든", listOf("ㅎ", "ㅐ", "ㅈ", "ㅜ", "ㄱ", "ㅓ", "ㄷ", "ㅡ", "ㄴ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "보여주거나",
            TypoCorrector.correctWithPresses(
                "보여주거나", listOf("ㅂ", "ㅗ", "ㅇ", "ㅓ", "ㅓ", "ㅈ", "ㅜ", "ㄱ", "ㅓ", "ㄴ", "ㅏ"), autoOnly = true, final = true
            )
        )
        assertEquals(
            "알려주거나",
            TypoCorrector.correctWithPresses(
                "알려주거나", listOf("ㅇ", "ㅏ", "ㄹ", "ㄹ", "ㅓ", "ㅓ", "ㅈ", "ㅜ", "ㄱ", "ㅓ", "ㄴ", "ㅏ"), autoOnly = true, final = true
            )
        )
    }

    @Test
    fun conversationTypos228() {
        // 2026-12-30 대화 오타입니다. ㅜ가 스페이스 대신
        // 눌리고, 낱자 자모가 섞이고, 단어가 붙은 경우를
        // 구간 교정으로 나눠 고칩니다. 제대로 친 문장은
        // 그대로 둡니다.
        TypoCorrector.warmUpSegmentedCorrection()
        fun pressesOf(word: String): List<String> {
            val out = mutableListOf<String>()
            val doubleVowel = mapOf(
                "ㅑ" to "ㅏ", "ㅕ" to "ㅓ", "ㅛ" to "ㅗ",
                "ㅠ" to "ㅜ", "ㅒ" to "ㅐ", "ㅖ" to "ㅔ"
            )
            val doubleCons = mapOf(
                "ㄲ" to "ㄱ", "ㄸ" to "ㄷ", "ㅃ" to "ㅂ",
                "ㅆ" to "ㅅ", "ㅉ" to "ㅈ"
            )
            for (ch in word) {
                val dec = HangulComposer.decompose(ch)
                if (dec == null) {
                    out.add(ch.toString())
                    continue
                }
                for (part in listOf(dec.first, dec.second, dec.third)) {
                    if (part.isEmpty()) continue
                    when {
                        doubleVowel.containsKey(part) -> {
                            out.add(doubleVowel[part]!!)
                            out.add(doubleVowel[part]!!)
                        }
                        doubleCons.containsKey(part) -> {
                            out.add(doubleCons[part]!!)
                            out.add(doubleCons[part]!!)
                        }
                        else -> out.add(part)
                    }
                }
            }
            return out
        }
        fun correct(word: String): String =
            TypoCorrector.correctWithPresses(
                word, pressesOf(word), autoOnly = true, final = true
            )
        assertEquals("여기서 오타 쳐도", correct("여기서ㅜ오타ㅜ쳐도"))
        assertEquals("다 알아먹잖아", correct("따구알아먹잔ㄹ아"))
        assertEquals("그런식으로", correct("그런식로"))
        assertEquals("고쳐줬으면 한다고", correct("고처즈ㅓㅆ며누한다고"))
        assertEquals("알아먹는걸로", correct("알아넉느누걸로"))
        assertEquals("학교로", correct("학교으로"))
        // 제대로 친 문장은 바꾸지 않습니다.
        assertEquals("이것도", correct("이것도"))
        assertEquals("넌", correct("넌"))
        assertEquals("알아먹잖아", correct("알아먹잖아"))
        assertEquals("키보드에서도", correct("키보드에서도"))
        assertEquals("그", correct("그"))
        assertEquals("고쳐줘", correct("고쳐줘"))
        assertEquals("여기서", correct("여기서"))
        assertEquals("오타", correct("오타"))
        assertEquals("쳐도", correct("쳐도"))
        assertEquals("다", correct("다"))
        assertEquals("고쳐줬으면", correct("고쳐줬으면"))
        assertEquals("한다고", correct("한다고"))
        assertEquals("알아먹는걸로", correct("알아먹는걸로"))
        assertEquals("수정확인", correct("수정확인"))
        assertEquals("여행동영상", correct("여행동영상"))
    }
}
