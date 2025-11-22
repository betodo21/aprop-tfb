package com.aprop.ui

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.aprop.R
import com.aprop.core.ApiResult
import com.aprop.repository.PuntuacionRepository
import kotlinx.coroutines.launch

class PuntuarProfesionalActivity : AppCompatActivity() {

    private lateinit var txtProfesionalInfo: TextView
    private lateinit var editReservaId: EditText
    private lateinit var ratingBar: RatingBar
    private lateinit var editComment: EditText
    private lateinit var btnEnviar: Button
    private lateinit var progress: ProgressBar

    private val repo = PuntuacionRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_puntuar_profesional)

        txtProfesionalInfo = findViewById(R.id.txtProfesionalInfo)
        editReservaId = findViewById(R.id.editReservaId)
        ratingBar = findViewById(R.id.ratingBar)
        editComment = findViewById(R.id.editComment)
        btnEnviar = findViewById(R.id.btnEnviarPuntuacion)
        progress = findViewById(R.id.progressPuntuacion)

        // Datos que pueden llegar por Intent
        val professionalEmail =
            intent.getStringExtra("professional_email") ?: "Profesional"
        val reservaIdExtra = intent.getIntExtra("reserva_id", 0)

        txtProfesionalInfo.text = professionalEmail

        if (reservaIdExtra > 0) {
            editReservaId.setText(reservaIdExtra.toString())
            // si querés que no se pueda cambiar:

        }

        btnEnviar.setOnClickListener {
            enviarPuntuacion()
        }
    }

    private fun enviarPuntuacion() {
        val reservaIdStr = editReservaId.text.toString().trim()
        val reservaId = reservaIdStr.toIntOrNull() ?: 0
        val stars = ratingBar.rating.toInt()
        val comment = editComment.text.toString().trim().ifBlank { null }

        if (reservaId <= 0) {
            Toast.makeText(
                this,
                "Falta el ID de la reserva",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        if (stars < 1 || stars > 5) {
            Toast.makeText(
                this,
                "Elegí entre 1 y 5 estrellas",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        progress.visibility = View.VISIBLE
        btnEnviar.isEnabled = false

        lifecycleScope.launch {
            val result = repo.enviarPuntuacion(reservaId, stars, comment)

            progress.visibility = View.GONE
            btnEnviar.isEnabled = true

            when (result) {
                is ApiResult.Success -> {
                    val avg = result.data
                    val msg = if (avg != null && avg > 0.0) {
                        "¡Gracias por tu opinión! Promedio actual: ${"%.1f".format(avg)} ⭐"
                    } else {
                        "¡Gracias por tu opinión!"
                    }
                    Toast.makeText(this@PuntuarProfesionalActivity, msg, Toast.LENGTH_LONG).show()
                    // Si querés cerrar la pantalla después de puntuar
                    finish()
                }

                is ApiResult.Error -> {
                    Toast.makeText(
                        this@PuntuarProfesionalActivity,
                        result.message.ifBlank { "Error al enviar la puntuación" },
                        Toast.LENGTH_LONG
                    ).show()
                }

                ApiResult.Loading -> {

                }
            }
        }
    }
}
