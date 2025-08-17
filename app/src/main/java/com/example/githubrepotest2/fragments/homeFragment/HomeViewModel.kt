package com.example.githubrepotest2.fragments.homeFragment

import android.content.SharedPreferences
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.githubrepotest2.R
import com.example.githubrepotest2.dataManagement.model.Meal
import com.example.githubrepotest2.dataManagement.repo.FavouriteRepo
import com.example.githubrepotest2.dataManagement.repo.MealRepository
import com.example.githubrepotest2.dataManagement.repo.UserRepo
import com.example.githubrepotest2.fragments.homeFragment.HomeAdapter.MealViewHolder
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.random.Random

class HomeViewModel(
    private val mealRepo: MealRepository,
    private val favRepo: FavouriteRepo,
    private val userRepo: UserRepo,
    private val sharedPreferences: SharedPreferences
) : ViewModel() {

    private val _randomMealList = MutableLiveData<List<Meal>>()
    val randomMealList: LiveData<List<Meal>> get() = _randomMealList

    private val _favorites = MutableLiveData<List<Meal>>()
    val favorites: LiveData<List<Meal>> get() = _favorites

    fun getRandomMealList() {
        viewModelScope.launch(Dispatchers.IO) {
            val alphabet = "abcdefghijklmnopqrstuvwxyz"
            val rand = alphabet[Random.nextInt(alphabet.length)]
            val randomMealResponse = mealRepo.searchMealByName(rand.toString())
            val randomMealItems = randomMealResponse.meals ?: emptyList()

            _randomMealList.postValue(randomMealItems)
            sharedPreferences.edit()
                .putString("random_meal_list_key", Gson().toJson(randomMealItems))
                .apply()
        }
    }

    fun getFavorites(email: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            val favoritesList = favRepo.getFavourites(email)
            _favorites.postValue(favoritesList)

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
                _randomMealList.value?.let { currentList ->
                    val updatedList = currentList.map {
                        if (it.idMeal == meal.idMeal) {
                            it.copy(isFavorite = !isCurrentlyFavorite)
                        } else {
                            it
                        }
                    }
                    _randomMealList.postValue(updatedList)
                }

                // Also update favorites list if needed
                getFavorites(email)
            } catch (e: Exception) {
                Log.e("HomeViewModel", "Error toggling favorite", e)
            }
        }
    }

}