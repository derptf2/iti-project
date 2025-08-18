package com.example.githubrepotest2.Fragments.recipe_detailsFragment

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.githubrepotest2.dataManagement.model.Meal
import com.example.githubrepotest2.dataManagement.repo.FavouriteRepo
import com.example.githubrepotest2.dataManagement.repo.MealRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class RecipeDetailsViewModel (private val favRepo: FavouriteRepo,
                              private val mealRepo: MealRepository) : ViewModel() {
    private val _userFavorites =MutableLiveData<List<Meal>>()
    val userFavorites:LiveData<List<Meal>>
        get() = _userFavorites

    private val _meal = MutableLiveData<Meal>()
    val meal: LiveData<Meal>
        get() = _meal




    fun toggleFavorite(meal: Meal, email: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Get current state from database
                val isCurrentlyFavorite = favRepo.isFavorite(meal.idMeal, email)

                if (isCurrentlyFavorite) {
                    favRepo.deleteFavourite(meal, email)
                } else {
                    // Get complete meal details only if needed
                    val mealResponse = mealRepo.lookupMealById(meal.idMeal)
                    val completeMeal = mealResponse.meals?.firstOrNull() ?: meal
                    favRepo.upsertFavourite(completeMeal, email, mealRepo)
                }


                // Also update favorites list if needed
                getUserFavourites(email)
            } catch (e: Exception) {
                Log.e("HomeViewModel", "Error toggling favorite", e)
            }
        }
    }




    fun getUserFavourites(email:String){
        viewModelScope.launch {
            val list : List<Meal> = favRepo.getFavourites(email)
            _userFavorites.postValue(list)
        }

    }
    fun insertFavourite(meal: Meal, email: String) {
        viewModelScope.launch {
            favRepo.upsertFavourite(meal, email,mealRepo)
            getUserFavourites(email) // refresh list
        }
    }


    fun deleteUserFavourite(meal:Meal,email: String){
        viewModelScope.launch{
            favRepo.deleteFavourite(meal, email)
            getUserFavourites(email)
        }
    }

}