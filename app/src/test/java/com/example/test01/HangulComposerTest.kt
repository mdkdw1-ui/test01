package com.example.test01

import org.junit.Assert.assertEquals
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
    fun nonStandardRepeatedVowelsDoNotMutate() {
        // 예전에는 ㅜ+ㅜ가 ㅠ, ㅏ+ㅏ가 ㅑ, ㅏ+ㅣ가 ㅐ로 바뀌었습니다.
        assertEquals("ㅜㅜ", type("ㅜ", "ㅜ"))
        assertEquals("ㅠㅠ", type("ㅠ", "ㅠ"))
        assertEquals("가ㅏ", type("ㄱ", "ㅏ", "ㅏ"))
        assertEquals("거ㅓ", type("ㄱ", "ㅓ", "ㅓ"))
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
}
