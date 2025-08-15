package com.example.githubrepotest2.Fragments.searchFragment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.githubrepotest2.Fragments.favouritesFragment.FavouritesViewModel
import com.example.githubrepotest2.dataManagement.repo.FavouriteRepo
import com.example.githubrepotest2.dataManagement.repo.MealRepository

class SearchViewModelFactory (private val mealRepo: MealRepository,private val favRepo: FavouriteRepo)
    : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return if (modelClass.isAssignableFrom(SearchViewModel::class.java)) {
            SearchViewModel(mealRepo,favRepo) as T
        } else {
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}