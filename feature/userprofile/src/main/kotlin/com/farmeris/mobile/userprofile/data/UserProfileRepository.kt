package com.farmeris.mobile.userprofile.data

import com.farmeris.mobile.core.model.ErrorResponseDto
import com.farmeris.mobile.core.serialization.JsonCodec
import com.farmeris.mobile.core.session.SessionRepository
import com.farmeris.mobile.userprofile.api.UserProfileApi
import com.farmeris.mobile.userprofile.model.UserProfile
import com.farmeris.mobile.userprofile.model.UserProfileForm
import com.farmeris.mobile.userprofile.model.SellerUserListItem
import com.farmeris.mobile.userprofile.model.toSellerListItemOrNull
import com.farmeris.mobile.userprofile.model.toRequestDto
import com.farmeris.mobile.userprofile.model.toUserProfile
import kotlinx.serialization.decodeFromString
import retrofit2.HttpException
import javax.inject.Inject

class UserProfileRepository @Inject constructor(
    private val api: UserProfileApi,
    private val sessionRepository: SessionRepository,
) {
    private val json = JsonCodec.json

    suspend fun listSellerUsers(): Result<List<SellerUserListItem>> {
        return runCatching {
            api.listAllUsersPublic()
                .mapNotNull { it.toSellerListItemOrNull() }
                .sortedBy { it.title.lowercase() }
        }.recoverCatching { error ->
            throw mapError(error)
        }
    }

    suspend fun getByUserId(userId: String): Result<UserProfile> {
        return runCatching {
            api.getUserInfoByUserId(userId).toUserProfile()
        }.recoverCatching { error ->
            throw mapError(error)
        }
    }

    suspend fun getMine(): Result<UserProfile> {
        val session = sessionRepository.snapshot()
            ?: return Result.failure(IllegalStateException("Login required"))

        return getByUserId(session.userId)
    }

    suspend fun saveMine(form: UserProfileForm): Result<UserProfile> {
        return runCatching {
            api.createOrUpdateMyUserInfo(form.toRequestDto()).toUserProfile()
        }.recoverCatching { error ->
            throw mapError(error)
        }
    }

    suspend fun updateMine(form: UserProfileForm): Result<UserProfile> {
        return runCatching {
            api.updateMyUserInfo(form.toRequestDto()).toUserProfile()
        }.recoverCatching { error ->
            throw mapError(error)
        }
    }

    suspend fun deleteMine(): Result<String> {
        return runCatching {
            api.deleteMyUserInfo().message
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

        return runCatching {
            json.decodeFromString<ErrorResponseDto>(errorBody).message
        }.getOrElse {
            "Request failed (${error.code()})"
        }
    }
}
