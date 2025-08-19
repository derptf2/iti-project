package com.example.githubrepotest2

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.appbar.MaterialToolbar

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


        val toolbarTitle = findViewById<TextView>(R.id.tvToolbarTitle)
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.homeFragment -> toolbarTitle.text = "Main Dishes"
                R.id.searchFragment -> toolbarTitle.text = "Search Recipes"
                R.id.favoritesFragment -> toolbarTitle.text = "Favorites"
                R.id.aboutFragment -> toolbarTitle.text = "About Creators"
                // Add more cases for other fragments as needed
                else -> toolbarTitle.text = "Recipe Explorer" // Default title
            }
        }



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

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.options_menu, menu) // غير الاسم لو اسم الملف مختلف
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val navController = findNavController(R.id.nav_host_fragment)
        return when (item.itemId) {
            R.id.about -> {
                navController.navigate(R.id.aboutFragment)
                true
            }
            R.id.signout -> {
                val sharedPref = getSharedPreferences("user", MODE_PRIVATE)
                sharedPref.edit().clear().apply()

                val intent = Intent(this, AuthActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

}
