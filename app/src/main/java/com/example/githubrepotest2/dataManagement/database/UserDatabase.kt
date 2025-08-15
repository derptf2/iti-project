package com.example.githubrepotest2.dataManagement.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.githubrepotest2.dataManagement.model.UserEntity

@Database(entities = [UserEntity::class], version = 1)
abstract class UserDB : RoomDatabase() {

    abstract fun getDao() : UserDao

    companion object{
        @Volatile
        private var instance: UserDB? = null

        fun getDatabase(context: Context): UserDB {
            return instance ?: synchronized(this){
                val db = instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    UserDB::class.java,
                    "UserDB"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                instance= db
                return db
            }
        }
    }


}