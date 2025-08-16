package com.example.githubrepotest2.Fragments.homeFragment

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
            val randomMealItems = randomMealResponse?.meals ?: emptyList()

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

                // Update the UI list
                _randomMealList.value?.let { currentList ->
                    val updatedList = currentList.map {
                        if (it.idMeal == meal.idMeal) it.copy(isFavorite = !it.isFavorite)
                        else it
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