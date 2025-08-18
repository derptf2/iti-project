package com.example.githubrepotest2

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.githubrepotest2.dataManagement.AppDatabase
import com.example.githubrepotest2.dataManagement.repo.FavouriteRepo
import com.example.githubrepotest2.dataManagement.repo.UserRepo
import kotlin.getValue

class AuthActivity : AppCompatActivity() {

    private val userDao by lazy { AppDatabase.getDatabase(this).userDao() }
    private val userRepo by lazy { UserRepo(userDao) }

    private val mealDao by lazy { AppDatabase.getDatabase(this).mealDao() }

    //    private val mealRepository by lazy { mealRepository(mealDao) }
    private val favouriteDao by lazy { AppDatabase.getDatabase(this).favoriteDao() }
    private val favouriteRepo by lazy { FavouriteRepo(favouriteDao, mealDao) }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sharedPref = getSharedPreferences("user", MODE_PRIVATE)
        val isLoggedIn = sharedPref.getBoolean("isLoggedIn", false)

        if (isLoggedIn) {
            startActivity(Intent(this, RecipeActivity::class.java))
            finish()
        } else {
            enableEdgeToEdge()
            setContentView(R.layout.activity_auth)

            ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                insets
            }
        }
    }
}