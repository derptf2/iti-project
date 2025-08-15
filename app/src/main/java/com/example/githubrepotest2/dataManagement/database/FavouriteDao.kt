package com.example.githubrepotest2.dataManagement.database

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.example.githubrepotest2.dataManagement.model.FavouriteEntity

@Dao
interface FavouriteDao{

    @Query("SELECT * FROM Favourite WHERE email = :email AND mealID = :mealID")
    fun getFavourite(email:String,mealID : String) : LiveData<FavouriteEntity>

    @Query("SELECT mealID FROM Favourite WHERE email = :email AND mealID = :mealID")
    fun checkMeal(email:String , mealID: String) : Boolean

    @Upsert
    suspend fun upsertFavourite(favouriteEntity: FavouriteEntity)

    @Delete
    suspend fun deleteFavourite(favouriteEntity: FavouriteEntity)
}