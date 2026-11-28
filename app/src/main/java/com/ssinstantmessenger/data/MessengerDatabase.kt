
package com.ssinstantmessenger.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProfileEntity::class,
        FriendEntity::class,
        FriendRequestEntity::class,
        MessageEntity::class,
        GroupEntity::class,
        GroupMemberEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MessengerDatabase : RoomDatabase() {

    abstract fun messengerDao(): MessengerDao

    companion object {
        @Volatile
        private var INSTANCE: MessengerDatabase? = null

        fun getDatabase(context: Context): MessengerDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MessengerDatabase::class.java,
                    "ss_instant_messenger.db"
                ).build().also {
                    INSTANCE = it
                }
            }
        }
    }
}
