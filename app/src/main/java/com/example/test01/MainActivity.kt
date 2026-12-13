package com.example.test01

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import kotlin.math.max

class MainActivity : AppCompatActivity() {

private lateinit var editText: EditText
private var state = HangulComposer.State()
private val committed = StringBuilder()

override fun onCreate(savedInstanceState: Bundle?) {
super.onCreate(savedInstanceState)
WindowCompat.setDecorFitsSystemWindows(window, false)
window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN)
setContentView(R.layout.activity_main)

editText = findViewById(R.id.editText)
editText.showSoftInputOnFocus = false

setupInsets()
setupKeyboard()
setupClipboard()
}

private fun setupInsets() {
val root = findViewById<View>(R.id.root)
val baseL = root.paddingLeft
val baseT = root.paddingTop
val baseR = root.paddingRight
val baseB = root.paddingBottom
ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
v.setPadding(
baseL + bars.left,
baseT + bars.top,
baseR + bars.right,
baseB + max(bars.bottom, ime.bottom)
)
insets
}
ViewCompat.requestApplyInsets(root)
}

private fun setupKeyboard() {
val consIds = listOf(
R.id.btnG, R.id.btnN, R.id.btnD, R.id.btnR,
R.id.btnM, R.id.btnB, R.id.btnS, R.id.btnNg,
R.id.btnJ, R.id.btnCh, R.id.btnK, R.id.btnT, R.id.btnP, R.id.btnH
)
val consChars = charArrayOf(
'ㄱ','ㄴ','ㄷ','ㄹ','ㅁ','ㅂ','ㅅ','ㅇ',
'ㅈ','ㅊ','ㅋ','ㅌ','ㅍ','ㅎ'
)
consIds.forEachIndexed { i, id ->
findViewById<View>(id).setOnClickListener { onJamo(consChars[i]) }
}
val vowIds = listOf(
R.id.btnA, R.id.btnEo, R.id.btnO, R.id.btnU,
R.id.btnEu, R.id.btnI, R.id.btnAe, R.id.btnE
)
val vowChars = charArrayOf('ㅏ','ㅓ','ㅗ','ㅜ','ㅡ','ㅣ','ㅐ','ㅔ')
vowIds.forEachIndexed { i, id ->
findViewById<View>(id).setOnClickListener { onJamo(vowChars[i]) }
}
findViewById<View>(R.id.btnBackspace).setOnClickListener { onBackspace() }
findViewById<View>(R.id.btnSpace).setOnClickListener { onSpace() }
findViewById<View>(R.id.btnEnter).setOnClickListener { onEnter() }
}

private fun setupClipboard() {
findViewById<View>(R.id.btnCopy).setOnClickListener { copyText() }
findViewById<View>(R.id.btnPaste).setOnClickListener { pasteText() }
findViewById<View>(R.id.btnCut).setOnClickListener { cutText() }
findViewById<View>(R.id.btnClear).setOnClickListener { clearText() }
}

private fun onJamo(c: Char) {
val (fin, ns) = HangulComposer.input(state, c)
if (fin.isNotEmpty()) committed.append(fin)
state = ns
render()
}

private fun onBackspace() {
if (!state.isEmpty) {
state = HangulComposer.backspace(state).second
} else if (committed.isNotEmpty()) {
committed.deleteCharAt(committed.length - 1)
}
render()
}

private fun onSpace() {
flushComposer()
committed.append(' ')
render()
}

private fun onEnter() {
flushComposer()
committed.append('\n')
render()
}

private fun flushComposer() {
if (!state.isEmpty) {
committed.append(state.toChar())
state = HangulComposer.State()
}
}

private fun render() {
val text = committed.toString() + if (!state.isEmpty) state.toChar().toString() else ""
editText.setText(text)
editText.setSelection(text.length)
}

private fun copyText() {
flushComposer()
render()
val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
cm.setPrimaryClip(ClipData.newPlainText("hangul", editText.text.toString()))
toast("복사되었습니다")
}

private fun pasteText() {
flushComposer()
val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
val clip = cm.primaryClip
if (clip != null && clip.itemCount > 0) {
val s = clip.getItemAt(0).text?.toString().orEmpty()
if (s.isNotEmpty()) {
committed.append(s)
render()
toast("붙여넣었습니다")
}
}
}

private fun cutText() {
flushComposer()
render()
val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
cm.setPrimaryClip(ClipData.newPlainText("hangul", editText.text.toString()))
clearText()
toast("잘라내었습니다")
}

private fun clearText() {
committed.clear()
state = HangulComposer.State()
render()
toast("모두 지웠습니다")
}

private fun toast(msg: String) {
Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}
}
