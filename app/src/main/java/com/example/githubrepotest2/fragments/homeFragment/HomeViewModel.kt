package com.example.githubrepotest2.fragments.homeFragment

import android.content.SharedPreferences
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.githubrepotest2.dataManagement.model.Meal
import com.example.githubrepotest2.dataManagement.repo.FavouriteRepo
import com.example.githubrepotest2.dataManagement.repo.MealRepository
import com.example.githubrepotest2.dataManagement.repo.UserRepo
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

    fun getFavorites(email: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val favoritesList = favRepo.getFavourites(email)
            _favorites.postValue(favoritesList)
        }
    }

    fun toggleFavorite(meal: Meal, email: String) {
        Log.i("HomeViewModel", "toggleFavorite: called for ${meal.idMeal}")
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Get the complete meal details from API
                val mealResponse = mealRepo.lookupMealById(meal.idMeal)
                val completeMeal = mealResponse.meals?.firstOrNull() ?: meal

                // Create updated meal with toggled favorite status
                val updatedMeal = completeMeal.copy(isFavorite = !completeMeal.isFavorite)

                if (completeMeal.isFavorite) {
                    favRepo.deleteFavourite(updatedMeal, email)
                } else {
                    favRepo.upsertFavourite(updatedMeal, email, mealRepo)
                }

                // Update the UI list
                _randomMealList.value?.let { currentList ->
                    val updatedList = currentList.map {
                        if (it.idMeal == meal.idMeal) updatedMeal else it
                    }
                    _randomMealList.postValue(updatedList)
                }

                getFavorites(email)
            } catch (e: Exception) {
                Log.e("HomeViewModel", "Error toggling favorite", e)
            }
        }
    }
}