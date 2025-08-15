package com.example.githubrepotest2.dataManagement.repo

import com.example.githubrepotest2.dataManagement.model.Meal
import com.example.githubrepotest2.dataManagement.dao.FavouriteDao
import com.example.githubrepotest2.dataManagement.dao.MealDao
import com.example.githubrepotest2.dataManagement.model.FavouriteEntity

class FavouriteRepo(
    private val favouriteDao: FavouriteDao,
    private val mealDao: MealDao
) {
    suspend fun getFavourites(email: String): List<Meal> {
        return favouriteDao.getFavourites(email)
    }

    suspend fun checkMeal(email: String, mealID: String): Boolean {
        return favouriteDao.checkMeal(email, mealID)
    }

    suspend fun upsertFavourite(meal: Meal, email: String) {
        mealDao.insertMeal(meal)
        favouriteDao.insertFavourite(FavouriteEntity(email, meal.idMeal))
    }

    suspend fun deleteFavourite(meal: Meal, email: String) {
        favouriteDao.deleteFavourite(email, meal.idMeal)
    }
}