package com.darianmd.esportium.auth

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.darianmd.esportium.databinding.ActivityAuthBinding
import com.darianmd.esportium.auth.login.LoginActivity
import com.darianmd.esportium.auth.register.RegisterActivity

class AuthActivity : AppCompatActivity() {

    //Instanciar activity deppendiendo de cual eliga el usuario
    private lateinit var binding: ActivityAuthBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)
        //Te lleva al logueo
        binding.btnLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
        //Te lleva la register
        binding.btnRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}
