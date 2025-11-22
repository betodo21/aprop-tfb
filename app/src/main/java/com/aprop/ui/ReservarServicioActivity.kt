package com.aprop.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.aprop.R
import com.aprop.SessionManager
import com.aprop.core.ApiResult
import com.aprop.data.AppDatabase
import com.aprop.data.Reserva
import com.aprop.repository.ReservasRepository
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

class ReservarServicioActivity : AppCompatActivity() {

    private lateinit var editTextFecha: EditText
    private lateinit var editTextHora: EditText
    private lateinit var editTextDescripcion: EditText
    private lateinit var buttonReservar: MaterialButton

    private var emailProfesional: String? = null
    private var rubroNombre: String? = null
    private var professionalId: Int = -1

    private val reservasRepository = ReservasRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reservar_servicio)

        editTextFecha = findViewById(R.id.editTextFecha)
        editTextHora = findViewById(R.id.editTextHora)
        editTextDescripcion = findViewById(R.id.editTextDescripcion)
        buttonReservar = findViewById(R.id.buttonReservar)

        // Datos que vienen desde ProfesionalesPorRubroActivity
        emailProfesional = intent.getStringExtra("emailProfesional")
        rubroNombre = intent.getStringExtra("rubroNombre")
        professionalId = intent.getIntExtra("professional_id", -1)

        // fecha
        editTextFecha.setOnClickListener { mostrarDatePicker() }
        // hora
        editTextHora.setOnClickListener { mostrarTimePicker() }

        buttonReservar.setOnClickListener {
            crearReserva()
        }
    }

    private fun mostrarDatePicker() {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH)
        val day = cal.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(
            this,
            { _, y, m, d ->
                val mes = m + 1
                val fecha = String.format("%04d-%02d-%02d", y, mes, d)
                editTextFecha.setText(fecha)
            },
            year,
            month,
            day
        ).show()
    }

    private fun mostrarTimePicker() {
        val cal = Calendar.getInstance()
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)

        TimePickerDialog(
            this,
            { _, h, m ->
                val hora = String.format("%02d:%02d", h, m)
                editTextHora.setText(hora)
            },
            hour,
            minute,
            true
        ).show()
    }

    private fun crearReserva() {
        val fecha = editTextFecha.text.toString().trim()
        val hora = editTextHora.text.toString().trim()
        val descripcion = editTextDescripcion.text.toString().trim()

        val emailUsuario = SessionManager.userEmail
        val emailProf = emailProfesional
        val rubro = rubroNombre ?: ""

        if (emailUsuario.isNullOrBlank()) {
            Toast.makeText(this, "No se encontró el email del usuario", Toast.LENGTH_SHORT).show()
            return
        }

        if (emailProf.isNullOrBlank()) {
            Toast.makeText(this, "No se encontró el email del profesional", Toast.LENGTH_SHORT)
                .show()
            return
        }

        if (professionalId <= 0) {
            Toast.makeText(this, "Profesional inválido", Toast.LENGTH_SHORT).show()
            return
        }

        if (fecha.isBlank() || hora.isBlank()) {
            Toast.makeText(this, "Seleccioná fecha y hora", Toast.LENGTH_SHORT).show()
            return
        }

        // Formato
        val fechaHoraServidor = "$fecha $hora:00"

        CoroutineScope(Dispatchers.Main).launch {
            // 1) Llamar a la API para crear la reserva en el servidor
            val apiResult = withContext(Dispatchers.IO) {
                reservasRepository.crearReserva(
                    userEmail = emailUsuario,
                    professionalId = professionalId,
                    fechaHora = fechaHoraServidor
                )
            }

            when (apiResult) {
                is ApiResult.Success -> {
                    // 2) Guardar también en la base de datos local (Room)
                    withContext(Dispatchers.IO) {
                        val db = AppDatabase.getDatabase(applicationContext)
                        val reserva = Reserva(
                            emailProfesional = emailProf,
                            emailUsuario = emailUsuario,
                            telefonoUsuario = null, // por ahora no lo pedimos en el formulario
                            rubroNombre = rubro,
                            fecha = fecha,
                            hora = hora,
                            descripcion = descripcion,
                            atendida = false
                        )
                        db.reservaDao().insert(reserva)
                    }

                    Toast.makeText(
                        this@ReservarServicioActivity,
                        "Reserva creada correctamente",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                }

                is ApiResult.Error -> {
                    val msg = apiResult.message.ifBlank { "Error al crear la reserva" }
                    Toast.makeText(
                        this@ReservarServicioActivity,
                        msg,
                        Toast.LENGTH_LONG
                    ).show()
                }

                ApiResult.Loading -> {

                }
            }
        }
    }
}
