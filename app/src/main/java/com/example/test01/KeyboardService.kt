package com.example.test01

import android.inputmethodservice.InputMethodService
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.View
import android.widget.Button
import kotlin.concurrent.thread

class KeyboardService : InputMethodService() {

private val currentWord = StringBuilder()
private val mainHandler = Handler(Looper.getMainLooper())

private var aiEnabled = false
private var endpoint = ""
private var apiKey = ""
private var model = "gpt-4o-mini"

override fun onCreateInputView(): View {
val view = layoutInflater.inflate(R.layout.keyboard_view, null)
loadAiSettings()

val letterIds = intArrayOf(
R.id.k_q, R.id.k_w, R.id.k_e, R.id.k_r, R.id.k_t,
R.id.k_y, R.id.k_u, R.id.k_i, R.id.k_o, R.id.k_p,
R.id.k_a, R.id.k_s, R.id.k_d, R.id.k_f, R.id.k_g,
R.id.k_h, R.id.k_j, R.id.k_k, R.id.k_l,
R.id.k_z, R.id.k_x, R.id.k_c, R.id.k_v, R.id.k_b,
R.id.k_n, R.id.k_m
)
for (id in letterIds) {
val btn = view.findViewById<Button>(id)
btn.setOnClickListener { commitLetter(btn.text.toString()) }
}

val aiToggle = view.findViewById<Button>(R.id.btn_ai_toggle)
aiToggle.text = if (aiEnabled) "AI ON" else "AI OFF"
aiToggle.setOnClickListener {
aiEnabled = !aiEnabled
(it as Button).text = if (aiEnabled) "AI ON" else "AI OFF"
}

view.findViewById<Button>(R.id.k_space).setOnClickListener {
commitWordAndSpace()
}

view.findViewById<Button>(R.id.k_enter).setOnClickListener {
commitWordOnly()
val ic = currentInputConnection ?: return@setOnClickListener
ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
}

view.findViewById<Button>(R.id.k_backspace).setOnClickListener {
val ic = currentInputConnection ?: return@setOnClickListener
if (currentWord.isNotEmpty()) {
currentWord.deleteCharAt(currentWord.length - 1)
}
ic.deleteSurroundingText(1, 0)
}

return view
}

override fun onStartInputView(info: android.view.inputmethod.EditorInfo?, restarting: Boolean) {
super.onStartInputView(info, restarting)
currentWord.clear()
loadAiSettings()
}

override fun onFinishInputView(finishingInput: Boolean) {
commitWordOnly()
currentWord.clear()
super.onFinishInputView(finishingInput)
}

private fun loadAiSettings() {
val prefs = getSharedPreferences("ai_prefs", MODE_PRIVATE)
endpoint = prefs.getString("endpoint", "") ?: ""
apiKey = prefs.getString("api_key", "") ?: ""
model = prefs.getString("model", "g
