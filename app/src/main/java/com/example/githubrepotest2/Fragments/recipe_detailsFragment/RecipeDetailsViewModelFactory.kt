package com.example.githubrepotest2.Fragments.recipe_detailsFragment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.githubrepotest2.dataManagement.repo.FavouriteRepo

class RecipeViewModelFactory (private val repo: FavouriteRepo) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return if (modelClass.isAssignableFrom(RecipeDetailsViewModel::class.java)) {
            RecipeDetailsViewModel(repo) as T
        } else {
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}