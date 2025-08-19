package com.example.githubrepotest2.fragments.searchFragment

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.githubrepotest2.dataManagement.model.Meal
import com.example.githubrepotest2.dataManagement.data.listItems.CategoryItem
import com.example.githubrepotest2.dataManagement.repo.FavouriteRepo
import com.example.githubrepotest2.dataManagement.repo.MealRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SearchViewModel(
    private val mealRepo: MealRepository,
    private val favRepo: FavouriteRepo
) : ViewModel() {

    private val _categoryList = MutableLiveData<List<CategoryItem>?>()
    val categoryList: LiveData<List<CategoryItem>?> get() = _categoryList

    private val _SearchList = MutableLiveData<List<Meal>>()
    val SearchList: LiveData<List<Meal>> get() = _SearchList


    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> get() = _errorMessage

    fun getALLCategories() {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.postValue(true) // Set loading to true before starting the request
            try {
                val response = mealRepo.listCategories()
                    val categories = response?.meals?: emptyList()
                    Log.d("SearchViewModel", "Categories: $categories")
                    _categoryList.postValue(categories)
                    _errorMessage.postValue(null) // Clear any previous errors
            } catch (e: Exception) {
                Log.e("SearchViewModel", "Exception: ${e.message}", e)
                _errorMessage.postValue("An error occurred: ${e.message}")
            } finally {
                _isLoading.postValue(false) // Set loading to false when the request is complete
            }
        }
    }

    fun getMealByName(mealName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.postValue(true) // Set loading to true before starting the request
            try {
                val response = mealRepo.searchMealByName(mealName)
                    val meals = response?.meals ?: emptyList()
                    Log.d("SearchViewModel", "Search results: $meals")
                    _SearchList.postValue(meals)
                    _errorMessage.postValue(null) // Clear any previous errors
            } catch (e: Exception) {
                Log.e("SearchViewModel", "Exception: ${e.message}", e)
                _errorMessage.postValue("Exception: ${e.message}")
            } finally {
                _isLoading.postValue(false) // Set loading to false when the request is complete
            }
        }
    }

    private val _favorites = MutableLiveData<List<Meal>>()
    val favorites: LiveData<List<Meal>> get() = _favorites

    private val _checking = MutableLiveData<Boolean>()
    val checking: LiveData<Boolean> get() = _checking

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
                _SearchList.value?.let { currentList ->
                    val updatedList = currentList.map {
                        if (it.idMeal == meal.idMeal) {
                            it.copy(isFavorite = !isCurrentlyFavorite)
                        } else {
                            it
                        }
                    }
                    _SearchList.postValue(updatedList)
                }

                // Also update favorites list if needed
                getFavorites(email)
            } catch (e: Exception) {
                Log.e("HomeViewModel", "Error toggling favorite", e)
            }
        }
    }
    // In SearchViewModel
    fun filterByArea(area: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.postValue(true)
            try {
                val response = mealRepo.filterByArea(area)
                _SearchList.postValue(response.meals ?: emptyList())
            } catch (e: Exception) {
                _errorMessage.postValue("Area filter failed: ${e.message}")
            } finally {
                _isLoading.postValue(false)
            }
        }
    }

    fun filterByCategory(category: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.postValue(true)
            try {
                val response = mealRepo.filterByCategory(category)
                _SearchList.postValue(response.meals ?: emptyList())
            } catch (e: Exception) {
                _errorMessage.postValue("Category filter failed: ${e.message}")
            } finally {
                _isLoading.postValue(false)
            }
        }
    }
}