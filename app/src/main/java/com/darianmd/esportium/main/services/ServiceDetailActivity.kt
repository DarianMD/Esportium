package com.darianmd.esportium.main.services

import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.darianmd.esportium.databinding.ActivityServiceDetailBinding
import com.google.firebase.firestore.FirebaseFirestore

class ServiceDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityServiceDetailBinding
    private lateinit var firestore: FirebaseFirestore
    private var serviceId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityServiceDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firestore = FirebaseFirestore.getInstance()

        serviceId = intent.getStringExtra("SERVICE_ID")
        if (serviceId == null) {
            Toast.makeText(this, "Error", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupToolbar()
        loadServiceDetails()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Detalle"
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun loadServiceDetails() {
        firestore.collection("services").document(serviceId!!).get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val service = document.toObject(Service::class.java)
                    if (service != null) {
                        binding.tvTitle.text = service.title
                        binding.tvDescription.text = service.description
                        binding.tvPlace.text = "Lugar: ${service.place}"
                        binding.tvLocation.text = "Ubicación: ${service.location}"
                        binding.tvPrice.text = "Precio: ${service.price}"
                        binding.tvContact.text = "Contacto: ${service.contact}"
                    }
                } else {
                    Toast.makeText(this, "No se encontraron detalles  servicio", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error al cargar: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
