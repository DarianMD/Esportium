package com.darianmd.esportium.auth.register

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.darianmd.esportium.MainActivity
import com.darianmd.esportium.databinding.ActivityRegisterBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    //Instancai firebase
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        firebaseAuth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        setupToolbar()

        binding.btnRegister.setOnClickListener {
            if (validateFields()) {
                registerUser()
            }
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Crear Cuenta"
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun registerUser() {
        //bind email y contra firebs
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        firebaseAuth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    saveUserData()
                } else {
                    Log.e("RegisterActivity", "Error al registrar el usuario", task.exception)
                    Toast.makeText(this, "Error al registrar el usuario: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
            }
    }
    //Guarda los datos
    private fun saveUserData() {
        val firebaseUser = firebaseAuth.currentUser
        val uid = firebaseUser!!.uid

        val user = hashMapOf(
            "name" to binding.etName.text.toString().trim(),
            "email" to binding.etEmail.text.toString().trim(),
            "phone" to binding.etPhone.text.toString().trim(),
            "age" to binding.etAge.text.toString().trim(),
            "description" to binding.etDescription.text.toString().trim(),
            "location" to binding.etLocation.text.toString().trim(),
            "favoriteSports" to binding.etFavoriteSports.text.toString().trim()
        )

        firestore.collection("users").document(uid)
            .set(user)
            .addOnSuccessListener { 
                Toast.makeText(this, "Registro exitoso", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            .addOnFailureListener { e ->
                Log.e("RegisterActivity", "Error al guardar los datos del usuario", e)
                Toast.makeText(this, "Error al guardar los datos del usuario: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun validateFields(): Boolean {
        //Variables registe trimeados
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val age = binding.etAge.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        val location = binding.etLocation.text.toString().trim()
        val favoriteSports = binding.etFavoriteSports.text.toString().trim()
        //validacion de datos
        if (name.isEmpty()) {
            binding.tilName.error = "El nombre es obligatorio"
            return false
        } else {
            binding.tilName.error = null
        }
        //validacion de datos
        if (email.isEmpty()) {
            binding.tilEmail.error = "El correo es obligatorio"
            return false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "El correo no es válido"
            return false
        } else {
            binding.tilEmail.error = null
        }
        //validacion de datos
        if (phone.isEmpty()) {
            binding.tilPhone.error = "El teléfono es obligatorio"
            return false
        } else {
            binding.tilPhone.error = null
        }
        //validacion de datos

        if (password.isEmpty()) {
            binding.tilPassword.error = "La contraseña es obligatoria"
            return false
        } else if (password.length < 6) {
            binding.tilPassword.error = "La contraseña debe tener al menos 6 caracteres"
            return false
        } else { binding.tilPassword.error = null
        }
        //validacion de datos

        if (age.isEmpty()) {
            binding.tilAge.error = "La edad es obligatoria"
            return false
        } else { binding.tilAge.error = null
        }
        //validacion de datos

        if (description.isEmpty()) {
            binding.tilDescription.error = "La descripción es obligatoria"
            return false
        } else { binding.tilDescription.error = null
        }
        //validacion de datos

        if (location.isEmpty()) { binding.tilLocation.error = "La ubicación es obligatoria"
            return false
        } else {
            binding.tilLocation.error = null
        }
        //validacion de datos

        if (favoriteSports.isEmpty()) { binding.tilFavoriteSports.error = "Los deportes favoritos son obligatorios"
            return false
        } else { binding.tilFavoriteSports.error = null
        }
        return true
    }
}
