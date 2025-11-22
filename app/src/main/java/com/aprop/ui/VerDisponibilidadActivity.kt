package com.aprop.ui

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.aprop.R
import com.aprop.viewmodel.DisponibilidadViewModel

class VerDisponibilidadActivity : ComponentActivity() {

    private lateinit var viewModel: DisponibilidadViewModel
    private lateinit var adapter: DisponibilidadAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ver_disponibilidad)

        val professionalName = intent.getStringExtra("professional_name") ?: "Profesional"
        val professionalEmail = intent.getStringExtra("professional_email") ?: ""

        val title: TextView = findViewById(R.id.textTituloProfesional)
        val recycler: RecyclerView = findViewById(R.id.recyclerDisponibilidad)
        val progress: ProgressBar = findViewById(R.id.progressDisponibilidad)
        val empty: TextView = findViewById(R.id.textEmpty)

        title.text = professionalName

        // en vista de usuario NO mostramos acciones
        adapter = DisponibilidadAdapter(
            showActions = false
        )
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        viewModel = ViewModelProvider(this)[DisponibilidadViewModel::class.java]

        viewModel.uiState.observe(this) { state ->
            progress.visibility = if (state.isLoading) View.VISIBLE else View.GONE

            state.error?.let {
                Toast.makeText(this, it, Toast.LENGTH_LONG).show()
            }

            val list = state.items
            if (list.isEmpty()) {
                empty.visibility = View.VISIBLE
                recycler.visibility = View.GONE
            } else {
                empty.visibility = View.GONE
                recycler.visibility = View.VISIBLE
                adapter.submitList(list)
            }
        }

        if (professionalEmail.isNotBlank()) {
            viewModel.cargarDisponibilidad(professionalEmail)
        } else {
            Toast.makeText(
                this,
                "No se recibió el email del profesional",
                Toast.LENGTH_LONG
            ).show()
            finish()
        }
    }
}
