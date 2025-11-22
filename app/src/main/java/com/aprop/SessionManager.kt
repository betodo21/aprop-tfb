package com.aprop

import android.content.Context
import android.content.SharedPreferences

/**
 * SessionManager compatible con el uso anterior:
 *  - SessionManager.init(context)
 *  - SessionManager.saveUserEmail(email)
 *  - SessionManager.userEmail
 *  - SessionManager.clear()
 * Además guarda token, role, userId y name para la nueva API.
 */
object SessionManager {

    private const val PREFS_NAME = "session_prefs"
    private const val KEY_TOKEN = "token"
    private const val KEY_ROLE = "role"
    private const val KEY_EMAIL = "email"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_NAME = "name"

    private var prefs: SharedPreferences? = null

    @Synchronized
    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }
    }

    private fun ensure() {
        check(prefs != null) {
            "SessionManager no inicializado. Llamá a SessionManager.init(context) en tu Activity o Application."
        }
    }

    // nueva api
    fun saveSession(
        token: String?,
        role: String?,
        email: String?,
        userId: Int? = null,
        name: String? = null
    ) {
        ensure()
        prefs!!.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_ROLE, role)
            .putString(KEY_EMAIL, email)
            .putInt(KEY_USER_ID, userId ?: -1)
            .putString(KEY_NAME, name)
            .apply()
    }

    fun clear() {
        ensure()
        prefs!!.edit().clear().apply()
    }

    val token: String? get() { ensure(); return prefs!!.getString(KEY_TOKEN, null) }
    val role: String? get() { ensure(); return prefs!!.getString(KEY_ROLE, null) }

    // comparar con codigo viejo
    // userEmail era muy usado en Activities; lo mapeamos a KEY_EMAIL
    val userEmail: String? get() { ensure(); return prefs!!.getString(KEY_EMAIL, null) }

    // Algunas pantallas pasaban explícitamente el email
    fun saveUserEmail(email: String?) {
        ensure()
        prefs!!.edit().putString(KEY_EMAIL, email).apply()
    }

    // Accesores equivalentes por si en algún lado usás estos nombres
    val email: String? get() = userEmail
    val userId: Int? get() { ensure(); val v = prefs!!.getInt(KEY_USER_ID, -1); return if (v >= 0) v else null }
    val name: String? get() { ensure(); return prefs!!.getString(KEY_NAME, null) }

    fun isLoggedIn(): Boolean = !token.isNullOrBlank()
}
