package com.example.githubrepotest2.dataManagement.repo

import androidx.lifecycle.LiveData
import com.example.githubrepotest2.dataManagement.database.FavouriteDao
import com.example.githubrepotest2.dataManagement.model.FavouriteEntity

class FavouriteRepo(private val dao: FavouriteDao)  {
    fun getFavourite(email:String,mealID : String) : LiveData<FavouriteEntity> {
        return dao.getFavourite(email,mealID)
    }
    fun checkMeal(email:String , mealID: String) : Boolean {
        return dao.checkMeal(email,mealID)
    }
    suspend fun upsertFavourite(favouriteEntity: FavouriteEntity) {
        dao.upsertFavourite(favouriteEntity)
    }
    suspend fun deleteFavourite(favouriteEntity: FavouriteEntity) {
        dao.deleteFavourite(favouriteEntity)
    }
}