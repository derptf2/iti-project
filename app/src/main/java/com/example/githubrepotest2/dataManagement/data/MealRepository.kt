package com.example.githubrepotest2.dataManagement.data

import com.example.githubrepotest2.dataManagement.data.categories.Category
import com.example.githubrepotest2.dataManagement.data.categories.FilterResponse
import com.example.githubrepotest2.dataManagement.data.categories.ListResponse
import com.example.githubrepotest2.dataManagement.data.listItems.AreaItem
import com.example.githubrepotest2.dataManagement.data.listItems.CategoryItem
import com.example.githubrepotest2.dataManagement.data.listItems.IngredientItem

class MealRepository(private val apiService: Api): MealsEndPoint {
    override suspend fun searchMealsByName(name: String): MealResponse {
        return apiService.mealEndpoint.searchMealsByName(name)
    }


    override suspend fun searchMealsByFirstLetter(letter: String): List<Meal> {
        return apiService.mealEndpoint.searchMealsByFirstLetter(letter)
    }

    // Lookups
    override suspend fun lookupMealById(id: String): Meal {
        return  apiService.mealEndpoint.lookupMealById(id)
    }

    override suspend fun getRandomMeal(): Meal {
        return  apiService.mealEndpoint.getRandomMeal()
    }

    // Categories
    override suspend fun getAllCategories(): List<Category> {
        return  apiService.mealEndpoint.getAllCategories()
    }

    // Lists
    override suspend fun listCategories(categoryName: String): ListResponse<CategoryItem> {
        return apiService.mealEndpoint.listCategories(categoryName)
    }


    override suspend fun listAreas(areaName: String): ListResponse<AreaItem> {
        return  apiService.mealEndpoint.listAreas(areaName)
    }

    override suspend fun listIngredients(ingredientName:String): ListResponse<IngredientItem> {
        return  apiService.mealEndpoint.listIngredients(ingredientName)
    }

    // Filters
    override suspend fun filterByCategory(category: String): FilterResponse<Meal> {
        return  apiService.mealEndpoint.filterByCategory(category)
    }

    override suspend fun filterByArea(area: String): FilterResponse<Meal> {
        return  apiService.mealEndpoint.filterByArea(area)
    }

    override suspend fun filterByIngredient(ingredient: String): FilterResponse<Meal> {
        return  apiService.mealEndpoint.filterByIngredient(ingredient)
    }
}