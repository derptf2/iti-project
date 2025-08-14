package com.example.githubrepotest2.dataManagement.model

import androidx.room.Entity


@Entity(tableName = "Favourite", primaryKeys = ["email", "mealID"])
data class FavouriteEntity (
    val email: String,
    val mealID: String
)