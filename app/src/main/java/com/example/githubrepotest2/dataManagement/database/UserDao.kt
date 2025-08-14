package com.example.githubrepotest2.dataManagement.database

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.example.githubrepotest2.dataManagement.model.UserEntity

@Dao
interface UserDao {

    @Query("SELECT * FROM User WHERE email = :email")
    fun getUser(email:String ) : LiveData<UserEntity>

    @Upsert
    suspend fun upsertUser(userEntity: UserEntity)

    @Delete
    suspend fun deleteUser(userEntity: UserEntity)
}