package com.example.githubrepotest2.Fragments.favouritesFragment

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.githubrepotest2.Fragments.homeFragment.HomeAdapter
import com.example.githubrepotest2.Fragments.homeFragment.HomeFragmentDirections
import com.example.githubrepotest2.Fragments.homeFragment.HomeViewModel
import com.example.githubrepotest2.Fragments.homeFragment.HomeViewModelFactory
import com.example.githubrepotest2.R
import com.example.githubrepotest2.dataManagement.AppDatabase
import com.example.githubrepotest2.dataManagement.data.Api
import com.example.githubrepotest2.dataManagement.repo.FavouriteRepo
import com.example.githubrepotest2.dataManagement.repo.MealRepository
import com.example.githubrepotest2.dataManagement.repo.UserRepo
import com.example.githubrepotest2.databinding.FragmentFavouritesBinding
import com.example.githubrepotest2.databinding.FragmentHomeBinding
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
                    HomeFragmentDirections.actionHomeFragmentToDetailsFragment(meal.idMeal)
                )
            }
        )
        binding.rvFavorites.apply {
            adapter = favouritesAdapter
            layoutManager = LinearLayoutManager(requireContext())
            setHasFixedSize(true)
        }
    }
    private fun setupObservers() {
        viewModel.favorites.observe(viewLifecycleOwner) { meals ->
            meals?.let {
                favouritesAdapter.updateData(it)
            }
        }
    }

    private fun getCurrentUserEmail(): String? {
        return requireContext().getSharedPreferences("user", Context.MODE_PRIVATE)
            .getString("user_email", "")
    }

    private lateinit var favouritesAdapter: FavouritesAdapter
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentFavouritesBinding.bind(view)

        setupAdapter()
        setupObservers()

        if (viewModel.favorites.value.isNullOrEmpty()) {
            viewModel.getFavorites(getCurrentUserEmail())
        }
        if (viewModel.favorites.value.isNullOrEmpty()) {
            R.id.tvEmpty = View.VISIBLE
        }

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}