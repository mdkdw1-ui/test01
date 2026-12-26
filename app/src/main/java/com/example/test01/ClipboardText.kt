package com.example.test01

/**
 * 클립보드 패널의 미리보기와 붙여넣기용 순수 함수 모음입니다.
 * Android API를 쓰지 않아 JVM 단위 테스트로 그대로 검증합니다.
 */
object ClipboardText {

    /** 목록 버튼에 보여 줄 미리보기 최대 글자 수(코드 포인트 기준, 이모지 1개 = 1) */
    const val PREVIEW_MAX_CODE_POINTS = 80

    /**
     * 붙여넣을 때 한 번에 보내는 최대 글자 수입니다. 아주 긴 글을
     * commitText 한 번으로 보내면 Binder 트랜잭션 한도(약 1MB)에 걸릴 수
     * 있어 나눠 보냅니다.
     */
    const val COMMIT_CHUNK_CHARS = 16_384

    /**
     * 목록 버튼에 보여 줄 미리보기입니다. 줄바꿈·탭은 공백으로 바꾸고,
     * 앞에서 maxCodePoints개(코드 포인트)만 남깁니다. 서로게이트 쌍(이모지)은
     * 중간에서 쪼개지 않습니다. 더 길면 말줄임표(…)를 붙입니다.
     * 화면에 보이는 글자일 뿐, 붙여넣을 때는 원문 전체를 씁니다.
     */
    fun preview(text: String, maxCodePoints: Int = PREVIEW_MAX_CODE_POINTS): String {
        if (maxCodePoints <= 0) return ""
        val flat = buildString(text.length) {
            for (c in text) {
                append(if (c == '\n' || c == '\t' || c == '\r') ' ' else c)
            }
        }
        var count = 0
        var i = 0
        while (i < flat.length && count < maxCodePoints) {
            val cp = flat.codePointAt(i)
            i += Character.charCount(cp)
            count++
        }
        return if (i < flat.length) flat.substring(0, i) + "…" else flat
    }

    /**
     * 클립보드 목록 버튼에 표시할 글자입니다. 미리보기가 잘렸으면 원문
     * 전체 길이를 함께 보여 줘서 다 저장됐는지 알 수 있게 합니다.
     */
    fun label(
        text: String,
        pinned: Boolean,
        maxCodePoints: Int = PREVIEW_MAX_CODE_POINTS
    ): String {
        val prefix = if (pinned) "📌 " else ""
        val fullCount = text.codePointCount(0, text.length)
        if (fullCount > maxCodePoints) {
            return "$prefix${preview(text, maxCodePoints)} (${withCommas(fullCount)}자)"
        }
        return prefix + preview(text, maxCodePoints)
    }

    /**
     * 붙여넣을 글을 chunkChars 이하 조각으로 나눕니다. 이어 붙이면 원문과
     * 똑같고, 서로게이트 쌍(이모지)은 조각 경계에서 쪼개지 않습니다.
     */
    fun chunksForCommit(
        text: String,
        chunkChars: Int = COMMIT_CHUNK_CHARS
    ): List<String> {
        if (text.isEmpty()) return emptyList()
        val limit = chunkChars.coerceAtLeast(2)
        if (text.length <= limit) return listOf(text)
        val out = ArrayList<String>((text.length + limit - 1) / limit)
        var start = 0
        while (start < text.length) {
            var end = minOf(start + limit, text.length)
            if (end < text.length &&
                Character.isHighSurrogate(text[end - 1]) &&
                Character.isLowSurrogate(text[end])
            ) {
                end--
            }
            out.add(text.substring(start, end))
            start = end
        }
        return out
    }

    private fun withCommas(n: Int): String {
        val s = n.toString()
        if (s.length <= 3) return s
        val sb = StringBuilder(s.length + s.length / 3)
        for ((idx, ch) in s.withIndex()) {
            if (idx > 0 && (s.length - idx) % 3 == 0) sb.append(',')
            sb.append(ch)
        }
        return sb.toString()
    }
}
