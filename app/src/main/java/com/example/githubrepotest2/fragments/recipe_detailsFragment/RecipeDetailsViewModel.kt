package com.example.githubrepotest2.fragments.recipe_detailsFragment

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.githubrepotest2.dataManagement.model.Meal
import com.example.githubrepotest2.dataManagement.repo.FavouriteRepo
import com.example.githubrepotest2.dataManagement.repo.MealRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class RecipeDetailsViewModel (private val favRepo: FavouriteRepo,
                              private val mealRepo: MealRepository) : ViewModel() {
    private val _userFavorites =MutableLiveData<List<Meal>>()
    val userFavorites:LiveData<List<Meal>>
        get() = _userFavorites

    private val _meal = MutableLiveData<Meal>()
    val meal: LiveData<Meal>
        get() = _meal

    fun getMealById(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = mealRepo.lookupMealById(id)
                val foundMeal = response.meals?.firstOrNull()
                foundMeal?.let {
                    _meal.postValue(it)
                } ?: run {
                    Log.e("RecipeDetailsVM", "No meal found for ID: $id")
                }
            } catch (e: Exception) {
                Log.e("RecipeDetailsVM", "Error getting meal by ID", e)
            }
        }
    }



    fun getUserFavourites(email:String){
        viewModelScope.launch {
            val list : List<Meal> = favRepo.getFavourites(email)
            _userFavorites.postValue(list)
        }

    }
    fun insertFavourite(meal: Meal, email: String) {
        viewModelScope.launch {
            favRepo.upsertFavourite(meal, email,mealRepo)
            getUserFavourites(email) // refresh list
        }
    }


    fun deleteUserFavourite(meal:Meal,email: String){
        viewModelScope.launch{
            favRepo.deleteFavourite(meal, email)
            getUserFavourites(email)
        }
    }

}