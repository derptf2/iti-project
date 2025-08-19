package com.example.githubrepotest2.recipeDetails

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.githubrepotest2.R
import com.example.githubrepotest2.dataManagement.data.listItems.Recipe
import com.example.githubrepotest2.dataManagement.model.Meal

class RecipeAdapter(
    private var recipes: List<Meal>,
    private val onItemClick: (Meal) -> Unit,
    private val onFavoriteClick: (Meal) -> Unit
) : RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder>() {

    inner class RecipeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val mealThumb: ImageView = itemView.findViewById(R.id.ivMealThumb)
        val mealName: TextView = itemView.findViewById(R.id.tvMealName)
        val imgFavorite: ImageView = itemView.findViewById(R.id.imgFavorite)
        val tag: TextView = itemView.findViewById(R.id.tvTag)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recipe, parent, false)
        return RecipeViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecipeViewHolder, position: Int) {
        val recipe = recipes[position]

        holder.mealName.text = recipe.mealName
        holder.tag.text = recipe.tags

        Glide.with(holder.itemView.context)
            .load(recipe.thumbnail)
            .into(holder.mealThumb)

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
    fun updateData(newMeals: List<Meal>) {
        recipes = newMeals
        notifyDataSetChanged()
    }
    override fun getItemCount(): Int = recipes.size
}

