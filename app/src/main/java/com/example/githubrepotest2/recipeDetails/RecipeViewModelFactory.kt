package com.example.githubrepotest2.recipeDetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.githubrepotest2.dataManagement.repo.MealRepository

class RecipeViewModelFactory(private val repo: MealRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return if (modelClass.isAssignableFrom(RecipeViewModel::class.java))
            RecipeViewModel(repo) as T
        else
            throw IllegalArgumentException("Unknown ViewModel class")
    }

}