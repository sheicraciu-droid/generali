package com.claude.assistant

import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.claude.assistant.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var chatAdapter: ChatAdapter
    private val messages = mutableListOf<ChatMessage>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupInput()
        setupButtons()

        // Welcome message
        addMessage(ChatMessage(
            text = "Salut! Sunt copia ta Claude. Pot să te ajut cu coding, întrebări tehnice, sau orice altceva. Ce vrei să facem?",
            isUser = false
        ))
    }

    private fun setupRecyclerView() {
        chatAdapter = ChatAdapter(messages)
        binding.recyclerView.apply {
            adapter = chatAdapter
            layoutManager = LinearLayoutManager(this@MainActivity)
        }
    }

    private fun setupInput() {
        binding.inputEditText.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage()
                true
            } else false
        }

        binding.sendButton.setOnClickListener { sendMessage() }
    }

    private fun setupButtons() {
        binding.settingsButton.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        binding.clearButton.setOnClickListener {
            messages.clear()
            chatAdapter.notifyDataSetChanged()
            addMessage(ChatMessage(
                text = "Conversația a fost ștearsă. Cu ce te pot ajuta?",
                isUser = false
            ))
        }
    }

    private fun sendMessage() {
        val text = binding.inputEditText.text.toString().trim()
        if (text.isEmpty()) return

        binding.inputEditText.text.clear()

        addMessage(ChatMessage(text = text, isUser = true))

        // Get AI response
        lifecycleScope.launch {
            try {
                val response = ClaudeApi.sendMessage(text)
                addMessage(ChatMessage(text = response, isUser = false))
            } catch (e: Exception) {
                addMessage(ChatMessage(
                    text = "Eroare: ${e.message}. Verifică conexiunea la internet și API key-ul.",
                    isUser = false
                ))
                Toast.makeText(this@MainActivity, "Eroare rețea", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun addMessage(message: ChatMessage) {
        messages.add(message)
        chatAdapter.notifyItemInserted(messages.size - 1)
        binding.recyclerView.scrollToPosition(messages.size - 1)
    }
}