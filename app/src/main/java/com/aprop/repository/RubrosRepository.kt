package com.aprop.repository

import com.aprop.core.ApiResult
import com.aprop.core.SimpleLogger
import com.aprop.network.RetrofitInstance
import com.aprop.network.dto.NetRubro
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class RubrosRepository {

    fun getRubros(): Flow<ApiResult<List<NetRubro>>> = flow {
        emit(ApiResult.Loading)
        try {
            val resp = RetrofitInstance.rubrosService.getRubros()
            if (resp.isSuccessful) {
                val body = resp.body()
                val list = body?.rubros ?: emptyList()
                emit(ApiResult.Success(list))
            } else {
                emit(ApiResult.Error("HTTP ${resp.code()}", resp.code()))
            }
        } catch (t: Throwable) {
            SimpleLogger.e("RubrosRepository error", t)
            emit(ApiResult.Error(t.message ?: "Unknown error", throwable = t))
        }
    }.flowOn(Dispatchers.IO)
}
