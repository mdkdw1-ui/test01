package com.example.test01

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * v2.31 — 일반 오타 교정 엔진(GeneralTypoEngine) 검증입니다.
 *
 * v2.30의 실제 대화 오타(ActualConversationTyposV230Test)에 없는
 * **새 합성 오타**로, 특정 낱말 치환표가 아니라 키 인접·모음 교환·
 * 받침 삽입·겹모음·스페이스 오타·QWERTY 영문 규칙이 낯선 오타에도
 * 그대로 적용되는지 확인합니다.
 */
class GeneralTypoEngineV231Test {

    private fun auto(word: String): String =
        TypoCorrector.correctWithPresses(
            word, HangulComposer.pressesFor(word),
            autoOnly = true, final = true
        )

    private fun suggestion(word: String): String =
        TypoCorrector.correctWithPresses(
            word, HangulComposer.pressesFor(word),
            autoOnly = false, final = false
        )

    private fun wholeText(text: String): String =
        TypoCorrector.correctWholeTextLocal(text)

    // ---------- 미지의 모음 교환 오타 (자동) ----------

    @Test
    fun unseenVowelSwapsAreCorrected() {
        // ㅣ↔ㅔ (붙은 키): 메시지
        assertEquals("메시지", auto("미시지"))
        // ㅡ↔ㅜ (붙은 키): 수정, 다운로드
        assertEquals("수정", auto("스정"))
        assertEquals("다운로드", auto("다운로두"))
        // ㅐ↔ㅔ (붙은 키): 삭제, 선택
        assertEquals("삭제", auto("삭재"))
        assertEquals("선택", auto("선텍"))
        // ㅇ 받침 자리 ㄴ: 로그인
        assertEquals("로그인", auto("로그잉"))
    }

    // ---------- 깨진 구두점-모음 복원 (일반 자모 조합) ----------

    @Test
    fun punctuationBetweenJamoIsRepairedGenerally() {
        // v2.30의 ㅇ.ㄴ(은)과 같은 규칙이 다른 자모 조합에도 적용됩니다.
        assertEquals("먹은", auto("먹ㅇ.ㄴ"))
        assertEquals("먹은", wholeText("먹ㅇ.ㄴ"))
        // 점을 ㅡ로 되돌려 사전에서 약어를 펼치는 규칙은 그대로입니다.
        assertEquals("특가", auto("ㅌ.ㄱ"))
    }

    // ---------- 스페이스 대신 찍힌 ㅜ·ㅡ 분리 (다른 받침·단어) ----------

    @Test
    fun spaceOverVowelSplitsAtAnySyllable() {
        assertEquals("수정 완료", auto("수정ㅜ완료"))
        assertEquals("저장 완료", auto("저장ㅜ완료"))
        assertEquals("검색 결과", auto("검색ㅜ결과"))
        assertEquals("재생 중지", auto("재생ㅡ중지"))
        assertEquals("업로드 실패", auto("업로드ㅡ실패"))
        assertEquals("수정 완료", wholeText("수정ㅜ완료"))
    }

    // ---------- 인접 자음 치환은 추천에만 ----------

    @Test
    fun unseenConsonantSwapsAreSuggestionOnly() {
        // ㄴ↔ㅁ, ㄱ↔ㄴ 같은 받침·초성 한 키 치환은 자동으로 바꾸지 않고
        // 추천 줄에만 보여줍니다. (v2.30 소푼·커뉴니티와 같은 보수 기준)
        val cases = mapOf(
            "병붠" to "병원",
            "안매" to "안내",
            "버특" to "버튼"
        )
        for ((typo, expected) in cases) {
            assertEquals("$typo 는 자동으로 바뀌면 안 됩니다", typo, auto(typo))
            assertEquals(expected, suggestion(typo))
        }
    }

    // ---------- 영문: QWERTY 인접 키 + 영어 빈도 목록 ----------

    private fun englishSuggestion(word: String): String =
        TypoCorrector.correctWithPresses(
            word, word.map { it.toString() },
            autoOnly = false, final = false, korean = false
        )

    private fun englishAuto(word: String): String =
        TypoCorrector.correctWithPresses(
            word, word.map { it.toString() },
            autoOnly = true, final = true, korean = false
        )

    @Test
    fun englishNeighborTyposUseQwertyAndFrequency() {
        // 한 자리 옆 키 오타를 영어 빈도 목록/고유명사 목록에서 찾습니다.
        assertEquals("download", englishSuggestion("dowbload"))
        assertEquals("download", englishAuto("dowbload"))
        assertEquals("download", englishAuto("dowmload"))
        assertEquals("download", englishAuto("downliad"))
        assertEquals("youtube", englishAuto("youtibe"))
        assertEquals("update", englishAuto("upfate"))
        // v2.30 브랜드 규칙도 그대로 동작합니다.
        assertEquals("cgv", englishAuto("cfv"))
        assertEquals("github", englishSuggestion("githib"))
    }

    @Test
    fun knownEnglishWordsAreNeverChanged() {
        // 이미 아는 영단어(사전·빈도 목록·고유명사)는 자동으로 바꾸지 않습니다.
        for (word in listOf(
            "cat", "book", "work", "code", "hello", "thanks", "upload",
            "iphone", "chrome", "tesla", "cgv", "github"
        )) {
            assertEquals(word, englishAuto(word))
        }
    }

    // ---------- 일반 교정에서 제대로 친 말 보호 ----------

    @Test
    fun unseenSyntheticSourcesAreProtectedFromAutoCorrection() {
        // 미지의 합성 오타를 만들 때 쓴 원래 정상어는 건드리지 않습니다.
        for (word in listOf(
            "메시지", "수정", "다운로드", "삭제", "선택", "로그인"
        )) {
            assertEquals(word, auto(word))
        }
        for (sentence in listOf("수정 완료", "저장 완료", "검색 결과")) {
            assertEquals(sentence, wholeText(sentence))
        }
    }

    @Test
    fun engineEnglishFrequencyIsLoadedFromOpenData() {
        // v2.31: FrequencyWords 영어 상위 10,000개.
        assertEquals(10000, EnglishFrequency.size())
        assertTrue(EnglishFrequency.isKnown("download"))
        assertTrue(EnglishFrequency.isKnown("youtube"))
        assertFalse(EnglishFrequency.isKnown("dowbload"))
        assertTrue(EnglishFrequency.rank("you") < EnglishFrequency.rank("download"))
    }
}
