package com.example.githubrepotest2.RecipeDetails

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.githubrepotest2.dataManagement.data.Api
import com.example.githubrepotest2.dataManagement.data.MealRepository
import com.example.githubrepotest2.databinding.ActivityRecipeBinding

class RecipeActivity : AppCompatActivity() {
    val repo by lazy {
        MealRepository(Api)
    }
    private val viewModel by viewModels<RecipeViewModel>(factoryProducer = { RecipeViewModelFactory(repo)})

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityRecipeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val mealId = intent.getStringExtra("meal_id") ?: return

//        viewModel.meal.observe(this) { meal ->
//            meal?.let {
//                binding.titleTv.text = it.mealName
//                binding.descriptionTv.text = it.instructions
//                Glide.with(this).load(it.thumbnail).into(binding.productImage)
//                binding.ingredientsTv.text = it.getFormattedIngredients().joinToString("\n")
//            }
//        }




        viewModel.getMealById(mealId)
    }
}