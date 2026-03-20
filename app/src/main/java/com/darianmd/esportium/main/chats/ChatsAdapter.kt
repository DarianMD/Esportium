package com.darianmd.esportium.main.chats

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.darianmd.esportium.databinding.ItemChatBinding

class ChatsAdapter(
    private val chats: List<Chat>,
    private val currentUserId: String,
    private val onJoinClickListener: (Chat) -> Unit,
    private val onViewClickListener: (Chat) -> Unit
) : RecyclerView.Adapter<ChatsAdapter.ChatViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val binding = ItemChatBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ChatViewHolder(binding)
    }
    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        val chat = chats[position]
        holder.bind(chat)
    }
    override fun getItemCount(): Int = chats.size

    inner class ChatViewHolder(private val binding: ItemChatBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(chat: Chat) {
            //Botones listener del chat
            binding.tvChatTitle.text = chat.title
            binding.tvChatLocation.text = chat.location
            if (chat.members.contains(currentUserId)) {
                binding.btnAction.text = "Ver"
                binding.btnAction.setOnClickListener { onViewClickListener(chat) }
            } else {
                binding.btnAction.text = "Unirse"
                binding.btnAction.setOnClickListener { onJoinClickListener(chat) }
            }
        }
    }
}
