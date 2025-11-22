package com.aprop.ui

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.aprop.R
import com.aprop.SessionManager
import com.aprop.core.ApiResult
import com.aprop.network.dto.NetReserva
import com.aprop.repository.ReservasRepository
import kotlinx.coroutines.launch

class ReservasProfesionalActivity : AppCompatActivity() {

    private lateinit var recycler: RecyclerView
    private lateinit var emptyView: TextView
    private lateinit var progress: ProgressBar
    private lateinit var adapter: ReservaAdapter

    private val reservasRepository = ReservasRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reservas_profesional)

        recycler = findViewById(R.id.recyclerReservasProf)
        emptyView = findViewById(R.id.emptyViewReservasProf)
        progress = findViewById(R.id.progressReservasProf)

        adapter = ReservaAdapter { reserva, nuevoEstado ->
            cambiarEstadoReserva(reserva, nuevoEstado)
        }

        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        cargarReservas()
    }

    private fun cargarReservas() {
        val emailProfesional = SessionManager.userEmail

        if (emailProfesional.isNullOrBlank()) {
            Toast.makeText(this, "No se encontró el email del profesional", Toast.LENGTH_SHORT)
                .show()
            finish()
            return
        }

        progress.visibility = View.VISIBLE
        emptyView.visibility = View.GONE
        recycler.visibility = View.GONE

        lifecycleScope.launch {
            val result = reservasRepository.obtenerReservasProfesional(emailProfesional)

            when (result) {
                is ApiResult.Success -> mostrarLista(result.data)
                is ApiResult.Error -> {
                    progress.visibility = View.GONE
                    recycler.visibility = View.GONE
                    emptyView.visibility = View.VISIBLE
                    emptyView.text =
                        result.message.ifBlank { "Error al cargar las reservas" }
                }
                ApiResult.Loading -> { /* no usamos */ }
            }
        }
    }

    private fun mostrarLista(lista: List<NetReserva>) {
        progress.visibility = View.GONE
        if (lista.isEmpty()) {
            recycler.visibility = View.GONE
            emptyView.visibility = View.VISIBLE
            emptyView.text = "No tienes reservas todavía"
        } else {
            emptyView.visibility = View.GONE
            recycler.visibility = View.VISIBLE
            adapter.submit(lista)
        }
    }

    private fun cambiarEstadoReserva(reserva: NetReserva, nuevoEstado: String) {
        val id = reserva.id
        if (id == null) {
            Toast.makeText(this, "Id de reserva inválido", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            val result = reservasRepository.cambiarEstadoReserva(id, nuevoEstado)

            when (result) {
                is ApiResult.Success -> {
                    Toast.makeText(
                        this@ReservasProfesionalActivity,
                        "Estado actualizado a $nuevoEstado",
                        Toast.LENGTH_SHORT
                    ).show()
                    // Recargamos lista para ver el cambio
                    cargarReservas()
                }
                is ApiResult.Error -> {
                    Toast.makeText(
                        this@ReservasProfesionalActivity,
                        result.message.ifBlank { "Error al cambiar estado" },
                        Toast.LENGTH_SHORT
                    ).show()
                }
                ApiResult.Loading -> { /* nada */ }
            }
        }
    }
}
