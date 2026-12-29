package com.example.test01

/**
 * v2.26: 키보드 맨 아래 줄 기호 버튼들의 기호 목록·배치입니다.
 *
 * - 왼쪽 기호 버튼(아래줄 맨 왼쪽, "기호"):
 *   짧게 누르면 기호 레이어(!#1 ↔ 가)를 열고 닫고,
 *   길게 누르면 빠른 기호 팝업([quickSymbols])이 떠서
 *   ? ! . , ~ - / @ ' " ( ) : ; 를 골라 바로 입력합니다.
 * - 오른쪽 구두점 버튼(아래줄 스페이스 오른쪽, 마지막에 고른 기호):
 *   예전처럼 마지막 기호를 기억하고, 길게 누르면 구두점 팝업
 *   ([punctSymbols])이 열립니다. 왼쪽 버튼이 생겨도 그대로 둡니다.
 *
 * 두 팝업의 기호는 여기 한곳에서만 관리해, 화면의 버튼과 입력
 * 처리(SymbolPopup.isPunctSymbol)가 어긋나지 않게 합니다.
 */
object SymbolPopup {

    // 왼쪽 기호 버튼의 키 토큰입니다(일반 모드: 기호 레이어 열기,
    // 기호 레이어: 한글로 돌아가기). keyRow의 quickSymbolKey와 같습니다.
    const val LEFT_KEY = "?!"
    const val LEFT_KEY_SYMBOL_MODE = "가"

    const val QUICK_COLUMNS = 7
    const val PUNCT_COLUMNS = 7

    // 왼쪽 기호 버튼을 길게 누르면 뜨는 빠른 기호 (2줄 × 7칸 = 14개).
    // 첫 줄 맨 앞은 가장 자주 쓰는 ? ! . , 로 둡니다.
    val quickSymbols: List<String> = listOf(
        "?", "!", ".", ",", "~", "-", "/",
        "@", "'", "\"", "(", ")", ":", ";"
    )

    // 오른쪽 구두점 버튼 팝업 (기존 13개 그대로 — InputGuard.allowedPunct와
    // 같은 목록이라 마지막 기호로 기억(sanitizePunct)될 수 있습니다).
    val punctSymbols: List<String> = listOf(
        "#", "*", "♡", "^", "~", "@", "'", "!", "?", ",", ".", ";", ":"
    )

    fun quickRows(): List<List<String>> = quickSymbols.chunked(QUICK_COLUMNS)

    fun punctRows(): List<List<String>> = punctSymbols.chunked(PUNCT_COLUMNS)

    /**
     * 아래줄 오른쪽 구두점 키는 무엇으로 바뀌어 있든(. ; ! ? # ♡ …)
     * 눌렀을 때 조합 글자가 아니라 기호가 바로 입력돼야 하고,
     * 길게 누르면 팝업이 열려야 합니다. 두 판단을 이 목록 하나로 맞춥니다.
     */
    fun isPunctSymbol(key: String): Boolean = key in punctSymbols

    // 아래줄 가중치(총 10칸). 왼쪽 기호 버튼과 오른쪽 구두점 버튼이 같은
    // 너비로 양 끝에 서고, 스페이스가 가장 넓게 남도록 나눕니다.
    // 일반 모드: 기호 · 한/영 · 📋 · 스페이스 · 구두점 · 🎤 · ⏎
    val normalBottomWeights: List<Float> = listOf(1.2f, 1f, 1f, 3.4f, 1.2f, 1f, 1.2f)

    // 기호 모드: 가(한글) · 한/영 · , · 스페이스 · 구두점 · ⏎
    val symbolBottomWeights: List<Float> = listOf(1.2f, 1f, 1f, 4.4f, 1.2f, 1.2f)

    fun weightSum(weights: List<Float>): Float = weights.sum()
}
