package com.example.githubrepotest2.fragments.searchFragment

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SearchView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.githubrepotest2.R
import com.example.githubrepotest2.dataManagement.AppDatabase
import com.example.githubrepotest2.dataManagement.data.Api
import com.example.githubrepotest2.dataManagement.model.Meal
import com.example.githubrepotest2.recipeDetails.RecipeAdapter
import kotlinx.coroutines.launch
import androidx.recyclerview.widget.RecyclerView
import com.example.githubrepotest2.dataManagement.repo.FavouriteRepo
import com.example.githubrepotest2.dataManagement.repo.MealRepository
import com.example.githubrepotest2.databinding.FragmentSearchBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext


class SearchFragment : Fragment(R.layout.fragment_search) {
    private val binding: FragmentSearchBinding by lazy {
        FragmentSearchBinding.inflate(layoutInflater)
    }

    private val mealList = mutableListOf<Meal>()
    private lateinit var adapter: RecipeAdapter
    private var selectedCategory: String? = null

    private val viewModel: SearchViewModel by viewModels {
        SearchViewModelFactory(
            mealRepo = MealRepository(Api),
            favRepo = FavouriteRepo(
                AppDatabase.getDatabase(requireContext()).favoriteDao(),
                AppDatabase.getDatabase(requireContext()).mealDao()
            )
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

        selectedCategory = savedInstanceState?.getString("selected_category")

        // Set up RecyclerView with RecipeAdapter using SafeArgs
        adapter = RecipeAdapter(mealList, { meal ->
            // Navigate using SafeArgs
            val direction = SearchFragmentDirections.actionSearchFragmentToDetailsFragment(
                mealId = meal.idMeal,
                mealName = meal.mealName,
                mealThumb = meal.thumbnail,
                mealInstructions = meal.instructions,
                mealCategory = meal.category,
                mealArea = meal.area,
                mealTag = meal.tags,
                mealVideo = meal.youtube,
                mealFavorite = meal.isFavorite
            )
            findNavController().navigate(direction)
        }, { meal ->
            lifecycleScope.launch {
                try {
                    val email = getCurrentUserEmail() ?: return@launch
                    viewModel.toggleFavorite(meal, email)
                    // Update UI immediately
                    meal.isFavorite = !meal.isFavorite
                    adapter.notifyItemChanged(mealList.indexOf(meal))
                } catch (e: Exception) {
                    Log.e("SearchFragment", "Favorite operation failed", e)
                }
            }
        })

        binding.rvSearch.layoutManager = LinearLayoutManager(context)
        binding.rvSearch.adapter = adapter

        // Fetch and populate categories
        lifecycleScope.launch {
            try {
                val categoriesResponse = withContext(Dispatchers.IO) {
                    Api.mealEndpoint.listCategories()
                }

                if (categoriesResponse.meals == null) {
                    Toast.makeText(context, "Categories data is null", Toast.LENGTH_SHORT).show()
                    Log.e("SearchFragment", "Categories response is null")
                    return@launch
                }

                if (categoriesResponse.meals.isEmpty()) {
                    Toast.makeText(context, "No categories available", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                // Success case - use binding for categories layout
                populateButtons(binding.llCategories, categoriesResponse.meals.map { it.name })

            } catch (e: Exception) {
                Log.e("SearchFragment", "Failed to fetch categories: ${e.message}", e)
                Toast.makeText(
                    context,
                    "Failed to load categories: ${e.message ?: "Unknown error"}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }


        binding.searchView.setOnQueryTextListener(
            object : SearchView.OnQueryTextListener {
                override fun onQueryTextSubmit(query: String): Boolean {
                    if (query.isNotBlank()) {
                        lifecycleScope.launch {
                            viewModel.getMealByName(query)
                        }
                    }
                    return true
                }

                override fun onQueryTextChange(newText: String): Boolean {
                    return false
                }
            }
        )


        setupObservers()
    }

    private fun setupObservers() {
        // Observe search results
        viewModel.SearchList.observe(viewLifecycleOwner) { meals ->
            mealList.clear()
            meals?.let { mealList.addAll(it) }
            adapter.notifyDataSetChanged()
            toggleNoResultsVisibility(meals.isNullOrEmpty())

            viewModel.favorites.observe(viewLifecycleOwner) { favorites ->
                favorites?.let {
                    // Update the adapter if needed
                    viewModel.SearchList.value?.let { currentMeals ->
                        val updatedMeals = currentMeals.map { meal ->
                            meal.copy(isFavorite = favorites.any { it.idMeal == meal.idMeal })
                        }
                        adapter.updateData(updatedMeals)
                    }
                }
            }
        }

        // Errors observer
        viewModel.errorMessage.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun getCurrentUserEmail(): String? {
        return requireContext().getSharedPreferences("user", Context.MODE_PRIVATE)
            .getString("user_email", null)
    }

    private fun populateButtons(linearLayout: LinearLayout, items: List<String>) {
        linearLayout.removeAllViews()
        var selectedButton: Button? = null

        items.forEach { item ->
            val button = Button(ContextThemeWrapper(context, R.style.CategoryButtonStyle), null, 0).apply {
                text = item
                // restore selected category
                if (item == selectedCategory) {
                    setBackgroundResource(R.drawable.category_button_selected)
                    selectedButton = this
                }
                setOnClickListener {
                    selectedButton?.setBackgroundResource(R.drawable.category_background)
                    setBackgroundResource(R.drawable.category_button_selected)
                    selectedButton = this
                    selectedCategory = item

                    lifecycleScope.launch { filterMeals(item) }
                }
            }

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                marginEnd = resources.getDimensionPixelSize(R.dimen.category_button_spacing)
            }
            button.layoutParams = params


            linearLayout.addView(button)
        }
    }

    private suspend fun filterMeals(filterValue: String) {
        try {
            viewModel.filterByCategory(filterValue)
        } catch (e: Exception) {
            Log.e("SearchFragment", "Filtering failed", e)
            withContext(Dispatchers.Main) {
                toggleNoResultsVisibility(true)
            }
        }
    }

    private fun toggleNoResultsVisibility(show: Boolean) {
        binding.llNoResults.visibility = if (show) View.VISIBLE else View.GONE
        binding.rvSearch.visibility = if (show) View.GONE else View.VISIBLE
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        selectedCategory?.let { outState.putString("selected_category", it) }
    }

    override fun onResume() {
        super.onResume()
        viewModel.getFavorites(getCurrentUserEmail())
    }

}