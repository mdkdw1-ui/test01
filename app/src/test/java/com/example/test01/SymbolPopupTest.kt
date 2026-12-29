package com.example.test01

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * v2.26: 아래줄 왼쪽 기호 버튼(짧은 탭: 기호 레이어 / 길게 누르기: 빠른 기호 팝업)과
 * 기존 오른쪽 구두점 버튼 유지 여부를 검증합니다.
 */
class SymbolPopupTest {

    // ---------- 빠른 기호 팝업 ----------

    @Test
    fun quickSymbolsStartWithCorePunctuation() {
        // 사용자가 말한 ? ! . , 가 맨 앞에 와야 합니다.
        assertEquals(listOf("?", "!", ".", ","), SymbolPopup.quickSymbols.take(4))
    }

    @Test
    fun quickSymbolsIncludeFrequentExtras() {
        val symbols = SymbolPopup.quickSymbols
        for (mark in listOf("~", "-", "/", "@", "'", "\"", "(", ")", ":", ";")) {
            assertTrue("빠른 기호에 $mark 가 없습니다", mark in symbols)
        }
    }

    @Test
    fun quickSymbolsFormTwoFullRowsWithoutDuplicates() {
        val symbols = SymbolPopup.quickSymbols
        assertEquals(14, symbols.size)
        assertTrue(symbols.all { it.length == 1 && it.isNotBlank() })
        assertEquals(symbols.size, symbols.toSet().size)
        val rows = SymbolPopup.quickRows()
        assertEquals(2, rows.size)
        assertTrue(rows.all { it.size == SymbolPopup.QUICK_COLUMNS })
        assertEquals(symbols, rows.flatten())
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
    fun isPunctSymbolMatchesRememberedRightKey() {
        for (mark in SymbolPopup.punctSymbols) {
            assertTrue("$mark 는 구두점 기호여야 합니다", SymbolPopup.isPunctSymbol(mark))
        }
        for (key in listOf("ㅂ", "a", " ", "한/영", "기호", "가", "⏎", "1/2", "📋", "🎤")) {
            assertFalse("$key 는 구두점 기호가 아닙니다", SymbolPopup.isPunctSymbol(key))
        }
    }

    // ---------- 아래줄 배치 ----------

    @Test
    fun bottomWeightsKeepLeftAndRightSymbolKeysEqual() {
        val normal = SymbolPopup.normalBottomWeights
        assertEquals(7, normal.size)
        assertEquals(10f, SymbolPopup.weightSum(normal), 0.001f)
        // 왼쪽 기호(0)와 오른쪽 구두점(4)이 같은 너비입니다.
        assertEquals(normal[0], normal[4], 0.001f)
        // 스페이스(3)가 가장 넓습니다.
        assertEquals(normal.max(), normal[3], 0.001f)
        assertTrue(normal.all { it >= 1f })

        val symbol = SymbolPopup.symbolBottomWeights
        assertEquals(6, symbol.size)
        assertEquals(10f, SymbolPopup.weightSum(symbol), 0.001f)
        // 기호 모드: 가(0)와 오른쪽 구두점(4)이 같은 너비입니다.
        assertEquals(symbol[0], symbol[4], 0.001f)
        assertEquals(symbol.max(), symbol[3], 0.001f)
        assertTrue(symbol.all { it >= 1f })
    }

    // ---------- 서비스 배선 ----------

    @Test
    fun serviceWiresLeftQuickSymbolKeyInBothModes() {
        val service = source("src/main/java/com/example/test01/SimpleImeService.kt")
        // 아래줄 왼쪽 기호 키가 일반 모드(?!)와 기호 모드(가) 모두
        // 길게 누르기 버튼으로 붙어 있어야 합니다.
        assertTrue(service.contains("quickSymbolKey = SymbolPopup.LEFT_KEY"))
        assertTrue(
            service.contains("quickSymbolKey = SymbolPopup.LEFT_KEY_SYMBOL_MODE")
        )
        assertTrue(
            service.contains("else if (quickSymbolKey != null && key == quickSymbolKey)")
        )
        assertTrue(service.contains("attachSymbolKeyTouch(btn, key)"))
        // 길게 누르기(400ms) 뒤 빠른 기호 팝업을 열고, 짧은 탭은 기존 onKey.
        assertTrue(service.contains("quickSymbolMode = true"))
        assertTrue(service.contains("if (!longPressed) onKey(key)"))
        // 팝업 내용은 SymbolPopup에서 그대로 가져옵니다.
        assertTrue(service.contains("SymbolPopup.quickRows()"))
        assertTrue(service.contains("SymbolPopup.QUICK_COLUMNS"))
        assertTrue(service.contains("if (quickSymbolMode) quickSymbolView() else punctuationView()"))
    }

    @Test
    fun serviceKeepsRightPunctuationKeyAndPopup() {
        val service = source("src/main/java/com/example/test01/SimpleImeService.kt")
        // 일반 모드·기호 모드 아래줄 모두 오른쪽 구두점 키(lastPunct)를 유지합니다.
        assertTrue(service.contains("listOf(\"?!\", \"한/영\", \"📋\", \" \", lastPunct(), \"🎤\", \"⏎\")"))
        assertTrue(service.contains("listOf(\"가\", \"한/영\", \",\", \" \", lastPunct(), \"⏎\")"))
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
        assertTrue(grid.contains("quickSymbolMode = false"))
        // 오른쪽 구두점 팝업만 마지막 기호를 기억합니다.
        assertTrue(grid.contains("if (rememberAsPunct) setLastPunct(mark)"))
    }

    @Test
    fun leftSymbolKeyLabelAndModeResetAreWired() {
        val service = source("src/main/java/com/example/test01/SimpleImeService.kt")
        // 왼쪽 기호 버튼 라벨은 "기호".
        assertTrue(service.contains("key == \"?!\" -> \"기호\""))
        // 입력창을 새로 열면 빠른 기호 팝업 상태를 초기화합니다.
        assertTrue(service.contains("quickSymbolMode = false"))
        // 팝업 바깥(스크림)을 눌러도 닫힙니다.
        assertTrue(service.contains("if (punctuationMode || quickSymbolMode) {"))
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
