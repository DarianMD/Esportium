package com.darianmd.esportium.main.chats

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.darianmd.esportium.databinding.FragmentChatsBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class ChatsFragment : Fragment() {

    private var _binding: FragmentChatsBinding? = null
    private val binding get() = _binding!!

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    private lateinit var chatsAdapter: ChatsAdapter
    private val chatList = mutableListOf<Chat>()

    //Crear view
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChatsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        firebaseAuth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()
        setupRecyclerView()

        binding.fabCreateChat.setOnClickListener {
            startActivity(Intent(requireContext(), CreateChatActivity::class.java))
        }
        fetchAllChats()
    }

    private fun setupRecyclerView() {
        chatsAdapter = ChatsAdapter(
            chatList,
            firebaseAuth.currentUser!!.uid,
            onJoinClickListener = { chat -> joinChat(chat) },
            onViewClickListener = { chat -> viewChat(chat) }
        )
        binding.rvChats.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = chatsAdapter
        }
    }
    //Funcion enseñar todos los chats
    private fun fetchAllChats() {
        firestore.collection("chats")
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Log.e("ChatsFragment", "Error escuchar cambios en los chats.", e)
                    return@addSnapshotListener
                }
                if (snapshots == null) {
                    Log.w("ChatsFragment", "snap nulos.")
                    return@addSnapshotListener
                }
                Log.d("ChatsFragment", "Se han recibido ${snapshots.size()} chats de fire.")
                chatList.clear()
                for (document in snapshots) {
                    val chat = document.toObject(Chat::class.java).copy(id = document.id)
                    chatList.add(chat)
                    Log.d("ChatsFragment", "Chat añadido: ${chat.title}")
                }
                chatsAdapter.notifyDataSetChanged()
            }
    }
//Unirse al chat
    private fun joinChat(chat: Chat) {
        val uid = firebaseAuth.currentUser?.uid ?: return
        firestore.collection("chats").document(chat.id)
            .update("members", FieldValue.arrayUnion(uid))
            .addOnSuccessListener {
                Toast.makeText(requireContext(), "Te has unido chat", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(requireContext(), "Error al unirse al chat final: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
    private fun viewChat(chat: Chat) {
        val intent = Intent(requireContext(), ChatRoomActivity::class.java)
        intent.putExtra("CHAT_ID", chat.id)
        startActivity(intent)
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
