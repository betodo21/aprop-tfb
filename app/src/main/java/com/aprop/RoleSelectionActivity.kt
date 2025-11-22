package com.aprop

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.drawerlayout.widget.DrawerLayout
import com.aprop.auth.LoginActivity
import com.aprop.R
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.card.MaterialCardView
import com.google.android.material.navigation.NavigationView

class RoleSelectionActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var toolbar: MaterialToolbar
    private lateinit var navView: NavigationView
    private lateinit var toggle: ActionBarDrawerToggle

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_role_selection)

        // layout
        drawerLayout = findViewById(R.id.drawerLayout)
        toolbar = findViewById(R.id.toolbar)
        navView = findViewById(R.id.navigationView)

        setSupportActionBar(toolbar)
        toggle = ActionBarDrawerToggle(
            this, drawerLayout, toolbar,
            R.string.app_name, R.string.app_name
        )
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        val cardUsuario = findViewById<MaterialCardView>(R.id.cardUsuario)
        val cardProfesional = findViewById<MaterialCardView>(R.id.cardProfesional)

        cardUsuario.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java).putExtra("ROLE", "user"))
        }
        cardProfesional.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java).putExtra("ROLE", "professional"))
        }

        navView.setNavigationItemSelectedListener { item ->
            val (title, content) = when (item.itemId) {
                R.id.nav_terms   -> "Términos y condiciones" to InfoContent.terminos
                R.id.nav_privacy -> "Política de privacidad"  to InfoContent.privacidad
                R.id.nav_contact -> "Contáctanos"             to InfoContent.contacto
                R.id.nav_about   -> "Acerca de"               to InfoContent.acerca
                else -> return@setNavigationItemSelectedListener false
            }
            drawerLayout.closeDrawers()
            startActivity(Intent(this, InfoActivity::class.java).apply {
                putExtra("TITLE", title)
                putExtra("CONTENT", content)
            })
            true
        }
    }
}
