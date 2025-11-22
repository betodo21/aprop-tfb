package com.aprop.auth

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.aprop.R
import com.aprop.SessionManager
import com.aprop.viewmodel.AuthUiState
import com.aprop.viewmodel.AuthViewModel
import com.aprop.viewmodel.AuthViewModelFactory
import kotlinx.coroutines.launch

class RegisterActivity : ComponentActivity() {

    private lateinit var viewModel: AuthViewModel

    private lateinit var inputName: EditText
    private lateinit var inputEmail: EditText
    private lateinit var inputPassword: EditText
    private lateinit var inputPhone: EditText
    private lateinit var radioUser: RadioButton
    private lateinit var radioProfessional: RadioButton
    private lateinit var buttonRegister: Button
    private lateinit var progressRegister: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register_api)

        SessionManager.init(this)

        inputName = findViewById(R.id.inputName)
        inputEmail = findViewById(R.id.inputEmail)
        inputPassword = findViewById(R.id.inputPassword)
        inputPhone = findViewById(R.id.inputPhone)
        radioUser = findViewById(R.id.radioUser)
        radioProfessional = findViewById(R.id.radioProfessional)
        buttonRegister = findViewById(R.id.buttonRegister)
        progressRegister = findViewById(R.id.progressRegister)

        viewModel = ViewModelProvider(this, AuthViewModelFactory(application))
            .get(AuthViewModel::class.java)

        buttonRegister.setOnClickListener {
            val name = inputName.text.toString().trim().ifEmpty { null }
            val email = inputEmail.text.toString().trim()
            val pass = inputPassword.text.toString()
            val phoneRaw = inputPhone.text.toString().trim()
            val phone = phoneRaw.ifEmpty { null }
            val role = if (radioProfessional.isChecked) "pro" else "user"

            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Email y contraseña obligatorios", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Si es usuario, el teléfono es obligatorio
            if (role == "user" && phone.isNullOrEmpty()) {
                Toast.makeText(this, "El teléfono es obligatorio para usuarios", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            progressRegister.visibility = View.VISIBLE
            viewModel.register(email, pass, role, name, phone)
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    when (state) {
                        is AuthUiState.Idle -> progressRegister.visibility = View.GONE
                        is AuthUiState.Loading -> progressRegister.visibility = View.VISIBLE
                        is AuthUiState.Error -> {
                            progressRegister.visibility = View.GONE
                            Toast.makeText(this@RegisterActivity, "Error: ${state.message}", Toast.LENGTH_LONG).show()
                        }
                        is AuthUiState.Success -> {
                            progressRegister.visibility = View.GONE
                            Toast.makeText(this@RegisterActivity, "Registro OK", Toast.LENGTH_SHORT).show()
                            finish()
                        }
                    }
                }
            }
        }
    }
}
