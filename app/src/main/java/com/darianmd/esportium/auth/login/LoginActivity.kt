package com.darianmd.esportium.auth.login

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.darianmd.esportium.MainActivity
import com.darianmd.esportium.databinding.ActivityLoginBinding
import com.google.firebase.auth.FirebaseAuth
//aCTIVIDAd de LoGIN que controla el codigo
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var firebaseAuth: FirebaseAuth
    //Instanciar activity
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        firebaseAuth = FirebaseAuth.getInstance()
        //Instancia toolbar
        setupToolbar()
        binding.btnLogin.setOnClickListener {
            validateAndLogin()
        }
    }
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        //Inicio boton
        supportActionBar?.title = "Iniciar Sesión"
    }
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
//Validación del login
    private fun validateAndLogin() {
        //Trim email y contraseña
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        //Campo obligatorio
        if (email.isEmpty()) {
            binding.tilEmail.error = "El correo es obligatorio"
            return
        } else {
            binding.tilEmail.error = null
        }
        //Campo obligatorio
        if (password.isEmpty()) {
            binding.tilPassword.error = "La contraseña es obligatoria"
            return
        } else {
            //No retornar errorr
            binding.tilPassword.error = null
        }
        //Loguear si todos sale bien
        firebaseAuth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, "Inicio de sesión exitoso", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    //Iniciar actividad una vez sale todo bien
                    startActivity(intent)
                    finish()
                } else {
                    //Trycatch por si sale mal, no tocar
                    Log.e("LoginActivity", "Error al iniciar sesión", task.exception)
                    Toast.makeText(this, "Error al iniciar sesión: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
            }
    }
}
