package com.example.test01

/**
 * 교정 직후 백스페이스 = 그 단어 학습 금지(neverAutoCorrect)입니다.
 *
 * 자동 교정이 적용될 때마다 직전 교정 1건(원문·교정본·시각)을
 * 메모리에 유지합니다. 교정 직후 짧은 시간 안에 백스페이스가
 * 오면 거부 신호로 보고 원문을 차단 목록에 넣어, 이후 자동
 * 교정과 개인 사전 학습 모두에서 제외합니다.
 * 추천 줄의 ↺ 원문 되돌리기를 눌러도 같은 차단이 걸립니다.
 *
 * 프라이버시: 민감 입력창이거나 숫자가 섞인 단어는 기록·차단
 * 목록 저장 자체를 하지 않습니다.
 */
object CorrectionGuard {

    /** 교정 직후 이 시간 안에 온 백스페이스만 거부 신호로 봅니다. */
    const val REJECT_WINDOW_MS = 8_000L

    private const val MAX_BLOCKED = 500

    data class LastCorrection(
        val original: String,
        val corrected: String,
        val atMs: Long
    )

    private val blocked = LinkedHashSet<String>()

    @Volatile
    var lastCorrection: LastCorrection? = null
        private set

    private fun recordable(word: String, sensitive: Boolean): Boolean =
        !sensitive && word.isNotEmpty() && word.length <= 20 &&
            word.none { it.isDigit() || it.isWhitespace() }

    /** 자동 교정이 적용됐을 때 호출합니다. */
    @Synchronized
    fun recordCorrection(
        original: String,
        corrected: String,
        sensitive: Boolean = false,
        nowMs: Long = System.currentTimeMillis()
    ) {
        if (original == corrected) return
        if (!recordable(original, sensitive) ||
            !recordable(corrected, sensitive)
        ) {
            return
        }
        lastCorrection = LastCorrection(original, corrected, nowMs)
    }

    /**
     * 백스페이스가 왔을 때 호출합니다. 직전 교정 직후면 원문을
     * 차단 목록에 넣고 그 원문을 돌려줍니다. 아니면 null입니다.
     */
    @Synchronized
    fun onBackspace(
        sensitive: Boolean = false,
        nowMs: Long = System.currentTimeMillis()
    ): String? {
        val last = lastCorrection ?: return null
        if (sensitive) return null
        if (nowMs - last.atMs !in 0..REJECT_WINDOW_MS) return null
        lastCorrection = null
        block(last.original)
        return last.original
    }

    /** ↺ 원문 되돌리기처럼 명시적으로 거부했을 때 호출합니다. */
    @Synchronized
    fun reject(original: String, sensitive: Boolean = false) {
        if (!recordable(original, sensitive)) return
        if (lastCorrection?.original == original) lastCorrection = null
        block(original)
    }

    private fun block(word: String) {
        blocked.add(word)
        while (blocked.size > MAX_BLOCKED) {
            blocked.remove(blocked.first())
        }
    }

    @Synchronized
    fun isBlocked(word: String): Boolean = word in blocked

    /** 저장용 차단 목록 복사본입니다. */
    @Synchronized
    fun blockedWords(): Set<String> = LinkedHashSet(blocked)

    /** 저장해 둔 차단 목록을 불러옵니다. 숫자·공백 섞인 값은 버립니다. */
    @Synchronized
    fun loadBlocked(words: Collection<String>) {
        blocked.clear()
        for (word in words) {
            if (recordable(word, sensitive = false)) block(word)
        }
    }

    /** 직전 교정 기록만 지웁니다. (입력창이 바뀔 때) */
    @Synchronized
    fun clearLastCorrection() {
        lastCorrection = null
    }

    /** 테스트용 전체 초기화입니다. */
    @Synchronized
    fun reset() {
        blocked.clear()
        lastCorrection = null
    }
}
