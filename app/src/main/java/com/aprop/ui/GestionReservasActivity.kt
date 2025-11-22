package com.aprop.ui

import android.content.Intent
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

class GestionReservasActivity : AppCompatActivity() {

    private lateinit var recycler: RecyclerView
    private lateinit var emptyView: TextView
    private lateinit var progress: ProgressBar
    private lateinit var adapter: ReservaUsuarioAdapter

    private val reservasRepository = ReservasRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gestion_reservas)

        recycler = findViewById(R.id.recyclerReservasUsu)
        emptyView = findViewById(R.id.emptyViewReservasUsu)
        progress = findViewById(R.id.progressReservasUsu)

        adapter = ReservaUsuarioAdapter { reserva ->
            val reservaId = reserva.id ?: 0
            if (reservaId <= 0) {
                Toast.makeText(
                    this,
                    "No se encontró el ID de la reserva",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                val intent = Intent(this, PuntuarProfesionalActivity::class.java).apply {
                    putExtra("reserva_id", reservaId)
                    putExtra("professional_email", reserva.professional_email ?: "")
                }
                startActivity(intent)
            }
        }

        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        cargarReservasUsuario()
    }

    private fun cargarReservasUsuario() {
        val emailUsuario = SessionManager.userEmail

        if (emailUsuario.isNullOrBlank()) {
            Toast.makeText(this, "No se encontró el email del usuario", Toast.LENGTH_SHORT)
                .show()
            finish()
            return
        }

        progress.visibility = View.VISIBLE
        emptyView.visibility = View.GONE
        recycler.visibility = View.GONE

        lifecycleScope.launch {
            when (val result = reservasRepository.obtenerReservasUsuario(emailUsuario)) {
                is ApiResult.Success -> {
                    val lista = result.data
                    mostrarLista(lista)
                }

                is ApiResult.Error -> {
                    progress.visibility = View.GONE
                    recycler.visibility = View.GONE
                    emptyView.visibility = View.VISIBLE
                    emptyView.text =
                        result.message.ifBlank { "Error al cargar tus reservas" }
                }

                ApiResult.Loading -> {
                    // No usamos Loading aquí
                }
            }
        }
    }

    private fun mostrarLista(lista: List<NetReserva>) {
        progress.visibility = View.GONE
        if (lista.isEmpty()) {
            recycler.visibility = View.GONE
            emptyView.visibility = View.VISIBLE
            emptyView.text = "Todavía no tienes reservas"
        } else {
            emptyView.visibility = View.GONE
            recycler.visibility = View.VISIBLE
            adapter.submit(lista)
        }
    }
}
