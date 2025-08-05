package com.example.moneytracking

import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.findNavController
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.DELETE
import retrofit2.http.Query
import retrofit2.Response
import androidx.lifecycle.lifecycleScope


// Retrofit API interface
interface ApiService {
    @DELETE("categories.php")
    suspend fun deleteCategory(@Query("id") categoryId: Int): Response<Void>
}

class EditCategoryFragment : Fragment() {

    private lateinit var save_button: LinearLayout
    private lateinit var cancel_button: LinearLayout
//    private lateinit var save_and_add_more_button: LinearLayout
    private lateinit var nameInput: EditText
    private lateinit var iconInput: EditText
    private lateinit var delete_button: LinearLayout

    var categoryName: String? = null
    var categoryIcon: String? = null

    // Retrofit Setup
    private val apiService: ApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://f074-2a09-bac1-3ca0-00-17-334.ngrok-free.app/")  // Update with the actual base URL
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        retrofit.create(ApiService::class.java)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_edit_category, container, false)

        // Initialize views
        save_button = view.findViewById(R.id.save_button)
        cancel_button = view.findViewById(R.id.cancel_button)
//        save_and_add_more_button = view.findViewById(R.id.save_and_add_more_button)
        nameInput = view.findViewById(R.id.nameInput)
        iconInput = view.findViewById(R.id.iconInput)
        delete_button = view.findViewById(R.id.delete_button)

        val category = arguments?.getParcelable<Category>("category")
        category?.let {
            categoryName = it.category_name
            categoryIcon = it.icon
        }

        // Set the text of the EditTexts
        nameInput.setText(categoryName)
        iconInput.setText(String.format("%s", categoryIcon))

        // Delete Button Click Listener
        delete_button.setOnClickListener {
            category?.let {
                deleteCategory(it.category_id)
            }
        }

        // Save Button
        save_button.setOnClickListener {
            val updatedName = nameInput.text.toString()
            val updatedIcon = iconInput.text.toString()

            // Validate inputs
            if (updatedName.isEmpty() || updatedIcon.isEmpty()) {
                val shakeAnimation = AnimationUtils.loadAnimation(requireContext(), R.anim.shake)

                if (updatedName.isEmpty()) {
                    nameInput.setBackgroundResource(R.drawable.long_input_rectangle_red)
                    nameInput.startAnimation(shakeAnimation)
                } else {
                    nameInput.setBackgroundResource(R.drawable.long_input_rectangle)
                }

                if (updatedIcon.isEmpty()) {
                    iconInput.setBackgroundResource(R.drawable.long_input_rectangle_red)
                    iconInput.startAnimation(shakeAnimation)
                } else {
                    iconInput.setBackgroundResource(R.drawable.long_input_rectangle)
                }
                return@setOnClickListener
            }

            // Retrieve categoryId and update the category
            val categoryId = arguments?.getParcelable<Category>("category")?.category_id
            if (categoryId != null) {
                val updatedCategory = mapOf(
                    "icon" to updatedIcon,
                    "category_name" to updatedName
                )
                updateCategory(categoryId, updatedCategory) // Call your Retrofit update function
            } else {
                Toast.makeText(requireContext(), "Category ID is missing!", Toast.LENGTH_SHORT).show()
            }
        }


        // Cancel Button
        cancel_button.setOnClickListener {
            findNavController().navigateUp()
        }

        return view
    }
    private fun updateCategory(categoryId: Int, updatedCategory: Map<String, String>) {
        val CategoryService = RetrofitInstance.getInstance().create(CategoryService::class.java)

        lifecycleScope.launch {
            try {
                Log.d("UpdateCategory", "Updating category with ID: $categoryId")
                val response = CategoryService.updateCategory(categoryId, updatedCategory)
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Category updated successfully!", Toast.LENGTH_SHORT).show()
                    findNavController().navigateUp()
                } else {
                    Log.e("UpdateCategory", "Failed: ${response.errorBody()?.string()}")
                    Toast.makeText(requireContext(), "Failed to update category", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e("UpdateCategory", "Error: ${e.message}")
                Toast.makeText(requireContext(), "An error occurred: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }




    // Delete category function
    private fun deleteCategory(categoryId: Int) {
        // Confirmation dialog before deleting
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Delete Category")
        builder.setMessage("Are you sure you want to delete this category?")
        builder.setPositiveButton("Yes") { _, _ ->
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val response = apiService.deleteCategory(categoryId)
                    if (response.isSuccessful) {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(requireContext(), "Category deleted", Toast.LENGTH_SHORT).show()
                            findNavController().navigateUp()  // Navigate back to the previous screen
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(requireContext(), "Failed to delete category", Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (e: Exception) {
                    // Handle network error or any exception
                    withContext(Dispatchers.Main) {
                        Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
        builder.setNegativeButton("No", null)
        builder.show()
    }
}
