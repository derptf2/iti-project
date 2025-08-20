package com.example.githubrepotest2.fragments.recipe_detailsFragment

import android.util.Log
import androidx.lifecycle.*
import com.example.githubrepotest2.dataManagement.model.Meal
import com.example.githubrepotest2.dataManagement.repo.FavouriteRepo
import com.example.githubrepotest2.dataManagement.repo.MealRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.collections.map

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

                // Update the random meal list with new favorite status
                _userFavorites.value?.let { currentList ->
                    val updatedList = currentList.map {
                        if (it.idMeal == meal.idMeal) {
                            it.copy(isFavorite = !isCurrentlyFavorite)
                        } else {
                            it
                        }
                    }
                    _userFavorites.postValue(updatedList)
                }

                // Also update favorites list if needed
                getFavorites(email)
            } catch (e: Exception) {
                Log.e("HomeViewModel", "Error toggling favorite", e)
            }
        }
    }

//    fun getUserFavourites(email: String) {
//        viewModelScope.launch(Dispatchers.IO) {
//            try {
//                val list: List<Meal> = favRepo.getFavourites(email)
//                _userFavorites.postValue(list)
//            } catch (e: Exception) {
//                Log.e("RecipeDetailsVM", "Error getting favorites", e)
//            }
//        }
//    }
    fun getFavorites(email: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            val favoritesList = favRepo.getFavourites(email)
            _userFavorites.postValue(favoritesList)

        }
    }
//    fun insertFavourite(meal: Meal, email: String) {
//        viewModelScope.launch(Dispatchers.IO) {
//            favRepo.upsertFavourite(meal, email, mealRepo)
//            getUserFavourites(email)
//        }
//    }
//
//    fun deleteUserFavourite(meal: Meal, email: String) {
//        viewModelScope.launch(Dispatchers.IO) {
//            favRepo.deleteFavourite(meal, email)
//            getUserFavourites(email)
//        }
//    }
}

