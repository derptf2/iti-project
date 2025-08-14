package com.example.githubrepotest2.dataManagement.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.githubrepotest2.dataManagement.model.FavouriteEntity


@Database(entities = [FavouriteEntity::class], version = 1)
abstract class FavouriteDB : RoomDatabase() {

    abstract fun getDao(): FavouriteDao

    companion object {
        @Volatile
        private var instance: FavouriteDB? = null

        fun getDatabase(context: Context): FavouriteDB {
            return instance ?: synchronized(this) {
                val db = instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    FavouriteDB::class.java,
                    "FavouriteDB"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                instance = db
                return db
            }
        }
    }
}