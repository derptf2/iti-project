package com.example.githubrepotest2.Fragments.homeFragment

import android.content.Context
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.githubrepotest2.R
import com.example.githubrepotest2.dataManagement.AppDatabase
import com.example.githubrepotest2.dataManagement.data.Api
import com.example.githubrepotest2.dataManagement.repo.FavouriteRepo
import com.example.githubrepotest2.dataManagement.repo.MealRepository
import com.example.githubrepotest2.dataManagement.repo.UserRepo
import com.example.githubrepotest2.databinding.FragmentHomeBinding
import com.example.githubrepotest2.fragments.homeFragment.HomeAdapter
import com.example.githubrepotest2.fragments.homeFragment.HomeViewModel
import com.example.githubrepotest2.fragments.homeFragment.HomeViewModelFactory
import kotlinx.coroutines.currentCoroutineContext

class HomeFragment : Fragment(R.layout.fragment_home) {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var homeAdapter: HomeAdapter

    private val viewModel: HomeViewModel by viewModels {
        HomeViewModelFactory(
            mealRepo = MealRepository(Api),
            favRepo = FavouriteRepo(
                AppDatabase.getDatabase(requireContext()).favoriteDao(),
                AppDatabase.getDatabase(requireContext()).mealDao()
            ),
            userRepo = UserRepo(AppDatabase.getDatabase(requireContext()).userDao()),
            sharedPreferences = requireContext().getSharedPreferences("user", Context.MODE_PRIVATE)
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentHomeBinding.bind(view)

        setupAdapter()
        setupObservers()

        if (viewModel.randomMealList.value.isNullOrEmpty()) {
            viewModel.getRandomMealList()
        }
    }

    private fun setupAdapter() {
        homeAdapter = HomeAdapter(
            meals = emptyList(),
            onFavoriteClick = { meal ->
                getCurrentUserEmail()?.let { email ->
                    viewModel.toggleFavorite(meal, email)
                }
            },
            onItemClick = { meal ->
                val action = HomeFragmentDirections
                    .actionHomeFragmentToDetailsFragment(
                        mealId = meal.idMeal,
                        mealName = meal.mealName ?: "",
                        mealThumb = meal.thumbnail ?: "",
                        mealInstructions = meal.instructions ?: "",
                        mealCategory = meal.category ?: "",
                        mealArea = meal.area ?: "",
                        mealTag = meal.tags ?: "",
                        mealVideo = meal.youtube ?: "",
                        mealFavorite = meal.isFavorite
                    )
                findNavController().navigate(action)
            }

        )

        binding.rvHome.apply {
            adapter = homeAdapter
            layoutManager = LinearLayoutManager(requireContext())
            setHasFixedSize(true)
        }
    }

    private fun setupObservers() {
        viewModel.randomMealList.observe(viewLifecycleOwner) { meals ->
            meals?.let {
                homeAdapter.updateData(it)
            }
        }
        //to observe favorite changes
        viewModel.favorites.observe(viewLifecycleOwner) { favorites ->
            favorites?.let {
                // Update the adapter if needed
                viewModel.randomMealList.value?.let { currentMeals ->
                    val updatedMeals = currentMeals.map { meal ->
                        meal.copy(isFavorite = favorites.any { it.idMeal == meal.idMeal })
                    }
                    homeAdapter.updateData(updatedMeals)
                }
            }
        }
    }

    private fun getCurrentUserEmail(): String? {
        return requireContext().getSharedPreferences("user", Context.MODE_PRIVATE)
            .getString("user_email", null)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onResume() {
        super.onResume()
        viewModel.getFavorites(getCurrentUserEmail())
    }
}
