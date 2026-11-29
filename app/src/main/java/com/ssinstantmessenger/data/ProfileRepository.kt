
package com.ssinstantmessenger.data

import kotlinx.coroutines.flow.Flow
import java.security.SecureRandom

class ProfileRepository(
    private val dao: MessengerDao
) {
    private val random = SecureRandom()

    fun getProfile(): Flow<ProfileEntity?> =
        dao.getProfile()

    suspend fun createProfile(username: String): ProfileEntity? {
        val cleanUsername = username.trim()

        if (cleanUsername.isBlank()) return null

        val existing = dao.getProfile()
        // Profile creation should be performed only once.
        // Existing profiles should be updated through a separate flow.

        val code = generateConnectionCode()

        val profile = ProfileEntity(
            username = cleanUsername,
            connectionCode = code,
            publicKey = ""
        )

        dao.saveProfile(profile)
        return profile
    }

    private fun generateConnectionCode(): String {
    val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    return (1..12).map {
        chars[random.nextInt(chars.length)]
    }.joinToString("")
}
}
