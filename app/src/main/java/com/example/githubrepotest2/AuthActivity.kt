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
import com.example.githubrepotest2.onBoarding.OnBoardingActivity
import kotlin.getValue

class AuthActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sharedPref = getSharedPreferences("user", MODE_PRIVATE)
        val onboardingCompleted = sharedPref.getBoolean("onboardingCompleted", false)
        val isLoggedIn = sharedPref.getBoolean("isLoggedIn", false)

        when {
            !onboardingCompleted -> {
                startActivity(Intent(this, OnBoardingActivity::class.java))
                finish()
            }
            isLoggedIn -> {
                startActivity(Intent(this, RecipeActivity::class.java))
                finish()
            }
            else -> {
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
}