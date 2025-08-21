package com.example.githubrepotest2.onBoarding

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.viewpager2.widget.ViewPager2
import com.example.githubrepotest2.AuthActivity
import com.example.githubrepotest2.R
import com.example.githubrepotest2.dataManagement.data.listItems.OnBoardingItem
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import androidx.core.content.edit

class OnBoardingActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager2
    private lateinit var nextBtn: Button
    private lateinit var skipBtn: TextView
    private lateinit var indicator: TabLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sharedPref = getSharedPreferences("user", MODE_PRIVATE)
        val onboardingCompleted = sharedPref.getBoolean("onboardingCompleted", false)

        // If onboarding was already completed, skip directly to AuthActivity
        if (onboardingCompleted) {
            startActivity(Intent(this, AuthActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_on_boarding)



        viewPager = findViewById(R.id.viewPager)
        nextBtn = findViewById(R.id.btnNext)
        skipBtn = findViewById(R.id.tvSkip)
        indicator = findViewById(R.id.tabIndicator)

        val items = listOf(
            OnBoardingItem(R.drawable.maindishes_onboarding, "Welcome to Cooksy!", "Discover delicious meals, step-by-step instructions, and cooking made easy."),
            OnBoardingItem(R.drawable.favorites_onboarding, "Your Personal Cookbook", "Save recipes you love and keep them all in one place."),
            OnBoardingItem(R.drawable.man_cooking, "Get Started", "Let's begin!")
        )

        val adapter = OnBoardingAdapter(items)
        viewPager.adapter = adapter


        TabLayoutMediator(indicator, viewPager) { _, _ -> }.attach()

        nextBtn.setOnClickListener {
            if (viewPager.currentItem < items.size - 1) {
                viewPager.currentItem += 1
            } else {
                finishOnboarding()
            }
        }

        skipBtn.setOnClickListener {
            finishOnboarding()
        }
    }

    private fun finishOnboarding() {
        val sharedPref = getSharedPreferences("user", MODE_PRIVATE)
        sharedPref.edit { putBoolean("onboardingCompleted", true) }


        startActivity(Intent(this, AuthActivity::class.java))
        finish()
    }
}