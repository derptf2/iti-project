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

class HomeFragment : Fragment(R.layout.fragment_home) {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels {
        val application = requireActivity().application
        HomeViewModelFactory(
            application = application,
            mealRepo = MealRepository(Api),
            favRepo = FavouriteRepo(
                AppDatabase.getDatabase(application).favoriteDao(),
                AppDatabase.getDatabase(application).mealDao()
            ),
            userRepo = UserRepo(AppDatabase.getDatabase(application).userDao()),
            sharedPreferences = application.getSharedPreferences("user", Context.MODE_PRIVATE),
        )
    }

    private lateinit var homeAdapter: HomeAdapter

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
    }

    private fun getCurrentUserEmail(): String? {
        return requireContext().getSharedPreferences("user", Context.MODE_PRIVATE)
            .getString("user_email", null)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}