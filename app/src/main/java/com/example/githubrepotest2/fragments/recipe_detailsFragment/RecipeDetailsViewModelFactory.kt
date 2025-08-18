package com.example.githubrepotest2.fragments.recipe_detailsFragment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.githubrepotest2.Fragments.recipe_detailsFragment.RecipeDetailsViewModel
import com.example.githubrepotest2.dataManagement.repo.FavouriteRepo
import com.example.githubrepotest2.dataManagement.repo.MealRepository

class RecipeDetailsViewModelFactory (private val repo: FavouriteRepo,private val mealRepo: MealRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return if (modelClass.isAssignableFrom(RecipeDetailsViewModel::class.java)) {
            RecipeDetailsViewModel(repo,mealRepo) as T
        } else {
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}