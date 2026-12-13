package com.example.test01

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val root = findViewById<View>(R.id.root)
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        findViewById<Button>(R.id.btn_ime_settings).setOnClickListener {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }
        findViewById<Button>(R.id.btn_ime_picker).setOnClickListener {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        }

        val prefs = getSharedPreferences("ai_prefs", MODE_PRIVATE)
        val endpointInput = findViewById<EditText>(R.id.et_endpoint)
        val keyInput = findViewById<EditText>(R.id.et_key)
        val modelInput = findViewById<EditText>(R.id.et_model)
        endpointInput.setText(prefs.getString("endpoint", ""))
        keyInput.setText(prefs.getString("api_key", ""))
        modelInput.setText(prefs.getString("model", "gpt-4o-mini"))

        findViewById<Button>(R.id.btn_save).setOnClickListener {
            prefs.edit()
                .putString("endpoint", endpointInput.text.toString().trim())
                .putString("api_key", keyInput.text.toString().trim())
                .putString(
                    "model",
                    modelInput.text.toString().trim().ifBlank { "gpt-4o-mini" }
                )
                .apply()
            Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show()
        }
    }
}
