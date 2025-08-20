package com.example.githubrepotest2.fragments.recipe_detailsFragment

import android.util.Log
import androidx.lifecycle.*
import com.example.githubrepotest2.dataManagement.model.Meal
import com.example.githubrepotest2.dataManagement.repo.FavouriteRepo
import com.example.githubrepotest2.dataManagement.repo.MealRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class RecipeDetailsViewModel(
    private val favRepo: FavouriteRepo,
    private val mealRepo: MealRepository
) : ViewModel() {

    private val _userFavorites = MutableLiveData<List<Meal>>()
    val userFavorites: LiveData<List<Meal>> get() = _userFavorites

    private val _meal = MutableLiveData<Meal>()
    val meal: LiveData<Meal> get() = _meal

    fun getMealById(mealId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = mealRepo.lookupMealById(mealId)
                val fetchedMeal = response.meals?.firstOrNull()
                fetchedMeal?.let { _meal.postValue(it) }
            } catch (e: Exception) {
                Log.e("RecipeDetailsVM", "Error fetching meal", e)
            }
        }
    }

    fun toggleFavorite(meal: Meal, email: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val isCurrentlyFavorite = favRepo.isFavorite(meal.idMeal, email)

                if (isCurrentlyFavorite) {
                    favRepo.deleteFavourite(meal, email)
                } else {
                    val mealResponse = mealRepo.lookupMealById(meal.idMeal)
                    val completeMeal = mealResponse.meals?.firstOrNull() ?: meal
                    favRepo.upsertFavourite(completeMeal, email, mealRepo)
                }

                getUserFavourites(email)
            } catch (e: Exception) {
                Log.e("RecipeDetailsVM", "Error toggling favorite", e)
            }
        }
    }

    fun getUserFavourites(email: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val list: List<Meal> = favRepo.getFavourites(email)
                _userFavorites.postValue(list)
            } catch (e: Exception) {
                Log.e("RecipeDetailsVM", "Error getting favorites", e)
            }
        }
    }

    fun insertFavourite(meal: Meal, email: String) {
        viewModelScope.launch(Dispatchers.IO) {
            favRepo.upsertFavourite(meal, email, mealRepo)
            getUserFavourites(email)
        }
    }

    fun deleteUserFavourite(meal: Meal, email: String) {
        viewModelScope.launch(Dispatchers.IO) {
            favRepo.deleteFavourite(meal, email)
            getUserFavourites(email)
        }
    }
}

