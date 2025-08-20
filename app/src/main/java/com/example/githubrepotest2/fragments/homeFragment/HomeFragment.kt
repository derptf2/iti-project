package com.example.githubrepotest2.fragments.homeFragment

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.githubrepotest2.R
import com.example.githubrepotest2.dataManagement.AppDatabase
import com.example.githubrepotest2.dataManagement.data.Api
import com.example.githubrepotest2.dataManagement.repo.FavouriteRepo
import com.example.githubrepotest2.dataManagement.repo.MealRepository
import com.example.githubrepotest2.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {
    private val binding: FragmentHomeBinding by lazy { FragmentHomeBinding.inflate(layoutInflater) }
    private val homeAdapter: HomeAdapter by lazy {
        HomeAdapter(
            meals = emptyList(),
            onFavoriteClick = { meal ->
                getCurrentUserEmail()?.let { email ->
                    viewModel.toggleFavorite(meal, email)
                }
            },
            onItemClick = { meal ->
                val direction = HomeFragmentDirections.actionHomeFragmentToDetailsFragment(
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
                findNavController().navigate(direction)
            }
        )
    }

    private val viewModel: HomeViewModel by viewModels {
        HomeViewModelFactory(
            mealRepo = MealRepository(Api),
            favRepo = FavouriteRepo(
                AppDatabase.getDatabase(requireContext()).favoriteDao(),
                AppDatabase.getDatabase(requireContext()).mealDao()
            ),
            sharedPreferences = requireContext().getSharedPreferences("user", Context.MODE_PRIVATE)
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupObservers()

        if (viewModel.randomMealList.value.isNullOrEmpty()) {
            viewModel.getRandomMealList()
        }
    }

    private fun setupRecyclerView() {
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

        viewModel.favorites.observe(viewLifecycleOwner) { favorites ->
            favorites?.let {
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

    override fun onResume() {
        super.onResume()
        viewModel.getFavorites(getCurrentUserEmail())
    }
}