package com.milos.keyboard

import android.app.Activity
import android.os.Bundle
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.*

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("milos", Context.MODE_PRIVATE)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 28)
            setBackgroundColor(0xFF101522.toInt())
        }
        fun label(text: String, size: Float = 16f) = TextView(this).apply {
            this.text = text; textSize = size; setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, 12, 0, 12)
        }
        root.addView(label("MILOS AI Keyboard", 25f))
        root.addView(label("Keyboard AI: Chat • Rewrite • Translate"))
        root.addView(label("Alamat API backend (HTTPS):"))
        val endpoint = EditText(this).apply {
            setSingleLine(true); hint = "https://server-kamu.example/assist"
            setText(prefs.getString("endpoint", ""))
            setTextColor(0xFFFFFFFF.toInt()); setHintTextColor(0xFF9AA4B2.toInt())
        }
        root.addView(endpoint)
        val save = Button(this).apply { text = "Simpan alamat API" }
        save.setOnClickListener {
            prefs.edit().putString("endpoint", endpoint.text.toString().trim()).apply()
            Toast.makeText(this, "Alamat API disimpan", Toast.LENGTH_SHORT).show()
        }
        root.addView(save)
        val enable = Button(this).apply { text = "1. Aktifkan MILOS Keyboard" }
        enable.setOnClickListener { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
        root.addView(enable)
        val choose = Button(this).apply { text = "2. Pilih MILOS Keyboard" }
        choose.setOnClickListener {
            (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
        }
        root.addView(choose)
        root.addView(label("Catatan: aplikasi ini memerlukan backend AI milikmu. Jangan masukkan API key rahasia ke APK."))
        setContentView(ScrollView(this).apply { addView(root) })
    }
}
