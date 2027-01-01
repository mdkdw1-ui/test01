package com.example.test01

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * v2.22: 설정 화면 '내 단어 사전' 카드·학습 금지 목록·키보드 서비스 반영 로직.
 */
class UserDictionaryUiTest {

    @After
    fun tearDown() {
        CorrectionGuard.reset()
        TypoCorrector.loadUserDictionary(null)
    }

    // ---------- 사전 저장 검증 ----------

    @Test
    fun saveNormalizesAndDropsBlankAndDuplicateLines() {
        val result = UserDictionaryUi.save("사과\n\n  바나나 \r\n사과\n")
        assertEquals("사과\n바나나", result.savedText)
        assertEquals(2, result.wordCount)
        // 빈 줄 2개(가운데·끝), 중복 1개
        assertEquals(3, result.rejectedCount)
        assertEquals(2, result.reasonCounts["blank"])
        assertEquals(1, result.reasonCounts["duplicate"])
        assertTrue(result.message.startsWith("사전에 2개 단어를 저장했습니다."))
        assertTrue(result.message.contains("빈 줄 2개"))
        assertTrue(result.message.contains("중복 1개"))
    }

    @Test
    fun saveEmptyInputClearsDictionaryWithoutNoise() {
        for (raw in listOf(null, "", "   \n  ")) {
            val result = UserDictionaryUi.save(raw)
            assertEquals("", result.savedText)
            assertEquals(0, result.wordCount)
            assertEquals(0, result.rejectedCount)
            assertTrue(result.reasonCounts.isEmpty())
            assertTrue(result.message.contains("비어"))
        }
    }

    @Test
    fun saveRejectsMalformedWordsWithReason() {
        val result = UserDictionaryUi.save("동신병원\nthis is two words\n-시작\n.점")
        assertEquals("동신병원", result.savedText)
        assertEquals(1, result.wordCount)
        assertEquals(3, result.rejectedCount)
        assertEquals(3, result.reasonCounts["badFormat"])
        assertTrue(result.message.contains("낱말 형식 아님 3개"))
    }

    @Test
    fun saveRejectsOverlongLineAndKeepsShortOne() {
        val long = "가".repeat(InputGuard.MAX_DICT_LINE + 1)
        val result = UserDictionaryUi.save("짧은말\n$long")
        assertEquals("짧은말", result.savedText)
        assertEquals(1, result.wordCount)
        assertEquals(1, result.reasonCounts["tooLong"])
    }

    @Test
    fun savedTextRoundTripsThroughKeyboardLoader() {
        val result = UserDictionaryUi.save("동신병원\n응암역효성해링턴플레이스\n동신병원")
        val loaded = TypoCorrector.loadUserDictionary(result.savedText)
        assertEquals(2, loaded)
        assertEquals(2, TypoCorrector.userDictionarySize())
        // 다시 같은 텍스트를 저장해도 결과가 같습니다(멱등).
        val again = UserDictionaryUi.save(result.savedText)
        assertEquals(result.savedText, again.savedText)
        assertEquals(2, again.wordCount)
        assertEquals(0, again.rejectedCount)
    }

    @Test
    fun blockedWordsAreSkippedByKeyboardLoader() {
        CorrectionGuard.reject("금지어")
        val result = UserDictionaryUi.save("사과\n금지어")
        assertEquals(2, result.wordCount)
        val loaded = TypoCorrector.loadUserDictionary(result.savedText)
        assertEquals(1, loaded)
        assertEquals(1, TypoCorrector.userDictionarySize())
    }

    // ---------- 문구·요약 ----------

    @Test
    fun reasonLabelsCoverEveryParseReason() {
        val reasons = mapOf(
            "blank" to "빈 줄",
            "tooLong" to "너무 긴 줄",
            "controlChar" to "제어 문자",
            "badEncoding" to "깨진 글자",
            "badFormat" to "낱말 형식 아님",
            "duplicate" to "중복",
            "tooManyLines" to "줄 수 초과",
            "tooLarge" to "전체 용량 초과"
        )
        for ((key, label) in reasons) assertEquals(label, UserDictionaryUi.reasonLabel(key))
        assertEquals("알수없음", UserDictionaryUi.reasonLabel("알수없음"))
    }

    @Test
    fun saveMessageWithoutRejectedLinesHasNoCount() {
        val message = UserDictionaryUi.saveMessage(4, 0, emptyMap())
        assertEquals("사전에 4개 단어를 저장했습니다.", message)
        assertEquals("저장할 수 있는 단어가 없습니다.", UserDictionaryUi.saveMessage(0, 0, emptyMap()))
        // 이유 목록이 비어 있어도 제외 개수는 표시합니다.
        val odd = UserDictionaryUi.saveMessage(1, 2, emptyMap())
        assertTrue(odd.contains("제외 2개"))
        assertFalse(odd.contains("("))
    }

    @Test
    fun statusLineShowsBothCounts() {
        assertEquals("사전 단어 12개 · 학습 금지 3개", UserDictionaryUi.statusLine(12, 3))
        assertEquals("사전 단어 0개 · 학습 금지 0개", UserDictionaryUi.statusLine(0, 0))
    }

    @Test
    fun blockedClearMessageAndPreview() {
        assertTrue(UserDictionaryUi.blockedClearMessage(0).contains("없습니다"))
        val cleared = UserDictionaryUi.blockedClearMessage(3)
        assertTrue(cleared.contains("3개를 비웠습니다"))

        assertEquals("", UserDictionaryUi.blockedPreview(emptyList()))
        assertEquals(
            "a, b, c, d, e, f 외 2개",
            UserDictionaryUi.blockedPreview(listOf("a", "b", "c", "d", "e", "f", "g", "h"))
        )
        assertEquals("a, b", UserDictionaryUi.blockedPreview(listOf("a", "b")))
        assertEquals("a 외 1개", UserDictionaryUi.blockedPreview(listOf("a", "b"), maxShown = 1))
    }

    // ---------- 버전 · 화면 배선 ----------

    @Test
    fun versionIs231() {
        val gradle = source("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 231"))
        assertTrue(gradle.contains("versionName = \"2.31\""))
    }

    @Test
    fun settingsScreenShowsOpenSourceNotice() {
        val layout = source("src/main/res/layout/activity_main.xml")
        assertTrue(layout.contains("@+id/tv_open_source_notice"))
        assertTrue(layout.contains("@string/open_source_notice"))
        val strings = source("src/main/res/values/strings.xml")
        assertTrue(strings.contains("name=\"open_source_notice\""))
        assertTrue(strings.contains("FrequencyWords"))
        assertTrue(strings.contains("MIT"))
    }

    @Test
    fun settingsScreenWiresDictionaryCard() {
        val layout = source("src/main/res/layout/activity_main.xml")
        for (id in listOf(
            "et_user_dict", "tv_user_dict_status", "tv_user_dict_result",
            "btn_user_dict_save", "btn_blocked_clear"
        )) {
            assertTrue("layout missing $id", layout.contains("@+id/$id"))
        }
        val activity = source("src/main/java/com/example/test01/MainActivity.kt")
        assertTrue(activity.contains("UserDictionaryUi.save("))
        assertTrue(activity.contains("TypoCorrector.loadUserDictionary("))
        assertTrue(activity.contains("CorrectionGuard.loadBlocked(emptyList())"))
        assertTrue(activity.contains("setupUserDictionaryCard()"))
        assertTrue(activity.contains("refreshUserDictionaryStatus()"))
        val strings = source("src/main/res/values/strings.xml")
        assertTrue("strings.xml을 찾지 못했습니다", strings.isNotEmpty())
        for (name in listOf(
            "user_dict_title", "user_dict_badge", "user_dict_desc", "user_dict_hint",
            "user_dict_save", "btn_blocked_clear", "user_dict_saved_toast"
        )) {
            assertTrue("string missing $name", strings.contains("name=\"$name\""))
        }
        val ui = source("src/main/java/com/example/test01/UserDictionaryUi.kt")
        assertFalse(ui.contains("import android."))
    }

    @Test
    fun keyboardServiceReloadsDictionaryWhenChanged() {
        val service = source("src/main/java/com/example/test01/SimpleImeService.kt")
        assertTrue(service.contains("syncUserDictionaryFromPrefs()"))
        assertTrue(service.contains("lastUserDictRaw"))
        assertTrue(service.contains("userDictLoaded"))
        assertTrue(service.contains("UserDictionaryUi.PREFS"))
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
