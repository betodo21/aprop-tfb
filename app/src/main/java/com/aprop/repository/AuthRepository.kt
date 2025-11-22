package com.aprop.repository

import com.aprop.core.ApiResult
import com.aprop.core.SimpleLogger
import com.aprop.network.RetrofitInstance
import com.aprop.network.dto.NetAuthResponse
import com.aprop.network.dto.NetLoginRequest
import com.aprop.network.dto.NetRegisterRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response

class AuthRepository {

    private suspend fun <T> safeCall(
        call: suspend () -> Response<T>
    ): ApiResult<T> = withContext(Dispatchers.IO) {
        try {
            val resp = call()
            if (resp.isSuccessful) {
                val body = resp.body()
                if (body != null) {
                    ApiResult.Success(body)
                } else {
                    ApiResult.Error("Empty body", resp.code())
                }
            } else {
                ApiResult.Error("HTTP ${resp.code()}", resp.code())
            }
        } catch (t: Throwable) {
            SimpleLogger.e("AuthRepository error", t)
            ApiResult.Error(t.message ?: "Unknown error", throwable = t)
        }
    }

    suspend fun register(
        email: String,
        password: String,
        role: String,
        name: String?,
        phone: String?
    ): ApiResult<NetAuthResponse> {
        val req = NetRegisterRequest(
            email = email,
            password = password,
            role = role,
            name = name,
            phone = phone
        )
        return safeCall { RetrofitInstance.authService.register(body = req) }
    }

    suspend fun login(email: String, password: String): ApiResult<NetAuthResponse> {
        val req = NetLoginRequest(email = email, password = password)
        return safeCall { RetrofitInstance.authService.login(body = req) }
    }
}
