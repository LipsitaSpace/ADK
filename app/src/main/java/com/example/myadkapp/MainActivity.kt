package com.example.myadkapp

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.adk.kt.runners.InMemoryRunner
import com.google.adk.kt.types.Content
import com.google.adk.kt.types.Part
import com.google.adk.kt.types.Role
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var userInput: EditText
    private lateinit var sendButton: ImageButton
    private lateinit var adapter: ChatAdapter

    private lateinit var agentManager: AgentManager
    private lateinit var runner: InMemoryRunner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.chatRecyclerView)
        userInput = findViewById(R.id.userInput)
        sendButton = findViewById(R.id.sendButton)

        // Handle Window Insets for Keyboard (IME)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime())
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, imeInsets.bottom)
            insets
        }

        adapter = ChatAdapter()
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        
        agentManager = AgentManager()
        runner = InMemoryRunner(agentManager.orchestrator)

        sendButton.setOnClickListener {
            val query = userInput.text.toString()
            if (query.isNotBlank()) {
                handleQuery(query)
                userInput.text.clear()
            }
        }

        recyclerView.addOnLayoutChangeListener { _, _, _, _, bottom, _, _, _, oldBottom ->
            if (bottom < oldBottom) {
                recyclerView.postDelayed({
                    if (adapter.itemCount > 0) {
                        recyclerView.smoothScrollToPosition(adapter.itemCount - 1)
                    }
                }, 100)
            }
        }
    }

    private fun handleQuery(query: String) {
        adapter.addMessage(ChatMessage(query, true))
        recyclerView.scrollToPosition(adapter.itemCount - 1)
        
        lifecycleScope.launch {
            try {
                val userMessage = Content(
                    role = Role.USER,
                    parts = listOf(Part(text = query))
                )
                
                runner.runAsync(
                    userId = "default_user",
                    sessionId = "main_session",
                    newMessage = userMessage
                ).collect { event ->
                    event.content?.parts?.forEach { part ->
                        val text = part.text
                        if (text != null) {
                            adapter.addMessage(ChatMessage(text, false))
                            recyclerView.scrollToPosition(adapter.itemCount - 1)
                        }
                    }
                }
            } catch (e: Exception) {
                adapter.addMessage(ChatMessage("Error: ${e.message}", false))
                recyclerView.scrollToPosition(adapter.itemCount - 1)
            }
        }
    }
}
