package com.example.test01

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.Normalizer

class InputGuardTest {

    @Test
    fun endpointAcceptsOnlyHttpsUrls() {
        assertEquals(
            "https://api.groq.com/openai/v1/chat/completions",
            InputGuard.sanitizeEndpoint(
                "  https://api.groq.com/openai/v1/chat/completions  "
            )
        )
        assertEquals(
            "https://generativelanguage.googleapis.com/v1beta/openai/chat/completions",
            InputGuard.sanitizeEndpoint(
                "https://generativelanguage.googleapis.com/v1beta/openai/chat/completions"
            )
        )
        assertEquals("", InputGuard.sanitizeEndpoint("http://api.groq.com/v1"))
        assertEquals("", InputGuard.sanitizeEndpoint("file:///etc/passwd"))
        assertEquals("", InputGuard.sanitizeEndpoint("javascript:alert(1)"))
        assertEquals("", InputGuard.sanitizeEndpoint("https://user:pass@evil.com/v1"))
        assertEquals("", InputGuard.sanitizeEndpoint("https://example.com/v1\nHeader"))
        assertEquals("", InputGuard.sanitizeEndpoint("https://example.com/a b"))
        assertEquals("", InputGuard.sanitizeEndpoint("https://"))
        assertEquals("", InputGuard.sanitizeEndpoint("https://example.com/" + "a".repeat(600)))
        assertEquals("", InputGuard.sanitizeEndpoint(null))
        assertEquals("", InputGuard.sanitizeEndpoint(""))
        assertTrue(InputGuard.sanitizeEndpoint("https://localhost:8080/v1").isNotEmpty())
    }

    @Test
    fun modelAndApiKeyRejectBadCharacters() {
        assertEquals("openai/gpt-oss-120b", InputGuard.sanitizeModel(" openai/gpt-oss-120b "))
        assertEquals("gemini-3.5-flash-lite", InputGuard.sanitizeModel("gemini-3.5-flash-lite"))
        assertEquals("", InputGuard.sanitizeModel("model name with spaces"))
        assertEquals("", InputGuard.sanitizeModel("모델"))
        assertEquals("", InputGuard.sanitizeModel("a".repeat(200)))
        assertEquals("", InputGuard.sanitizeModel(null))

        assertEquals("gsk_abc123-XYZ", InputGuard.sanitizeApiKey(" gsk_abc123-XYZ "))
        assertEquals("", InputGuard.sanitizeApiKey("key with space"))
        assertEquals("", InputGuard.sanitizeApiKey("key\nnewline"))
        assertEquals("", InputGuard.sanitizeApiKey("키"))
        assertEquals("", InputGuard.sanitizeApiKey("k".repeat(600)))
        assertEquals("", InputGuard.sanitizeApiKey(null))
    }

    @Test
    fun punctOnlyAllowsKeyboardMarks() {
        assertEquals("?", InputGuard.sanitizePunct("?"))
        assertEquals("♡", InputGuard.sanitizePunct("♡"))
        assertEquals(".", InputGuard.sanitizePunct(null))
        assertEquals(".", InputGuard.sanitizePunct(".."))
        assertEquals(".", InputGuard.sanitizePunct("\u0000"))
    }

    @Test
    fun clipEntriesSalvageValidStringsAndIgnoreBadOnes() {
        assertEquals(
            listOf("가", "나", "마"),
            InputGuard.sanitizeClipEntries("[\"가\",\"나\",null,42,\"\",\"가\",\"마\"]")
        )
        assertEquals(emptyList<String>(), InputGuard.sanitizeClipEntries("["))
        assertEquals(emptyList<String>(), InputGuard.sanitizeClipEntries("{\"a\":1}"))
        assertEquals(emptyList<String>(), InputGuard.sanitizeClipEntries("[\"끝까지"))
        assertEquals(emptyList<String>(), InputGuard.sanitizeClipEntries("[\"a\" \"b\"]"))
        assertEquals(emptyList<String>(), InputGuard.sanitizeClipEntries(null))
        // 초대형 원본은 통째로 무시
        val huge = "[\"" + "a".repeat(InputGuard.MAX_CLIP_RAW + 10) + "\"]"
        assertEquals(emptyList<String>(), InputGuard.sanitizeClipEntries(huge))
    }

    @Test
    fun clipEntriesDropOversizedAndCleanControlCharacters() {
        val longItem = "가".repeat(11)
        val okItem = "나".repeat(10)
        // 상한을 넘는 항목은 중간에서 자르지 않고 통째로 버림
        assertEquals(
            listOf(okItem),
            InputGuard.sanitizeClipEntries("[\"$longItem\",\"$okItem\"]", maxTextLength = 10)
        )
        assertEquals(
            listOf("가나다\n라"),
            InputGuard.sanitizeClipEntries("[\"가\\u0007나\\u200b다\\n라\"]")
        )
        // NUL이 든 항목은 손상으로 보고 버림
        assertEquals(
            emptyList<String>(),
            InputGuard.sanitizeClipEntries("[\"가\\u0000나\"]")
        )
        // ZWJ(U+200D)는 이모지 조합에 필요하므로 남김
        val family = "👨‍👩‍👧‍👦"
        assertTrue(family.contains('\u200D'))
        assertEquals(
            listOf(family),
            InputGuard.sanitizeClipEntries("[\"$family\"]")
        )
        // 개수 제한
        val many = (1..25).joinToString(",", "[", "]") { "\"항목$it\"" }
        assertEquals(20, InputGuard.sanitizeClipEntries(many).size)
    }

    @Test
    fun clipTextPreservesLongTextWithoutTruncation() {
        // v2.19~v2.22 버그: 클립보드 글이 2,000자에서 잘렸습니다.
        val longText = buildString {
            for (i in 1..4000) append("줄$i ")
        }
        assertTrue(longText.length > 2000)
        val sanitized = InputGuard.sanitizeClipText(longText)
        assertEquals(longText, sanitized)
        assertEquals(longText.length, sanitized!!.length)
    }

    @Test
    fun clipTextRejectsOverLimitInsteadOfTruncating() {
        assertNull(InputGuard.sanitizeClipText("가".repeat(11), maxLength = 10))
        assertEquals("가".repeat(10), InputGuard.sanitizeClipText("가".repeat(10), maxLength = 10))
        assertNull(InputGuard.sanitizeClipText(" \n\t "))
        assertNull(InputGuard.sanitizeClipText(null))
    }

    @Test
    fun clipTextKeepsWhitespaceNewlinesAndEmojiZwj() {
        val text = "  들여쓰기\n\t탭\t\"따옴표\" \\ 백슬래시\n👨‍👩‍👧‍👦 👩‍💻 🏳️‍🌈 🇰🇷\n끝\n"
        assertEquals(text, InputGuard.sanitizeClipText(text))
        // CRLF는 LF로 맞춥니다.
        assertEquals("가\n나", InputGuard.sanitizeClipText("가\r\n나"))
    }

    @Test
    fun clipHistoryKeepsLongEntriesBeyondOld64KbLimit() {
        // 2,000자 초과 항목 20개(JSON 64KB 초과)가 그대로 왕복해야 합니다.
        val entries = (1..20).map { i -> "항목$i " + "가".repeat(5000) + " 끝" }
        val encoded = InputGuard.encodeClipEntries(entries)
        assertTrue(encoded.length > 64 * 1024)
        assertEquals(entries, InputGuard.sanitizeClipEntries(encoded))
    }

    @Test
    fun clipEntriesRoundTripLargeMultilineEmojiText() {
        val large = (1..300).joinToString("\n") {
            "줄 $it: \"따옴표\" \\ 👨‍👩‍👧‍👦 " + "나".repeat(30)
        }
        val list = listOf(large, "둘째\t탭")
        assertTrue(large.length > 10_000)
        val encoded = InputGuard.encodeClipEntries(list)
        assertEquals(list, InputGuard.sanitizeClipEntries(encoded))
    }

    @Test
    fun clipEntriesSkipOversizedInsteadOfTruncating() {
        val tooLong = "가".repeat(11)
        val ok = "나".repeat(10)
        val encoded = InputGuard.encodeClipEntries(listOf(tooLong, ok), maxTextLength = 10)
        assertEquals(listOf(ok), InputGuard.sanitizeClipEntries(encoded, maxTextLength = 10))
        assertEquals(
            listOf(ok),
            InputGuard.sanitizeClipEntries("[\"$tooLong\",\"$ok\"]", maxTextLength = 10)
        )
    }

    @Test
    fun clipEntriesRespectTotalBudgetByDroppingOldestWholeEntries() {
        val a = "가".repeat(40)
        val b = "나".repeat(40)
        val c = "다".repeat(40)
        val encoded = InputGuard.encodeClipEntries(
            listOf(a, b, c),
            maxTextLength = 100,
            maxTotalChars = 100
        )
        assertEquals(
            listOf(a, b),
            InputGuard.sanitizeClipEntries(
                encoded, maxTextLength = 100, maxTotalChars = 100
            )
        )
        // 남은 항목은 중간에서 잘리지 않은 원문 그대로입니다.
        assertTrue(encoded.contains(a))
        assertTrue(encoded.contains(b))
        assertFalse(encoded.contains(c))
    }

    @Test
    fun clipEncodeRoundTripsAndEscapes() {
        val list = listOf("따옴표\"와\\백슬래시", "줄바꿈\n탭\t있음", "중복", "중복", "", "끝")
        val encoded = InputGuard.encodeClipEntries(list)
        assertEquals(
            listOf("따옴표\"와\\백슬래시", "줄바꿈\n탭\t있음", "중복", "끝"),
            InputGuard.sanitizeClipEntries(encoded)
        )
        assertFalse(encoded.contains("\n탭"))
        val capped = InputGuard.encodeClipEntries((1..30).map { "항목$it" })
        assertEquals(20, InputGuard.sanitizeClipEntries(capped).size)
    }

    @Test
    fun relativePathGuardBlocksTraversalAndAbsolutePaths() {
        assertTrue(InputGuard.isSafeRelativePath("safe/backup.json"))
        assertTrue(InputGuard.isSafeRelativePath("사전/단어목록.txt"))
        assertTrue(InputGuard.isSafeRelativePath("dict.txt"))
        assertTrue(InputGuard.isSafeRelativePath("a/b/c/d.json"))

        assertFalse(InputGuard.isSafeRelativePath(null))
        assertFalse(InputGuard.isSafeRelativePath(""))
        assertFalse(InputGuard.isSafeRelativePath("../evil.txt"))
        assertFalse(InputGuard.isSafeRelativePath("..\\evil.txt"))
        assertFalse(InputGuard.isSafeRelativePath("a/../../b"))
        assertFalse(InputGuard.isSafeRelativePath("a/.."))
        assertFalse(InputGuard.isSafeRelativePath("a/./b"))
        assertFalse(InputGuard.isSafeRelativePath("a//b"))
        assertFalse(InputGuard.isSafeRelativePath("/etc/passwd"))
        assertFalse(InputGuard.isSafeRelativePath("\\\\server\\share\\x"))
        assertFalse(InputGuard.isSafeRelativePath("C:\\Windows\\x"))
        assertFalse(InputGuard.isSafeRelativePath("file:///x"))
        assertFalse(InputGuard.isSafeRelativePath("~/.ssh/id"))
        assertFalse(InputGuard.isSafeRelativePath("a/file:stream"))
        assertFalse(InputGuard.isSafeRelativePath("con.txt"))
        assertFalse(InputGuard.isSafeRelativePath("dir/aux"))
        assertFalse(InputGuard.isSafeRelativePath("dir/file "))
        assertFalse(InputGuard.isSafeRelativePath("a/%2e%2e/b"))
        assertFalse(InputGuard.isSafeRelativePath("a/%2f.."))
        assertFalse(InputGuard.isSafeRelativePath("a/" + "b/".repeat(20) + "c"))
        assertFalse(InputGuard.isSafeRelativePath("a/\u0001b"))
    }

    @Test
    fun dictionaryImportReportsReasonsAndNormalizes() {
        val nfd = Normalizer.normalize("한글", Normalizer.Form.NFD)
        val raw = listOf(
            "사과",
            "",
            "  ",
            "사과",              // duplicate
            "한 글자 아님",       // badFormat (공백)
            "가\u0007나",         // controlChar
            "가\uFFFD나",         // badEncoding
            "가".repeat(InputGuard.MAX_DICT_LINE + 1), // tooLong
            "\u200B보이지않음",   // zero-width → badFormat
            "a/b",               // badFormat
            "F-16",
            "MySQL8.0",
            nfd
        ).joinToString("\n")
        val result = InputGuard.parseDictionaryImport(raw)
        assertEquals(listOf("사과", "F-16", "MySQL8.0", "한글"), result.words)
        assertEquals(1, result.reasons["blank"]) // 빈 줄 2개 중? 아래에서 확인
    }

    @Test
    fun dictionaryImportCountsEachReason() {
        val raw = listOf(
            "사과",
            "",
            "사과",
            "한 글자 아님",
            "가\u0007나",
            "가\uFFFD나",
            "가".repeat(InputGuard.MAX_DICT_LINE + 1),
            "\u200B보이지않음"
        ).joinToString("\r\n")
        val result = InputGuard.parseDictionaryImport(raw)
        assertEquals(listOf("사과"), result.words)
        assertEquals(7, result.rejectedCount)
        assertEquals(1, result.reasons["blank"])
        assertEquals(1, result.reasons["duplicate"])
        assertEquals(1, result.reasons["badFormat"])
        assertEquals(2, result.reasons["controlChar"]) // \u0007 과 \u200B
        assertEquals(1, result.reasons["badEncoding"])
        assertEquals(1, result.reasons["tooLong"])
    }

    @Test
    fun dictionaryImportRejectsOversizedFileAndCapsLines() {
        val huge = "가\n".repeat(1)
        val big = huge.repeat(InputGuard.MAX_DICT_RAW)
        val tooLarge = InputGuard.parseDictionaryImport(big)
        assertEquals(emptyList<String>(), tooLarge.words)
        assertEquals(1, tooLarge.reasons["tooLarge"])

        val lines = (1..6).joinToString("\n") { "낱말$it" }
        val capped = InputGuard.parseDictionaryImport(lines, maxLines = 3)
        assertEquals(listOf("낱말1", "낱말2", "낱말3"), capped.words)
        assertEquals(3, capped.reasons["tooManyLines"])

        assertNull(InputGuard.sanitizeDictionaryWord("가 나"))
        assertNull(InputGuard.sanitizeDictionaryWord(""))
        assertNull(InputGuard.sanitizeDictionaryWord(".."))
        assertNull(InputGuard.sanitizeDictionaryWord("-시작"))
        assertEquals("사과", InputGuard.sanitizeDictionaryWord(" 사과 "))
    }

    @Test
    fun keyGeometryMatchesKeyboardCoordinates() {
        // 백스페이스는 ㅡ 오른쪽 빈칸까지 합쳐 1.5칸
        assertEquals(1.5f, KeyGeometry.backspace.width, 0.001f)
        assertEquals("ㅡ", KeyGeometry.hitTest(6.4f, 3.5f))
        // 예전에 터치가 먹히지 않던 6.5~7.0 빈칸이 이제 백스페이스다
        assertEquals("⌫", KeyGeometry.hitTest(6.6f, 3.5f))
        assertEquals("⌫", KeyGeometry.hitTest(7.9f, 3.5f))
        assertEquals("⌫", KeyGeometry.hitTest(7.5f, 3.5f))
        // 백스페이스 위의 ㅣ는 그대로 ㅣ
        assertEquals("ㅣ", KeyGeometry.hitTest(7.5f, 2.9f))
        assertEquals(" ", KeyGeometry.hitTest(4.0f, 4.5f))
    }

    @Test
    fun keyGeometryDerivesNearBackspaceAndSpaceVowels() {
        val nearBackspace = KeyGeometry.nearBackspaceVowels()
        assertTrue(nearBackspace.containsAll(setOf("ㅡ", "ㅣ", "ㅏ", "ㅓ", "ㅔ", "ㅐ", "ㅗ", "ㅜ")))
        assertTrue(nearBackspace.containsAll(setOf("ㅖ", "ㅒ", "ㅕ", "ㅛ", "ㅠ", "ㅢ")))
        assertFalse(nearBackspace.contains("ㅂ"))
        assertFalse(nearBackspace.contains("ㅍ"))
        assertFalse(nearBackspace.contains("ㅋ"))

        assertEquals(setOf("ㅜ", "ㅡ", "ㅠ", "ㅢ"), KeyGeometry.nearSpaceVowels())
        assertTrue(KeyGeometry.isNearBackspace("ㅡ"))
        assertTrue(KeyGeometry.isNearBackspace("ㅖ"))
        assertFalse(KeyGeometry.isNearBackspace("ㄱ"))
        assertTrue(KeyGeometry.isNearSpace("ㅜ"))
        assertTrue(KeyGeometry.isNearSpace("ㅡ"))
        assertFalse(KeyGeometry.isNearSpace("ㅏ"))

        val koreanNeighbors = KeyGeometry.backspaceNeighbors()
        assertTrue(koreanNeighbors.containsAll(setOf("ㅡ", "ㅣ", "ㅏ")))
        val englishNeighbors = KeyGeometry.backspaceNeighbors(english = true)
        assertTrue(englishNeighbors.containsAll(setOf("l", "p", "0")))
        assertEquals(0f, KeyGeometry.distance(
            KeyGeometry.koreanKeys.getValue("ㅡ"), KeyGeometry.backspace
        ), 0.001f)
    }
}
