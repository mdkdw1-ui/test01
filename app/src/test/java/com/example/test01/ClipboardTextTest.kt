package com.example.test01

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClipboardTextTest {

    @Test
    fun previewFlattensNewlinesAndKeepsShortText() {
        assertEquals("짧은 글", ClipboardText.preview("짧은 글"))
        assertEquals("첫 줄 둘째 줄", ClipboardText.preview("첫 줄\n둘째 줄"))
        assertEquals("탭 공백", ClipboardText.preview("탭\t공백"))
    }

    @Test
    fun previewTruncatesAtCodePointBoundaryWithEllipsis() {
        val emoji = "😀"
        val text = emoji.repeat(100)
        val preview = ClipboardText.preview(text, maxCodePoints = 10)
        assertTrue(preview.endsWith("…"))
        // 이모지 10개 + 말줄임표: 서로게이트 쌍이 쪼개지지 않음
        assertEquals(emoji.repeat(10) + "…", preview)
        assertEquals(11, preview.codePointCount(0, preview.length))

        val exact = emoji.repeat(10)
        assertEquals(exact, ClipboardText.preview(exact, maxCodePoints = 10))
    }

    @Test
    fun labelShowsFullLengthOnlyWhenPreviewIsShortened() {
        val shortText = "반갑습니다"
        assertEquals(shortText, ClipboardText.label(shortText, pinned = false))
        assertEquals("📌 $shortText", ClipboardText.label(shortText, pinned = true))

        val longText = "가".repeat(2500)
        val label = ClipboardText.label(longText, pinned = false)
        assertTrue(label.endsWith("(2,500자)"))
        assertTrue(label.startsWith("가".repeat(80) + "…"))

        val pinnedLong = ClipboardText.label(longText, pinned = true)
        assertTrue(pinnedLong.startsWith("📌 "))
        assertEquals("📌 " + label, pinnedLong)
    }

    @Test
    fun chunksForCommitReturnWholeTextForSmallInput() {
        assertEquals(emptyList<String>(), ClipboardText.chunksForCommit(""))
        assertEquals(listOf("짧은 글"), ClipboardText.chunksForCommit("짧은 글"))
        val exact = "가".repeat(10)
        assertEquals(listOf(exact), ClipboardText.chunksForCommit(exact, chunkChars = 10))
    }

    @Test
    fun chunksForCommitJoinBackToOriginal() {
        val text = (1..5000).joinToString("\n") { "줄 $it 😀 한국어 텍스트" }
        val chunks = ClipboardText.chunksForCommit(text, chunkChars = 1024)
        assertTrue(chunks.size > 1)
        assertTrue(chunks.all { it.length <= 1024 })
        assertEquals(text, chunks.joinToString(""))
    }

    @Test
    fun chunksForCommitNeverSplitSurrogatePairs() {
        // 경계가 정확히 이모지(서로게이트 쌍) 중간에 걸리도록 chunkChars=2
        val text = "a😀b😀c"
        val chunks = ClipboardText.chunksForCommit(text, chunkChars = 2)
        assertEquals(text, chunks.joinToString(""))
        for (chunk in chunks) {
            assertFalse(chunk.isEmpty())
            val first = chunk[0]
            val last = chunk[chunk.length - 1]
            // 조각이 서로게이트 쌍의 반쪽에서 시작하거나 끝나면 안 됨
            assertFalse(Character.isLowSurrogate(first))
            assertFalse(Character.isHighSurrogate(last))
        }
        // 모든 이모지가 온전히 한 조각 안에 남아 있음
        assertTrue(chunks.contains("😀"))
    }
}
