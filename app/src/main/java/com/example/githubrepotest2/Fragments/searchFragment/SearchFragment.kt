package com.example.githubrepotest2.Fragments.searchFragment

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.SearchView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.githubrepotest2.R
import com.example.githubrepotest2.dataManagement.data.listItems.Recipe
import com.example.githubrepotest2.recipeDetails.RecipeAdapter

class SearchFragment : Fragment(R.layout.fragment_search) {

    private lateinit var searchView: SearchView
    private lateinit var rvSearch: RecyclerView
    private lateinit var gifSearch: ImageView
    private lateinit var recipeAdapter: RecipeAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        searchView = view.findViewById(R.id.searchView)
        rvSearch = view.findViewById(R.id.rvSearch)
        gifSearch = view.findViewById(R.id.gifSearch)

        rvSearch.visibility = View.GONE
        gifSearch.visibility = View.VISIBLE

        Glide.with(this)
            .asDrawable()
            .load(R.drawable.ic_search2_foreground)
            .into(gifSearch)

        recipeAdapter = RecipeAdapter(
            mutableListOf(),
            onItemClick = { recipe ->
                Toast.makeText(requireContext(), "you pressed ${recipe.name}", Toast.LENGTH_SHORT).show()
            },
            onFavoriteClick = { recipe ->
            }
        )

        rvSearch.layoutManager = LinearLayoutManager(requireContext())
        rvSearch.adapter = recipeAdapter

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                if (newText.isNullOrEmpty()) {
                    gifSearch.visibility = View.VISIBLE
                    rvSearch.visibility = View.GONE
                    recipeAdapter.updateData(emptyList())
                } else {
                    gifSearch.visibility = View.GONE
                    rvSearch.visibility = View.VISIBLE

                    val dummySearchResults = listOf(
                        Recipe("10", "Pizza", "Cheese Pizza", "Italy", "", false),
                        Recipe("11", "Burger", "Beef Burger", "USA", "", false),
                        Recipe("12", "Pasta", "Italian Pasta", "Italy", "", false),
                        Recipe("13", "Shawarma", "Middle Eastern Shawarma", "Egypt", "", false),
                    ).filter { it.name.contains(newText, ignoreCase = true) }

                    if (dummySearchResults.isNotEmpty()) {
                        recipeAdapter.updateData(dummySearchResults)
                    } else {
                        Toast.makeText(requireContext(), "thare is no result of : $newText", Toast.LENGTH_SHORT).show()
                        recipeAdapter.updateData(emptyList())
                    }
                }
                return true
            }
        })
    }
}
