package com.aprop.ui

import android.app.TimePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.aprop.R
import com.aprop.SessionManager
import com.aprop.network.dto.NetDisponibilidadCreateRequest
import com.aprop.network.dto.NetDisponibilidadItem
import com.aprop.network.dto.NetDisponibilidadUpdateRequest
import com.aprop.viewmodel.DisponibilidadViewModel
import java.util.Calendar

class GestionDisponibilidadActivity : AppCompatActivity() {

    private lateinit var viewModel: DisponibilidadViewModel
    private lateinit var adapter: DisponibilidadAdapter

    private lateinit var textEmailProfesional: TextView
    private lateinit var recycler: RecyclerView
    private lateinit var progress: ProgressBar
    private lateinit var empty: TextView
    private lateinit var spinnerDia: Spinner
    private lateinit var textHoraInicio: TextView
    private lateinit var textHoraFin: TextView
    private lateinit var btnAgregar: Button

    private var emailProfesional: String = ""
    private var horaInicioSel: String? = null
    private var horaFinSel: String? = null
    private var itemEnEdicion: NetDisponibilidadItem? = null

    private val diasSemana = listOf(
        "Lunes",
        "Martes",
        "Miércoles",
        "Jueves",
        "Viernes",
        "Sábado",
        "Domingo"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gestion_disponibilidad)

        textEmailProfesional = findViewById(R.id.textEmailProfesional)
        recycler = findViewById(R.id.recyclerDisponibilidad)
        progress = findViewById(R.id.progressDisponibilidad)
        empty = findViewById(R.id.textEmptyDisponibilidad)
        spinnerDia = findViewById(R.id.spinnerDiaSemana)
        textHoraInicio = findViewById(R.id.textHoraInicio)
        textHoraFin = findViewById(R.id.textHoraFin)
        btnAgregar = findViewById(R.id.btnAgregarDisponibilidad)

        emailProfesional =
            SessionManager.userEmail ?: intent.getStringExtra("email_profesional") ?: ""

        if (emailProfesional.isBlank()) {
            Toast.makeText(this, "No se encontró el email del profesional", Toast.LENGTH_LONG)
                .show()
            finish()
            return
        }

        textEmailProfesional.text = emailProfesional

        viewModel = ViewModelProvider(this)[DisponibilidadViewModel::class.java]

        adapter = DisponibilidadAdapter(
            showActions = true,
            onEdit = { item -> empezarEdicion(item) },
            onDelete = { item -> confirmarEliminacion(item) }
        )

        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        val adapterSpinner = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            diasSemana
        )
        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerDia.adapter = adapterSpinner

        textHoraInicio.setOnClickListener { mostrarTimePicker(true) }
        textHoraFin.setOnClickListener { mostrarTimePicker(false) }

        btnAgregar.setOnClickListener {
            guardarOActualizar()
        }

        viewModel.uiState.observe(this) { state ->
            progress.visibility = if (state.isLoading) View.VISIBLE else View.GONE

            val list = state.items
            if (list.isEmpty()) {
                empty.visibility = View.VISIBLE
                recycler.visibility = View.GONE
            } else {
                empty.visibility = View.GONE
                recycler.visibility = View.VISIBLE
                adapter.submitList(list)
            }

            state.message?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
                viewModel.clearMessage()
            }

            state.error?.let {
                Toast.makeText(this, it, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }

        viewModel.cargarDisponibilidad(emailProfesional)
    }

    private fun mostrarTimePicker(esInicio: Boolean) {
        val calendar = Calendar.getInstance()
        val horaActual = calendar.get(Calendar.HOUR_OF_DAY)
        val minutoActual = calendar.get(Calendar.MINUTE)

        val dialog = TimePickerDialog(
            this,
            { _, hourOfDay, minute ->
                val hh = String.format("%02d", hourOfDay)
                val mm = String.format("%02d", minute)
                val valor = "$hh:$mm:00"

                if (esInicio) {
                    horaInicioSel = valor
                    textHoraInicio.text = valor
                } else {
                    horaFinSel = valor
                    textHoraFin.text = valor
                }
            },
            horaActual,
            minutoActual,
            true
        )
        dialog.show()
    }

    private fun empezarEdicion(item: NetDisponibilidadItem) {
        itemEnEdicion = item

        val idx = diasSemana.indexOf(item.dia ?: "")
        if (idx >= 0) {
            spinnerDia.setSelection(idx)
        }

        horaInicioSel = item.horaDesde
        horaFinSel = item.horaHasta

        textHoraInicio.text = item.horaDesde ?: "- Tocar para elegir -"
        textHoraFin.text = item.horaHasta ?: "- Tocar para elegir -"

        btnAgregar.text = "Guardar cambios"
    }

    private fun confirmarEliminacion(item: NetDisponibilidadItem) {
        val id = item.id ?: return

        AlertDialog.Builder(this)
            .setTitle("Eliminar disponibilidad")
            .setMessage("¿Eliminar ${item.dia} ${item.horaDesde} - ${item.horaHasta}?")
            .setPositiveButton("Eliminar") { _, _ ->
                viewModel.eliminarDisponibilidad(emailProfesional, id)
                if (itemEnEdicion?.id == id) {
                    itemEnEdicion = null
                    btnAgregar.text = "Agregar disponibilidad"
                    limpiarFormulario()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun limpiarFormulario() {
        horaInicioSel = null
        horaFinSel = null
        textHoraInicio.text = "- Tocar para elegir -"
        textHoraFin.text = "- Tocar para elegir -"
    }

    private fun guardarOActualizar() {
        val dia = spinnerDia.selectedItem as? String ?: ""
        val inicio = horaInicioSel
        val fin = horaFinSel

        if (dia.isBlank() || inicio.isNullOrBlank() || fin.isNullOrBlank()) {
            Toast.makeText(
                this,
                "Elegí día, hora de inicio y hora de fin",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val itemEdit = itemEnEdicion

        if (itemEdit == null) {
            // Crear
            val req = NetDisponibilidadCreateRequest(
                email = emailProfesional,
                dia = dia,
                horaDesde = inicio,
                horaHasta = fin
            )
            viewModel.crearDisponibilidad(req)
        } else {
            // Actualizar
            val id = itemEdit.id ?: -1
            if (id <= 0) {
                Toast.makeText(this, "ID de disponibilidad inválido", Toast.LENGTH_LONG).show()
                return
            }

            val req = NetDisponibilidadUpdateRequest(
                email = emailProfesional,
                id = id,
                dia = dia,
                horaDesde = inicio,
                horaHasta = fin
            )
            viewModel.actualizarDisponibilidad(req)
            itemEnEdicion = null
            btnAgregar.text = "Agregar disponibilidad"
        }

        limpiarFormulario()
    }
}
