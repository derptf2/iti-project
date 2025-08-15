package com.example.githubrepotest2.dataManagement.repo

import androidx.lifecycle.LiveData
import com.example.githubrepotest2.dataManagement.data.Meal
import com.example.githubrepotest2.dataManagement.database.FavouriteDao
import com.example.githubrepotest2.dataManagement.model.FavouriteEntity

class FavouriteRepo(private val dao: FavouriteDao)  {

    fun getFavourites(email:String) : List<Meal> {
        return dao.getFavourites(email)
    }
    fun checkMeal(email:String , mealID: String) : Boolean {
        return dao.checkMeal(email,mealID)
    }
    suspend fun upsertFavourite(meal: Meal, email: String) {
        dao.upsertFavourite(meal,email)
    }
    suspend fun deleteFavourite(meal: Meal, email: String) {
        dao.deleteFavourite(meal,email)
    }
}