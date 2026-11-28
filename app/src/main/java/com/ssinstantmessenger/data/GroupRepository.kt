
package com.ssinstantmessenger.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class GroupRepository(
    private val database: MessengerDatabase
) {
    private val dao = database.messengerDao()

    fun getGroups(): Flow<List<GroupEntity>> =
        dao.getGroups()

    fun getMembers(groupId: String): Flow<List<GroupMemberEntity>> =
        dao.getGroupMembers(groupId)

    suspend fun createGroup(
        groupName: String,
        creatorId: String,
        creatorUsername: String
    ): String? {
        val cleanName = groupName.trim()

        if (cleanName.isBlank()) return null

        val groupId = UUID.randomUUID().toString()

        database.withTransaction {
            dao.createGroup(
                GroupEntity(
                    groupId = groupId,
                    groupName = cleanName,
                    createdBy = creatorId,
                    createdAt = System.currentTimeMillis()
                )
            )

            dao.addGroupMember(
                GroupMemberEntity(
                    groupId = groupId,
                    memberId = creatorId,
                    username = creatorUsername,
                    role = "ADMIN",
                    approved = true
                )
            )
        }

        return groupId
    }

    suspend fun approveMember(
        groupId: String,
        memberId: String
    ) {
        dao.approveGroupMember(
            groupId = groupId,
            memberId = memberId,
            approved = true
        )
    }

    suspend fun rejectMember(
        groupId: String,
        memberId: String
    ) {
        dao.approveGroupMember(
            groupId = groupId,
            memberId = memberId,
            approved = false
        )
    }

    suspend fun deleteGroup(groupId: String) {
        dao.deleteGroup(groupId)
    }
}
