package com.example.githubrepotest2.dataManagement.data.listItems

import com.example.githubrepotest2.dataManagement.model.Meal

data class Recipe(
    val id: String,
    val name: String?,
    val description: String?,
    val source: String?,
    val imageUrl: String?,

    var isFavorite: Boolean = false
)

fun Meal.toRecipe(): Recipe {
    return Recipe(
        id = this.idMeal ,
        name = this.mealName ,
        description = this.instructions ,
        imageUrl = this.thumbnail ,
        source = this.area,
        isFavorite = false
    )
}
