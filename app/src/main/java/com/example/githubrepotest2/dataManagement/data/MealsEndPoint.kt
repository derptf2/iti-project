package com.example.githubrepotest2.dataManagement.data

import com.example.githubrepotest2.dataManagement.data.categories.Category
import com.example.githubrepotest2.dataManagement.data.categories.FilterResponse
import com.example.githubrepotest2.dataManagement.data.categories.ListResponse
import com.example.githubrepotest2.dataManagement.data.listItems.AreaItem
import com.example.githubrepotest2.dataManagement.data.listItems.CategoryItem
import com.example.githubrepotest2.dataManagement.data.listItems.IngredientItem
import retrofit2.http.GET
import retrofit2.http.Query

interface MealsEndPoint {
    // Basic searches
    @GET("search.php")
    suspend fun searchMealsByName(@Query("s") name: String): MealResponse

    @GET("search.php")
    suspend fun searchMealsByFirstLetter(@Query("f") letter: String): List<Meal>

    // Lookups
    @GET("lookup.php")
    suspend fun lookupMealById(@Query("i") id: String): Meal

    @GET("random.php")
    suspend fun getRandomMeal(): Meal

    @GET("categories.php")
    suspend fun getAllCategories(): List<Category>


    @GET("list.php")
    suspend fun listCategories(@Query("c") c: String = "list"): ListResponse<CategoryItem>
    @GET("list.php")
    suspend fun listAreas(@Query("a") a: String = "list"): ListResponse<AreaItem>
    @GET("list.php")
    suspend fun listIngredients(@Query("i") i: String = "list"): ListResponse<IngredientItem>



    @GET("filter.php")
    suspend fun filterByCategory (@Query("c")c: String = "filter"): FilterResponse<Meal>
    @GET("filter.php")
    suspend fun filterByArea (@Query("c")c: String = "filter"): FilterResponse<Meal>
    @GET("filter.php")
    suspend fun filterByIngredient (@Query("c")c: String = "filter"): FilterResponse<Meal>
}