package com.example.test01

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * v2.29: 오픈소스 한국어 빈도 목록(hermitdave/FrequencyWords, MIT)을
 * 적용한 후보 정렬·완성 우선순위·키 경계 터치 가중치를 확인합니다.
 */
class WordFrequencyTest {

    // ---------- 데이터 확인 ----------

    @Test
    fun frequencyListIsLoadedInRankOrder() {
        // 한글 2~8음절 상위 6,000개만 담았습니다.
        assertEquals(6000, WordFrequency.size())
        assertEquals(1, WordFrequency.rank("내가"))
        assertEquals(4, WordFrequency.rank("있어"))
        // 흔한 말이 덜 흔한 말보다 앞 순위입니다.
        assertTrue(WordFrequency.rank("확인") < WordFrequency.rank("수정"))
        assertTrue(WordFrequency.rank("수정") < WordFrequency.rank("여행"))
        // 상위 6,000개 밖이거나 목록에 없는 말은 UNKNOWN입니다.
        assertEquals(WordFrequency.UNKNOWN, WordFrequency.rank("수영"))
        assertEquals(WordFrequency.UNKNOWN, WordFrequency.rank("무료"))
        assertEquals(WordFrequency.UNKNOWN, WordFrequency.rank("멘트"))
        assertEquals(WordFrequency.UNKNOWN, WordFrequency.rank(""))
        assertEquals(WordFrequency.UNKNOWN, WordFrequency.rank("123"))
        assertEquals(WordFrequency.UNKNOWN, WordFrequency.rank("hello"))
        assertTrue(WordFrequency.isKnown("확인"))
        assertTrue(!WordFrequency.isKnown("수영"))
    }

    @Test
    fun orderedPutsKnownFrequentWordsFirst() {
        val sorted = WordFrequency.ordered(
            listOf("수영", "수정", "확인", "없는말")
        ) { it }
        assertEquals(listOf("확인", "수정", "수영", "없는말"), sorted)
    }

    // ---------- 완성 후보 우선순위 ----------

    @Test
    fun completionsPutFrequentWordsFirst() {
        // 예전에는 길이 순서·Set 순서라 '확실'이 '확인'보다 먼저 나올 수 있었습니다.
        assertEquals("확인", TypoCorrector.completions("확").first())
        assertEquals(
            listOf("있어", "있어요"),
            TypoCorrector.completions("있").take(2)
        )
        assertEquals("수정", TypoCorrector.completions("수").first())
        assertEquals("하지만", TypoCorrector.completions("하").first())
        // 기존 완성 후보도 그대로 남습니다.
        assertTrue(TypoCorrector.completions("멘").contains("멘트"))
        assertTrue(TypoCorrector.completions("무").contains("무료"))
        // 빈 입력은 빈 목록입니다.
        assertTrue(TypoCorrector.completions("").isEmpty())
    }

    // ---------- OOV 동점 정렬 ----------

    @Test
    fun oovTieBreakUsesFrequency() {
        // '수벙'은 수정(ㅂ→ㅈ)·수영(ㅇ 등) 등이 같은 비용으로 나오던 말입니다.
        // 수정이 빈도 목록에 있어 1순위가 됩니다.
        val candidates = TypoCorrector.oovCandidates("수벙")
        assertTrue(candidates.isNotEmpty())
        assertEquals("수정", candidates.first().word)
        assertEquals("수정", TypoCorrector.oovSuggestion("수벙"))
        // 같은 비용 후보의 순서는 빈도 순위에 따라 안정적으로 정해집니다.
        val sameCost = candidates.filter {
            it.cost == candidates.first().cost
        }
        assertEquals(
            sameCost.sortedBy { WordFrequency.rank(it.word) },
            sameCost
        )
        // 빈도 정렬이 자동 교체 기준을 느슨하게 만들지는 않습니다.
        // (수정과 다음 후보의 비용 차이가 0.35 미만이면 자동 교체 안 함)
        assertNull(TypoCorrector.oovAutoCorrection("수벙"))
        // 기존 OOV 추천 품질은 그대로입니다.
        assertEquals("안녕", TypoCorrector.oovSuggestion("안뇽"))
        assertEquals("연결", TypoCorrector.oovSuggestion("뎐결"))
        assertEquals("토큰", TypoCorrector.oovSuggestion("코큰"))
        assertEquals("사람", TypoCorrector.oovSuggestion("가람"))
        assertNull(TypoCorrector.oovSuggestion("시안"))
    }

    // ---------- 키 경계 터치 가중치 ----------

    @Test
    fun boundaryTouchLowersNeighborSubstitutionCost() {
        val presses = HangulComposer.pressesFor("수벙")
        assertEquals(listOf("ㅅ", "ㅜ", "ㅂ", "ㅓ", "ㅇ"), presses)
        // ㅂ 키(가로 0~1, 세로 1~2칸)의 오른쪽 경계(0.95, 1.5)를 누르면
        // 이웃 키 ㅈ이 후보에 오릅니다.
        assertEquals(
            listOf("ㅈ"),
            KeyGeometry.touchNeighbors("ㅂ", 0.95f, 1.5f)
        )
        val boundaryTouches = listOf<Pair<Float, Float>?>(
            null, null, 0.95f to 1.5f, null, null
        )
        val boundary = TypoCorrector.oovCandidates(
            "수벙", boundaryTouches, presses = presses
        )
        assertEquals("수정", boundary.first().word)
        // 경계 터치 자리의 이웃 키 치환 비용(0.3 × 0.8 = 0.24)이
        // 경계가 아닌 같은 계산(0.3)보다 낮습니다.
        assertEquals(0.24, boundary.first().cost, 1e-6)
        // 추천은 수정으로 좁혀지지만, 1·2위 비용 차이가 0.35보다
        // 작아 자동 교체는 하지 않습니다. (보수적 기준 유지)
        assertEquals(
            "수정",
            TypoCorrector.oovSuggestion("수벙", presses, boundaryTouches)
        )
        assertNull(
            TypoCorrector.oovAutoCorrection("수벙", presses, boundaryTouches)
        )
    }

    @Test
    fun centerTapAndMismatchedPressesKeepPlainCost() {
        val presses = HangulComposer.pressesFor("수벙")
        // 키 한가운데(0.5, 1.5)를 누르면 이웃 키 후보가 없어 경계 단서가
        // 아닙니다. 비용은 터치 단서만 있을 때의 0.3 그대로입니다.
        val centerTouches = listOf<Pair<Float, Float>?>(
            null, null, 0.5f to 1.5f, null, null
        )
        val center = TypoCorrector.oovCandidates(
            "수벙", centerTouches, presses = presses
        )
        assertEquals("수정", center.first().word)
        assertEquals(0.3, center.first().cost, 1e-6)
        // 누른 키 기록이 없거나 자리 수가 다르면(복합모음 등) 기존처럼
        // 전체 터치 단서 비용만 씁니다.
        val boundaryTouches = listOf<Pair<Float, Float>?>(
            null, null, 0.95f to 1.5f, null, null
        )
        val noPresses = TypoCorrector.oovCandidates(
            "수벙", boundaryTouches
        )
        assertEquals(0.3, noPresses.first().cost, 1e-6)
        val wrongSize = TypoCorrector.oovCandidates(
            "수벙", listOf(0.95f to 1.5f), presses = presses
        )
        assertEquals(0.3, wrongSize.first().cost, 1e-6)
    }

    // ---------- 영타 변환 추천 ----------

    @Test
    fun layoutSuggestionRecognizesFrequentWords() {
        // 사전(OOV 확장 목록 포함)에 없던 흔한 말도 영타로 쳤을 때
        // 한국어 빈도 목록에 있으면 바꿔 추천합니다. (추천 줄에만 표시)
        assertEquals("내가", TypoCorrector.layoutSuggestion("sork"))
        assertEquals("너무", TypoCorrector.layoutSuggestion("sjan"))
        assertEquals("우리가", TypoCorrector.layoutSuggestion("dnflrk"))
        // 기존 기술 용어·제대로 친 한글 보호는 그대로입니다.
        assertNull(TypoCorrector.layoutSuggestion("build"))
        assertNull(TypoCorrector.layoutSuggestion("git"))
        assertNull(TypoCorrector.layoutSuggestion("api"))
        assertNull(TypoCorrector.layoutSuggestion("확인"))
        assertEquals("안녕", TypoCorrector.layoutSuggestion("dkssud"))
        assertEquals("한글", TypoCorrector.layoutSuggestion("gksrmf"))
    }
}
