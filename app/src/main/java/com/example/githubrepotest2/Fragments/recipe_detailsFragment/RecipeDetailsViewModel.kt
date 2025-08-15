package com.example.githubrepotest2.Fragments.recipe_detailsFragment

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.githubrepotest2.dataManagement.model.Meal
import com.example.githubrepotest2.dataManagement.repo.FavouriteRepo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class RecipeDetailsViewModel (private val repo: FavouriteRepo) : ViewModel() {
    private val _userFavorites =MutableLiveData<Boolean>()
    val userFavorites:LiveData<Boolean> get() = _userFavorites

    fun getUserFavourites(email:String,meals: Meal){
        viewModelScope.launch(Dispatchers.IO) {
            _userFavorites.postValue(repo.checkMeal(email,meals.idMeal)!=null)
        }

    }
    fun insertFavourite(meal: Meal,email: String){
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repo.upsertFavourite(meal,email)
                getUserFavourites(email,meal)
            }
            catch (e:Exception){
                Log.d("safwa","error in inserting user favourites")
            }

        }

    }
    fun deleteUserFavourite(meal:Meal,email: String){
        viewModelScope.launch(Dispatchers.IO){
            try{
                repo.deleteFavourite(meal, email)
                getUserFavourites(email,meal)
            }catch (e:Exception){
                Log.d("safwa","error in deleting user favourite item")
            }
        }
    }

}