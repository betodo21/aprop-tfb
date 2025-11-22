package com.aprop.ui

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.aprop.R
import com.aprop.SessionManager
import com.aprop.core.ApiResult
import com.aprop.data.AppDatabase
import com.aprop.data.Postulacion
import com.aprop.network.dto.NetRubro
import com.aprop.repository.PostulacionesRepository
import com.aprop.repository.RubrosRepository
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PostularseActivity : AppCompatActivity() {

    private lateinit var spinnerRubros: Spinner
    private lateinit var editTextDescripcion: EditText
    private lateinit var buttonPostularse: MaterialButton

    private var rubros: List<NetRubro> = emptyList()

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var latitudProfesional: Double? = null
    private var longitudProfesional: Double? = null

    private val permisoUbicacionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) obtenerUbicacion()
        else Toast.makeText(this,"Permiso de ubicación denegado",Toast.LENGTH_LONG).show()
    }

    private val activityJob = Job()
    private val uiScope = CoroutineScope(Dispatchers.Main + activityJob)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_postularse)

        spinnerRubros = findViewById(R.id.spinnerRubros)
        editTextDescripcion = findViewById(R.id.editTextDescripcion)
        buttonPostularse = findViewById(R.id.btnPostularse)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        val userEmail = SessionManager.userEmail ?: run {
            Toast.makeText(this, "Error: usuario no autenticado", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) obtenerUbicacion()
        else permisoUbicacionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)

        cargarRubrosDesdeServidor()

        buttonPostularse.setOnClickListener {
            val descripcion = editTextDescripcion.text.toString().trim()
            val rubroSeleccionado = rubros.getOrNull(spinnerRubros.selectedItemPosition)

            if (rubroSeleccionado == null || descripcion.isEmpty()) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            enviarPostulacion(userEmail, rubroSeleccionado, descripcion)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        uiScope.cancel()
    }

    private fun cargarRubrosDesdeServidor() {
        val repo = RubrosRepository()

        uiScope.launch {
            repo.getRubros().collect { result ->
                when (result) {
                    is ApiResult.Success -> {
                        rubros = result.data
                        val adapter = android.widget.ArrayAdapter(
                            this@PostularseActivity,
                            android.R.layout.simple_spinner_item,
                            rubros.map { it.name }
                        )
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        spinnerRubros.adapter = adapter
                    }

                    is ApiResult.Error -> Toast.makeText(
                        this@PostularseActivity,
                        "Error cargando rubros: ${result.message}",
                        Toast.LENGTH_LONG
                    ).show()

                    else -> {}
                }
            }
        }
    }

    private fun enviarPostulacion(
        userEmail: String,
        rubroSeleccionado: NetRubro,
        descripcion: String
    ) {
        val repo = PostulacionesRepository()

        uiScope.launch {

            Toast.makeText(
                this@PostularseActivity,
                "Enviando postulación...",
                Toast.LENGTH_SHORT
            ).show()

            val resultado = withContext(Dispatchers.IO) {
                repo.crearPostulacion(
                    email = userEmail,
                    rubroId = rubroSeleccionado.id,
                    descripcion = descripcion,
                    phone = null,
                    lat = latitudProfesional,      // <<<--- NUEVO
                    lng = longitudProfesional       // <<<--- NUEVO
                )
            }

            when (resultado) {
                is ApiResult.Success -> {
                    // Guardar copia local
                    withContext(Dispatchers.IO) {
                        val db = AppDatabase.getDatabase(this@PostularseActivity)
                        db.postulacionDao().insertar(
                            Postulacion(
                                emailProfesional = userEmail,
                                rubroNombre = rubroSeleccionado.name,
                                descripcion = descripcion,
                                latitud = latitudProfesional,
                                longitud = longitudProfesional
                            )
                        )
                    }

                    Toast.makeText(
                        this@PostularseActivity,
                        resultado.data.message ?: "Postulación enviada",
                        Toast.LENGTH_LONG
                    ).show()
                    finish()
                }

                is ApiResult.Error -> {
                    Toast.makeText(
                        this@PostularseActivity,
                        "Error: ${resultado.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }

                else -> {}
            }
        }
    }

    private fun obtenerUbicacion() {
        fusedLocationClient.lastLocation
            .addOnSuccessListener { location: Location? ->
                if (location != null) {
                    latitudProfesional = location.latitude
                    longitudProfesional = location.longitude
                }
            }
            .addOnFailureListener {
                Toast.makeText(this,"No se pudo obtener ubicación",Toast.LENGTH_SHORT).show()
            }
    }
}
