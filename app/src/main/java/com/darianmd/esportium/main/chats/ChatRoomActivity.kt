package com.darianmd.esportium.main.chats

import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.darianmd.esportium.databinding.ActivityChatRoomBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class ChatRoomActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatRoomBinding
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    private lateinit var messageAdapter: MessageAdapter
    private val messageList = mutableListOf<Message>()
    private var chatId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatRoomBinding.inflate(layoutInflater)
        setContentView(binding.root)
        firebaseAuth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()
        chatId = intent.getStringExtra("CHAT_ID")
        if (chatId == null) {
            Toast.makeText(this, "Error: Chat no encontrado", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        setupToolbar()
        setupRecyclerView()
        listenForMessages()
        binding.btnSend.setOnClickListener {
            val messageText = binding.etMessage.text.toString().trim()
            if (messageText.isNotEmpty()) {
                sendMessage(messageText)
            }
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        firestore.collection("chats").document(chatId!!).get().addOnSuccessListener {
            val chatTitle = it.getString("title") ?: "Chat"
            supportActionBar?.title = chatTitle
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun setupRecyclerView() {
        messageAdapter = MessageAdapter(messageList, firebaseAuth.currentUser!!.uid)
        binding.rvMessages.apply {
            layoutManager = LinearLayoutManager(this@ChatRoomActivity).apply {
                stackFromEnd = true
            }
            adapter = messageAdapter
        }
    }

    private fun listenForMessages() {
        firestore.collection("chats").document(chatId!!).collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Toast.makeText(this, "Error al cargar", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                messageList.clear()
                for (document in snapshots!!) {
                    val message = document.toObject(Message::class.java)
                    messageList.add(message)
                }
                //Notififacion
                messageAdapter.notifyDataSetChanged()
                binding.rvMessages.scrollToPosition(messageList.size - 1)
            }
    }
//Funcion manadar mensaje
    private fun sendMessage(text: String) {
        val currentUser = firebaseAuth.currentUser!!
        val uid = currentUser.uid

        firestore.collection("users").document(uid).get().addOnSuccessListener { userDoc ->
            val userName = userDoc.getString("name") ?: "Usuario inexistente"
            val message = Message(text, uid, userName)
            firestore.collection("chats").document(chatId!!).collection("messages")
                .add(message)
                .addOnSuccessListener {
                    binding.etMessage.text.clear()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Error al enviar mensaje: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
