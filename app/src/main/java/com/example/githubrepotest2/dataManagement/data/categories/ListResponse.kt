package com.example.githubrepotest2.dataManagement.data.categories


import com.google.gson.annotations.SerializedName

data class ListResponse<T>(
    @SerializedName("meals") val meals: List<T>?
)

