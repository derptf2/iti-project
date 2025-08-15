package com.example.githubrepotest2.dataManagement

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import com.example.githubrepotest2.dataManagement.dao.FavouriteDao
import com.example.githubrepotest2.dataManagement.dao.MealDao
import com.example.githubrepotest2.dataManagement.dao.UserDao
import com.example.githubrepotest2.dataManagement.model.FavouriteEntity
import com.example.githubrepotest2.dataManagement.model.Meal
import com.example.githubrepotest2.dataManagement.model.UserEntity

@Database(entities = [UserEntity::class, Meal::class, FavouriteEntity::class], version = 3)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun mealDao(): MealDao
    abstract fun favoriteDao(): FavouriteDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun getDatabase(context: Context):
                AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                        context.applicationContext,
                        AppDatabase::class.java,
                        "user"
                    ).fallbackToDestructiveMigration(true)
                .build().also { instance = it }
        }
    }
}
