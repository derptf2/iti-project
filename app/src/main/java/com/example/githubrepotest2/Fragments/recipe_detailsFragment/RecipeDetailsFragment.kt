package com.example.githubrepotest2.Fragments.recipe_detailsFragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.bumptech.glide.Glide
import com.example.githubrepotest2.dataManagement.AppDatabase
import com.example.githubrepotest2.dataManagement.data.Api
import com.example.githubrepotest2.dataManagement.repo.FavouriteRepo
import com.example.githubrepotest2.dataManagement.repo.MealRepository
import com.example.githubrepotest2.databinding.FragmentDetailsBinding


class DetailsFragment : Fragment() {

    private var _binding: FragmentDetailsBinding? = null
    private val binding get() = _binding!!

    // repository
    private val mealRepo by lazy {
        MealRepository(Api)
    }
    private val mealDao by lazy { AppDatabase.getDatabase(requireContext()).mealDao()  }
    private val favouriteDao by lazy { AppDatabase.getDatabase(requireContext()).favoriteDao() }
    private val favRepo by lazy { FavouriteRepo(favouriteDao,mealDao) }


    private val viewModel by viewModels< RecipeDetailsViewModel> { RecipeDetailsViewModelFactory(favRepo,mealRepo) }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        val mealId = arguments?.getString("meal_id") ?: ""



        viewModel.getMealById(mealId)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
