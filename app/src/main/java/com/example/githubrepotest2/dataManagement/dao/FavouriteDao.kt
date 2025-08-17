package com.example.githubrepotest2.dataManagement.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.githubrepotest2.dataManagement.model.FavouriteEntity
import com.example.githubrepotest2.dataManagement.model.Meal

@Dao
interface FavouriteDao {
    @Query("""
        SELECT m.* FROM meal m
        INNER JOIN Favourite f ON m.idMeal = f.mealID
        WHERE f.email = :email
    """)
    suspend fun getFavourites(email: String?): List<Meal>

    @Query("SELECT EXISTS(SELECT 1 FROM Favourite WHERE email = :email AND mealID = :mealID)")
    suspend fun checkMeal(email: String, mealID: String): Boolean
    @Upsert
    suspend fun upsertFavourite(fav: FavouriteEntity)

    @Query("SELECT * FROM Favourite WHERE email = :email AND mealId = :mealId")
    suspend fun getFavorite(email: String, mealId: String): FavouriteEntity?
    @Query("DELETE FROM Favourite WHERE email = :email AND mealID = :mealID")
    suspend fun deleteFavourite(email: String?, mealID: String)
}