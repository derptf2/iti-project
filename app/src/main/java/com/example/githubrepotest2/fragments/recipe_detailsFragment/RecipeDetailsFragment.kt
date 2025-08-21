package com.example.githubrepotest2.fragments.recipe_detailsFragment

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebViewClient
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.example.githubrepotest2.R
import com.example.githubrepotest2.dataManagement.AppDatabase
import com.example.githubrepotest2.dataManagement.model.Meal
import com.example.githubrepotest2.dataManagement.repo.FavouriteRepo
import com.example.githubrepotest2.dataManagement.repo.MealRepository
import com.example.githubrepotest2.dataManagement.data.Api
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView

class RecipeDetailsFragment : Fragment() {

    private val args: RecipeDetailsFragmentArgs by navArgs()

    private val viewModel: RecipeDetailsViewModel by viewModels {
        val context = requireContext()
        val db = AppDatabase.getDatabase(context)
        val favRepo = FavouriteRepo(db.favoriteDao(), db.mealDao())
        val mealRepo = MealRepository(Api)
        RecipeDetailsViewModelFactory(favRepo, mealRepo)
    }

    private lateinit var imageDetails: ImageView
    private lateinit var recipeTitle: TextView
    private lateinit var tvMealCategory: TextView
    private lateinit var tvMealArea: TextView
    private lateinit var ratingBar: RatingBar
    private lateinit var tvInstructions: TextView
    private lateinit var tvExpand: TextView
    private lateinit var tvIngredients: TextView
    private lateinit var tvExpand2: TextView
    private lateinit var youtubePlayerView: YouTubePlayerView
    private lateinit var webViewDetails: android.webkit.WebView
    private lateinit var btnFavorite: ImageButton

    private var isExpanded = false
    private var isExpanded2 = false
    private var currentMeal: Meal? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_details, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        imageDetails = view.findViewById(R.id.imageDetails)
        recipeTitle = view.findViewById(R.id.recipeTitle)
        tvMealCategory = view.findViewById(R.id.tvMealCategory)
        tvMealArea = view.findViewById(R.id.tvMealArea)
        ratingBar = view.findViewById(R.id.ratingBar)
        tvInstructions = view.findViewById(R.id.tvInstructions)
        tvExpand = view.findViewById(R.id.tvExpand)
        tvIngredients = view.findViewById(R.id.tvIngredients)
        tvExpand2 = view.findViewById(R.id.tvExpand2)
        youtubePlayerView = view.findViewById(R.id.youtubePlayerView)
        webViewDetails = view.findViewById(R.id.webViewDetails)
        btnFavorite = view.findViewById(R.id.btnFavorite)

        lifecycle.addObserver(youtubePlayerView)

        val mealId = args.mealId
        viewModel.getMealById(mealId)

        viewModel.meal.observe(viewLifecycleOwner, Observer { meal ->
            meal?.let {
                currentMeal = it
                bindMealDetails(it)
                // Update favorite icon when meal data is loaded
                viewModel.userFavorites.value?.let { favorites ->
                    val isFav = favorites.any { fav -> fav.idMeal == it.idMeal }
                    updateFavoriteIcon(isFav)
                }
            }

        })

        viewModel.userFavorites.observe(viewLifecycleOwner, Observer { favorites ->
            val isFav = favorites?.any { it.idMeal == currentMeal?.idMeal } ?: false
            updateFavoriteIcon(isFav)
        })

        btnFavorite.setOnClickListener {
            currentMeal?.let { meal ->
                getCurrentUserEmail()?.let { email ->
                    viewModel.toggleFavorite(meal, email)
                }
            }
        }

        // زرار Show More/Show Less بتاع Instructions
        tvExpand.setOnClickListener {
            isExpanded = !isExpanded
            tvInstructions.maxLines = if (isExpanded) Int.MAX_VALUE else 2
            tvExpand.text =
                if (isExpanded)
                    getString(R.string.show_less)
                else
                    getString(R.string.show_more)
        }

        // زرار Show More/Show Less بتاع الـ Ingredients
        tvExpand2.setOnClickListener {
            isExpanded2 = !isExpanded2
            tvIngredients.maxLines = if (isExpanded2) Int.MAX_VALUE else 2
            tvExpand2.text =
                if (isExpanded2)
                    getString(R.string.show_less)
                else
                    getString(R.string.show_more)
        }
    }

    private fun bindMealDetails(meal: Meal) {
        recipeTitle.text = meal.mealName ?: ""
        tvMealCategory.text = "Category: ${meal.category ?: ""}"
        tvMealArea.text = "Area: ${meal.area ?: ""}"
        tvInstructions.text = meal.instructions ?: ""

        Glide.with(requireContext())
            .load(meal.thumbnail)
            .into(imageDetails)

        val ingredients = meal.getFormattedIngredients()
            .joinToString("\n") { "• $it" }

        tvIngredients.text = ingredients

        meal.youtube?.let { url ->
            try {
                val videoId = url.substringAfter("v=")

                youtubePlayerView.visibility = View.VISIBLE
                webViewDetails.visibility = View.GONE

                youtubePlayerView.addYouTubePlayerListener(object : AbstractYouTubePlayerListener() {
                    override fun onReady(youTubePlayer: YouTubePlayer) {
                        youTubePlayer.cueVideo(videoId, 0f)
                    }
                })
            } catch (e: Exception) {
                youtubePlayerView.visibility = View.GONE
                webViewDetails.visibility = View.VISIBLE

                webViewDetails.settings.javaScriptEnabled = true
                webViewDetails.webViewClient = WebViewClient()
                webViewDetails.loadUrl(url)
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

    private fun updateFavoriteIcon(isFavorite: Boolean) {
        btnFavorite.setImageResource(
            if (isFavorite)
                R.drawable.ic_favorite_filled
            else
                R.drawable.ic_favorite
        )
    }
}
