package com.aprop.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.aprop.R
import com.aprop.network.dto.NetProfessional
import com.aprop.viewmodel.ProfessionalsUiState
import com.aprop.viewmodel.ProfessionalsViewModel
import com.aprop.viewmodel.ProfessionalsViewModelFactory
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class ProfesionalesPorRubroActivity : ComponentActivity() {

    private lateinit var recycler: RecyclerView
    private lateinit var emptyView: TextView
    private lateinit var progress: ProgressBar
    private lateinit var spinnerDistance: Spinner
    private lateinit var adapter: ProfessionalAdapter
    private lateinit var viewModel: ProfessionalsViewModel
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private var userLat: Double? = null
    private var userLng: Double? = null
    private var currentRadiusKm: Double = 50.0
    private var fullList: List<NetProfessional> = emptyList()

    // Opciones de distancia para el filtro
    private val radiusOptions = listOf(
        0.0 to "Todos",
        5.0 to "Hasta 5 km",
        10.0 to "Hasta 10 km",
        20.0 to "Hasta 20 km",
        50.0 to "Hasta 50 km"
    )

    companion object {
        private const val REQUEST_LOCATION = 1001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profesionales_por_rubro)

        val rubroId = intent.getIntExtra("rubro_id", -1)
        val rubroName = intent.getStringExtra("rubro_name") ?: ""

        recycler = findViewById(R.id.recyclerPros)
        emptyView = findViewById(R.id.emptyViewPros)
        progress = findViewById(R.id.progressPros)
        spinnerDistance = findViewById(R.id.spinnerDistance)

        // >>> Click en cualquier profesional => diálogo Ver disponibilidad / Reservar
        adapter = ProfessionalAdapter { pro ->
            mostrarDialogoOpciones(pro, rubroName)
        }

        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        setupDistanceSpinner()
        requestUserLocation()

        val factory = ProfessionalsViewModelFactory(application)
        viewModel = ViewModelProvider(this, factory)[ProfessionalsViewModel::class.java]

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    when (state) {
                        is ProfessionalsUiState.Loading -> {
                            progress.visibility = View.VISIBLE
                            recycler.visibility = View.GONE
                            emptyView.visibility = View.GONE
                        }

                        is ProfessionalsUiState.Data -> {
                            progress.visibility = View.GONE
                            fullList = state.list

                            if (fullList.isEmpty()) {
                                emptyView.visibility = View.VISIBLE
                                emptyView.text = "No hay profesionales para este rubro"
                                recycler.visibility = View.GONE
                                adapter.submit(emptyList(), null)
                            } else {
                                applyDistanceFilter()
                            }
                        }

                        is ProfessionalsUiState.Error -> {
                            progress.visibility = View.GONE
                            recycler.visibility = View.GONE
                            emptyView.visibility = View.VISIBLE
                            emptyView.text = state.message
                        }

                        ProfessionalsUiState.Idle -> Unit
                    }
                }
            }
        }

        if (rubroId > 0) {
            viewModel.load(rubroId)
        } else {
            progress.visibility = View.GONE
            recycler.visibility = View.GONE
            emptyView.visibility = View.VISIBLE
            emptyView.text = "Rubro no válido"
        }
    }

    // DIÁLOGO

    private fun mostrarDialogoOpciones(pro: NetProfessional, rubroName: String) {
        val emailProf = pro.email
        if (emailProf.isNullOrBlank()) {
            Toast.makeText(this, "El profesional no tiene email asociado", Toast.LENGTH_SHORT).show()
            return
        }

        val builder = MaterialAlertDialogBuilder(this)
        builder.setTitle(pro.name ?: "")

        val opciones = arrayOf("Ver disponibilidad", "Reservar")
        builder.setItems(opciones) { _, which ->
            when (which) {
                // Ver disponibilidad
                0 -> {
                    val intent = Intent(this, VerDisponibilidadActivity::class.java).apply {
                        putExtra("professional_name", pro.name ?: "")
                        putExtra("professional_email", emailProf)
                    }
                    startActivity(intent)
                }
                // Reservar
                1 -> {
                    val intent = Intent(this, ReservarServicioActivity::class.java).apply {
                        putExtra("professional_id", pro.id)
                        putExtra("emailProfesional", emailProf)
                        putExtra("rubroNombre", rubroName)
                    }
                    startActivity(intent)
                }
            }
        }

        builder.show()
    }



    private fun setupDistanceSpinner() {
        val labels = radiusOptions.map { it.second }
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, labels)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerDistance.adapter = spinnerAdapter

        // Seleccionar por defecto "50 km"
        val defaultIndex = radiusOptions.indexOfFirst { it.first == 50.0 }.takeIf { it >= 0 } ?: 0
        spinnerDistance.setSelection(defaultIndex)

        spinnerDistance.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?, view: View?, position: Int, id: Long
            ) {
                currentRadiusKm = radiusOptions[position].first
                applyDistanceFilter()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun requestUserLocation() {
        val hasFine = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val hasCoarse = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasFine && !hasCoarse) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                REQUEST_LOCATION
            )
            return
        }

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location: Location? ->
                if (location != null) {
                    userLat = location.latitude
                    userLng = location.longitude
                    applyDistanceFilter()
                } else {
                    Toast.makeText(this, "No se pudo obtener la ubicación actual", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { ex ->
                Toast.makeText(this, "Error obteniendo ubicación: ${ex.message}", Toast.LENGTH_SHORT).show()
            }
    }

    @Suppress("DEPRECATION")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (
            requestCode == REQUEST_LOCATION &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            requestUserLocation()
        }
    }

    private fun applyDistanceFilter() {
        if (fullList.isEmpty()) return

        val lat = userLat
        val lng = userLng

        if (lat == null || lng == null) {
            recycler.visibility = View.VISIBLE
            emptyView.visibility = View.GONE
            adapter.submit(fullList, null)
            return
        }

        val distances = mutableMapOf<Int, Double>()

        val listWithCoords = fullList.mapNotNull { pro ->
            val plat = pro.lat
            val plng = pro.lng
            if (plat != null && plng != null) {
                val d = haversineKm(lat, lng, plat, plng)
                distances[pro.id] = d
                pro to d
            } else null
        }

        if (listWithCoords.isEmpty()) {
            recycler.visibility = View.VISIBLE
            emptyView.visibility = View.GONE
            adapter.submit(fullList, null)
            return
        }

        val filteredSorted =
            if (currentRadiusKm > 0.0)
                listWithCoords.filter { it.second <= currentRadiusKm }.sortedBy { it.second }
            else
                listWithCoords.sortedBy { it.second }

        val finalList = filteredSorted.map { it.first }

        if (finalList.isEmpty()) {
            emptyView.visibility = View.VISIBLE
            emptyView.text = "No hay profesionales dentro de $currentRadiusKm km"
            recycler.visibility = View.GONE
            adapter.submit(emptyList(), null)
        } else {
            emptyView.visibility = View.GONE
            recycler.visibility = View.VISIBLE
            adapter.submit(finalList, distances)
        }
    }

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val R = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a =
            sin(dLat / 2) * sin(dLat / 2) +
                    cos(Math.toRadians(lat1)) *
                    cos(Math.toRadians(lat2)) *
                    sin(dLon / 2) * sin(dLon / 2)

        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return R * c
    }
}
