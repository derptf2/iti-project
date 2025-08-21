package com.example.githubrepotest2.dataManagement.repo

import android.util.Log
import com.example.githubrepotest2.dataManagement.data.Api
import com.example.githubrepotest2.dataManagement.model.Meal
import com.example.githubrepotest2.dataManagement.data.MealResponse
import com.example.githubrepotest2.dataManagement.data.MealsEndPoint
import com.example.githubrepotest2.dataManagement.data.listItems.FilterResponse
import com.example.githubrepotest2.dataManagement.data.listItems.ListResponse
import com.example.githubrepotest2.dataManagement.data.listItems.AreaItem
import com.example.githubrepotest2.dataManagement.data.listItems.CategoryItem
import com.example.githubrepotest2.dataManagement.data.listItems.IngredientItem

class MealRepository(private val apiService: Api): MealsEndPoint {

    override suspend fun searchMealByName(name: String): MealResponse {
        return apiService.mealEndpoint.searchMealByName(name)
    }


    override suspend fun searchMealsByFirstLetter(letter: String): List<Meal> {
        return apiService.mealEndpoint.searchMealsByFirstLetter(letter)
    }

    // Lookups
    override suspend fun lookupMealById(id: String): MealResponse {
        return apiService.mealEndpoint.lookupMealById(id)
    }

    override suspend fun getRandomMeal(): MealResponse {
        return apiService.mealEndpoint.getRandomMeal()
    }

    // Categories
    override suspend fun getAllCategories(): ListResponse<CategoryItem> {
        return apiService.mealEndpoint.getAllCategories()
    }

    suspend fun getMealById(id: String): Meal? {
        return try {
            val response = lookupMealById(id)
            response.meals?.firstOrNull()
        } catch (e: Exception) {
            Log.e("MealRepository", "Error getting meal by ID", e)
            null
        }
    }
    // Lists
    override suspend fun listCategories(c: String): ListResponse<CategoryItem> {
        return apiService.mealEndpoint.listCategories(c)
    }


    override suspend fun listAreas(a: String): ListResponse<AreaItem> {
        return  apiService.mealEndpoint.listAreas(a)
    }

    override suspend fun listIngredients(i:String): ListResponse<IngredientItem> {
        return  apiService.mealEndpoint.listIngredients(i)
    }

    // Filters
    override suspend fun filterByCategory(c: String): FilterResponse<Meal> {
        return  apiService.mealEndpoint.filterByCategory(c)
    }

    override suspend fun filterByArea(c: String): FilterResponse<Meal> {
        return  apiService.mealEndpoint.filterByArea(c)
    }

    override suspend fun filterByIngredient(c: String): FilterResponse<Meal> {
        return  apiService.mealEndpoint.filterByIngredient(c)
    }
}