package com.example.githubrepotest2.dataManagement

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import android.util.Log
import com.example.githubrepotest2.dataManagement.dao.FavouriteDao
import com.example.githubrepotest2.dataManagement.dao.MealDao
import com.example.githubrepotest2.dataManagement.dao.UserDao
import com.example.githubrepotest2.dataManagement.model.FavouriteEntity
import com.example.githubrepotest2.dataManagement.model.Meal
import com.example.githubrepotest2.dataManagement.model.UserEntity
const val TAG = "AppDatabase"
@Database(entities = [UserEntity::class, Meal::class, FavouriteEntity::class], version = 3)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun mealDao(): MealDao
    abstract fun favoriteDao(): FavouriteDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return instance ?: synchronized(this){
                val db = instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "meal_database"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                instance = db
                Log.i(TAG, "getDatabase: finished ")
                return db
            }
        }
    }
}
