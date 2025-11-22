package com.aprop.network.services

import com.aprop.network.dto.NetAuthResponse
import com.aprop.network.dto.NetLoginRequest
import com.aprop.network.dto.NetRegisterRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthService {

    @POST("auth.php?action=login")
    suspend fun login(
        @Body body: NetLoginRequest
    ): Response<NetAuthResponse>

    @POST("auth.php?action=register")
    suspend fun register(
        @Body body: NetRegisterRequest
    ): Response<NetAuthResponse>
}
