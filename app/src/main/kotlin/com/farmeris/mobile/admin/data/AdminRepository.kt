package com.farmeris.mobile.admin.data

import com.farmeris.mobile.admin.api.AdminApi
import com.farmeris.mobile.admin.model.AdminErrorResponseDto
import com.farmeris.mobile.admin.model.AdminUser
import com.farmeris.mobile.admin.model.toAdminUser
import com.google.gson.Gson
import retrofit2.HttpException
import javax.inject.Inject

class AdminRepository @Inject constructor(
    private val api: AdminApi,
) {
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
            Gson().fromJson(trimmedBody, AdminErrorResponseDto::class.java).message
        }.getOrElse {
            trimmedBody.ifBlank { "Request failed (${error.code()})" }
        }
    }
}
