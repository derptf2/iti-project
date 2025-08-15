package com.example.githubrepotest2.RecipeDetails

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.githubrepotest2.dataManagement.data.Meal
import com.example.githubrepotest2.dataManagement.data.MealRepository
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
                val result = repo.lookupMealById(id)
                _meal.value = result ?: throw Exception("Meal not found")
            } catch (e: Exception) {
                _error.value = "Failed to load meal: ${e.message}"
            }
        }
    }
}
class RecipeViewModelFactory(private val repo: MealRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return if (modelClass.isAssignableFrom(RecipeViewModel::class.java))
            RecipeViewModel(repo) as T
        else
            throw IllegalArgumentException("Unknown ViewModel class")
    }

}