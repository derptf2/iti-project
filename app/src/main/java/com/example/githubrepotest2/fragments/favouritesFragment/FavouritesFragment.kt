package com.example.githubrepotest2.fragments.favouritesFragment

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.View
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager


import com.example.githubrepotest2.R
import com.example.githubrepotest2.dataManagement.AppDatabase
import com.example.githubrepotest2.dataManagement.data.Api
import com.example.githubrepotest2.dataManagement.repo.FavouriteRepo
import com.example.githubrepotest2.dataManagement.repo.MealRepository
import com.example.githubrepotest2.databinding.FragmentFavouritesBinding
import kotlin.getValue

class FavouritesFragment : Fragment(R.layout.fragment_favourites) {
    private var _binding: FragmentFavouritesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: FavouritesViewModel by viewModels {
        FavouritesViewModelFactory(
            mealRepo = MealRepository(Api),
            favRepo = FavouriteRepo(
                AppDatabase.getDatabase(requireContext()).favoriteDao(),
                AppDatabase.getDatabase(requireContext()).mealDao()
            ),
        )
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        Log.i("tag", "onViewCreated:done ")
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentFavouritesBinding.bind(view)

        setupAdapter()
        setupObservers()

            viewModel.getFavorites(getCurrentUserEmail())
    }
    private fun setupAdapter() {
        favouritesAdapter = FavouritesAdapter(
            meals = emptyList(),
            onFavoriteClick = { meal ->  // meal is already a Meal object
                getCurrentUserEmail()?.let { email ->
                    viewModel.toggleFavorite(meal, email)
                }
            },
            onItemClick = { meal ->
                findNavController().navigate(
                    FavouritesFragmentDirections.actionFavoritesFragmentToDetailsFragment(meal.idMeal, meal.mealName, meal.thumbnail, meal.instructions, meal.category, meal.area, meal.tags, meal.youtube, meal.isFavorite)
                )
            }
        )
        binding.rvfavorite.apply {
            adapter = favouritesAdapter
            layoutManager = LinearLayoutManager(requireContext())
            setHasFixedSize(true)
        }
    }
    private fun setupObservers() {
        viewModel.favorites.observe(viewLifecycleOwner) { meals ->
            meals?.let {
                favouritesAdapter.updateData(it)
                // Show empty state if no favorites
                if (it.isEmpty()) {
                    binding.emptyStateLayout.visibility = View.VISIBLE
                    binding.rvfavorite.visibility = View.GONE
                } else {
                    binding.emptyStateLayout.visibility = View.GONE
                    binding.rvfavorite.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun getCurrentUserEmail(): String? {
        return requireContext().getSharedPreferences("user", Context.MODE_PRIVATE)
            .getString("user_email", "noEmailFound")
    }

    private lateinit var favouritesAdapter: FavouritesAdapter

    override fun onDestroyView() {
        Log.i("tag", "onDestroyView:done ")
        super.onDestroyView()
        _binding = null
    }
}