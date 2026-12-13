package com.example.test01

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

class MainActivity : AppCompatActivity() {

private lateinit var root: LinearLayout
private lateinit var editText: EditText
private lateinit var btnBackspace: Button
private lateinit var btnSpace: Button
private lateinit var btnEnter: Button
private lateinit var btnCopy: Button
private lateinit var btnPaste: Button
private lateinit var btnCut: Button
private lateinit var btnClear: Button

private var jamoHistory: List<String> = emptyList()
private var lastShownComposing: String = ""

override fun onCreate(savedInstanceState: Bundle?) {
super.onCreate(savedInstanceState)

root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
val bars = insets.getInsets(
WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
)
v.updatePadding(bars.left, bars.top, bars.right, bars.bottom)
insets
}

// 입력창
editText = EditText(this).apply {
inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
minLines = 3
gravity = Gravity.TOP or Gravity.START
hint = "여기에 입력하세요"
}
root.addView(editText, LinearLayout.LayoutParams(
LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
))

// 자음
addJamoRow(listOf("ㄱ", "ㄴ", "ㄷ", "ㄹ"))
addJamoRow(listOf("ㅁ", "ㅂ", "ㅅ", "ㅇ"))
addJamoRow(listOf("ㅈ", "ㅊ", "ㅋ", "ㅌ"))
addJamoRow(listOf("ㅍ", "ㅎ"))

// 모음
addJamoRow(listOf("ㅏ", "ㅓ", "ㅗ", "ㅜ"))
addJamoRow(listOf("ㅡ", "ㅣ", "ㅐ", "ㅔ"))

// 기능
btnBackspace = makeButton("⌫")
btnSpace = makeButton("␣")
btnEnter = makeButton("⏎")
addCustomRow(listOf(btnBackspace, btnSpace, btnEnter))

// 클립보드 / 편집
btnCopy = makeButton("복사")
btnPaste = makeButton("붙여넣기")
btnCut = makeButton("잘라내기")
btnClear = makeButton("전체삭제")
addCustomRow(listOf(btnCopy, btnPaste, btnCut, btnClear))

setContentView(root)

btnBackspace.setOnClickListener { handleBackspace() }
btnSpace.setOnClickListener {
commitComposing()
appendToText(" ")
}
btnEnter.setOnClickListener {
commitComposing()
appendToText("\n")
}
btnCopy.setOnClickListener { copyToClipboard(cut = false) }
btnCut.setOnClickListener { copyToClipboard(cut = true) }
btnPaste.setOnClickListener { pasteFromClipboard() }
btnClear.setOnClickListener {
commitComposing()
editText.setText("")
}
}

// ── UI 헬퍼 ──
private fun makeButton(label: String): Button =
Button(this).apply {
text = label
isAllCaps = false
}

private fun addJamoRow(labels: List<String>) {
val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
for (label in labels) {
val b = makeButton(label)
b.setOnClickListener { typeJamo(label) }
row.addView(b, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
}
root.addView(row, LinearLayout.LayoutParams(
LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
))
}

private fun addCustomRow(buttons: List<Button>) {
val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
for (b in buttons) {
row.addView(b, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
}
root.addView(row, LinearLayout.LayoutParams(
LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
))
}

// ── 한글 조합 ──
private fun typeJamo(jamo: String) {
jamoHistory = jamoHistory + jamo
recompose()
}

private fun handleBackspace() {
if (jamoHistory.isNotEmpty()) {
jamoHistory = jamoHistory.dropLast(1)
recompose()
} else {
val current = editText.text?.toString().orEmpty()
if (current.isNotEmpty()) {
val next = current.dropLast(1)
editText.setText(next)
editText.setSelection(next.length)
}
}
}

private fun recompose() {
var composed = ""
for (j in jamoHistory) {
composed = HangulComposer.append(composed, j)
}
val current = editText.text?.toString().orEmpty()
val committed = if (lastShownComposing.isEmpty()) current
else current.dropLast(lastShownComposing.length)
val newText = committed + composed
editText.setText(newText)
editText.setSelection(newText.length)
lastShownComposing = composed
}

private fun commitComposing() {
jamoHistory = emptyList()
lastShownComposing = ""
}

// ── 텍스트 / 클립보드 ──
private fun appendToText(s: String) {
val current = editText.text?.toString().orEmpty()
val next = current + s
editText.setText(next)
editText.setSelection(next.length)
}

private fun copyToClipboard(cut: Boolean) {
commitComposing()
val text = editText.text?.toString().orEmpty()
if (text.isEmpty()) {
toast("복사할 텍스트가 없습니다")
return
}
val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
cm.setPrimaryClip(ClipData.newPlainText("text", text))
if (cut) {
editText.setText("")
toast("잘라내기 완료")
} else {
toast("복사 완료 (${text.length}자)")
}
}

private fun pasteFromClipboard() {
commitComposing()
val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
val clip = cm.primaryClip
val text = if (clip != null && clip.itemCount > 0)
clip.getItemAt(0).text?.toString().orEmpty() else ""
if (text.isEmpty()) {
toast("클립보드가 비어있습니다")
return
}
val editable = editText.text ?: return
val start = editText.selectionStart.coerceAtLeast(0)
val end = editText.selectionEnd.coerceAtLeast(0)
val min = minOf(start, end)
val max = maxOf(start, end)
editable.replace(min, max, text)
editText.setSelection(min + text.length)
toast("붙여넣기 완료")
}

private fun toast(msg: String) {
Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}
}
