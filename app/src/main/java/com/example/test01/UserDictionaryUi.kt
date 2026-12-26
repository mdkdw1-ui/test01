package com.example.test01

/**
 * 설정 화면의 '내 단어 사전' 카드와 '학습 금지' 목록을 다루는 순수 로직입니다.
 * Android API를 쓰지 않아 JVM 단위 테스트로 그대로 검증합니다.
 *
 * 저장 형식은 키보드 서비스가 읽는 SharedPreferences
 * (`user_dictionary` / `words_text`)와 같습니다 — 한 줄에 낱말 하나.
 * 여기서는 [InputGuard.parseDictionaryImport]로 검증한 낱말만 남기고,
 * 같은 규칙(빈 줄·중복·제어 문자·너무 긴 줄·형식 오류 제외)으로 셉니다.
 */
object UserDictionaryUi {

    const val PREFS = "user_dictionary"
    const val KEY_TEXT = "words_text"
    const val GUARD_PREFS = "correction_guard"
    const val KEY_BLOCKED = "never_auto_correct"

    data class SaveResult(
        val savedText: String,
        val wordCount: Int,
        val rejectedCount: Int,
        val reasonCounts: Map<String, Int>,
        val message: String
    )

    /**
     * 사용자가 입력한 사전 텍스트를 검증해 저장할 텍스트와 안내 문구를 만듭니다.
     * 비어 있으면 빈 사전으로 저장합니다(사전 비우기로도 쓸 수 있습니다).
     */
    fun save(raw: String?): SaveResult {
        if (raw.isNullOrBlank()) {
            return SaveResult(
                savedText = "",
                wordCount = 0,
                rejectedCount = 0,
                reasonCounts = emptyMap(),
                message = "사전이 비어 있습니다. 단어를 한 줄에 하나씩 입력하세요."
            )
        }
        val parsed = InputGuard.parseDictionaryImport(raw)
        val savedText = parsed.words.joinToString("\n")
        return SaveResult(
            savedText = savedText,
            wordCount = parsed.words.size,
            rejectedCount = parsed.rejectedCount,
            reasonCounts = parsed.reasons,
            message = saveMessage(parsed.words.size, parsed.rejectedCount, parsed.reasons)
        )
    }

    fun saveMessage(
        wordCount: Int,
        rejectedCount: Int,
        reasons: Map<String, Int>
    ): String {
        val base = if (wordCount > 0) {
            "사전에 ${wordCount}개 단어를 저장했습니다."
        } else {
            "저장할 수 있는 단어가 없습니다."
        }
        if (rejectedCount <= 0) return base
        val detail = reasons.entries
            .filter { it.value > 0 }
            .joinToString(", ") { "${reasonLabel(it.key)} ${it.value}개" }
        return base + " 제외 ${rejectedCount}개" + if (detail.isEmpty()) "" else " ($detail)"
    }

    /** [InputGuard.parseDictionaryImport]의 거부 사유 키를 화면에 보여 줄 말로 바꿉니다. */
    fun reasonLabel(reason: String): String = when (reason) {
        "blank" -> "빈 줄"
        "tooLong" -> "너무 긴 줄"
        "controlChar" -> "제어 문자"
        "badEncoding" -> "깨진 글자"
        "badFormat" -> "낱말 형식 아님"
        "duplicate" -> "중복"
        "tooManyLines" -> "줄 수 초과"
        "tooLarge" -> "전체 용량 초과"
        else -> reason
    }

    /** 사전 카드 위의 한 줄 요약입니다. 예: "사전 단어 12개 · 학습 금지 3개" */
    fun statusLine(wordCount: Int, blockedCount: Int): String =
        "사전 단어 ${wordCount}개 · 학습 금지 ${blockedCount}개"

    /** 학습 금지 목록을 비운 뒤 보여 줄 문구입니다. */
    fun blockedClearMessage(blockedCount: Int): String =
        if (blockedCount <= 0) {
            "비울 학습 금지 단어가 없습니다."
        } else {
            "학습 금지 단어 ${blockedCount}개를 비웠습니다. 이제 다시 자동 교정됩니다."
        }

    /**
     * 학습 금지 단어는 500개까지 쌓이므로 화면에는 앞의 몇 개만
     * 쉼표로 이어 보여 줍니다. 나머지는 "외 N개"로 줄입니다.
     */
    fun blockedPreview(words: Collection<String>, maxShown: Int = 6): String {
        if (words.isEmpty()) return ""
        val shown = words.take(maxShown.coerceAtLeast(1)).joinToString(", ")
        val rest = words.size - maxShown
        return if (rest > 0) "$shown 외 ${rest}개" else shown
    }
}
