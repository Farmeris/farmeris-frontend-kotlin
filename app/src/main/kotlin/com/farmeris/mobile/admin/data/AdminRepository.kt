package com.farmeris.mobile.admin.data

import com.farmeris.mobile.admin.api.AdminApi
import com.farmeris.mobile.admin.model.AdminErrorResponseDto
import com.farmeris.mobile.admin.model.AdminUser
import com.farmeris.mobile.admin.model.toAdminUser
import com.farmeris.mobile.core.serialization.JsonCodec
import kotlinx.serialization.decodeFromString
import retrofit2.HttpException
import javax.inject.Inject

class AdminRepository @Inject constructor(
    private val api: AdminApi,
) {
    private val json = JsonCodec.json

    suspend fun listAllUsers(): Result<List<AdminUser>> {
        return runCatching {
            api.listAllUsers()
                .map { it.toAdminUser() }
                .sortedBy { it.username.lowercase() }
        }.recoverCatching { error ->
            throw mapError(error)
        }
    }

    suspend fun verifySeller(userId: String): Result<String> {
        return runCatching {
            api.verifySeller(userId).message
        }.recoverCatching { error ->
            throw mapError(error)
        }
    }

    private fun mapError(error: Throwable): Throwable {
        return when (error) {
            is HttpException -> IllegalStateException(extractHttpErrorMessage(error), error)
            else -> error
        }
    }

    private fun extractHttpErrorMessage(error: HttpException): String {
        val errorBody = error.response()?.errorBody()?.string()
        if (errorBody.isNullOrBlank()) {
            return "Request failed (${error.code()})"
        }

        val trimmedBody = errorBody.trim()
        if (trimmedBody.isBlank()) {
            return "Request failed (${error.code()})"
        }

        return runCatching {
            json.decodeFromString<AdminErrorResponseDto>(trimmedBody).message
        }.getOrElse {
            trimmedBody.ifBlank { "Request failed (${error.code()})" }
        }
    }
}
