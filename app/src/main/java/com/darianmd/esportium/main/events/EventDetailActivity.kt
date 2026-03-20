package com.darianmd.esportium.main.events

import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.darianmd.esportium.databinding.ActivityEventDetailBinding
import com.google.firebase.firestore.FirebaseFirestore

class EventDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEventDetailBinding
    private lateinit var firestore: FirebaseFirestore
    private var eventId: String? = null
    //iNSTANCIa evento
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEventDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firestore = FirebaseFirestore.getInstance()

        eventId = intent.getStringExtra("EVENT_ID")
        if (eventId == null) {
            Toast.makeText(this, "Error: Evento no encontrado", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        setupToolbar()
        loadEventDetails()
    }
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Detalle del Evento"
    }
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
    //Cargar datos evento cuando se invoca fun
    private fun loadEventDetails() {
        firestore.collection("events").document(eventId!!).get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val event = document.toObject(Event::class.java)
                    if (event != null) {
                        binding.tvTitle.text = event.title
                        binding.tvDescription.text = event.description
                        binding.tvLocation.text = "Ubicación: ${event.location}"
                        binding.tvDate.text = "Fecha: ${event.date}"
                        binding.tvPlace.text = "Lugar: ${event.place}"
                    }
                } else {
                    Toast.makeText(this, "No datos evento", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error al cargar evento: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
