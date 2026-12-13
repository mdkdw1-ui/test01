package com.example.test01

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.example.test01.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

private lateinit var binding: ActivityMainBinding
private var jamoHistory: List<String> = emptyList()
private var lastShownComposing: String = ""

override fun onCreate(savedInstanceState: Bundle?) {
super.onCreate(savedInstanceState)
binding = ActivityMainBinding.inflate(layoutInflater)
setContentView(binding.root)

// 시스템 내비게이션 바 + IME 여백 (하단 버튼 겹침 방지)
ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
val bars = insets.getInsets(
WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
)
v.updatePadding(bars.left, bars.top, bars.right, bars.bottom)
insets
}

// 자음
listOf(
binding.btnG to "ㄱ", binding.btnN to "ㄴ", binding.btnD to "ㄷ",
binding.btnR to "ㄹ", binding.btnM to "ㅁ", binding.btnB to "ㅂ",
binding.btnS to "ㅅ", binding.btnNg to "ㅇ", binding.btnJ to "ㅈ",
binding.btnCh to "ㅊ", binding.btnK to "ㅋ", binding.btnT to "ㅌ",
binding.btnP to "ㅍ", binding.btnH to "ㅎ"
).forEach { (btn, jamo) ->
btn.setOnClickListener { typeJamo(jamo) }
}

// 모음
listOf(
binding.btnA to "ㅏ", binding.btnEo to "ㅓ", binding.btnO to "ㅗ",
binding.btnU to "ㅜ", binding.btnEu to "ㅡ", binding.btnI to "ㅣ",
binding.btnAe to "ㅐ", binding.btnE to "ㅔ"
).forEach { (btn, jamo) ->
btn.setOnClickListener { typeJamo(jamo) }
}

binding.btnBackspace.setOnClickListener { handleBackspace() }
binding.btnSpace.setOnClickListener {
commitComposing()
appendToText(" ")
}
binding.btnEnter.setOnClickListener {
commitComposing()
appendToText("\n")
}

binding.btnCopy.setOnClickListener { copyToClipboard(cut = false) }
binding.btnCut.setOnClickListener { copyToClipboard(cut = true) }
binding.btnPaste.setOnClickListener { pasteFromClipboard() }
binding.btnClear.setOnClickListener {
commitComposing()
binding.editText.setText("")
}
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
val edit = binding.editText
val current = edit.text?.toString().orEmpty()
if (current.isNotEmpty()) {
val next = current.dropLast(1)
edit.setText(next)
edit.setSelection(next.length)
}
}
}

private fun recompose() {
var composed = ""
for (j in jamoHistory) {
composed = HangulComposer.append(composed, j)
}
val edit = binding.editText
val current = edit.text?.toString().orEmpty()
val committed = if (lastShownComposing.isEmpty()) current
else current.dropLast(lastShownComposing.length)
val newText = committed + composed
edit.setText(newText)
edit.setSelection(newText.length)
lastShownComposing = composed
}

private fun commitComposing() {
jamoHistory = emptyList()
lastShownComposing = ""
}

// ── 텍스트 / 클립보드 ──
private fun appendToText(s: String) {
val edit = binding.editText
val current = edit.text?.toString().orEmpty()
val next = current + s
edit.setText(next)
edit.setSelection(next.length)
}

private fun copyToClipboard(cut: Boolean) {
commitComposing()
val text = binding.editText.text?.toString().orEmpty()
if (text.isEmpty()) {
toast("복사할 텍스트가 없습니다")
return
}
val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
cm.setPrimaryClip(ClipData.newPlainText("text", text))
if (cut) {
binding.editText.setText("")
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
val edit = binding.editText
val editable = edit.text ?: return
val start = edit.selectionStart.coerceAtLeast(0)
val end = edit.selectionEnd.coerceAtLeast(0)
val min = minOf(start, end)
val max = maxOf(start, end)
editable.replace(min, max, text)
edit.setSelection(min + text.length)
toast("붙여넣기 완료")
}

private fun toast(msg: String) {
Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}
}
