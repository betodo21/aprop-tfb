package com.aprop.ui

import android.net.Uri
import android.os.Bundle
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.aprop.R
import com.aprop.SessionManager
import com.aprop.data.AppDatabase
import kotlinx.coroutines.*
import com.google.android.material.button.MaterialButton

class ProfileActivity : AppCompatActivity() {

    private lateinit var imageViewFotoPerfil: ImageView
    private lateinit var buttonSubirFoto: MaterialButton

    private val imagePickerLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            guardarUriFoto(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        imageViewFotoPerfil = findViewById(R.id.imageViewFotoPerfil)
        buttonSubirFoto = findViewById(R.id.buttonSubirFoto)

        val email = SessionManager.userEmail

        if (email != null) {
            cargarFoto(email)
        }

        buttonSubirFoto.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }
    }

    private fun guardarUriFoto(uri: Uri) {
        val email = SessionManager.userEmail ?: return
        CoroutineScope(Dispatchers.IO).launch {
            AppDatabase.getDatabase(applicationContext)
                .userDao()
                .actualizarFotoPerfil(email, uri.toString())

            withContext(Dispatchers.Main) {
                imageViewFotoPerfil.setImageURI(uri)
                Toast.makeText(this@ProfileActivity, "Foto actualizada", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun cargarFoto(email: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val uri = AppDatabase.getDatabase(applicationContext)
                .userDao()
                .getUserByEmail(email)
                ?.fotoPerfilUri

            withContext(Dispatchers.Main) {
                if (uri != null) {
                    imageViewFotoPerfil.setImageURI(Uri.parse(uri))
                }
            }
        }
    }
}

