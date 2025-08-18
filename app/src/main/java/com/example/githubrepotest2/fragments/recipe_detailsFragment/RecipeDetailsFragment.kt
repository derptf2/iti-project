package com.example.githubrepotest2.fragments.recipe_detailsFragment

import android.os.Bundle
import android.view.View
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.example.githubrepotest2.R

class RecipeDetailsFragment : Fragment(R.layout.fragment_details) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val mealImageView: ImageView = view.findViewById(R.id.imageDetails)
        val mealTitleView: TextView = view.findViewById(R.id.recipeTitle)
        val mealCategoryView: TextView = view.findViewById(R.id.tvMealCategory)
        val mealAreaView: TextView = view.findViewById(R.id.tvMealArea)
        val mealInstructionsView: TextView = view.findViewById(R.id.tvInstructions)
        val expandText: TextView = view.findViewById(R.id.tvExpand)
        val webView: WebView = view.findViewById(R.id.webViewDetails)
        val backButton: ImageButton = view.findViewById(R.id.btnBack)
        val favButton: ImageButton = view.findViewById(R.id.btnFavorite)
        val args: RecipeDetailsFragmentArgs by navArgs()
        var isFavorite = args.mealFavorite


        // عرض البيانات
        mealTitleView.text = args.mealName
        mealCategoryView.text = "Category: ${args.mealCategory}"
        mealAreaView.text = "Area: ${args.mealArea}"
        mealInstructionsView.text = args.mealInstructions
        val mealId = args.mealId
        val mealName = args.mealName

        // إعداد الفيديو
        args.mealVideo.takeIf { it?.isNotEmpty() == true }?.let { url ->
            val embedUrl = url.replace("watch?v=", "embed/")
            webView.webViewClient = WebViewClient()
            val webSettings: WebSettings = webView.settings
            webSettings.javaScriptEnabled = true

            val videoEmbed = """
                <html>
                    <body style="margin:0;padding:0;">
                        <iframe width="100%" height="100%" 
                            src="$embedUrl?autoplay=0" 
                            frameborder="0" allowfullscreen>
                        </iframe>
                    </body>
                </html>
            """
            webView.loadData(videoEmbed, "text/html", "utf-8")
        }

        Glide.with(requireContext())
            .load(args.mealThumb)
            .into(mealImageView)

        // زرار رجوع
        backButton.setOnClickListener { findNavController().navigateUp() }

        // Favorite toggle
        fun updateFavoriteIcon() {
            val iconRes = if (isFavorite)
                R.drawable.ic_favorite_filled
            else
                R.drawable.ic_favorite
            favButton.setImageResource(iconRes)
        }
        updateFavoriteIcon()

        favButton.setOnClickListener {

        }

        // Show more / Show less للـ instructions
        var isExpanded = false
        expandText.setOnClickListener {
            if (isExpanded) {
                mealInstructionsView.maxLines = 3
                expandText.text = getString(R.string.show_more)
                isExpanded = false
            } else {
                mealInstructionsView.maxLines = Int.MAX_VALUE
                expandText.text = getString(R.string.show_less)
                isExpanded = true
            }
        }
    }
}
