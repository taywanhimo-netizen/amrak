package com.example.agent

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognizerIntent
import android.text.InputType
import android.widget.*

class MainActivity : Activity() {
    private lateinit var task: EditText

    private fun box(color: String) = GradientDrawable().apply {
        setColor(Color.parseColor(color)); cornerRadius = 40f
    }

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        val prefs = getSharedPreferences("agent", MODE_PRIVATE)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 120, 48, 48)
        }
        fun add(v: android.view.View) = page.addView(v,
            LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 32 })
        fun field(h: String, value: String) = EditText(this).apply {
            hint = h; setText(value); background = box("#1E293B")
            setPadding(40, 36, 40, 36); add(this)
        }
        fun button(t: String, c: String, f: () -> Unit) = Button(this).apply {
            text = t; background = box(c); setTextColor(Color.WHITE)
            setOnClickListener { f() }; add(this)
        }
        add(TextView(this).apply { text = "🤖 أمرك"; textSize = 30f })
        val key = field("مفتاح Gemini", prefs.getString("key", "")!!)
        key.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        val model = field("اسم النموذج", prefs.getString("model", "gemini-3.8-flash")!!)
        task = field("ماذا تريد أن أفعل؟", "")
        button("🎤 تحدث", "#059669") {
            val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar")
            try { startActivityForResult(i, 1) }
            catch (e: Exception) {
                Toast.makeText(this, "خدمة الصوت غير متوفرة", Toast.LENGTH_LONG).show()
            }
        }
        button("1. فعّل التحكم بالهاتف", "#475569") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        button("2. ابدأ", "#2563EB") {
            val k = key.text.toString().trim()
            val m = model.text.toString().trim()
            prefs.edit().putString("key", k).putString("model", m).apply()
            val s = AgentService.instance
            if (s == null) Toast.makeText(this, "فعّل التحكم أولاً", Toast.LENGTH_LONG).show()
            else if (k.isNotEmpty() && task.text.isNotEmpty()) s.start(task.text.toString(), k, m)
        }
        setContentView(ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#0F172A")); addView(page)
        })
    }

    override fun onActivityResult(code: Int, result: Int, data: Intent?) {
        super.onActivityResult(code, result, data)
        if (code == 1 && result == RESULT_OK) {
            data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()?.let { task.setText(it) }
        }
    }
}
