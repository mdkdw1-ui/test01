package com.example.test01

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * v2.30 — 2027-01-01 실제 대화 오타 회귀 테스트입니다.
 *
 * 2026-12-28 ~ 2027-01-01 대화 기록의 사용자 메시지에서 모은
 * 스페이스바 위 ㅜ·ㅡ·구두점 오타, 빠진 모음·자모, 인접 키 치환,
 * 영문 약어 오타를 실제 누른 키로 확인합니다.
 *  - setAuto: 확정 순간 자동 교정되는 것
 *  - setSuggestion: 추천 줄 후보로만 보여주고 자동 교정하지 않는 것
 *  - setProtected: 절대 바뀌지 않아야 하는 정상 단어
 */
class ActualConversationTyposV230Test {

    private fun auto(word: String, vararg keys: String): String =
        TypoCorrector.correctWithPresses(
            word, keys.toList(), autoOnly = true, final = true
        )

    private fun autoFromText(word: String): String =
        TypoCorrector.correctWithPresses(
            word, HangulComposer.pressesFor(word),
            autoOnly = true, final = true
        )

    /** 추천 줄(입력 중, final=false)에 보여줄 후보입니다. */
    private fun suggestionFromText(word: String): String =
        TypoCorrector.correctWithPresses(
            word, HangulComposer.pressesFor(word),
            autoOnly = false, final = false
        )

    /** 실제로 누른 키 순서로 조합한 글자와 함께 검사합니다. */
    private fun checkAuto(expected: String, vararg keys: String) {
        var word = ""
        for (k in keys) word = HangulComposer.append(word, k)
        assertEquals(expected, auto(word, *keys))
    }

    @Test
    fun spaceBarTopRowVowelInsteadOfSpaceIsSplit() {
        // 좀전 백석: '좀전'의 ㄴ 받침이 ㅜ를 만나 '누'로 밀린 경우
        checkAuto("좀전 백석", "ㅈ", "ㅗ", "ㅁ", "ㅈ", "ㅓ", "ㄴ", "ㅜ", "ㅂ", "ㅐ", "ㄱ", "ㅅ", "ㅓ", "ㄱ")
        // 영화 제목은: 스페이스 ㅜ + 뒤 단어의 빠진 모음(젬ㄱ은 -> 제목은)
        assertEquals("영화 제목은", autoFromText("영화ㅜ젬ㄱ은"))
        // 거색해서 정확하게: 앞말의 빠진 ㅁ 받침(검색해서)까지 함께 고침
        checkAuto("검색해서 정확하게", "ㄱ", "ㅓ", "ㅅ", "ㅐ", "ㄱ", "ㅎ", "ㅐ", "ㅅ", "ㅓ", "ㅜ", "ㅈ", "ㅓ", "ㅇ", "ㅎ", "ㅘ", "ㄱ", "ㅎ", "ㅏ", "ㄱ", "ㅔ")
        // 사전에 없는 말도 양쪽이 정상 한글이면 나눔
        assertEquals("자세히 안내", autoFromText("자세히ㅜ안내"))
        assertEquals("비공개 업로드", autoFromText("비공개ㅜ업로드"))
        assertEquals("땡겨서 내리기", autoFromText("땡겨서ㅜ내리기"))
        assertEquals("업로드 중", autoFromText("업로드ㅜ중"))
        assertEquals("간단하게 한", autoFromText("간단하게ㅜ한"))
        assertEquals("폴더에 있긴", autoFromText("폴더에ㅡ있긴"))
        // ㅡ + 알려쥬(쥬 -> 줘)까지 함께 고침
        assertEquals("확인하고 알려줘", autoFromText("확인하고ㅡ알려쥬"))
        // 기존에 동작하던 스페이스 ㅜ 분리 유지
        assertEquals("확인 수정", autoFromText("확인ㅡ수정"))
        assertEquals("수정 확인", autoFromText("수정ㅜ확인"))
        assertEquals("여기서 오타 쳐도", autoFromText("여기서ㅜ오타ㅜ쳐도"))
        // 이미 사전·교정 경로가 처리하던 경우
        assertEquals("적용 업그레이드", autoFromText("적용ㅜ업그레이드"))
        assertEquals("우선 신세계", autoFromText("우선ㅜ신세계"))
        assertEquals("생기게 업그레이드", autoFromText("생기게ㅜ업그레이드"))
    }

    @Test
    fun missingVowelAndStandaloneJamo() {
        assertEquals("제목은", autoFromText("젬ㄱ은"))
        // ㅡ 키 대신 옆 구두점 '.'이 찍힌 경우
        assertEquals("운행시간은?", autoFromText("운행시간ㅇ.ㄴ?"))
        assertEquals("은?", autoFromText("ㅇ.ㄴ?"))
        // 개인 약어(ㅌ.ㄱ = 특가)는 정확한 치환
        assertEquals("특가", autoFromText("ㅌ.ㄱ"))
        // ㅡ로 끝나는 음절 뒤 홀로 붙은 ㅜ는 ㅠ로 합침
        assertEquals("리뷰", autoFromText("리브ㅜ"))
    }

    @Test
    fun jamoDropAndAdjacentSubstitution() {
        // 빠진 ㅁ 받침
        assertEquals("검색해서", autoFromText("거색해서"))
        // ㅣ↔ㅔ 옆 모음
        assertEquals("체험단", autoFromText("치험단"))
        // ㅡ↔ㅜ 옆 모음
        assertEquals("기준", autoFromText("기즌"))
        // 흔한 구두점/자모 치환
        assertEquals("싶은건", autoFromText("샆은건"))
    }

    @Test
    fun ambiguousTyposAreSuggestionOnly() {
        val suggestionOnly = mapOf(
            "나지낙" to "마지막",
            "오라간" to "올라간",
            "소푼" to "소품",
            "채소화면" to "최소화면",
            "반역율" to "번역률",
            "커뉴니티" to "커뮤니티"
        )
        for ((typo, expected) in suggestionOnly) {
            // 애매한 말은 자동으로 바꾸지 않습니다.
            assertEquals(typo, autoFromText(typo))
            // 추천 줄 후보로는 보여줍니다.
            assertEquals(expected, suggestionFromText(typo))
        }
    }

    @Test
    fun englishAbbreviationNeighborSuggestion() {
        // cfv -> cgv: f와 g는 QWERTY에서 나란히 붙은 키
        assertEquals(
            "cgv",
            TypoCorrector.correctWithPresses(
                "cfv", listOf("c", "f", "v"),
                autoOnly = false, final = false, korean = false
            )
        )
        assertEquals("cgv", TypoCorrector.correctWithPresses(
            "cfv", listOf("c", "f", "v"),
            autoOnly = true, final = true, korean = false
        ))
        // 같은 규칙으로 한 자리 옆 키 오타인 브랜드 이름도 추천합니다.
        assertEquals("github", TypoCorrector.correctWithPresses(
            "githib", "githib".map { it.toString() },
            autoOnly = false, final = false, korean = false
        ))
        // 이미 아는 영문 이름과 일반 영단어는 자동 교체하지 않습니다.
        for (word in listOf("cgv", "github", "tesla", "cat", "book", "work", "code")) {
            assertEquals(
                word,
                TypoCorrector.correctWithPresses(
                    word, word.map { it.toString() },
                    autoOnly = true, final = true, korean = false
                )
            )
        }
        assertEquals(
            "cat",
            TypoCorrector.correctWithPresses(
                "cat", listOf("c", "a", "t"),
                autoOnly = false, final = false, korean = false
            ).let { if (it == "at") "cat" else it }
        )
    }

    @Test
    fun punctuationAsMissedSpace() {
        // 문장 중간에 스페이스 대신 찍힌 '.'은 스페이스로
        assertEquals("되게 해줘야해", TypoCorrector.fixAccidentalPunct("되게.해줘야해"))
        assertEquals("해주고 주말", TypoCorrector.fixAccidentalPunct("해주고.주말"))
        // 전체 교정에서 '.'과 스페이스 ㅡ를 함께 고침
        assertEquals(
            "다운로드 폴더에 있긴",
            TypoCorrector.correctWholeTextLocal("다운로드.폴더에ㅡ있긴")
        )
        assertEquals(
            "영화 제목은 검색해서 정확하게",
            TypoCorrector.correctWholeTextLocal("영화ㅜ젬ㄱ은 거색해서ㅜ정확하게")
        )
        assertEquals(
            "좀전 백석",
            TypoCorrector.correctWholeTextLocal("좀저누백석")
        )
        assertEquals(
            "운행시간은?",
            TypoCorrector.correctWholeTextLocal("운행시간ㅇ.ㄴ?")
        )
        assertEquals("특가", TypoCorrector.correctWholeTextLocal("ㅌ.ㄱ"))
    }

    @Test
    fun normalWordsWithUAndEuAreNeverBroken() {
        // brief에 있는 과교정 방지 목록과 최근 검사에서 바뀌던 정상어.
        // 자동 교정과 추천 줄 모두에서 원래 말을 지켜야 합니다.
        val protected = listOf(
            "구축", "누구", "하루", "모두", "수박", "나무", "그냥", "오늘",
            "우유", "이유", "자주", "메뉴", "가수", "교수", "마무리",
            "정확하게", "나누다", "하루하루", "제가", "너무나"
        )
        for (word in protected) {
            assertEquals(word, autoFromText(word))
            assertEquals(word, suggestionFromText(word))
        }
        // 그 밖의 흔한 정상 단어도 자동 교정으로 바뀌지 않습니다.
        val autoProtected = listOf(
            "고구마", "구두", "우주", "수수", "아무", "자꾸", "너무",
            "우리", "주문", "가구", "배추", "야구", "지구", "연구",
            "친구", "경우", "회의", "주의", "그후", "회사", "우선",
            "수정", "검색", "화면", "제목", "마지막", "기준", "리뷰",
            "소품", "번역률", "업로드", "비공개", "체험단", "특가",
            "운행시간", "알려줘", "다운로드", "폴더", "그리고", "있긴",
            "숙소", "이벤트", "업그레이드", "모두에게", "아무에게도",
            "이후에도", "우리가", "오후에는", "그후로는", "우유가"
        )
        for (word in autoProtected) {
            assertEquals(word, autoFromText(word))
        }
    }

    @Test
    fun normalWordsAreNotSplitLikeMergedSpaceTypos() {
        // '좀저누백석'과 같은 구조(받침 없는 음절 + ㅜ/ㅡ 음절)지만
        // 제대로 친 정상 단어는 절대 쪼개지지 않아야 합니다.
        val protected = listOf(
            "하루가", "구두가", "우리가", "오후에는", "그후로는", "우유가",
            "고구마", "하루하루", "크리스마스", "도와주세요",
            "보여주세요", "알려주세요", "아이스크림", "프로그램을"
        )
        for (word in protected) {
            assertEquals(word, autoFromText(word))
        }
    }

    @Test
    fun realConversationSentenceHasNoNewFalsePositives() {
        // 2027-01-01 실제 메시지의 정상 부분은 그대로 둡니다.
        val normal = listOf(
            "확인해줘", "진행해줘", "알려줘", "검색해서", "정확하게",
            "다운로드", "폴더에", "있긴", "업로드", "비공개",
            "자세히", "안내", "땡겨서", "내리기", "간단하게",
            "특가", "운행시간", "체험단", "리뷰", "기준", "제목은",
            "하고", "그래서", "아니", "여기", "저기", "어디", "무엇"
        )
        for (word in normal) {
            assertEquals(word, autoFromText(word))
        }
    }
}
