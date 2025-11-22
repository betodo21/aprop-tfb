package com.aprop.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.aprop.R
import com.aprop.SessionManager
import com.aprop.data.AppDatabase
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.*
import com.google.android.material.button.MaterialButton

class ProfessionalMainActivity : AppCompatActivity() {

    private lateinit var btnActualizarUbicacion: MaterialButton
    private lateinit var btnVerPostulaciones: MaterialButton
    private lateinit var btnIrAPostularse: MaterialButton
    private lateinit var btnVerReservas: MaterialButton
    private lateinit var btnDisponibilidad: MaterialButton
    private lateinit var btnPerfil: MaterialButton  //  Nuevo botón

    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private val permisoUbicacionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            actualizarUbicacion()
        } else {
            mostrarDialogoPermisoRechazado()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_professional_main)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        btnActualizarUbicacion = findViewById(R.id.buttonActualizarUbicacion)
        btnVerPostulaciones = findViewById(R.id.buttonVerPostulaciones)
        btnIrAPostularse = findViewById(R.id.buttonIrAPostularse)
        btnVerReservas = findViewById(R.id.buttonVerReservas)
        btnDisponibilidad = findViewById(R.id.buttonDisponibilidad)
        btnPerfil = findViewById(R.id.buttonPerfil) // nuevo botón

        btnActualizarUbicacion.setOnClickListener {
            solicitarPermisoUbicacion()
        }

        btnVerPostulaciones.setOnClickListener {
            startActivity(Intent(this, VerPostulacionesActivity::class.java))
        }

        btnIrAPostularse.setOnClickListener {
            val email = SessionManager.userEmail
            if (email.isNullOrEmpty()) {
                Toast.makeText(this, "No se ha iniciado sesión", Toast.LENGTH_SHORT).show()
            } else {
                startActivity(Intent(this, PostularseActivity::class.java))
            }
        }

        btnVerReservas.setOnClickListener {
            val email = SessionManager.userEmail
            if (email.isNullOrEmpty()) {
                Toast.makeText(this, "No se ha iniciado sesión", Toast.LENGTH_SHORT).show()
            } else {
                startActivity(Intent(this, ReservasProfesionalActivity::class.java))
            }
        }


        btnDisponibilidad.setOnClickListener {
            val email = SessionManager.userEmail
            if (email.isNullOrEmpty()) {
                Toast.makeText(this, "No se ha iniciado sesión", Toast.LENGTH_SHORT).show()
            } else {
                val intent = Intent(this, GestionDisponibilidadActivity::class.java)
                intent.putExtra("emailProfesional", email)
                startActivity(intent)
            }
        }

        btnPerfil.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))  // ✅ Abre perfil para subir foto
        }
    }

    private fun solicitarPermisoUbicacion() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED
        ) {
            actualizarUbicacion()
        } else {
            permisoUbicacionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    private fun actualizarUbicacion() {
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                val lat = location.latitude
                val lon = location.longitude
                val email = SessionManager.userEmail

                if (email != null) {
                    CoroutineScope(Dispatchers.IO).launch {
                        val db = AppDatabase.getDatabase(applicationContext)
                        val userDao = db.userDao()
                        val user = userDao.getUserByEmail(email)
                        if (user != null) {
                            val actualizado = user.copy(latitud = lat, longitud = lon)
                            userDao.update(actualizado)

                            withContext(Dispatchers.Main) {
                                Toast.makeText(
                                    this@ProfessionalMainActivity,
                                    "Ubicación actualizada correctamente",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                }
            } else {
                Toast.makeText(
                    this,
                    "No se pudo obtener la ubicación",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun mostrarDialogoPermisoRechazado() {
        AlertDialog.Builder(this)
            .setTitle("Permiso necesario")
            .setMessage("Para actualizar tu ubicación debes permitir el acceso a la ubicación en los ajustes.")
            .setPositiveButton("Abrir ajustes") { _, _ ->
                val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = android.net.Uri.fromParts("package", packageName, null)
                }
                startActivity(intent)
            }
            .setNegativeButton("Cancelar") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
}
