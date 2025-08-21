package com.example.githubrepotest2.onBoarding

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import com.example.githubrepotest2.AuthActivity
import com.example.githubrepotest2.R
import com.example.githubrepotest2.dataManagement.data.listItems.OnBoardingItem
import com.example.githubrepotest2.databinding.ActivityOnBoardingBinding
import com.google.android.material.tabs.TabLayoutMediator

class OnBoardingActivity : AppCompatActivity() {
    private val binding by lazy { ActivityOnBoardingBinding.inflate(layoutInflater) }
    private val sharedPref by lazy { getSharedPreferences("user", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (sharedPref.getBoolean("onboardingCompleted", false)) {
            startActivity(Intent(this, AuthActivity::class.java))
            finish()
            return
        }

        setContentView(binding.root)

        val items = listOf(
            OnBoardingItem(
                R.drawable.maindishes_onboarding,
                "Welcome to Cooksy!",
                "Discover delicious meals, step-by-step instructions, and cooking made easy."
            ),
            OnBoardingItem(
                R.drawable.favorites_onboarding,
                "Your Personal Cookbook",
                "Save recipes you love and keep them all in one place."
            ),
            OnBoardingItem(
                R.drawable.man_cooking,
                "Get Started",
                "Let's begin!"
            )
        )

        val adapter = OnBoardingAdapter(items)
        binding.viewPager.adapter = adapter

        TabLayoutMediator(binding.tabIndicator, binding.viewPager) { _, _ -> }.attach()

        binding.btnNext.setOnClickListener {
            if (binding.viewPager.currentItem < items.size - 1) {
                binding.viewPager.currentItem += 1
            } else {
                finishOnboarding()
            }
        }

        binding.tvSkip.setOnClickListener {
            finishOnboarding()
        }
    }

    private fun finishOnboarding() {
        sharedPref.edit { putBoolean("onboardingCompleted", true) }
        startActivity(Intent(this, AuthActivity::class.java))
        finish()
    }
}
