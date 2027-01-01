package com.example.test01

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 평가 하네스입니다. 개별 사례 나열과 별도로, 실제 대화 오타
 * Gold Set과 합성 시프트 회귀 테스트로 지표(FPR/Recall)를
 * 고정합니다. 정상어 오교정률(FPR)이 최우선이라 0을 요구합니다.
 */
class EvaluationHarnessTest {

    private fun auto(word: String, presses: List<String>): String =
        TypoCorrector.correctWithPresses(
            word, presses, autoOnly = true, final = true
        )

    private fun suggest(word: String, presses: List<String>): String =
        TypoCorrector.correctWithPresses(
            word, presses, autoOnly = false, final = true
        )

    private fun presses(word: String): List<String> =
        HangulComposer.pressesFor(word)

    // 실제 대화에서 나온 오타 쌍입니다. (자동 교정 대상)
    private val goldAuto = listOf(
        Triple("무로ㅓ", listOf("ㅁ", "ㅜ", "ㄹ", "ㅗ", "ㅓ"), "무료"),
        Triple("확이니", presses("확이니"), "확인"),
        Triple("서벼", presses("서벼"), "서버"),
        Triple("하꾜", presses("하꾜"), "학교"),
        Triple("한ㅂㄴ", listOf("ㅎ", "ㅏ", "ㄴ", "ㅂ", "ㄴ"), "한번"),
        Triple("자도으로", presses("자도으로"), "자동으로"),
        Triple("건련", presses("건련"), "관련"),
        Triple("여행으누", presses("여행으누"), "여행은"),
        Triple("수장되며누", presses("수장되며누"), "수정되면"),
        Triple("ㅊㅇ전", listOf("ㅊ", "ㅇ", "ㅈ", "ㅓ", "ㄴ"), "충전"),
        // 2026-12-27 대화 오타와 산청하자·아려주고입니다.
        Triple("이거ㅜ", presses("이거ㅜ"), "이거"),
        Triple("적용하느느것이", presses("적용하느느것이"), "적용하는것이"),
        Triple("점으르", presses("점으르"), "점을"),
        Triple("산청하자", presses("산청하자"), "신청하자"),
        Triple("아려주고", presses("아려주고"), "알려주고"),
        // v2.30: 2027-01-01 실제 대화 오타입니다.
        Triple("좀저누백석", presses("좀저누백석"), "좀전 백석"),
        Triple("영화ㅜ젬ㄱ은", presses("영화ㅜ젬ㄱ은"), "영화 제목은"),
        Triple("거색해서ㅜ정확하게", presses("거색해서ㅜ정확하게"), "검색해서 정확하게"),
        Triple("자세히ㅜ안내", presses("자세히ㅜ안내"), "자세히 안내"),
        Triple("비공개ㅜ업로드", presses("비공개ㅜ업로드"), "비공개 업로드"),
        Triple("땡겨서ㅜ내리기", presses("땡겨서ㅜ내리기"), "땡겨서 내리기"),
        Triple("확인하고ㅡ알려쥬", presses("확인하고ㅡ알려쥬"), "확인하고 알려줘"),
        Triple("업로드ㅜ중", presses("업로드ㅜ중"), "업로드 중"),
        Triple("간단하게ㅜ한", presses("간단하게ㅜ한"), "간단하게 한"),
        Triple("운행시간ㅇ.ㄴ?", presses("운행시간ㅇ.ㄴ?"), "운행시간은?"),
        Triple("ㅌ.ㄱ", presses("ㅌ.ㄱ"), "특가"),
        Triple("리브ㅜ", presses("리브ㅜ"), "리뷰"),
        Triple("거색해서", presses("거색해서"), "검색해서"),
        Triple("치험단", presses("치험단"), "체험단"),
        Triple("기즌", presses("기즌"), "기준"),
        Triple("샆은건", presses("샆은건"), "싶은건")
    )

    // 맞춤법성 오타는 추천 줄에서만 바뀝니다.
    private val goldSuggestion = listOf(
        Triple(
            "맨트", listOf("ㅁ", "ㅐ", "ㄴ", "ㅌ", "ㅡ"), "멘트"
        ),
        Triple(
            "버꿀건",
            listOf("ㅂ", "ㅓ", "ㄱ", "ㄱ", "ㅜ", "ㄹ", "ㄱ", "ㅓ", "ㄴ"),
            "바꿀건"
        ),
        Triple(
            "앇는거야",
            listOf(
                "ㅇ", "ㅏ", "ㄱ", "ㅅ", "ㄴ", "ㅡ", "ㄴ",
                "ㄱ", "ㅓ", "ㅇ", "ㅏ", "ㅏ"
            ),
            "있는거야"
        ),
        Triple("면서점", presses("면서점"), "면세점"),
        // v2.30: 애매한 여러 글자 오타는 추천 줄 후보로만 보여줍니다.
        Triple("나지낙", presses("나지낙"), "마지막"),
        Triple("오라간", presses("오라간"), "올라간"),
        Triple("소푼", presses("소푼"), "소품"),
        Triple("채소화면", presses("채소화면"), "최소화면"),
        Triple("반역율", presses("반역율"), "번역률"),
        Triple("커뉴니티", presses("커뉴니티"), "커뮤니티")
    )

    // 절대 건드리면 안 되는 정상어입니다.
    private val protectedWords = listOf(
        "확인", "수정", "키보드", "학교", "여행", "자동", "충전",
        "서버", "정보", "추천", "멘트", "무료", "있는거야",
        "오타나면", "조합해서", "만들고", "확인하지", "맨처음",
        "없는거야", "무료입니다",
        "오타", "없나", "적용하는", "어떻게", "이거", "점을",
        "신청하자", "알려주고", "키보드에", "생각해보고",
        "얘기해줘", "어떤", "좋아진다",
        // v2.30: ㅜ·ㅡ가 정상적으로 들어간 말은 자동 교정에서 지킵니다.
        "구축", "누구", "하루", "모두", "수박", "나무", "그냥", "오늘",
        "우유", "이유", "자주", "메뉴", "가수", "교수", "마무리"
    )

    @Test
    fun goldSetRecallAndProtectedFpr() {
        var autoHits = 0
        for ((typo, pressList, expected) in goldAuto) {
            if (auto(typo, pressList) == expected) autoHits++
        }
        var suggestionHits = 0
        for ((typo, pressList, expected) in goldSuggestion) {
            if (suggest(typo, pressList) == expected) suggestionHits++
            // 맞춤법성 오타는 자동으로 바뀌면 안 됩니다.
            assertEquals(typo, auto(typo, pressList))
        }
        val recall = (autoHits + suggestionHits).toDouble() /
            (goldAuto.size + goldSuggestion.size)
        assertTrue("Gold Recall=$recall", recall >= 0.85)

        var falsePositives = 0
        for (word in protectedWords) {
            if (auto(word, presses(word)) != word) falsePositives++
        }
        val fpr = falsePositives.toDouble() / protectedWords.size
        assertEquals("FPR=$fpr", 0.0, fpr, 0.0)
    }

    @Test
    fun syntheticShiftRegression() {
        val baseWords = listOf(
            "확인", "수정", "키보드", "학교", "여행",
            "자동", "충전", "서버", "정보", "추천"
        )
        var total = 0
        var recovered = 0
        fun compose(pressList: List<String>): String {
            var result = ""
            for (press in pressList) {
                result = HangulComposer.append(result, press)
            }
            return result
        }
        fun check(original: String, mutatedPresses: List<String>) {
            val mutated = compose(mutatedPresses)
            if (mutated == original || mutated.isEmpty()) return
            total++
            val fixed = auto(mutated, mutatedPresses)
            val suggested = suggest(mutated, mutatedPresses)
            if (fixed == original || suggested == original) recovered++
        }
        for (word in baseWords) {
            val base = presses(word)
            if (base.size < 3) continue
            // ① 인접 키 치환
            val neighbor = KeyGeometry.neighbors(base[1])
                .firstOrNull()
            if (neighbor != null) {
                check(
                    word,
                    base.toMutableList().apply { this[1] = neighbor }
                )
            }
            // ② 자모 누락
            check(word, base.toMutableList().apply { removeAt(1) })
            // ③ 자모 중복 삽입
            check(
                word,
                base.toMutableList().apply { add(2, base[1]) }
            )
            // ④ 인접 두 키 전치
            check(
                word,
                base.toMutableList().apply {
                    val tmp = this[1]
                    this[1] = this[2]
                    this[2] = tmp
                }
            )
            // ⑤ 백스페이스 인접 모음 추가
            check(word, base + "ㅣ")
            // ⑥ 영타↔한타 왕복
            assertEquals(
                word,
                LayoutConverter.englishToKorean(
                    LayoutConverter.koreanToEnglish(word)
                )
            )
        }
        assertTrue("synthetic total=$total", total >= 30)
        val recall = recovered.toDouble() / total
        assertTrue(
            "synthetic Recall=$recall ($recovered/$total)",
            recall >= 0.15
        )
    }

    @Test
    fun layoutConverterAndSuggestion() {
        assertEquals("안녕", LayoutConverter.englishToKorean("dkssud"))
        assertEquals("한글", LayoutConverter.englishToKorean("gksrmf"))
        assertEquals("빠", LayoutConverter.englishToKorean("Qk"))
        assertEquals("과", LayoutConverter.englishToKorean("rhk"))
        assertEquals("gksrmf", LayoutConverter.koreanToEnglish("한글"))
        assertEquals("rhk", LayoutConverter.koreanToEnglish("과"))
        assertEquals("rkqt", LayoutConverter.koreanToEnglish("값"))
        assertEquals("Qk", LayoutConverter.koreanToEnglish("빠"))
        assertEquals("dml", LayoutConverter.koreanToEnglish("의"))

        // 변환 결과가 사전에 있을 때만 추천합니다.
        assertEquals("안녕", TypoCorrector.layoutSuggestion("dkssud"))
        assertEquals("한글", TypoCorrector.layoutSuggestion("gksrmf"))
        // 기술 용어는 건드리지 않습니다.
        assertNull(TypoCorrector.layoutSuggestion("build"))
        assertNull(TypoCorrector.layoutSuggestion("git"))
        assertNull(TypoCorrector.layoutSuggestion("api"))
        // 낱자가 깨진 한글 입력은 영타로 봅니다.
        assertEquals(
            "hello", TypoCorrector.layoutSuggestion("ㅗ디ㅣㅐ")
        )
        // 제대로 친 한글은 영문으로 권하지 않습니다.
        assertNull(TypoCorrector.layoutSuggestion("확인"))
    }

    @Test
    fun oovApproximateSearch() {
        // 제대로 친 말은 OOV 검색 자체를 돌리지 않습니다.
        assertTrue(TypoCorrector.oovCandidates("확인").isEmpty())
        assertTrue(TypoCorrector.oovCandidates("학교").isEmpty())
        // 이웃 키 치환은 낮은 비용으로 1위가 됩니다.
        val candidates = TypoCorrector.oovCandidates("안뇽")
        assertTrue(candidates.isNotEmpty())
        assertEquals("안녕", candidates.first().word)
        assertEquals("안녕", TypoCorrector.oovSuggestion("안뇽"))
        // 터치 단서 + 마진이 충분하면 자동 교체 후보입니다.
        assertEquals(
            "서버",
            TypoCorrector.oovAutoCorrection("서버ㅣ")
        )
        // 수벙은 수정·수영이 동점이라 자동 교체하지 않습니다.
        assertNull(
            TypoCorrector.oovAutoCorrection(
                "수벙",
                touches = listOf(0.5f to 1.5f)
            )
        )
        // 단서가 없으면 맞춤법성 오타를 자동 교체하지 않습니다.
        assertNull(TypoCorrector.oovAutoCorrection("안뇽"))
        // 삭제 인덱스 경로에서도 같은 1위가 나옵니다. (두 번째 호출은 캐시 사용)
        assertEquals(
            "안녕",
            TypoCorrector.oovCandidates("안뇽").first().word
        )
        // 제대로 친 말·숫자 섞인 말은 인덱스를 타도 후보가 없습니다.
        assertTrue(TypoCorrector.oovCandidates("확인").isEmpty())
        assertTrue(TypoCorrector.oovCandidates("확인123").isEmpty())
    }

    @Test
    fun correctionGuardBlocksRejectedWord() {
        CorrectionGuard.reset()
        try {
            CorrectionGuard.recordCorrection(
                "거부단어", "교정단어", sensitive = false, nowMs = 1_000L
            )
            assertEquals(
                "거부단어",
                CorrectionGuard.onBackspace(
                    sensitive = false, nowMs = 2_000L
                )
            )
            assertTrue(CorrectionGuard.isBlocked("거부단어"))
            // 차단된 단어는 자동 교정·추천 모두 원래 말 그대로입니다.
            assertEquals(
                "거부단어",
                auto("거부단어", presses("거부단어"))
            )
            // 민감 입력창·숫자 섞인 단어는 기록하지 않습니다.
            CorrectionGuard.recordCorrection(
                "민감단어", "교정단어", sensitive = true, nowMs = 3_000L
            )
            assertNull(
                CorrectionGuard.onBackspace(
                    sensitive = false, nowMs = 3_500L
                )
            )
            CorrectionGuard.recordCorrection(
                "숫자123", "교정단어", sensitive = false, nowMs = 4_000L
            )
            assertNull(
                CorrectionGuard.onBackspace(
                    sensitive = false, nowMs = 4_500L
                )
            )
            // 시간이 지나면 거부 신호로 보지 않습니다.
            CorrectionGuard.recordCorrection(
                "늦은단어", "교정단어", sensitive = false, nowMs = 5_000L
            )
            assertNull(
                CorrectionGuard.onBackspace(
                    sensitive = false,
                    nowMs = 5_000L + CorrectionGuard.REJECT_WINDOW_MS + 1
                )
            )
        } finally {
            CorrectionGuard.reset()
        }
    }

    @Test
    fun userDictionaryImportConnectsToOov() {
        try {
            val count = TypoCorrector.loadUserDictionary(
                "사용자단어\n잘못된 단어\n사용자단어\n"
            )
            assertEquals(1, count)
            assertEquals(1, TypoCorrector.userDictionarySize())
            // 사용자 사전 단어는 제대로 친 말로 보호됩니다.
            assertTrue(
                TypoCorrector.oovCandidates("사용자단어").isEmpty()
            )
        } finally {
            TypoCorrector.loadUserDictionary(null)
        }
    }
}
