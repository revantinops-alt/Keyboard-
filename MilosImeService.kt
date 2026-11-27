package com.milos.keyboard

import android.inputmethodservice.InputMethodService
import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputConnection
import android.widget.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MilosImeService : InputMethodService() {
    private val bg = 0xFF101522.toInt()
    private val accent = 0xFF526DFF.toInt()

    override fun onCreateInputView(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(6, 8, 6, 8)
            setBackgroundColor(bg)
        }
        val tools = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        tools.addView(action("MILOS AI") { chatDialog() }, weight())
        tools.addView(action("Rewrite") { runTask("rewrite") }, weight())
        tools.addView(action("Translate") { runTask("translate") }, weight())
        root.addView(tools)
        val rows = listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")
        rows.forEach { row ->
            val line = LinearLayout(this).apply { gravity = Gravity.CENTER }
            row.forEach { ch -> line.addView(key(ch.toString()) { commit(ch.toString()) }, weight()) }
            root.addView(line)
        }
        val bottom = LinearLayout(this).apply { gravity = Gravity.CENTER }
        bottom.addView(key("?123") { commit("?123") }, weight(1.4f))
        bottom.addView(key("🌐") { switchToNextInputMethod(false) }, weight())
        bottom.addView(key("space") { commit(" ") }, weight(4f))
        bottom.addView(key("⌫") { currentInputConnection?.deleteSurroundingText(1, 0) }, weight())
        bottom.addView(key("↵") { commit("\n") }, weight(1.3f))
        root.addView(bottom)
        return root
    }

    private fun weight(w: Float = 1f) = LinearLayout.LayoutParams(0, dp(48), w).apply {
        setMargins(2, 3, 2, 3)
    }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun action(text: String, click: () -> Unit) = Button(this).apply {
        this.text = text; textSize = 11f; isAllCaps = false
        setTextColor(Color.WHITE); setBackgroundColor(accent); setOnClickListener { click() }
    }
    private fun key(text: String, click: () -> Unit) = Button(this).apply {
        this.text = text; textSize = 16f; isAllCaps = false
        setTextColor(Color.WHITE); setBackgroundColor(0xFF273247.toInt())
        setOnClickListener { click() }
    }
    private fun commit(s: String) { currentInputConnection?.commitText(s, 1) }
    private fun selectedOrBeforeCursor(): String {
        val ic: InputConnection = currentInputConnection ?: return ""
        return ic.getSelectedText(0)?.toString()?.takeIf { it.isNotBlank() }
            ?: ic.getTextBeforeCursor(500, 0)?.toString().orEmpty()
    }
    private fun runTask(task: String) {
        val text = selectedOrBeforeCursor()
        if (text.isBlank()) { Toast.makeText(this, "Pilih atau ketik teks dahulu", Toast.LENGTH_SHORT).show(); return }
        requestAi(task, text, false)
    }
    private fun chatDialog() {
        val input = EditText(this).apply { hint = "Tanyakan sesuatu kepada MILOS AI" }
        AlertDialog.Builder(this)
            .setTitle("MILOS AI Chat").setView(input)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Kirim") { _, _ ->
                val q = input.text.toString().trim()
                if (q.isNotEmpty()) requestAi("chat", q, true)
            }.show()
    }
    private fun requestAi(task: String, text: String, chat: Boolean) {
        val endpoint = getSharedPreferences("milos", Context.MODE_PRIVATE).getString("endpoint", "").orEmpty()
        if (!endpoint.startsWith("https://")) {
            Toast.makeText(this, "Atur alamat HTTPS backend di aplikasi MILOS terlebih dahulu", Toast.LENGTH_LONG).show()
            return
        }
        Toast.makeText(this, "Menghubungi MILOS AI…", Toast.LENGTH_SHORT).show()
        thread {
            try {
                val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"; connectTimeout = 15000; readTimeout = 30000
                    doOutput = true; setRequestProperty("Content-Type", "application/json")
                }
                val payload = JSONObject().put("task", task).put("text", text)
                conn.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
                val stream = if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
                val body = stream.bufferedReader().use { it.readText() }
                if (conn.responseCode !in 200..299) throw Exception("HTTP ${conn.responseCode}")
                val result = JSONObject(body).optString("result")
                if (result.isBlank()) throw Exception("Respons tidak memiliki field result")
                runOnUiThread {
                    if (chat) AlertDialog.Builder(this).setTitle("Jawaban MILOS AI").setMessage(result)
                        .setPositiveButton("Salin ke kolom", { _, _ -> commit(result) })
                        .setNegativeButton("Tutup", null).show()
                    else {
                        currentInputConnection?.commitText(result, 1)
                        Toast.makeText(this, "Hasil AI dimasukkan", Toast.LENGTH_SHORT).show()
                    }
                }
                conn.disconnect()
            } catch (e: Exception) {
                runOnUiThread { Toast.makeText(this, "AI gagal: ${e.message}", Toast.LENGTH_LONG).show() }
            }
        }
    }
}
