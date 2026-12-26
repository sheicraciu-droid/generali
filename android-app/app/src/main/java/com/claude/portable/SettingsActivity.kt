package com.claude.portable

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.claude.portable.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val prefs = getSharedPreferences("claude_portable", Context.MODE_PRIVATE)
        binding.apiKeyEditText.setText(prefs.getString("api_key", ""))
        binding.gatewayUrlEditText.setText(prefs.getString("gateway_url", "http://127.0.0.1:3001"))

        binding.saveButton.setOnClickListener {
            val key = binding.apiKeyEditText.text.toString().trim()
            val url = binding.gatewayUrlEditText.text.toString().trim()
            prefs.edit()
                .putString("api_key", key)
                .putString("gateway_url", url)
                .apply()
            finish()
        }

        binding.cancelButton.setOnClickListener { finish() }
    }
}