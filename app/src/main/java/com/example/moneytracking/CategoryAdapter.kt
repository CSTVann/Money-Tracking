package com.example.moneytracking

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import androidx.recyclerview.widget.RecyclerView

class CategoryAdapter(private val categories: List<Category>) :
    RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder>() {

    class CategoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val name: TextView = itemView.findViewById(R.id.categoryName)
        val icon: TextView = itemView.findViewById(R.id.categoryIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_category, parent, false)
        return CategoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        val category = categories[position]

        // No need for null safety here since category_name is non-nullable
        holder.name.text = category.category_name
        holder.icon.text = category.icon ?: "No Icon"

        holder.itemView.setOnClickListener {
            Log.d("CategoryAdapter", "Name clicked at position: $position")

            val bundle = Bundle().apply {
                putParcelable("category", category) // Pass the Category object
            }

            holder.itemView.findNavController().navigate(
                R.id.action_categoriesFragment_to_editCategoryFragment,
                bundle
            )
        }
    }

    override fun getItemCount(): Int = categories.size
}
