package com.example.githubrepotest2.dataManagement.data.listItems

import com.example.githubrepotest2.dataManagement.data.Meal

data class Recipe(
    val id: String,
    val name: String,
    val description: String,
    val imageUrl: String,
    var isFavorite: Boolean = false
)

fun Meal.toRecipe(): Recipe {
    return Recipe(
        id = this.id ?: "",
        name = this.mealName ?: "Unknown Meal",
        description = this.instructions ?: "",
        imageUrl = this.thumbnail ?: "",
        isFavorite = false
    )
}
