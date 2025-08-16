package com.example.githubrepotest2.Fragments.homeFragment

import android.app.Application
import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.githubrepotest2.Fragments.favouritesFragment.FavouritesViewModel
import com.example.githubrepotest2.dataManagement.repo.FavouriteRepo
import com.example.githubrepotest2.dataManagement.repo.MealRepository
import com.example.githubrepotest2.dataManagement.repo.UserRepo

class HomeViewModelFactory ( private val application: Application,
                             private val mealRepo: MealRepository,
                            private val favRepo: FavouriteRepo,
                            private val userRepo: UserRepo,
                            private val sharedPreferences: SharedPreferences) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            HomeViewModel(mealRepo,favRepo,userRepo,sharedPreferences) as T
        } else {
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}