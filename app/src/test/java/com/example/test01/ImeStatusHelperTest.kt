package com.example.test01

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ImeStatusHelperTest {

    private val serviceId = "com.example.test01/.SimpleImeService"

    @Test
    fun enabledAndSelectedIsActive() {
        val status = ImeStatusHelper.evaluate(
            enabledIds = listOf("com.android.inputmethod.latin/.LatinIME", serviceId),
            selectedId = serviceId,
            serviceId = serviceId
        )
        assertEquals(ImeStatus.ACTIVE, status)
        assertEquals("● 활성화 및 사용 중", ImeStatusHelper.label(status))
    }

    @Test
    fun enabledButOtherKeyboardSelectedNeedsSelection() {
        val status = ImeStatusHelper.evaluate(
            enabledIds = listOf(serviceId),
            selectedId = "com.android.inputmethod.latin/.LatinIME",
            serviceId = serviceId
        )
        assertEquals(ImeStatus.ENABLED_NOT_SELECTED, status)
        assertEquals("● 활성화됨 (선택 필요)", ImeStatusHelper.label(status))
    }

    @Test
    fun notEnabledNeedsActivation() {
        val status = ImeStatusHelper.evaluate(
            enabledIds = listOf("com.android.inputmethod.latin/.LatinIME"),
            selectedId = "com.android.inputmethod.latin/.LatinIME",
            serviceId = serviceId
        )
        assertEquals(ImeStatus.NOT_ENABLED, status)
        assertEquals("● 활성화 필요", ImeStatusHelper.label(status))
    }

    @Test
    fun disabledKeyboardIsNotEnabledEvenIfSettingStillNamesIt() {
        val status = ImeStatusHelper.evaluate(
            enabledIds = emptyList(),
            selectedId = serviceId,
            serviceId = serviceId
        )
        assertEquals(ImeStatus.NOT_ENABLED, status)
    }

    @Test
    fun shorthandAndFullClassNameCompareEqual() {
        val fullName = "com.example.test01/com.example.test01.SimpleImeService"
        val status = ImeStatusHelper.evaluate(
            enabledIds = listOf(fullName),
            selectedId = serviceId,
            serviceId = serviceId
        )
        assertEquals(ImeStatus.ACTIVE, status)
    }

    @Test
    fun blankOrMissingIdsAreHandledSafely() {
        assertNull(ImeStatusHelper.canonicalId(null))
        assertNull(ImeStatusHelper.canonicalId("   "))
        assertEquals(
            ImeStatus.NOT_ENABLED,
            ImeStatusHelper.evaluate(emptyList(), null, serviceId)
        )
        assertEquals(
            ImeStatus.NOT_ENABLED,
            ImeStatusHelper.evaluate(listOf(serviceId), serviceId, " ")
        )
    }
}
