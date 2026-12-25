package com.example.test01

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HangulComposerTest {

    private fun type(vararg keys: String): String {
        var cur = ""
        for (k in keys) cur = HangulComposer.append(cur, k)
        return cur
    }

    @Test
    fun basicSyllables() {
        assertEquals("가", type("ㄱ", "ㅏ"))
        assertEquals("간", type("ㄱ", "ㅏ", "ㄴ"))
        assertEquals("가나", type("ㄱ", "ㅏ", "ㄴ", "ㅏ"))
        assertEquals("정리", type("ㅈ", "ㅓ", "ㅇ", "ㄹ", "ㅣ"))
        assertEquals("할까", type("ㅎ", "ㅏ", "ㄹ", "ㄲ", "ㅏ"))
        assertEquals("있어", type("ㅇ", "ㅣ", "ㅆ", "ㅇ", "ㅓ"))
        assertEquals("했어", type("ㅎ", "ㅐ", "ㅆ", "ㅇ", "ㅓ"))
        assertEquals("안녕", type("ㅇ", "ㅏ", "ㄴ", "ㄴ", "ㅕ", "ㅇ"))
        assertEquals("밝혀", type("ㅂ", "ㅏ", "ㄹ", "ㄱ", "ㅎ", "ㅕ"))
    }

    @Test
    fun doubleConsonantAfterVowelSyllableIsNotDropped() {
        // 예전에는 받침 자리에 ㄸ·ㅃ·ㅉ이 오면 indexOf(-1)+1 = 0이 되어
        // 그 글자가 통째로 사라졌습니다. (아 + ㅃ -> 아)
        assertEquals("아빠", type("ㅇ", "ㅏ", "ㅃ", "ㅏ"))
        assertEquals("저쪽", type("ㅈ", "ㅓ", "ㅉ", "ㅗ", "ㄱ"))
        assertEquals("가뜩", type("ㄱ", "ㅏ", "ㄸ", "ㅡ", "ㄱ"))
        assertEquals("가ㄸ", type("ㄱ", "ㅏ", "ㄸ"))
    }

    @Test
    fun standardCompoundVowelsOnly() {
        assertEquals("과", type("ㄱ", "ㅗ", "ㅏ"))
        assertEquals("의", type("ㅇ", "ㅡ", "ㅣ"))
        assertEquals("ㅘ", type("ㅗ", "ㅏ"))
        assertEquals("괜찮", type("ㄱ", "ㅗ", "ㅐ", "ㄴ", "ㅊ", "ㅏ", "ㄴ", "ㅎ"))
    }

    @Test
    fun doubleSingleVowelMakesDoubleVowel() {
        // 단모음만 두고 두 번 눌러 ㅑㅕㅛㅠ를 만듭니다.
        // 우ㅜ·아ㅏ 같은 오타가 아니라 유·야가 나와야 합니다.
        assertEquals("ㅠ", type("ㅜ", "ㅜ"))
        assertEquals("유", type("ㅇ", "ㅜ", "ㅜ"))
        assertEquals("야", type("ㅇ", "ㅏ", "ㅏ"))
        assertEquals("갸", type("ㄱ", "ㅏ", "ㅏ"))
        assertEquals("겨", type("ㄱ", "ㅓ", "ㅓ"))
        // ㅏ+ㅣ처럼 이중모음이 아닌 조합은 그대로 둡니다.
        assertEquals("가ㅣ", type("ㄱ", "ㅏ", "ㅣ"))
    }

    @Test
    fun compoundJongseongAndSplit() {
        assertEquals("값", type("ㄱ", "ㅏ", "ㅂ", "ㅅ"))
        assertEquals("갑사", type("ㄱ", "ㅏ", "ㅂ", "ㅅ", "ㅏ"))
        assertEquals("닭", type("ㄷ", "ㅏ", "ㄹ", "ㄱ"))
        assertEquals("달가", type("ㄷ", "ㅏ", "ㄹ", "ㄱ", "ㅏ"))
    }

    @Test
    fun doublePressConsonantMakesDoubleInitial() {
        assertEquals("ㄲ", type("ㄱ", "ㄱ"))
        assertEquals("까", type("ㄱ", "ㄱ", "ㅏ"))
        assertEquals("오타때", type("ㅇ", "ㅗ", "ㅌ", "ㅏ", "ㄷ", "ㄷ", "ㅐ"))
    }

    @Test
    fun decomposeRoundTrip() {
        val (cho, jung, jong) = HangulComposer.decompose('한')!!
        assertEquals("ㅎ", cho)
        assertEquals("ㅏ", jung)
        assertEquals("ㄴ", jong)
        assertEquals("한", HangulComposer.compose(cho, jung, jong))
    }

    @Test
    fun backspaceUndoesOneKeyPress() {
        // 복합모음·이중모음은 첫 성분으로, 쌍받침은 첫 자음으로
        // 줄입니다. 예전에는 과 -> ㄱ, 야 -> ㅇ으로 사라졌습니다.
        assertEquals("고", HangulComposer.dropLastJamo("과", "ㅏ"))
        assertEquals("아", HangulComposer.dropLastJamo("야", "ㅏ"))
        assertEquals("애", HangulComposer.dropLastJamo("얘", "ㅐ"))
        // 시프트로 친 ㅒ 한 번은 통째로 지웁니다.
        assertEquals("ㅇ", HangulComposer.dropLastJamo("얘", "ㅒ"))
        assertEquals("우", HangulComposer.dropLastJamo("유", "ㅜ"))
        assertEquals("으", HangulComposer.dropLastJamo("의", "ㅣ"))
        assertEquals("박", HangulComposer.dropLastJamo("밖", "ㄱ"))
        assertEquals("바", HangulComposer.dropLastJamo("밖", "ㄲ"))
        assertEquals("잇", HangulComposer.dropLastJamo("있", "ㅅ"))
        assertEquals("갑", HangulComposer.dropLastJamo("값", "ㅅ"))
        assertEquals("ㄱ", HangulComposer.dropLastJamo("가", "ㅏ"))
        assertEquals("가", HangulComposer.dropLastJamo("간", "ㄴ"))
        assertEquals("ㅗ", HangulComposer.dropLastJamo("ㅘ", "ㅏ"))
        assertEquals("ㄱ", HangulComposer.dropLastJamo("ㄲ", "ㄱ"))
        assertEquals("", HangulComposer.dropLastJamo("ㄲ", "ㄲ"))
    }

    @Test
    fun pressesForRebuildsKeyHistory() {
        assertEquals(
            listOf("ㅅ", "ㅜ", "ㅈ", "ㅓ", "ㅇ"),
            HangulComposer.pressesFor("수정")
        )
        assertEquals(
            listOf("ㄱ", "ㅗ", "ㅏ"),
            HangulComposer.pressesFor("과")
        )
        assertEquals(
            listOf("ㅇ", "ㅏ", "ㅏ"),
            HangulComposer.pressesFor("야")
        )
        assertEquals(
            listOf("ㄱ", "ㅏ", "ㅂ", "ㅅ"),
            HangulComposer.pressesFor("값")
        )
    }

    @Test
    fun loneJamoBackspaceClearsComposingCleanly() {
        // 단독 자음(ㅇ)·단독 모음을 백스페이스하면 빈 문자열이 됩니다.
        assertEquals("", HangulComposer.dropLastJamo("ㅇ", "ㅇ"))
        assertEquals("", HangulComposer.dropLastJamo("ㅇ"))
        assertEquals("", HangulComposer.dropLastJamo("ㅋ", "ㅋ"))
        assertEquals("", HangulComposer.dropLastJamo("ㅏ", "ㅏ"))
        assertEquals("", HangulComposer.dropLastJamo("ㅡ"))
        // 남은 낱자가 없으므로 누른 키 기록도 비어야 합니다.
        assertEquals(emptyList<String>(), HangulComposer.pressesFor(""))
        assertTrue(HangulComposer.isStandaloneJamo("ㅇ"))
        assertTrue(HangulComposer.isStandaloneJamo("ㅏ"))
        assertFalse(HangulComposer.isStandaloneJamo("가"))
        assertFalse(HangulComposer.isStandaloneJamo(""))

        // ㅇ 입력 -> 백스페이스 -> 빈 문자열
        var text = HangulComposer.append("", "ㅇ")
        assertEquals("ㅇ", text)
        text = HangulComposer.dropLastJamo(text, "ㅇ")
        assertEquals("", text)
        assertEquals(emptyList<String>(), HangulComposer.pressesFor(text))
    }

    @Test
    fun composingBackspaceAcrossSyllableBoundaryStaysInSync() {
        // "강시" = ㄱ ㅏ ㅇ ㅅ ㅣ (마지막 ㅅ은 받침이 아니라 ㅣ와 합쳐진 다음 음절 초성)
        val presses = listOf("ㄱ", "ㅏ", "ㅇ", "ㅅ", "ㅣ")
        var text = ""
        for (p in presses) text = HangulComposer.append(text, p)
        assertEquals("강시", text)

        // 1) ㅣ 백스페이스: 시 -> ㅅ 낱자 (강ㅅ)
        text = HangulComposer.dropLastJamo(text, presses.last())
        assertEquals("강ㅅ", text)
        var synced = HangulComposer.pressesFor(text)
        assertEquals(listOf("ㄱ", "ㅏ", "ㅇ", "ㅅ"), synced)
        // 2) ㅅ 백스페이스: 강
        text = HangulComposer.dropLastJamo(text, synced.last())
        assertEquals("강", text)
        synced = HangulComposer.pressesFor(text)
        assertEquals(listOf("ㄱ", "ㅏ", "ㅇ"), synced)
        // 3) 받침 ㅇ 백스페이스: 가
        text = HangulComposer.dropLastJamo(text, synced.last())
        assertEquals("가", text)
        synced = HangulComposer.pressesFor(text)
        assertEquals(listOf("ㄱ", "ㅏ"), synced)
        // 4) ㅏ 백스페이스: ㄱ 낱자
        text = HangulComposer.dropLastJamo(text, synced.last())
        assertEquals("ㄱ", text)
        synced = HangulComposer.pressesFor(text)
        assertEquals(listOf("ㄱ"), synced)
        // 5) 단독 자음 ㄱ 백스페이스: 빈 문자열
        text = HangulComposer.dropLastJamo(text, synced.last())
        assertEquals("", text)
        assertEquals(emptyList<String>(), HangulComposer.pressesFor(text))
    }
}
