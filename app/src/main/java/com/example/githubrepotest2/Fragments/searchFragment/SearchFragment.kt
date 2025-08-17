package com.example.githubrepotest2.Fragments.searchFragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.SearchView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.githubrepotest2.R

private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

class SearchFragment : Fragment(R.layout.fragment_search) {

    private var param1: String? = null
    private var param2: String? = null

    private lateinit var searchView: SearchView
    private lateinit var rvSearch: RecyclerView
    private lateinit var gifSearch: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        searchView = view.findViewById(R.id.searchView)
        //rvSearch = view.findViewById(R.id.rvSearch)
        //gifSearch = view.findViewById(R.id.gifSearch)

        rvSearch.visibility = View.GONE
        gifSearch.visibility = View.VISIBLE

        Glide.with(this)
            .asDrawable()
            .load(R.drawable.ic_search2_foreground)
            .into(gifSearch)

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                if (newText.isNullOrEmpty()) {
                    gifSearch.visibility = View.VISIBLE
                    rvSearch.visibility = View.GONE
                } else {
                    gifSearch.visibility = View.VISIBLE
                    rvSearch.visibility = View.GONE
                }
                return true
            }
        })
    }
}