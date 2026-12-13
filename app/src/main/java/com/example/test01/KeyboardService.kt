package com.example.test01

import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

class KeyboardService : InputMethodService() {

private var currentWord: String = ""

override fun onCreateInputView(): View {
val root = LinearLayout(this).apply {
orientation = LinearLayout.VERTICAL
}
ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
val bars = insets.getInsets(
WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
)
v.updatePadding(bars.left, bars.top, bars.right, bars.bottom)
insets
}
return root
}

/** 낱자를 조합해 composing 상태로 반영 */
fun commitLetter(letter: String) {
val ic = currentInputConnection ?: return
currentWord = HangulComposer.append(currentWord, letter)
ic.setComposingText(currentWord, 1)
}

/** 현재 단어만 확정 (공백 없음) */
fun commitWordOnly() {
val ic = currentInputConnection ?: return
if (currentWord.isNotEmpty()) {
ic.commitText(currentWord, 1)
currentWord = ""
}
}

/** 현재 단어를 확정하고 공백 추가 */
fun commitWordAndSpace() {
val ic = currentInputConnection ?: return
if (currentWord.isNotEmpty()) {
ic.commitText("$currentWord ", 1)
currentWord = ""
} else {
ic.commitText(" ", 1)
}
}

override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
super.onStartInput(attribute, restarting)
currentWord = ""
}

override fun onFinishInput() {
super.onFinishInput()
currentWord = ""
}
}
