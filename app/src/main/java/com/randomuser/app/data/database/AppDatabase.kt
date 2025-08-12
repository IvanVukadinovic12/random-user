package com.randomuser.app.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.randomuser.app.core.constants.DatabaseConstants
import com.randomuser.app.data.database.dao.UserDao
import com.randomuser.app.data.database.entities.UserEntity

@Database(
    entities = [UserEntity::class],
    version = DatabaseConstants.DATABASE_VERSION,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
}
