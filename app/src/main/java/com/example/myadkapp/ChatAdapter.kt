package com.example.myadkapp

import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView

data class ChatMessage(val text: String, val isUser: Boolean)

class ChatAdapter : RecyclerView.Adapter<ChatAdapter.ChatViewHolder>() {
    private val messages = mutableListOf<ChatMessage>()

    fun addMessage(message: ChatMessage) {
        messages.add(message)
        notifyItemInserted(messages.size - 1)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_message, parent, false)
        return ChatViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        holder.bind(messages[position])
    }

    override fun getItemCount() = messages.size

    class ChatViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val container = view.findViewById<LinearLayout>(R.id.messageContainer)
        private val card = view.findViewById<CardView>(R.id.messageCard)
        private val text = view.findViewById<TextView>(R.id.messageText)

        fun bind(message: ChatMessage) {
            text.text = message.text
            
            if (message.isUser) {
                container.gravity = Gravity.END
                card.setCardBackgroundColor(0xFFDCF8C6.toInt()) // WhatsApp green
            } else {
                container.gravity = Gravity.START
                card.setCardBackgroundColor(0xFFFFFFFF.toInt()) // White
            }
        }
    }
}
