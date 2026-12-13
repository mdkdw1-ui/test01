package com.example.test01

import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout

class SimpleImeService : InputMethodService() {

private var shiftOn = false

private val rows = listOf(
listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
listOf("⇧", "z", "x", "c", "v", "b", "n", "m", "⌫"),
listOf(",", " ", ".", "⏎")
)

override fun onCreateInputView(): View {
val root = LinearLayout(this).apply {
orientation = LinearLayout.VERTICAL
setBackgroundColor(0xFF222222.toInt())
setPadding(4, 4, 4, 4)
}

rows.forEach { row ->
val rowView = LinearLayout(this).apply {
orientation = LinearLayout.HORIZONTAL
layoutParams = LinearLayout.LayoutParams(
ViewGroup.LayoutParams.MATCH_PARENT, dp(56)
)
}
row.forEach { key ->
val btn = Button(this).apply {
text = if (shiftOn && key.length == 1) key.uppercase() else key
isAllCaps = false
textSize = 14f
setPadding(0, 0, 0, 0)
layoutParams = LinearLayout.LayoutParams(
0, ViewGroup.LayoutParams.MATCH_PARENT, 1f
)
setOnClickListener { onKey(key) }
}
rowView.addView(btn)
}
root.addView(rowView)
}
return root
}

private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

private fun onKey(key: String) {
val ic = currentInputConnection ?: return
when (key) {
"⌫" -> ic.deleteSurroundingText(1, 0)
"⏎" -> ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
"⇧" -> {
shiftOn = !shiftOn
setInputView(onCreateInputView())
}
" " -> ic.commitText(" ", 1)
else -> {
val t = if (shiftOn) key.uppercase() else key
ic.commitText(t, 1)
if (shiftOn) {
shiftOn = false
setInputView(onCreateInputView())
}
}
}
}
}
