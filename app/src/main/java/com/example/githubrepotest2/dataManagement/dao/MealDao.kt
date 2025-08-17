package com.example.githubrepotest2.dataManagement.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.githubrepotest2.dataManagement.model.Meal

@Dao
interface MealDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMeal(mealDataBase: Meal)


    @Query("SELECT * FROM meal where mealName Like :mealName")
    suspend fun searchMeal(mealName :String) : List<Meal>


    @Query("Delete from meal Where idMeal = :mealId")
    suspend fun deleteMeal(mealId :String)
}