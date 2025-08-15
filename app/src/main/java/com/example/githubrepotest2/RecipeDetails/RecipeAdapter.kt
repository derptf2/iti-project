package com.example.githubrepotest2.RecipeDetails

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.githubrepotest2.R
import com.example.githubrepotest2.dataManagement.data.listItems.Recipe

class RecipeAdapter(
    private val recipes: MutableList<Recipe>,
    private val onItemClick: (Recipe) -> Unit,
    private val onFavoriteClick: (Recipe) -> Unit
) : RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder>() {

    inner class RecipeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageRecipe: ImageView = itemView.findViewById(R.id.imageRecipe)
        val tvRecipeName: TextView = itemView.findViewById(R.id.tvRecipeName)
        val tvRecipeDescription: TextView = itemView.findViewById(R.id.tvRecipeDescription)
        val imgFavorite: ImageView = itemView.findViewById(R.id.imgFavorite)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recipe, parent, false)
        return RecipeViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecipeViewHolder, position: Int) {
        val recipe = recipes[position]

        holder.tvRecipeName.text = recipe.name
        holder.tvRecipeDescription.text = recipe.description

        Glide.with(holder.itemView.context)
            .load(recipe.imageUrl)
            .into(holder.imageRecipe)

        if (recipe.isFavorite) {
            holder.imgFavorite.setImageResource(R.drawable.ic_favorite_filled)
        } else {
            holder.imgFavorite.setImageResource(R.drawable.ic_favorite)
        }

        holder.itemView.setOnClickListener {
            onItemClick(recipe)
        }

        holder.imgFavorite.setOnClickListener {
            recipe.isFavorite = !recipe.isFavorite
            notifyItemChanged(position)
            onFavoriteClick(recipe)
        }
    }

    override fun getItemCount(): Int = recipes.size
}

