package com.aprop

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import com.aprop.auth.LoginActivity
import com.aprop.ui.ProfessionalMainActivity
import com.aprop.ui.UserMainActivity

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SessionManager.init(this)

        if (SessionManager.isLoggedIn()) {
            val role = SessionManager.role ?: "user"
            val next = if (role == "pro") ProfessionalMainActivity::class.java else UserMainActivity::class.java
            startActivity(Intent(this, next))
            finish()
        } else {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
