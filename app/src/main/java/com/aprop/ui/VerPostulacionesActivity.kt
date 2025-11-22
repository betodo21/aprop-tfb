package com.aprop.ui

import android.os.Bundle
import android.text.InputType
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.aprop.R
import com.aprop.SessionManager
import com.aprop.data.AppDatabase
import com.aprop.data.Postulacion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class VerPostulacionesActivity : AppCompatActivity() {

    private lateinit var recycler: RecyclerView
    private lateinit var adapter: PostulacionAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ver_postulaciones)

        recycler = findViewById(R.id.recyclerPostulaciones)
        recycler.layoutManager = LinearLayoutManager(this)
        adapter = PostulacionAdapter(mutableListOf(),
            onEditar = { editarPostulacion(it) },
            onEliminar = { eliminarPostulacion(it) }
        )
        recycler.adapter = adapter

        cargarPostulaciones()
    }

    private fun cargarPostulaciones() {
        val email = SessionManager.userEmail
        if (email.isNullOrEmpty()) {
            Toast.makeText(this, "Sesión no válida", Toast.LENGTH_SHORT).show()
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            val db = AppDatabase.getDatabase(this@VerPostulacionesActivity)
            val lista = db.postulacionDao().obtenerPorEmail(email)

            withContext(Dispatchers.Main) {
                adapter.setData(lista)
                if (lista.isEmpty()) {
                    Toast.makeText(this@VerPostulacionesActivity, "Aún no tienes postulaciones", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun editarPostulacion(p: Postulacion) {
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            setText(p.descripcion)
        }
        AlertDialog.Builder(this)
            .setTitle("Editar descripción")
            .setView(input)
            .setPositiveButton("Guardar") { d, _ ->
                val nueva = input.text.toString().trim()
                if (nueva.isEmpty()) {
                    Toast.makeText(this, "La descripción no puede estar vacía", Toast.LENGTH_SHORT).show()
                } else {
                    CoroutineScope(Dispatchers.IO).launch {
                        val db = AppDatabase.getDatabase(this@VerPostulacionesActivity)
                        db.postulacionDao().actualizarDescripcion(p.id, nueva)
                        withContext(Dispatchers.Main) {
                            Toast.makeText(this@VerPostulacionesActivity, "Actualizado", Toast.LENGTH_SHORT).show()
                            cargarPostulaciones()
                        }
                    }
                }
                d.dismiss()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun eliminarPostulacion(p: Postulacion) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar postulación")
            .setMessage("¿Seguro quieres eliminar \"${p.rubroNombre}\"?")
            .setPositiveButton("Eliminar") { d, _ ->
                CoroutineScope(Dispatchers.IO).launch {
                    val db = AppDatabase.getDatabase(this@VerPostulacionesActivity)
                    db.postulacionDao().eliminarPorId(p.id)
                    withContext(Dispatchers.Main) {
                        adapter.removeById(p.id)
                        Toast.makeText(this@VerPostulacionesActivity, "Eliminada", Toast.LENGTH_SHORT).show()
                    }
                }
                d.dismiss()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
