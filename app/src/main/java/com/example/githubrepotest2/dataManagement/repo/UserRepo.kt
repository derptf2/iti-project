package com.example.githubrepotest2.dataManagement.repo

import androidx.lifecycle.LiveData
import com.example.githubrepotest2.dataManagement.database.UserDao
import com.example.githubrepotest2.dataManagement.model.UserEntity

class UserRepo(private val dao : UserDao) {
    fun getUser(email:String) : LiveData<UserEntity> {
        return dao.getUser(email)
    }
    suspend fun upsertUser(userEntity: UserEntity) {
        dao.upsertUser(userEntity)
    }
    suspend fun deleteUser(userEntity: UserEntity) {
        dao.deleteUser(userEntity)
    }
}