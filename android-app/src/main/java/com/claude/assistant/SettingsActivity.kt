package com.claude.assistant

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.claude.assistant.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val prefs = getSharedPreferences("claude_prefs", Context.MODE_PRIVATE)
        binding.apiKeyEditText.setText(prefs.getString("api_key", ""))

        binding.saveButton.setOnClickListener {
            val key = binding.apiKeyEditText.text.toString().trim()
            prefs.edit().putString("api_key", key).apply()
            ClaudeApi.setApiKey(key)
            finish()
        }

        binding.cancelButton.setOnClickListener { finish() }
    }
}