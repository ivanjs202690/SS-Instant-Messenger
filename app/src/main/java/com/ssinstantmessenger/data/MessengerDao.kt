
package com.ssinstantmessenger.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MessengerDao {

    // Profile
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: ProfileEntity)

    @Query("SELECT * FROM profile LIMIT 1")
    fun getProfile(): Flow<ProfileEntity?>

    // Friends
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFriend(friend: FriendEntity)

    @Query("SELECT * FROM friends ORDER BY username")
    fun getFriends(): Flow<List<FriendEntity>>

    @Query("DELETE FROM friends WHERE friendId = :friendId")
    suspend fun removeFriend(friendId: String)

    // Friend requests
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveFriendRequest(request: FriendRequestEntity)

    @Query("SELECT * FROM friend_requests WHERE status = 'PENDING'")
    fun getPendingRequests(): Flow<List<FriendRequestEntity>>

    @Query("""
        UPDATE friend_requests
        SET status = :newStatus
        WHERE requestId = :requestId
    """)
    suspend fun updateRequestStatus(
        requestId: String,
        newStatus: String
    )

    @Query("DELETE FROM friend_requests WHERE requestId = :requestId")
    suspend fun deleteFriendRequest(requestId: String)

    // Messages
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveMessage(message: MessageEntity)

    @Query("""
        SELECT * FROM messages
        WHERE conversationId = :conversationId
        ORDER BY sentAt ASC
    """)
    fun getMessages(
        conversationId: String
    ): Flow<List<MessageEntity>>

    @Query("""
        UPDATE messages
        SET deliveryStatus = :status
        WHERE messageId = :messageId
    """)
    suspend fun updateMessageStatus(
        messageId: String,
        status: String
    )

    // Groups
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun createGroup(group: GroupEntity)

    @Query("SELECT * FROM `groups` ORDER BY createdAt DESC")
    fun getGroups(): Flow<List<GroupEntity>>

    @Query("DELETE FROM `groups` WHERE groupId = :groupId")
    suspend fun deleteGroup(groupId: String)

    // Group members
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addGroupMember(member: GroupMemberEntity)

    @Query("""
        SELECT * FROM group_members
        WHERE groupId = :groupId
    """)
    fun getGroupMembers(
        groupId: String
    ): Flow<List<GroupMemberEntity>>

    @Query("""
        UPDATE group_members
        SET approved = :approved
        WHERE groupId = :groupId AND memberId = :memberId
    """)
    suspend fun approveGroupMember(
        groupId: String,
        memberId: String,
        approved: Boolean
    )
}
