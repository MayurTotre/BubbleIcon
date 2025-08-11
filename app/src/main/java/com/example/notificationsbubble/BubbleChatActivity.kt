package com.example.notificationsbubble


import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class BubbleChatActivity : AppCompatActivity() {

    private lateinit var chatText: TextView
    private lateinit var messageInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bubble_chat)

        chatText = findViewById(R.id.tvChat)
        messageInput = findViewById(R.id.etMessage)

        findViewById<Button>(R.id.btnSend).setOnClickListener {
            sendMessage()
        }

        // Add welcome message
        addMessage("Assistant: Hello! This is your bubble chat.")
    }

    private fun sendMessage() {
        val message = messageInput.text.toString().trim()
        if (message.isNotEmpty()) {
            addMessage("You: $message")
            messageInput.text.clear()

            // Simple bot response
            val response = when {
                message.lowercase().contains("hello") -> "Hello there!"
                message.lowercase().contains("how are you") -> "I'm doing great!"
                else -> "Thanks for your message!"
            }

            addMessage("Assistant: $response")
        }
    }

    private fun addMessage(message: String) {
        val currentText = chatText.text.toString()
        chatText.text = if (currentText.isEmpty()) {
            message
        } else {
            "$currentText\n\n$message"
        }
    }
}
