package com.aprop.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.aprop.R
import com.google.android.material.button.MaterialButton

class UserMainActivity : AppCompatActivity() {

    private lateinit var buttonVerRubros: MaterialButton
    private lateinit var buttonMisReservas: MaterialButton
    private lateinit var buttonPerfilUsuario: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_main)

        buttonVerRubros = findViewById(R.id.buttonVerRubros)
        buttonMisReservas = findViewById(R.id.buttonMisReservas)
        buttonPerfilUsuario = findViewById(R.id.buttonPerfilUsuario)

        // Ver profesionales por rubro
        buttonVerRubros.setOnClickListener {
            startActivity(Intent(this, ListaRubrosActivity::class.java))
        }

        // Mis reservas (usuario)
        buttonMisReservas.setOnClickListener {
            startActivity(Intent(this, GestionReservasActivity::class.java))
        }

        // Ver y editar perfil
        buttonPerfilUsuario.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }
}
