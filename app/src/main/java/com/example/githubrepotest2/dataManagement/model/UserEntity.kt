package com.example.githubrepotest2.dataManagement.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "User")
data class  UserEntity (
    @PrimaryKey
    val email: String,
    val password: String
)