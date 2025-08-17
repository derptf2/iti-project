package com.example.githubrepotest2.dataManagement.data

import com.example.githubrepotest2.dataManagement.data.listItems.FilterResponse
import com.example.githubrepotest2.dataManagement.data.listItems.ListResponse
import com.example.githubrepotest2.dataManagement.data.listItems.AreaItem
import com.example.githubrepotest2.dataManagement.data.listItems.CategoryItem
import com.example.githubrepotest2.dataManagement.data.listItems.IngredientItem
import com.example.githubrepotest2.dataManagement.model.Meal
import retrofit2.http.GET
import retrofit2.http.Query

interface MealsEndPoint {
    // Basic searches
    @GET("api/json/v1/1/search.php")
    suspend fun searchMealByName(@Query("s") name: String): MealResponse

    @GET("api/json/v1/1/search.php")
    suspend fun searchMealsByFirstLetter(@Query("f") letter: String): List<Meal>

    // Lookups
    @GET("api/json/v1/1/lookup.php")
    suspend fun lookupMealById(@Query("i") id: String): MealResponse

    @GET("api/json/v1/1/random.php")
    suspend fun getRandomMeal(): MealResponse

    @GET("api/json/v1/1/categories.php")
    suspend fun getAllCategories(): ListResponse<CategoryItem>


    @GET("api/json/v1/1/list.php")
    suspend fun listCategories(@Query("c") c: String = "list"): ListResponse<CategoryItem>
    @GET("api/json/v1/1/list.php")
    suspend fun listAreas(@Query("a") a: String = "list"): ListResponse<AreaItem>
    @GET("api/json/v1/1/list.php")
    suspend fun listIngredients(@Query("i") i: String = "list"): ListResponse<IngredientItem>



    @GET("api/json/v1/1/filter.php")
    suspend fun filterByCategory (@Query("c")c: String = "filter"): FilterResponse<Meal>
    @GET("api/json/v1/1/filter.php")
    suspend fun filterByArea (@Query("c")c: String = "filter"): FilterResponse<Meal>
    @GET("api/json/v1/1/filter.php")
    suspend fun filterByIngredient (@Query("c")c: String = "filter"): FilterResponse<Meal>
}