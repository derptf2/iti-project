package com.example.githubrepotest2.dataManagement.data.categories

import com.google.gson.annotations.SerializedName

data class CategoriesResponse(
    @SerializedName("categories") val categories: List<Category>
)
