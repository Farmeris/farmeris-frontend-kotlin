package com.farmeris.mobile.userprofile.data

import com.farmeris.mobile.testing.FakeSessionRepository
import com.farmeris.mobile.auth.model.ErrorResponseDto
import com.farmeris.mobile.userprofile.api.UserProfileApi
import com.farmeris.mobile.userprofile.model.PublicUserInfoDto
import com.farmeris.mobile.userprofile.model.UpsertUserInfoRequestDto
import com.farmeris.mobile.userprofile.model.UserInfoDto
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class UserProfileRepositorySellerUsersTest {
    @Test
    fun listSellerUsers_filtersOnlySellerRoleAndSortsByUsername() = runTest {
        val repository = UserProfileRepository(
            api = FakeUserProfileApi(
                publicUsers = listOf(
                    PublicUserInfoDto(
                        id = "buyer-1",
                        username = "Buyer",
                        email = "buyer@example.com",
                        role = "buyer",
                    ),
                    PublicUserInfoDto(
                        id = "seller-2",
                        username = "zeta seller",
                        email = "zeta@example.com",
                        role = "seller",
                    ),
                    PublicUserInfoDto(
                        id = "seller-1",
                        username = "alpha seller",
                        email = "alpha@example.com",
                        role = "seller",
                    ),
                    PublicUserInfoDto(
                        id = "mod-1",
                        username = "Moderator",
                        email = "moderator@example.com",
                        role = "moderator",
                    ),
                ),
            ),
            sessionRepository = FakeSessionRepository(),
        )

        val result = repository.listSellerUsers()

        assertTrue(result.isSuccess)
        val sellers = result.getOrThrow()
        assertEquals(2, sellers.size)
        assertEquals("seller-1", sellers[0].userId)
        assertEquals("alpha seller", sellers[0].title)
        assertEquals("alpha@example.com", sellers[0].subtitle)
        assertEquals("seller-2", sellers[1].userId)
    }
}

private class FakeUserProfileApi(
    private val publicUsers: List<PublicUserInfoDto>,
) : UserProfileApi {
    override suspend fun listAllUsersPublic(): List<PublicUserInfoDto> = publicUsers

    override suspend fun getUserInfoByUserId(userId: String): UserInfoDto {
        throw UnsupportedOperationException("Not needed for this test")
    }

    override suspend fun createOrUpdateMyUserInfo(payload: UpsertUserInfoRequestDto): UserInfoDto {
        throw UnsupportedOperationException("Not needed for this test")
    }

    override suspend fun updateMyUserInfo(payload: UpsertUserInfoRequestDto): UserInfoDto {
        throw UnsupportedOperationException("Not needed for this test")
    }

    override suspend fun deleteMyUserInfo(): ErrorResponseDto {
        throw UnsupportedOperationException("Not needed for this test")
    }
}
