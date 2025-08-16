package com.example.githubrepotest2.Fragments.favouritesFragment

import android.content.SharedPreferences
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.githubrepotest2.dataManagement.model.Meal
import com.example.githubrepotest2.dataManagement.model.FavouriteEntity
import com.example.githubrepotest2.dataManagement.repo.FavouriteRepo
import com.example.githubrepotest2.dataManagement.repo.MealRepository
import com.example.githubrepotest2.dataManagement.repo.UserRepo
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.random.Random

class FavouritesViewModel(
    private val mealRepo: MealRepository,
    private val favRepo: FavouriteRepo,
) : ViewModel() {

    private val _favorites = MutableLiveData<List<Meal>>()
    val favorites: LiveData<List<Meal>> get() = _favorites



    fun getFavorites(email: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            val favoritesList = favRepo.getFavourites(email)
            _favorites.postValue(favoritesList)

        }
    }

    fun toggleFavorite(meal: Meal, email: String) { // Changed parameter to Meal
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val existingMeal = mealRepo.lookupMealById(meal.idMeal)
                val dbMeal = existingMeal?.copy(isFavorite = !meal.isFavorite) ?: meal.copy(isFavorite = !meal.isFavorite)

                if (meal.isFavorite) {
                    favRepo.deleteFavourite(dbMeal, email)
                } else {
                    favRepo.upsertFavourite(dbMeal, email)
                }

                getFavorites(email)
            } catch (e: Exception) {
                Log.e("FavouritesViewModel", "Error toggling favorite", e)
            }
        }
    }
}
