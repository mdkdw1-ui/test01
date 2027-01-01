package com.example.test01

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * v2.31: 아래줄 왼쪽에 기본 '?' 버튼을 추가하고(우하 구두점 버튼과 대칭),
 * 기호 버튼의 400ms 롱프레스 빠른 기호 팝업을 없앤 배치를 검증합니다.
 *
 * - 일반 모드 순서: 기호 · 한/영 · 📋 · ? · 스페이스 · 구두점 · 🎤 · ⏎
 * - 기호 모드 순서: 가 · 한/영 · , · ? · 스페이스 · 구두점 · ⏎
 * - '?' 한 번 탭 = 바로 ? 입력 (구두점 직접 입력 경로)
 * - 오른쪽 구두점 버튼의 길게 누르기 구두점 팝업은 그대로 유지
 */
class SymbolPopupTest {

    // ---------- 기본 '?' 버튼 ----------

    @Test
    fun defaultQuestionKeyEntersQuestionMarkDirectly() {
        assertEquals("?", SymbolPopup.DEFAULT_QUESTION_KEY)
        // 오른쪽 구두점 버튼과 같은 직접 입력 경로를 씁니다.
        assertTrue(SymbolPopup.isPunctSymbol("?"))
    }

    // ---------- 기존 오른쪽 구두점 팝업 유지 ----------

    @Test
    fun punctSymbolsAreUnchangedAndRememberable() {
        assertEquals(
            listOf("#", "*", "♡", "^", "~", "@", "'", "!", "?", ",", ".", ";", ":"),
            SymbolPopup.punctSymbols
        )
        // 기존 팝업에서 고른 기호는 last_punct로 기억되므로
        // InputGuard.sanitizePunct를 그대로 통과해야 합니다.
        for (mark in SymbolPopup.punctSymbols) {
            assertEquals(mark, InputGuard.sanitizePunct(mark, "?"))
        }
        val rows = SymbolPopup.punctRows()
        assertEquals(2, rows.size)
        assertEquals(7, rows[0].size)
        assertEquals(6, rows[1].size)
        assertEquals(SymbolPopup.punctSymbols, rows.flatten())
    }

    @Test
    fun isPunctSymbolMatchesDirectInputKeys() {
        for (mark in SymbolPopup.punctSymbols) {
            assertTrue("$mark 는 구두점 기호여야 합니다", SymbolPopup.isPunctSymbol(mark))
        }
        for (key in listOf("ㅂ", "a", " ", "한/영", "기호", "가", "⏎", "1/2", "📋", "🎤")) {
            assertFalse("$key 는 구두점 기호가 아닙니다", SymbolPopup.isPunctSymbol(key))
        }
    }

    // ---------- 아래줄 배치 ----------

    @Test
    fun bottomWeightsPutQuestionAndPunctSymmetricallyAroundSpace() {
        val normal = SymbolPopup.normalBottomWeights
        // 기호 · 한/영 · 📋 · ? · 스페이스 · 구두점 · 🎤 · ⏎
        assertEquals(8, normal.size)
        assertEquals(10f, SymbolPopup.weightSum(normal), 0.001f)
        // '?'(3)와 오른쪽 구두점(5)이 스페이스(4)를 사이에 두고 대칭입니다.
        assertEquals(normal[3], normal[5], 0.001f)
        // 스페이스가 가장 넓고, 다른 키는 너무 좁아지지 않습니다.
        assertEquals(normal.max(), normal[4], 0.001f)
        assertTrue(normal.all { it >= 0.9f })
        assertTrue(normal[4] >= 2.8f)

        val symbol = SymbolPopup.symbolBottomWeights
        // 가 · 한/영 · , · ? · 스페이스 · 구두점 · ⏎
        assertEquals(7, symbol.size)
        assertEquals(10f, SymbolPopup.weightSum(symbol), 0.001f)
        assertEquals(symbol[3], symbol[5], 0.001f)
        assertEquals(symbol.max(), symbol[4], 0.001f)
        assertTrue(symbol.all { it >= 0.95f })
        assertTrue(symbol[4] >= 3.2f)
    }

    @Test
    fun geometryMatchesBottomRowWithoutOverlap() {
        // KeyGeometry의 아래줄 사각형이 새 가중치와 맞고 서로 겹치지 않습니다.
        val keys = listOf("?!", "한/영", "📋", "?", " ", ".", "🎤", "⏎")
        val unit = 8f / SymbolPopup.weightSum(SymbolPopup.normalBottomWeights)
        var expectedLeft = 0f
        var previousRight = -1f
        for ((index, key) in keys.withIndex()) {
            val rect = KeyGeometry.koreanKeys[key]
            assertNotNull("$key 키 사각형이 있어야 합니다", rect)
            rect!!
            assertEquals(expectedLeft, rect.left, 0.001f)
            assertEquals(
                SymbolPopup.normalBottomWeights[index] * unit,
                rect.width, 0.001f
            )
            assertTrue(rect.left >= previousRight - 0.001f)
            previousRight = rect.right
            expectedLeft += SymbolPopup.normalBottomWeights[index] * unit
        }
        assertEquals(8f, previousRight, 0.001f)

        // '?'는 스페이스 왼쪽에, 구두점(.)은 스페이스 오른쪽에 맞닿습니다.
        val question = KeyGeometry.koreanKeys.getValue("?")
        val space = KeyGeometry.koreanKeys.getValue(" ")
        val punct = KeyGeometry.koreanKeys.getValue(".")
        assertEquals(question.right, space.left, 0.001f)
        assertEquals(space.right, punct.left, 0.001f)
        assertEquals(question.width, punct.width, 0.001f)
        // '?'는 키보드 왼쪽 절반에, 구두점은 오른쪽 절반에 있습니다.
        assertTrue(question.centerX < 4f)
        assertTrue(punct.centerX > 4f)
    }

    // ---------- 서비스 배선 ----------

    @Test
    fun serviceWiresQuestionKeyLeftOfSpaceInBothModes() {
        val service = source("src/main/java/com/example/test01/SimpleImeService.kt")
        // 일반 모드 아래줄: 기호 · 한/영 · 📋 · ? · 스페이스 · 구두점 · 🎤 · ⏎
        assertTrue(
            service.contains(
                "listOf(\"?!\", \"한/영\", \"📋\", SymbolPopup.DEFAULT_QUESTION_KEY, \" \", lastPunct(), \"🎤\", \"⏎\")"
            )
        )
        // 기호 모드 아래줄: 가 · 한/영 · , · ? · 스페이스 · 구두점 · ⏎
        assertTrue(
            service.contains(
                "listOf(\"가\", \"한/영\", \",\", SymbolPopup.DEFAULT_QUESTION_KEY, \" \", lastPunct(), \"⏎\")"
            )
        )
        // '?'는 구두점 기호라 한 번 탭하면 onKey의 직접 입력 경로로 바로 들어갑니다.
        assertTrue(service.contains("SymbolPopup.isPunctSymbol(key)"))
    }

    @Test
    fun serviceRemovesSymbolLongPressPopup() {
        val service = source("src/main/java/com/example/test01/SimpleImeService.kt")
        // v2.26의 400ms 롱프레스 빠른 기호 팝업이 완전히 빠졌는지 봅니다.
        assertFalse(service.contains("quickSymbolMode"))
        assertFalse(service.contains("quickSymbolView"))
        assertFalse(service.contains("quickSymbolKey"))
        assertFalse(service.contains("attachSymbolKeyTouch"))
        assertFalse(service.contains("SymbolPopup.quickRows()"))
        assertFalse(service.contains("SymbolPopup.quickSymbols"))
        // 기호 버튼은 손을 뗄 때 레이어만 바꾸는 단순 탭입니다.
        assertTrue(service.contains("attachSymbolKeyTap(btn, key)"))
        assertTrue(service.contains("key == SymbolPopup.LEFT_KEY"))
        assertTrue(service.contains("SymbolPopup.LEFT_KEY_SYMBOL_MODE"))
        // 기호 버튼 라벨과 레이어 전환은 그대로입니다.
        assertTrue(service.contains("key == \"?!\" -> \"기호\""))
        assertTrue(service.contains("\"?!\" -> {"))
        assertTrue(service.contains("symbolMode = !symbolMode"))
    }

    @Test
    fun serviceKeepsRightPunctuationKeyAndPopup() {
        val service = source("src/main/java/com/example/test01/SimpleImeService.kt")
        // 두 아래줄 모두 길게 누르기 구두점 팝업이 연결돼 있어야 합니다.
        assertEquals(2, Regex("punctPopupKey = lastPunct\\(\\)").findAll(service).count())
        // 구두점 팝업 목록과 입력 처리(직접 입력)가 SymbolPopup 한곳을 씁니다.
        assertTrue(service.contains("SymbolPopup.punctRows()"))
        assertTrue(service.contains("SymbolPopup.PUNCT_COLUMNS"))
        assertTrue(service.contains("SymbolPopup.isPunctSymbol(key)"))
        assertFalse(
            "구두점 직접 입력 목록이 서비스에 따로 하드코딩돼 있습니다",
            service.contains("key in listOf(\",\", \".\", \"!\", \"?\", \";\", \":\",")
        )
    }

    @Test
    fun symbolPopupCommitsAfterFinishingComposition() {
        val service = source("src/main/java/com/example/test01/SimpleImeService.kt")
        val gridStart = service.indexOf("private fun symbolGrid(")
        assertTrue(gridStart >= 0)
        val gridEnd = service.indexOf("private fun popupCloseButton()", gridStart)
        assertTrue(gridEnd > gridStart)
        val grid = service.substring(gridStart, gridEnd)
        val finish = grid.indexOf("finishComposing()")
        val commit = grid.indexOf("commitText(mark, 1)")
        assertTrue("팝업에서 고른 기호가 조합 글자를 확정한 뒤 입력돼야 합니다", finish in 0 until commit)
        // 고른 기호를 입력하고 팝업을 닫습니다.
        assertTrue(grid.contains("punctuationMode = false"))
        // 오른쪽 구두점 팝업만 마지막 기호를 기억합니다.
        assertTrue(grid.contains("if (rememberAsPunct) setLastPunct(mark)"))
    }

    // ---------- 도우미 ----------

    private fun source(relative: String): String {
        val dir = moduleDir() ?: return ""
        val file = File(dir, relative)
        return if (file.exists()) file.readText() else ""
    }

    private fun moduleDir(): File? {
        var current: File? = File(".").absoluteFile
        var guard = 0
        while (current != null && guard < 8) {
            if (File(current, "src/main/res/values/strings.xml").exists()) return current
            if (File(current, "app/src/main/res/values/strings.xml").exists()) {
                return File(current, "app")
            }
            current = current.parentFile
            guard++
        }
        return null
    }
}
