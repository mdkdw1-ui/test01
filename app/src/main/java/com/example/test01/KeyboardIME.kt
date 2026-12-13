package com.example.test01

import android.annotation.SuppressLint
import android.inputmethodservice.InputMethodService
import android.inputmethodservice.Keyboard
import android.inputmethodservice.KeyboardView
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.inputmethod.EditorInfo

@Suppress("DEPRECATION")
class KeyboardIME : InputMethodService(), KeyboardView.OnKeyboardActionListener {

private lateinit var kv: KeyboardView
private var qwerty: Keyboard? = null
private var symbols: Keyboard? = null
private var caps = false
private var symbolMode = false

override fun onCreateInputView(): View {
kv = layoutInflater.inflate(R.layout.keyboard_view, null) as KeyboardView
qwerty = Keyboard(this, R.xml.keyboard_qwerty)
symbols = Keyboard(this, R.xml.keyboard_symbols)
kv.keyboard = qwerty
kv.setOnKeyboardActionListener(this)
kv.isPreviewEnabled = false
return kv
}

override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
super.onStartInput(attribute, restarting)
caps = false
symbolMode = false
qwerty?.setShifted(false)
symbols?.setShifted(false)
if (::kv.isInitialized) {
kv.keyboard = qwerty
kv.invalidateAllKeys()
}
}

override fun onPress(primaryCode: Int) {
if (::kv.isInitialized) {
kv.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
}
}

override fun onRelease(primaryCode: Int) {}

override fun onText(text: CharSequence?) {
if (text != null) currentInputConnection?.commitText(text, 1)
}

override fun swipeLeft() {}
override fun swipeRight() {}
override fun swipeUp() {}
override fun swipeDown() {}

@SuppressLint("MissingSuperCall")
override fun onKey(primaryCode: Int, keyCodes: IntArray?) {
val ic = currentInputConnection ?: return
when (primaryCode) {
Keyboard.KEYCODE_DELETE -> {
ic.deleteSurroundingText(1, 0)
}
Keyboard.KEYCODE_SHIFT -> {
caps = !caps
qwerty?.setShifted(caps)
symbols?.setShifted(caps)
kv.invalidateAllKeys()
}
Keyboard.KEYCODE_MODE_CHANGE -> {
symbolMode = !symbolMode
caps = false
qwerty?.setShifted(false)
symbols?.setShifted(false)
kv.keyboard = if (symbolMode) symbols else qwerty
kv.invalidateAllKeys()
}
else -> {
val c = primaryCode.toChar()
if (c.isLetter()) {
val out = if (caps) c.uppercaseChar() else c.lowercaseChar()
ic.commitText(out.toString(), 1)
if (caps) {
caps = false
qwerty?.setShifted(false)
kv.invalidateAllKeys()
}
} else {
ic.commitText(c.toString(), 1)
}
}
}
}
}
