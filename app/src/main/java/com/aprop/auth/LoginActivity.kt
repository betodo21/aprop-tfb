package com.aprop.auth

import android.content.Intent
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
import com.aprop.ui.ProfessionalMainActivity
import com.aprop.ui.UserMainActivity
import com.aprop.viewmodel.AuthUiState
import com.aprop.viewmodel.AuthViewModel
import com.aprop.viewmodel.AuthViewModelFactory
import kotlinx.coroutines.launch

class LoginActivity : ComponentActivity() {

    private lateinit var viewModel: AuthViewModel

    private lateinit var inputEmail: EditText
    private lateinit var inputPassword: EditText
    private lateinit var buttonLogin: Button
    private lateinit var buttonGoToRegister: Button
    private lateinit var progressLogin: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login_api)

        SessionManager.init(this)

        inputEmail = findViewById(R.id.inputEmail)
        inputPassword = findViewById(R.id.inputPassword)
        buttonLogin = findViewById(R.id.buttonLogin)
        buttonGoToRegister = findViewById(R.id.buttonGoToRegister)
        progressLogin = findViewById(R.id.progressLogin)

        viewModel = ViewModelProvider(this, AuthViewModelFactory(application))
            .get(AuthViewModel::class.java)

        buttonLogin.setOnClickListener {
            val email = inputEmail.text.toString().trim()
            val pass = inputPassword.text.toString()
            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Completa email y contraseña", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            progressLogin.visibility = View.VISIBLE
            viewModel.login(email, pass)
        }

        buttonGoToRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    when (state) {
                        is AuthUiState.Idle -> progressLogin.visibility = View.GONE
                        is AuthUiState.Loading -> progressLogin.visibility = View.VISIBLE
                        is AuthUiState.Error -> {
                            progressLogin.visibility = View.GONE
                            Toast.makeText(this@LoginActivity, "Error: ${state.message}", Toast.LENGTH_LONG).show()
                        }
                        is AuthUiState.Success -> {
                            progressLogin.visibility = View.GONE
                            val role = SessionManager.role ?: "user"
                            if (role == "pro") {
                                startActivity(Intent(this@LoginActivity, ProfessionalMainActivity::class.java))
                            } else {
                                startActivity(Intent(this@LoginActivity, UserMainActivity::class.java))
                            }
                            finish()
                        }
                    }
                }
            }
        }
    }
}
