package com.example.test01

import java.text.Normalizer

/**
 * 바깥에서 들어오는 문자열(클립보드 기록 JSON, AI 설정, 사전 가져오기
 * 텍스트, 백업 파일 경로)을 검증하고 다듬는 순수 함수 모음입니다.
 * Android API를 쓰지 않아 JVM 단위 테스트로 그대로 검증합니다.
 *
 * 설계 원칙 (다른 키보드 프로젝트의 검증 전략을 참고한 자체 구현):
 * - 크기를 먼저 제한하고, 손상된 입력은 예외를 던지지 않고 안전하게 비웁니다.
 * - 무엇을 버렸는지 이유별로 셀 수 있게 돌려줍니다.
 * - 경로는 상대 경로만, `..`·절대 경로·드라이브 문자·제어문자를 거부합니다.
 * - 사전 낱말은 NFC로 정규화하고 빈 줄·제어문자·보이지 않는 방향 문자·
 *   깨진 인코딩(U+FFFD)·중복·초대형 줄을 걸러냅니다.
 */
object InputGuard {

    const val MAX_CLIP_ENTRIES = 20
    const val MAX_PINNED_ENTRIES = 50
    const val MAX_CLIP_TEXT = 2000
    const val MAX_CLIP_RAW = 64 * 1024

    const val MAX_ENDPOINT = 512
    const val MAX_MODEL = 128
    const val MAX_API_KEY = 512

    const val MAX_DICT_LINE = 64
    const val MAX_DICT_LINES = 20000
    const val MAX_DICT_RAW = 512 * 1024

    const val MAX_PATH_LENGTH = 256
    const val MAX_PATH_DEPTH = 8

    private val allowedPunct = setOf(
        ".", ",", "!", "?", ";", ":", "#", "*", "♡", "^", "~", "@", "'"
    )

    private val endpointRegex = Regex(
        "^https://[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?" +
            "(?:\\.[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?)*" +
            "(?::[0-9]{1,5})?(?:/[^\\s]*)?$"
    )

    private val modelRegex = Regex("^[A-Za-z0-9][A-Za-z0-9._:/-]{0,127}$")

    private val reservedWindowsNames = setOf(
        "con", "prn", "aux", "nul",
        "com1", "com2", "com3", "com4", "com5", "com6", "com7", "com8", "com9",
        "lpt1", "lpt2", "lpt3", "lpt4", "lpt5", "lpt6", "lpt7", "lpt8", "lpt9"
    )

    // ---------------------------------------------------------------
    // 구두점 · 클립보드
    // ---------------------------------------------------------------

    fun sanitizePunct(raw: String?, default: String = "."): String {
        val value = raw?.trim().orEmpty()
        return if (value in allowedPunct) value else default
    }

    private fun isDisallowedChar(c: Char): Boolean {
        if (c == '\n' || c == '\t') return false
        val code = c.code
        return code < 0x20 || code == 0x7F || code in 0x80..0x9F ||
            c == '\u200B' || c == '\u200C' || c == '\u200D' || c == '\uFEFF' ||
            c in '\u202A'..'\u202E' || c in '\u2066'..'\u2069'
    }

    /**
     * 클립보드 글 하나를 다듬습니다. NUL이 있으면 손상된 데이터로 보고
     * null을 돌려줍니다. 줄바꿈·탭은 남기고 나머지 제어문자와 보이지
     * 않는 방향 문자는 지웁니다. maxLength를 넘으면 앞부분만 씁니다.
     */
    fun sanitizeClipText(raw: String?, maxLength: Int = MAX_CLIP_TEXT): String? {
        if (raw == null) return null
        if (raw.indexOf('\u0000') >= 0) return null
        val cleaned = buildString(raw.length) {
            for (c in raw) {
                if (c == '\r') continue
                if (!isDisallowedChar(c)) append(c)
            }
        }.trim()
        if (cleaned.isEmpty()) return null
        return if (cleaned.length <= maxLength) {
            cleaned
        } else {
            cleaned.substring(0, maxLength)
        }
    }

    /**
     * clip_prefs에 저장된 JSON 문자열 배열을 읽습니다.
     * - 원본이 너무 크거나 배열 구조가 깨져 있으면 빈 목록
     * - 문자열이 아닌 원소와 빈 문자열, 너무 긴 항목은 조용히 버림
     * - 중복은 한 번만, 개수는 maxEntries까지
     */
    fun sanitizeClipEntries(
        raw: String?,
        maxEntries: Int = MAX_CLIP_ENTRIES,
        maxTextLength: Int = MAX_CLIP_TEXT
    ): List<String> {
        if (raw == null) return emptyList()
        if (raw.length > MAX_CLIP_RAW) return emptyList()
        val parsed = parseJsonStringArray(raw) ?: return emptyList()
        val out = LinkedHashSet<String>()
        for (item in parsed) {
            if (item.length > maxTextLength) continue
            val text = sanitizeClipText(item, maxTextLength) ?: continue
            out.add(text)
            if (out.size >= maxEntries) break
        }
        return out.toList()
    }

    /** 클립보드 목록을 안전한 JSON 문자열 배열로 만듭니다. */
    fun encodeClipEntries(
        list: List<String>,
        maxEntries: Int = MAX_CLIP_ENTRIES,
        maxTextLength: Int = MAX_CLIP_TEXT
    ): String {
        val sb = StringBuilder("[")
        val seen = HashSet<String>()
        var count = 0
        for (item in list) {
            if (count >= maxEntries) break
            if (item.length > maxTextLength) continue
            val text = sanitizeClipText(item, maxTextLength) ?: continue
            if (!seen.add(text)) continue
            if (count > 0) sb.append(',')
            appendJsonString(sb, text)
            count++
        }
        sb.append(']')
        return sb.toString()
    }

    private fun appendJsonString(sb: StringBuilder, text: String) {
        sb.append('"')
        for (c in text) {
            when (c) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\n' -> sb.append("\\n")
                '\t' -> sb.append("\\t")
                else -> {
                    if (c.code < 0x20 || c == '\u2028' || c == '\u2029') {
                        sb.append("\\u")
                        sb.append(c.code.toString(16).padStart(4, '0'))
                    } else {
                        sb.append(c)
                    }
                }
            }
        }
        sb.append('"')
    }

    /**
     * 문자열 배열만 담긴 JSON을 읽습니다. 문자열이 아닌 원소는 건너뛰고,
     * 따옴표·이스케이프·쉼표 구조가 깨졌으면 null을 돌려줍니다.
     */
    private fun parseJsonStringArray(raw: String): List<String>? {
        val s = raw.trim()
        if (s.length < 2 || s[0] != '[' || s[s.length - 1] != ']') return null
        val out = mutableListOf<String>()
        var i = 1
        val end = s.length - 1
        fun skipWs() {
            while (i < end && s[i].isWhitespace()) i++
        }
        skipWs()
        if (i == end) return out
        while (true) {
            skipWs()
            if (i >= end) return null
            if (s[i] == '"') {
                val sb = StringBuilder()
                i++
                var closed = false
                while (i < end) {
                    val c = s[i]
                    if (c == '"') {
                        i++
                        closed = true
                        break
                    }
                    if (c == '\\') {
                        i++
                        if (i >= end) return null
                        val e = s[i]
                        when (e) {
                            '"' -> sb.append('"')
                            '\\' -> sb.append('\\')
                            '/' -> sb.append('/')
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                if (i + 4 >= end) return null
                                val hex = s.substring(i + 1, i + 5)
                                val code = hex.toIntOrNull(16) ?: return null
                                sb.append(code.toChar())
                                i += 4
                            }
                            else -> return null
                        }
                        i++
                    } else {
                        if (c.code < 0x20) return null
                        sb.append(c)
                        i++
                    }
                }
                if (!closed) return null
                out.add(sb.toString())
            } else {
                val next = skipJsonValue(s, i, end)
                if (next < 0) return null
                i = next
            }
            skipWs()
            if (i >= end) break
            if (s[i] != ',') return null
            i++
            skipWs()
            if (i >= end) return null
        }
        return out
    }

    private fun skipJsonValue(s: String, start: Int, end: Int): Int {
        var i = start
        var depth = 0
        var inString = false
        while (i < end) {
            val c = s[i]
            if (inString) {
                if (c == '\\') {
                    i += 2
                    continue
                }
                if (c == '"') inString = false
            } else {
                when (c) {
                    '"' -> inString = true
                    '{', '[' -> depth++
                    '}', ']' -> {
                        if (depth == 0) return i
                        depth--
                    }
                    ',' -> if (depth == 0) return i
                }
            }
            i++
        }
        return if (depth == 0 && !inString) end else -1
    }

    // ---------------------------------------------------------------
    // AI 설정
    // ---------------------------------------------------------------

    /**
     * AI 엔드포인트는 https만 받습니다. API 키가 평문으로 나가는
     * http·file·javascript 같은 주소와 제어문자·공백을 막습니다.
     */
    fun sanitizeEndpoint(raw: String?): String {
        val v = raw?.trim().orEmpty()
        if (v.isEmpty() || v.length > MAX_ENDPOINT) return ""
        if (v.any { it.code < 0x20 || it.code == 0x7F }) return ""
        if (!endpointRegex.matches(v)) return ""
        return v
    }

    fun sanitizeModel(raw: String?): String {
        val v = raw?.trim().orEmpty()
        if (v.isEmpty() || v.length > MAX_MODEL) return ""
        return if (modelRegex.matches(v)) v else ""
    }

    fun sanitizeApiKey(raw: String?): String {
        val v = raw?.trim().orEmpty()
        if (v.isEmpty() || v.length > MAX_API_KEY) return ""
        for (c in v) {
            if (c.code < 0x21 || c.code > 0x7E) return ""
        }
        return v
    }

    // ---------------------------------------------------------------
    // 백업 · 사전 가져오기
    // ---------------------------------------------------------------

    /**
     * 백업 등에 쓰는 상대 경로인지 봅니다. 절대 경로, `..`·`.` 조각,
     * 드라이브 문자, UNC 경로, 제어문자, 윈도 Windows 예약 이름,
     * 퍼센트 인코딩으로 숨긴 `..`를 거부합니다.
     */
    fun isSafeRelativePath(path: String?): Boolean {
        if (path == null) return false
        if (path.isEmpty() || path.length > MAX_PATH_LENGTH) return false
        if (path != path.trim()) return false
        if (path.startsWith("/") || path.startsWith("\\") || path.startsWith("~")) {
            return false
        }
        for (c in path) {
            if (c.code < 0x20 || c.code == 0x7F) return false
            if (c in "<>:\"|?*") return false
        }
        if (path.contains("://")) return false
        if (path.contains(':')) return false // 드라이브 문자·ADS(파일명:스트림) 차단
        val parts = path.split('/', '\\')
        if (parts.size > MAX_PATH_DEPTH) return false
        for (part in parts) {
            if (part.isEmpty()) return false
            if (part == "." || part == "..") return false
            if (part.endsWith(" ") || part.endsWith(".")) return false
            val lower = part.lowercase()
            val stem = lower.substringBefore('.')
            if (stem in reservedWindowsNames) return false
        }
        // %2e%2e, %2f, %5c 같은 인코딩으로 숨긴 경로 조각도 봅니다.
        val decoded = percentDecode(path).lowercase()
        if (decoded.contains('%')) return false // 깨진 인코딩
        if (decoded.startsWith("/") || decoded.startsWith("\\")) return false
        if (decoded.contains(':')) return false
        for (part in decoded.split('/', '\\')) {
            if (part == ".." || part == ".") return false
            if (part.isEmpty()) return false
        }
        return true
    }

    private fun percentDecode(text: String): String {
        val out = StringBuilder(text.length)
        var i = 0
        while (i < text.length) {
            val c = text[i]
            if (c == '%') {
                if (i + 2 >= text.length) return text // 깨진 인코딩 표시로 남깁니다
                val hex = text.substring(i + 1, i + 3)
                val code = hex.toIntOrNull(16) ?: return text
                out.append(code.toChar())
                i += 3
            } else {
                out.append(c)
                i++
            }
        }
        return out.toString()
    }

    /** 사전 낱말 하나를 검증하고 NFC로 정규화합니다. 잘못됐으면 null. */
    fun sanitizeDictionaryWord(
        raw: String?,
        maxLength: Int = MAX_DICT_LINE
    ): String? {
        if (raw == null) return null
        if (raw.indexOf('\u0000') >= 0) return null
        val normalized = Normalizer.normalize(raw, Normalizer.Form.NFC).trim()
        if (normalized.isEmpty() || normalized.length > maxLength) return null
        if (normalized == "." || normalized == "..") return null
        if (normalized.startsWith("-") || normalized.startsWith(".")) return null
        if (normalized.any { it.isWhitespace() }) return null
        if (normalized.any { isDisallowedChar(it) }) return null
        if (normalized.indexOf('\uFFFD') >= 0) return null
        for (c in normalized) {
            val allowed = c.isLetterOrDigit() ||
                c == '-' || c == '\'' || c == '.' || c == '_'
            if (!allowed) return null
        }
        return normalized
    }

    data class DictionaryImportResult(
        val words: List<String>,
        val rejectedCount: Int,
        val reasons: Map<String, Int>
    )

    /**
     * 사전 텍스트(한 줄에 낱말 하나)를 검증해 읽습니다.
     * - 파일 전체가 maxBytes를 넘으면 통째로 거부
     * - 줄마다 NFC 정규화 후 빈 줄·제어문자·깨진 인코딩·형식 오류·
     *   너무 긴 줄·중복을 이유별로 세고 안전하게 무시
     * - maxLines를 넘는 줄은 "tooManyLines"로 셈
     */
    fun parseDictionaryImport(
        raw: String?,
        maxLines: Int = MAX_DICT_LINES,
        maxLineLength: Int = MAX_DICT_LINE,
        maxBytes: Int = MAX_DICT_RAW
    ): DictionaryImportResult {
        val reasons = LinkedHashMap<String, Int>()
        fun reject(reason: String) {
            reasons[reason] = (reasons[reason] ?: 0) + 1
        }
        if (raw == null) return DictionaryImportResult(emptyList(), 0, reasons)
        if (raw.length > maxBytes || raw.toByteArray(Charsets.UTF_8).size > maxBytes) {
            reject("tooLarge")
            return DictionaryImportResult(emptyList(), 1, reasons)
        }
        val words = mutableListOf<String>()
        val seen = HashSet<String>()
        var rejected = 0
        val lines = raw.split('\n')
        for ((index, rawLine) in lines.withIndex()) {
            if (index >= maxLines) {
                reject("tooManyLines")
                rejected++
                continue
            }
            val line = rawLine.trimEnd('\r')
            if (line.isEmpty()) {
                reject("blank")
                rejected++
                continue
            }
            if (line.length > maxLineLength) {
                reject("tooLong")
                rejected++
                continue
            }
            if (line.indexOf('\u0000') >= 0 || line.any { it.isDisallowedControlChar() && it != '\t' }) {
                reject("controlChar")
                rejected++
                continue
            }
            if (line.indexOf('\uFFFD') >= 0) {
                reject("badEncoding")
                rejected++
                continue
            }
            val normalized = sanitizeDictionaryWord(line, maxLineLength)
            if (normalized == null) {
                reject("badFormat")
                rejected++
                continue
            }
            if (!seen.add(normalized)) {
                reject("duplicate")
                rejected++
                continue
            }
            words.add(normalized)
        }
        return DictionaryImportResult(words, rejected, reasons)
    }

    private fun Char.isDisallowedControlChar(): Boolean =
        isDisallowedChar(this) && this != '\n' && this != '\t'
}
