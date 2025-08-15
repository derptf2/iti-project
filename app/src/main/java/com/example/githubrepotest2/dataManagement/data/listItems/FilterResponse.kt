package com.example.githubrepotest2.dataManagement.data.listItems

import com.google.gson.annotations.SerializedName

data class FilterResponse<T>(
    @SerializedName("meals") val meals: List<T>?
)