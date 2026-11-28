
package com.ssinstantmessenger.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.UUID

class MessageRepository(
    private val dao: MessengerDao
) {

    fun getMessages(conversationId: String): Flow<List<MessageEntity>> {
        return dao.getMessages(conversationId)
    }

    suspend fun sendMessage(
        friendId: String,
        senderId: String,
        text: String
    ): Boolean {

        val cleanText = text.trim()

        if (cleanText.isBlank()) return false

        // Only approved friends can receive messages.
        val approvedFriend = dao.getFriends()
            .first()
            .any { it.friendId == friendId }

        if (!approvedFriend) return false

        val message = MessageEntity(
            messageId = UUID.randomUUID().toString(),
            conversationId = friendId,
            senderId = senderId,
            messageText = cleanText,
            sentAt = System.currentTimeMillis(),
            deliveryStatus = "LOCAL"
        )

        dao.saveMessage(message)
        return true
    }
}
