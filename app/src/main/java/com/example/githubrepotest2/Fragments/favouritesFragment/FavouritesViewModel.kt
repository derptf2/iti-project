package com.example.githubrepotest2.Fragments.favouritesFragment

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.githubrepotest2.dataManagement.model.Meal
import com.example.githubrepotest2.dataManagement.model.FavouriteEntity
import com.example.githubrepotest2.dataManagement.repo.FavouriteRepo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class FavouritesViewModel (val repo : FavouriteRepo) : ViewModel() {

    private val _favoriteMealsList = MutableLiveData<List<Meal>>()
    val favoriteMealsList : LiveData<List<Meal>> get() = _favoriteMealsList

    fun getFavorites(email : String)
    {
        viewModelScope.launch(Dispatchers.IO) {
            _favoriteMealsList.postValue(repo.getFavourites(email))
        }

    }

    fun deleteFavorite(meal:Meal,email:String)
    {
        viewModelScope.launch(Dispatchers.IO) {
            repo.deleteFavourite(meal,email)
        }
    }

}
