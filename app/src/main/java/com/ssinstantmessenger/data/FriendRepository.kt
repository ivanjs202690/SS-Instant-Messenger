
package com.ssinstantmessenger.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class FriendRepository(
    private val database: MessengerDatabase
) {
    private val dao = database.messengerDao()

    fun getFriends(): Flow<List<FriendEntity>> =
        dao.getFriends()

    fun getPendingRequests(): Flow<List<FriendRequestEntity>> =
        dao.getPendingRequests()

    suspend fun acceptRequest(requestId: String): Boolean {
        return database.withTransaction {
            val request = dao.getPendingRequests()
                .first()
                .firstOrNull { it.requestId == requestId }
                ?: return@withTransaction false

            if (request.status != "PENDING") {
                return@withTransaction false
            }

            dao.addFriend(
                FriendEntity(
                    friendId = request.requestId,
                    username = request.username,
                    publicKey = request.publicKey,
                    approvedAt = System.currentTimeMillis()
                )
            )

            dao.updateRequestStatus(requestId, "ACCEPTED")
            true
        }
    }

    suspend fun rejectRequest(requestId: String): Boolean {
        return database.withTransaction {
            val request = dao.getPendingRequests()
                .first()
                .firstOrNull { it.requestId == requestId }
                ?: return@withTransaction false

            if (request.status != "PENDING") {
                return@withTransaction false
            }

            dao.updateRequestStatus(requestId, "REJECTED")
            true
        }
    }

    suspend fun removeFriend(friendId: String) {
        dao.removeFriend(friendId)
    }
}
