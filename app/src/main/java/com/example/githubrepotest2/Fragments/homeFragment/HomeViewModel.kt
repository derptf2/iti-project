package com.example.githubrepotest2.Fragments.homeFragment

import android.content.SharedPreferences
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.githubrepotest2.dataManagement.model.Meal
import com.example.githubrepotest2.dataManagement.data.listItems.AreaItem
import com.example.githubrepotest2.dataManagement.model.UserEntity
import com.example.githubrepotest2.dataManagement.repo.FavouriteRepo
import com.example.githubrepotest2.dataManagement.repo.MealRepository
import com.example.githubrepotest2.dataManagement.repo.UserRepo
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.random.Random

class HomeViewModel(val mealRepo: MealRepository,
                                 val favRepo: FavouriteRepo,
                                 val userRepo: UserRepo,
                                 private val sharedPreferences: SharedPreferences)
    : ViewModel() {
    private val _randomMeal = MutableLiveData<Meal?>()
    val randomMeal: LiveData<Meal?> get() = _randomMeal

    private val _randomMealList = MutableLiveData<List<Meal>?>()
    val randomMealList: LiveData<List<Meal>?> get() = _randomMealList

    private val _areas = MutableLiveData<List<AreaItem>>()
    val areas: LiveData<List<AreaItem>> get() = _areas

    private val _favorites = MutableLiveData<List<Meal>>()
    val favorites: LiveData<List<Meal>> get() = _favorites

    private val _currentUser = MutableLiveData<UserEntity>()
    val currentUser : LiveData<UserEntity> get() = _currentUser

    fun getRandomMeal() {
        if (_randomMeal.value == null) {
            viewModelScope.launch(Dispatchers.IO) {
                val randomMealResponse = mealRepo.getRandomMeal()
                val randomMealItem = randomMealResponse?.meals?.get(0)
                _randomMeal.postValue(randomMealItem)
                sharedPreferences.edit().putString("random_meal_key", Gson().toJson(randomMealItem)).apply()

            }

        }
    }

    fun getRandomMealList() {
        if (_randomMealList.value == null) {
            viewModelScope.launch(Dispatchers.IO) {
                val alphabet = "abcdefghijklmnopqrstuvwxyz"
                val rand = alphabet[Random.nextInt(alphabet.length)]
                val randomMealResponse = mealRepo.searchMealByName(rand.toString())
                val randomMealItems = randomMealResponse?.meals
                _randomMealList.postValue(randomMealItems)
                sharedPreferences.edit().putString("random_meal_list_key", Gson().toJson(randomMealItems)).apply()

            }

        }
    }

    fun getAreas() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val areasResponse = mealRepo.listAreas()
                _areas.postValue(areasResponse?.meals ?: emptyList())
            } catch (e: Exception) {
                Log.e("HomeViewModel", "Error fetching areas", e)
                _areas.postValue(emptyList())
            }
        }
    }
    fun insertFavourite(meal: Meal, email: String) {
        viewModelScope.launch(Dispatchers.IO) {
            favRepo.upsertFavourite(meal, email)
            getFavorites(email) // Refresh favorites list after insertion
        }
    }

    fun deleteFavourite(meal: Meal, email: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                favRepo.deleteFavourite(meal, email)
                getFavorites(email) // Refresh favorites list after deletion
            } catch (e: Exception) {
                Log.e("HomeViewModel", "Delete favourite failed", e)
            }
        }
    }

    fun getFavorites(email: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val favoritesList = favRepo.getFavourites(email)
            _favorites.postValue(favoritesList)
        }
    }



    fun getUser(email: String) {
        viewModelScope.launch(Dispatchers.IO) {
            userRepo.getUser(email).observeForever { user ->
                _currentUser.postValue(user)
            }
        }
    }
}

