package com.example.githubrepotest2

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.example.githubrepotest2.dataManagement.data.Api
//import com.example.githubrepotest2.dataManagement.repo.MealRepository
import com.example.githubrepotest2.databinding.ActivityRecipeBinding

class RecipeActivity : AppCompatActivity() {


  /*  val repo by lazy {
        MealRepository(Api)
    }*/
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_recipe)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottom_navigation)

        bottomNavigationView.setupWithNavController(navController)

      /* val binding = ActivityRecipeBinding.inflate(layoutInflater)
        setContentView(binding.root)*/

        /*val mealId = intent.getStringExtra("meal_id") ?: return*/

//        viewModel.meal.observe(this) { meal ->
//            meal?.let {
//                binding.titleTv.text = it.mealName
//                binding.descriptionTv.text = it.instructions
//                Glide.with(this).load(it.thumbnail).into(binding.productImage)
//                binding.ingredientsTv.text = it.getFormattedIngredients().joinToString("\n")
//            }
//        }



    }
}