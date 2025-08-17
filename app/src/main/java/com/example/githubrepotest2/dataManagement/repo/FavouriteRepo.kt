package com.example.githubrepotest2.dataManagement.repo

import android.util.Log
import com.example.githubrepotest2.dataManagement.model.Meal
import com.example.githubrepotest2.dataManagement.dao.FavouriteDao
import com.example.githubrepotest2.dataManagement.dao.MealDao
import com.example.githubrepotest2.dataManagement.model.FavouriteEntity
const val TAG = "AppDatabase"
class FavouriteRepo(private val favouriteDao: FavouriteDao, private val mealDao: MealDao) {
    suspend fun getFavourites(email: String?): List<Meal> {
        Log.i(TAG, "getFavourites:called ")
        return favouriteDao.getFavourites(email)
    }

    suspend fun checkMeal(email: String, mealID: String): Boolean {
        return favouriteDao.checkMeal(email, mealID)
    }

    suspend fun upsertFavourite(meal: Meal, email: String, mealRepo: MealRepository) {
        try {
            // Use the new getMealById function
            val completeMeal = mealRepo.getMealById(meal.idMeal)?.copy(isFavorite = true)
                ?: meal.copy(isFavorite = true)

            Log.d(TAG, "Upserting meal: ${completeMeal.idMeal}")

            mealDao.upsertMeal(completeMeal)
            val favEntity = FavouriteEntity(email = email, mealID = meal.idMeal)
            favouriteDao.upsertFavourite(favEntity)
        } catch (e: Exception) {
            Log.e(TAG, "Error upserting favorite", e)
        }
    }

    suspend fun isFavorite(mealId: String, email: String): Boolean {
        return favouriteDao.getFavorite(email, mealId) != null
    }
    suspend fun deleteFavourite(meal: Meal, email: String) {
        Log.i(TAG, "deleteFavourite:called ")
        mealDao.upsertMeal(meal.copy(isFavorite = false)) // Set isFavorite to false
        favouriteDao.deleteFavourite(email, meal.idMeal)
    }
}