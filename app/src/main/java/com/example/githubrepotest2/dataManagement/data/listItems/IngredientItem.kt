package com.example.githubrepotest2.dataManagement.data.listItems

import com.google.gson.annotations.SerializedName


data class IngredientItem(
    @SerializedName("strIngredient") val ingredient: String?
)