package com.example.test01

/**
 * v2.31: 키보드 맨 아래 줄 기호 버튼들의 배치입니다.
 *
 * - 왼쪽 기호 버튼(아래줄 맨 왼쪽, "기호"):
 *   짧게 누르면 기호 레이어(!#1 ↔ 가)를 열고 닫습니다.
 *   v2.26에 있던 400ms 롱프레스 빠른 기호 팝업은 v2.31에서 없앴습니다.
 * - 왼쪽 구두점 버튼("?", 기본값 고정):
 *   오른쪽 구두점 버튼과 같은 모양으로 스페이스 왼쪽에 둡니다.
 *   한 번 탭하면 바로 ? 가 입력됩니다.
 * - 오른쪽 구두점 버튼(아래줄 스페이스 오른쪽, 마지막에 고른 기호):
 *   예전처럼 마지막 기호를 기억하고, 길게 누르면 구두점 팝업
 *   ([punctSymbols])이 열립니다.
 *
 * 두 구두점 버튼의 기호는 여기 한곳에서 관리해, 화면의 버튼과 입력
 * 처리(SymbolPopup.isPunctSymbol)가 어긋나지 않게 합니다.
 */
object SymbolPopup {

    // 왼쪽 기호 버튼의 키 토큰입니다(일반 모드: 기호 레이어 열기,
    // 기호 레이어: 한글로 돌아가기).
    const val LEFT_KEY = "?!"
    const val LEFT_KEY_SYMBOL_MODE = "가"

    // 스페이스 왼쪽의 기본 '?' 버튼입니다. 한 번 탭하면 바로 ? 가 입력됩니다.
    const val DEFAULT_QUESTION_KEY = "?"

    const val PUNCT_COLUMNS = 7

    // 오른쪽 구두점 버튼 팝업 (기존 13개 그대로 — InputGuard.allowedPunct와
    // 같은 목록이라 마지막 기호로 기억(sanitizePunct)될 수 있습니다).
    val punctSymbols: List<String> = listOf(
        "#", "*", "♡", "^", "~", "@", "'", "!", "?", ",", ".", ";", ":"
    )

    fun punctRows(): List<List<String>> = punctSymbols.chunked(PUNCT_COLUMNS)

    /**
     * 아래줄 오른쪽 구두점 키는 무엇으로 바뀌어 있든(. ; ! ? # ♡ …)
     * 눌렀을 때 조합 글자가 아니라 기호가 바로 입력돼야 하고,
     * 길게 누르면 팝업이 열려야 합니다. 스페이스 왼쪽의 기본 ? 키도
     * 같은 기호 입력 경로를 씁니다. 두 판단을 이 목록 하나로 맞춥니다.
     */
    fun isPunctSymbol(key: String): Boolean = key in punctSymbols

    // 아래줄 가중치(총 10칸).
    // 일반 모드: 기호 · 한/영 · 📋 · ? · 스페이스 · 구두점 · 🎤 · ⏎
    // '?'와 오른쪽 구두점이 같은 너비로 스페이스를 사이에 두고
    // 대칭으로 서고, 스페이스가 가장 넓습니다(2.9칸).
    val normalBottomWeights: List<Float> =
        listOf(1.05f, 0.95f, 0.9f, 0.95f, 2.9f, 0.95f, 0.9f, 1.4f)

    // 기호 모드: 가 · 한/영 · , · ? · 스페이스 · 구두점 · ⏎
    val symbolBottomWeights: List<Float> =
        listOf(1.2f, 1.0f, 0.95f, 1.0f, 3.5f, 1.0f, 1.35f)

    fun weightSum(weights: List<Float>): Float = weights.sum()
}
