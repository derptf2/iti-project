package com.example.githubrepotest2.recipeDetails

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

import androidx.lifecycle.viewModelScope
import com.example.githubrepotest2.dataManagement.model.Meal
import com.example.githubrepotest2.dataManagement.repo.MealRepository
import kotlinx.coroutines.launch

class RecipeViewModel(private val repo: MealRepository) : ViewModel() {
    private val _meal = MutableLiveData<Meal?>()
    val meal: LiveData<Meal?> get() = _meal

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error

    fun getMealById(id: String) {
        viewModelScope.launch {
            try {
                _error.value = null
                val response = repo.lookupMealById(id)
                _meal.value = response.meals?.firstOrNull() ?: run {
                    _error.value = "Meal not found"
                    null
                }
            } catch (e: Exception) {
                _error.value = "Failed to load meal: ${e.message}"
                _meal.value = null
            }
        }
    }
}
