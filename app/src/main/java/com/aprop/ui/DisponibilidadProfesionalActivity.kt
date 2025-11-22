package com.aprop.ui

import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.aprop.R
import com.aprop.SessionManager
import com.aprop.data.AppDatabase
import com.aprop.data.Disponibilidad
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.*

private lateinit var btnGuardar: MaterialButton


class DisponibilidadProfesionalActivity : AppCompatActivity() {

    private lateinit var spinnerDia: Spinner
    private lateinit var editHoraInicio: EditText
    private lateinit var editHoraFin: EditText
    private lateinit var btnGuardar: MaterialButton
    private lateinit var listaDisponibilidad: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_disponibilidad_profesional)

        spinnerDia = findViewById(R.id.spinnerDia)
        editHoraInicio = findViewById(R.id.editHoraInicio)
        editHoraFin = findViewById(R.id.editHoraFin)
        btnGuardar = findViewById(R.id.btnGuardar)
        listaDisponibilidad = findViewById(R.id.listaDisponibilidad)

        val dias = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo")
        spinnerDia.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, dias)

        editHoraInicio.setOnClickListener { mostrarTimePicker(editHoraInicio) }
        editHoraFin.setOnClickListener { mostrarTimePicker(editHoraFin) }

        btnGuardar.setOnClickListener {
            guardarDisponibilidad()
        }

        cargarDisponibilidad()
    }

    private fun mostrarTimePicker(editText: EditText) {
        val picker = TimePickerDialog(this, { _, h, m ->
            editText.setText(String.format("%02d:%02d", h, m))
        }, 9, 0, true)
        picker.show()
    }

    private fun guardarDisponibilidad() {
        val email = SessionManager.userEmail ?: return
        val dia = spinnerDia.selectedItem.toString()
        val inicio = editHoraInicio.text.toString()
        val fin = editHoraFin.text.toString()

        if (inicio.isEmpty() || fin.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        val disponibilidad = Disponibilidad(
            emailProfesional = email,
            diaSemana = dia,
            horaInicio = inicio,
            horaFin = fin
        )

        CoroutineScope(Dispatchers.IO).launch {
            val db = AppDatabase.getDatabase(applicationContext)
            db.disponibilidadDao().insertar(disponibilidad)

            withContext(Dispatchers.Main) {
                Toast.makeText(this@DisponibilidadProfesionalActivity, "Guardado correctamente", Toast.LENGTH_SHORT).show()
                cargarDisponibilidad()
            }
        }
    }

    private fun cargarDisponibilidad() {
        val email = SessionManager.userEmail ?: return

        CoroutineScope(Dispatchers.IO).launch {
            val db = AppDatabase.getDatabase(applicationContext)
            val lista = db.disponibilidadDao().obtenerPorEmailProfesional(email)

            withContext(Dispatchers.Main) {
                listaDisponibilidad.removeAllViews()
                for (d in lista) {
                    val tv = TextView(this@DisponibilidadProfesionalActivity).apply {
                        text = "${d.diaSemana}: ${d.horaInicio} - ${d.horaFin}"
                        textSize = 16f
                    }
                    listaDisponibilidad.addView(tv)
                }
            }
        }
    }
}
