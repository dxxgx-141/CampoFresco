package com.campofresco.app

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.campofresco.app.databinding.ActivityLoginBinding
import com.google.firebase.auth.FirebaseAuth

/**
 * Pantalla de inicio de sesión — Elemento de SEGURIDAD.
 * Usa Firebase Authentication con correo y contraseña.
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (!FirebaseHelper.estaDisponible(this)) {
            Toast.makeText(
                this,
                "Firebase no configurado. Sigue el PASO_A_PASO para conectarlo.",
                Toast.LENGTH_LONG
            ).show()
        }
        auth = FirebaseAuth.getInstance()

        binding.btnIngresar.setOnClickListener {
            val email = binding.edtEmail.text.toString().trim()
            val password = binding.edtPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Completa correo y contraseña", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!FirebaseHelper.estaDisponible(this)) {
                Toast.makeText(this, "Conecta Firebase primero (ver PASO_A_PASO)", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { tarea ->
                    if (tarea.isSuccessful) {
                        Toast.makeText(this, "¡Bienvenido!", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    } else {
                        Toast.makeText(
                            this,
                            "Error: ${tarea.exception?.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }

        binding.btnIrRegistro.setOnClickListener {
            startActivity(Intent(this, RegistroActivity::class.java))
        }
    }
}
