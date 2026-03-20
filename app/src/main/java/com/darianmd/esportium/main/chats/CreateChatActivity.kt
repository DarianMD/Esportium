package com.darianmd.esportium.main.chats

import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.darianmd.esportium.databinding.ActivityCreateChatBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class CreateChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateChatBinding
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateChatBinding.inflate(layoutInflater)
        setContentView(binding.root)
        firebaseAuth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()
        setupToolbar()

        binding.btnCreate.setOnClickListener {
            validateAndCreateChat()
        }

        binding.btnCancel.setOnClickListener {
            finish()
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Crear Nuevo Chat"
    }
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun validateAndCreateChat() {
        val title = binding.etTitle.text.toString().trim()
        val location = binding.etLocation.text.toString().trim()

        if (title.isEmpty()) {
            binding.tilTitle.error = "El título es obligatorio"
            return
        } else {
            binding.tilTitle.error = null
        }
        if (location.isEmpty()) {
            binding.tilLocation.error = "La ubicación es obligatoria"
            return
        } else {
            binding.tilLocation.error = null
        }
        createChat(title, location)
    }
    private fun createChat(title: String, location: String) {
        val currentUser = firebaseAuth.currentUser
        if (currentUser == null) {
            Toast.makeText(this, "Error: Usuario no autenticado", Toast.LENGTH_SHORT).show()
            return
        }
        //Var para firest
        val uid = currentUser.uid
        val chat = hashMapOf(
            "title" to title,
            "location" to location,
            "creatorId" to uid,
            "members" to listOf(uid)
        )
        //Añadir a la colección chats
        firestore.collection("chats")
            .add(chat)
            .addOnSuccessListener {
                Toast.makeText(this, "Chat creado con éxito", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error al crear el chat: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
