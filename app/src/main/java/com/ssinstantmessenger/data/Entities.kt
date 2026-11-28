
package com.ssinstantmessenger.data

import androidx.room.Entity
import androidx.room.Index

@Entity(tableName = "profile")
data class ProfileEntity(
    @androidx.room.PrimaryKey val id: Int = 1,
    val username: String,
    val connectionCode: String,
    val publicKey: String
)

@Entity(
    tableName = "friends",
    indices = [Index(value = ["username"], unique = true)]
)
data class FriendEntity(
    @androidx.room.PrimaryKey val friendId: String,
    val username: String,
    val publicKey: String,
    val approvedAt: Long
)

@Entity(tableName = "friend_requests")
data class FriendRequestEntity(
    @androidx.room.PrimaryKey val requestId: String,
    val username: String,
    val publicKey: String,
    val receivedAt: Long,
    val status: String = "PENDING"
)

@Entity(
    tableName = "messages",
    indices = [
        Index(value = ["conversationId", "sentAt"])
    ]
)
data class MessageEntity(
    @androidx.room.PrimaryKey val messageId: String,
    val conversationId: String,
    val senderId: String,
    val messageText: String,
    val sentAt: Long,
    val deliveryStatus: String = "SENT"
)

@Entity(tableName = "groups")
data class GroupEntity(
    @androidx.room.PrimaryKey val groupId: String,
    val groupName: String,
    val createdBy: String,
    val createdAt: Long
)

@Entity(
    tableName = "group_members",
    primaryKeys = ["groupId", "memberId"]
)
data class GroupMemberEntity(
    val groupId: String,
    val memberId: String,
    val username: String,
    val role: String = "MEMBER",
    val approved: Boolean = false
)
