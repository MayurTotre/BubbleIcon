package com.example.notificationsbubble

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.*
import android.widget.ImageView
import android.widget.Toast
import androidx.core.content.ContextCompat

class FloatingBubbleService : Service() {

    private var windowManager: WindowManager? = null
    private var floatingView: View? = null
    private var chatView: View? = null
    private var isChatExpanded = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        createFloatingBubble()
    }

    private fun createFloatingBubble() {
        floatingView = LayoutInflater.from(this).inflate(R.layout.floating_bubble, null)

        val layoutFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutFlag,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )

        params.gravity = Gravity.TOP or Gravity.START
        params.x = 0
        params.y = 100

        windowManager?.addView(floatingView, params)

        setupBubbleInteractions()
    }

    private fun setupBubbleInteractions() {
        val bubbleImage = floatingView?.findViewById<ImageView>(R.id.ivBubble)

        bubbleImage?.setOnTouchListener(object : View.OnTouchListener {
            private var initialX = 0
            private var initialY = 0
            private var initialTouchX = 0f
            private var initialTouchY = 0f
            private var isMoving = false

            override fun onTouch(v: View?, event: MotionEvent?): Boolean {
                when (event?.action) {
                    MotionEvent.ACTION_DOWN -> {
                        val params = floatingView?.layoutParams as WindowManager.LayoutParams
                        initialX = params.x
                        initialY = params.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        isMoving = false
                        return true
                    }

                    MotionEvent.ACTION_MOVE -> {
                        val params = floatingView?.layoutParams as WindowManager.LayoutParams
                        params.x = initialX + (event.rawX - initialTouchX).toInt()
                        params.y = initialY + (event.rawY - initialTouchY).toInt()
                        windowManager?.updateViewLayout(floatingView, params)
                        isMoving = true
                        return true
                    }

                    MotionEvent.ACTION_UP -> {
                        if (!isMoving) {
                            // Single tap - expand/collapse chat
                            toggleChat()
                        } else {
                            // Snap to edge after dragging
                            snapToEdge()
                        }
                        return true
                    }
                }
                return false
            }
        })
    }

    private fun snapToEdge() {
        val displayMetrics = resources.displayMetrics
        val params = floatingView?.layoutParams as WindowManager.LayoutParams

        // Snap to left or right edge
        params.x = if (params.x < displayMetrics.widthPixels / 2) {
            20 // Left edge with some margin
        } else {
            displayMetrics.widthPixels - floatingView!!.width - 20 // Right edge with margin
        }

        windowManager?.updateViewLayout(floatingView, params)
    }

    private fun toggleChat() {
        if (isChatExpanded) {
            collapseChat()
        } else {
            expandChat()
        }
    }

    private fun expandChat() {
        if (chatView != null) return // Already expanded

        chatView = LayoutInflater.from(this).inflate(R.layout.floating_chat, null)

        val layoutFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val chatParams = WindowManager.LayoutParams(
            800,
            600,
            layoutFlag,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        )

        chatParams.gravity = Gravity.CENTER

        windowManager?.addView(chatView, chatParams)
        isChatExpanded = true

        // Setup chat close button
        chatView?.findViewById<ImageView>(R.id.ivClose)?.setOnClickListener {
            collapseChat()
        }

        // Setup chat functionality
        setupChatFunctionality()
    }

    private fun setupChatFunctionality() {
        val etMessage = chatView?.findViewById<android.widget.EditText>(R.id.etMessage)
        val btnSend = chatView?.findViewById<android.widget.Button>(R.id.btnSend)
        val tvChat = chatView?.findViewById<android.widget.TextView>(R.id.tvChat)

        btnSend?.setOnClickListener {
            val message = etMessage?.text.toString().trim()
            if (message.isNotEmpty()) {
                val currentText = tvChat?.text.toString()
                val newText = if (currentText.isEmpty()) {
                    "You: $message"
                } else {
                    "$currentText\n\nYou: $message"
                }
                tvChat?.text = newText
                etMessage?.text?.clear()

                // Simple bot response
                val response = when {
                    message.lowercase().contains("hello") -> "Bot: Hello there!"
                    message.lowercase().contains("how are you") -> "Bot: I'm great!"
                    else -> "Bot: Thanks for your message!"
                }
                tvChat?.text = "${tvChat?.text}\n\n$response"
            }
        }
    }

    private fun collapseChat() {
        chatView?.let {
            windowManager?.removeView(it)
            chatView = null
            isChatExpanded = false
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        floatingView?.let { windowManager?.removeView(it) }
        chatView?.let { windowManager?.removeView(it) }
    }
}