package com.example.githubrepotest2.Fragments.homeFragment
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

class HomeAdapter(
    private var meals: List<Meal>,
    private val onFavoriteClick: (Meal) -> Unit,
    private val onItemClick: (Meal) -> Unit
) : RecyclerView.Adapter<HomeAdapter.MealViewHolder>() {

    inner class MealViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val mealThumb: ImageView = itemView.findViewById(R.id.ivMealThumb)
        val mealName: TextView = itemView.findViewById(R.id.tvMealName)
        val favoriteIcon: ImageView = itemView.findViewById(R.id.imgFavorite)
        val tag: TextView = itemView.findViewById(R.id.tvTag)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MealViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recipe, parent, false)
        return MealViewHolder(view)
    }

    override fun onBindViewHolder(holder: MealViewHolder, position: Int) {
        val meal = meals[position]

        // Load recipe image
        Glide.with(holder.itemView.context)
            .load(meal.thumbnail)
            .centerCrop()
            .into(holder.mealThumb)

        // Set recipe name
        holder.mealName.text = meal.mealName
        holder.tag.text = meal.tags

        // Update favorite icon
        updateFavoriteIcon(holder, meal)


        holder.favoriteIcon.setOnClickListener {
            meal.isFavorite = !meal.isFavorite  // Toggle state
            updateFavoriteIcon(holder, meal)
            onFavoriteClick(meal)
        }

        holder.itemView.setOnClickListener {
            onItemClick(meal)
        }
    }

    private fun updateFavoriteIcon(holder: MealViewHolder, meal: Meal) {
        val iconRes = if (meal.isFavorite) {
            R.drawable.ic_favorite_filled
        } else {
            R.drawable.ic_favorite
        }
        holder.favoriteIcon.setImageResource(iconRes)
    }


    override fun getItemCount(): Int = meals.size

    fun updateData(newMeals: List<Meal>) {
        meals = newMeals
        notifyDataSetChanged()
    }

}