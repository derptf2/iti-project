package com.example.githubrepotest2.dataManagement.data

import com.example.githubrepotest2.dataManagement.model.Meal
import com.google.gson.annotations.SerializedName

class MealResponse {
    @SerializedName("meals")
    val meals: List<Meal>? = null
}

