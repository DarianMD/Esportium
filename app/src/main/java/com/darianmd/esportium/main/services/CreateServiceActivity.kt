package com.darianmd.esportium.main.services

import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.darianmd.esportium.databinding.ActivityCreateServiceBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class CreateServiceActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateServiceBinding
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateServiceBinding.inflate(layoutInflater)
        setContentView(binding.root)
        firebaseAuth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()
        setupToolbar()

        binding.btnCreate.setOnClickListener {
            validateAndCreateService()
        }
        binding.btnCancel.setOnClickListener {
            finish()
        }
    }
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Crear Nuevo Servicio"
    }
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
    private fun validateAndCreateService() {
        val title = binding.etTitle.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        val place = binding.etPlace.text.toString().trim()
        val location = binding.etLocation.text.toString().trim()
        val price = binding.etPrice.text.toString().trim()
        val contact = binding.etContact.text.toString().trim()

        if (title.isEmpty() || description.isEmpty() || place.isEmpty() || location.isEmpty() || price.isEmpty() || contact.isEmpty()) {
            Toast.makeText(this, "Todos los campos son obligatorios", Toast.LENGTH_SHORT).show()
            return
        }
        //Fun crear servicio
        createService(title, description, place, location, price, contact)
    }
    private fun createService(title: String, description: String, place: String, location: String, price: String, contact: String) {
        val currentUser = firebaseAuth.currentUser
        if (currentUser == null) {
            Toast.makeText(this, "Error: Usuario no autenticado", Toast.LENGTH_SHORT).show()
            return
        }

        val uid = currentUser.uid
        //Variables serivico
        val service = hashMapOf(
            "title" to title,
            "description" to description,
            "place" to place,
            "location" to location,
            "price" to price,
            "contact" to contact,
            "creatorId" to uid,
            "createdAt" to FieldValue.serverTimestamp()
        )
        firestore.collection("services")
            .add(service)
            .addOnSuccessListener {
                Toast.makeText(this, "Servicio creado con éxito", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error al crear el servicio: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
