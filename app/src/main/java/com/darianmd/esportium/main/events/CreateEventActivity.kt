package com.darianmd.esportium.main.events

import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.darianmd.esportium.databinding.ActivityCreateEventBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class CreateEventActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateEventBinding
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateEventBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firebaseAuth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()
        setupToolbar()
        binding.btnCreate.setOnClickListener {
            validateAndCreateEvent()
        }
        binding.btnCancel.setOnClickListener {
            finish()
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Crear Nuevo Evento"
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
    private fun validateAndCreateEvent() {
        //Validador de las variables del evento
        val title = binding.etTitle.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        val location = binding.etLocation.text.toString().trim()
        val date = binding.etDate.text.toString().trim()
        val place = binding.etPlace.text.toString().trim()
        //Condicional todos los campos deben ser rellenados
        if (title.isEmpty() || description.isEmpty() || location.isEmpty() || date.isEmpty() || place.isEmpty()) {
            Toast.makeText(this, "Rellena todos los campos", Toast.LENGTH_SHORT).show()
            return
        }
        createEvent(title, description, location, date, place)
    }
//Creador evento
    private fun createEvent(title: String, description: String, location: String, date: String, place: String) {
        val currentUser = firebaseAuth.currentUser
        if (currentUser == null) {
            Toast.makeText(this, "Error: Usuario no authenti", Toast.LENGTH_SHORT).show()
            return
        }
        //Usuario actual
        val uid = currentUser.uid
        //Hash map variables
        val event = hashMapOf(
            "title" to title,
            "description" to description,
            "location" to location,
            "date" to date,
            "place" to place,
            "creatorId" to uid,
            "createdAt" to FieldValue.serverTimestamp()
        )

        firestore.collection("events")
            .add(event)
            .addOnSuccessListener {
                Toast.makeText(this, "Evento creado éxito", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error al crear evento: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
