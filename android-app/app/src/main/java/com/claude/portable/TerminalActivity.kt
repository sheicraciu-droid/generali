package com.claude.portable

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.claude.portable.databinding.ActivityTerminalBinding

class TerminalActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTerminalBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTerminalBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Terminal"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.terminalOutput.text = "Claude Portable Terminal\n\n" +
            "Comenzi disponibile:\n" +
            "  help     - afișează ajutorul\n" +
            "  status   - statusul aplicației\n" +
            "  clear    - șterge ecranul\n" +
            "  exit     - închide terminalul\n\n" +
            "$ "

        binding.commandInput.setOnEditorActionListener { _, _, _ ->
            val cmd = binding.commandInput.text.toString().trim()
            binding.commandInput.text.clear()
            executeCommand(cmd)
            true
        }
    }

    private fun executeCommand(cmd: String) {
        val output = when (cmd.lowercase()) {
            "help" -> "Comenzi:\n  help - ajutor\n  status - status app\n  clear - șterge\n  exit - închide"
            "status" -> "Claude Portable v1.0.0\nAndroid 14+\nAPI: Anthropic Claude"
            "clear" -> ""
            "exit" -> { finish(); return }
            "" -> ""
            else -> "Comandă necunoscută: $cmd\nScrie 'help' pentru ajutor."
        }

        val current = binding.terminalOutput.text.toString()
        binding.terminalOutput.text = if (output.isEmpty()) "$ " else "$current\n$output\n$ "
        binding.scrollView.fullScroll(android.view.View.FOCUS_DOWN)
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}