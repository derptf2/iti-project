package com.example.githubrepotest2.dataManagement.data.listItems

import com.google.gson.annotations.SerializedName

data class CategoryItem(
    @SerializedName("idCategory") val id: String,
    @SerializedName("strCategory") val name: String,
    @SerializedName("strCategoryThumb") val thumbnail: String,
    @SerializedName("strCategoryDescription") val description: String
)