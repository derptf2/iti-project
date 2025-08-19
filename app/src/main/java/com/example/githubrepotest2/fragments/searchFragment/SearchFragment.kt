package com.example.githubrepotest2.fragments.searchFragment

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SearchView
import android.widget.Toast
import androidx.core.os.bundleOf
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext


class SearchFragment : Fragment(R.layout.fragment_search) {
    private lateinit var llCategories: LinearLayout
    private lateinit var rvSearch: RecyclerView
    private lateinit var llNoResults: LinearLayout
    private val mealList = mutableListOf<Meal>()
    private lateinit var adapter: RecipeAdapter
    private var selectedCategory: String? = null
    private var selectedButton: Button? = null

    private val viewModel: SearchViewModel by viewModels {
        // Use context safely after attachment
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
    ): View? {
        val view = inflater.inflate(R.layout.fragment_search, container, false)
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        selectedCategory = savedInstanceState?.getString("selected_category")
        llCategories = view.findViewById(R.id.llCategories)
        rvSearch = view.findViewById(R.id.rvSearch)
        llNoResults = view.findViewById(R.id.llNoResults)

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
                    viewModel.toggleFavorite(meal,email)
                    // Update UI immediately
                    meal.isFavorite = !meal.isFavorite
                    adapter.notifyItemChanged(mealList.indexOf(meal))
                } catch (e: Exception) {
                    Log.e("SearchFragment", "Favorite operation failed", e)
                }
            }

        })
        rvSearch.layoutManager = LinearLayoutManager(context)
        rvSearch.adapter = adapter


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

                // Success case
                populateButtons(llCategories, categoriesResponse.meals.map { it.name })

            } catch (e: Exception) {
                Log.e("SearchFragment", "Failed to fetch categories: ${e.message}", e)
                Toast.makeText(
                    context,
                    "Failed to load categories: ${e.message ?: "Unknown error"}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
        view.findViewById<SearchView>(R.id.searchView).setOnQueryTextListener(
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
                    // Optional: implement as-you-type search
                    return false
                }
            }
        )
//        to observe favorite changes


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
            Button(context).apply {
                // Set layout parameters
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    marginEnd = 8.dpToPx(context)
                    topMargin = 4.dpToPx(context)
                    bottomMargin = 4.dpToPx(context)
                }

                text = item
                setTextColor(resources.getColor(R.color.black, null))
                setBackgroundResource(R.drawable.category_background)
                setPadding(
                    16.dpToPx(context),
                    8.dpToPx(context),
                    16.dpToPx(context),
                    8.dpToPx(context)
                )
                // Restore selected state if this was the previously selected category
                if (item == selectedCategory) {
                    setBackgroundResource(R.drawable.category_button_selected)
                    selectedButton = this
                } else {
                    setBackgroundResource(R.drawable.category_background)
                }

                setOnClickListener {
                    selectedButton?.setBackgroundResource(R.drawable.category_background)
                    setBackgroundResource(R.drawable.category_button_selected)
                    selectedButton = this
                    selectedCategory = item

                    lifecycleScope.launch {
                        filterMeals(item)
                    }
                }

                linearLayout.addView(this)
            }
        }
    }

    // Extension function to convert dp to pixels
    fun Int.dpToPx(context: Context): Int {
        return (this * context.resources.displayMetrics.density).toInt()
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
        llNoResults.visibility = if (show) View.VISIBLE else View.GONE
        rvSearch.visibility = if (show) View.GONE else View.VISIBLE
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


