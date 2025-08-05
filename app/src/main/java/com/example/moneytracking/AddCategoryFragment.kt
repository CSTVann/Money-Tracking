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
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.findNavController
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import android.widget.Toast
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory

class AddCategoryFragment : Fragment() {

    private lateinit var save_button: LinearLayout
    private lateinit var cancel_button: LinearLayout
    private lateinit var save_and_add_more_button: LinearLayout
    private lateinit var nameInput: EditText
    private lateinit var iconInput: EditText

    private var categoryType: String = "expense"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_add_category, container, false)

        save_button = view.findViewById(R.id.save_button)
        cancel_button = view.findViewById(R.id.cancel_button)
        save_and_add_more_button = view.findViewById(R.id.save_and_add_more_button)
        nameInput = view.findViewById(R.id.nameInput)
        iconInput = view.findViewById(R.id.iconInput)

        val toggleGroup = view.findViewById<MaterialButtonToggleGroup>(R.id.toggleGroup)
        val expenseButton = view.findViewById<MaterialButton>(R.id.expenseButton)
        val incomeButton = view.findViewById<MaterialButton>(R.id.incomeButton)

        val selectedColor = ContextCompat.getColor(requireContext(), R.color.md_theme_secondaryContainer)
        val unselectedColor = ContextCompat.getColor(requireContext(), R.color.md_theme_background)


        val listener = MaterialButtonToggleGroup.OnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                when (checkedId) {
                    R.id.expenseButton -> {
                        categoryType = "expense" // Update to "expense" when Expense is clicked
                        expenseButton.setBackgroundColor(selectedColor)
                        incomeButton.setBackgroundColor(unselectedColor)
                        Log.d("AddCategoryFragment", "Expense selected")
                    }
                    R.id.incomeButton -> {
                        categoryType = "income" // Update to "income" when Income is clicked
                        incomeButton.setBackgroundColor(selectedColor)
                        expenseButton.setBackgroundColor(unselectedColor)
                        Log.d("AddCategoryFragment", "Income selected")
                    }
                }
            }
        }

        toggleGroup.clearOnButtonCheckedListeners()
        toggleGroup.addOnButtonCheckedListener(listener)

        save_button.setOnClickListener {
            if (validateInputs()) {
                createCategory(nameInput.text.toString(), iconInput.text.toString(), categoryType) {
                    findNavController().navigateUp()
                }
            }
        }

        save_and_add_more_button.setOnClickListener {
            if (validateInputs()) {
                createCategory(nameInput.text.toString(), iconInput.text.toString(), categoryType) {
                    nameInput.text.clear()
                    iconInput.text.clear()
                }
            }
        }

        cancel_button.setOnClickListener {
            findNavController().navigateUp()
        }

        return view
    }

    private fun validateInputs(): Boolean {
        val isInputNameEmpty = nameInput.text.toString().isEmpty()
        val isInputIconEmpty = iconInput.text.toString().isEmpty()
        val shakeAnimation = AnimationUtils.loadAnimation(requireContext(), R.anim.shake)

        if (isInputNameEmpty) {
            nameInput.setBackgroundResource(R.drawable.long_input_rectangle_red)
            nameInput.startAnimation(shakeAnimation)
        } else {
            nameInput.setBackgroundResource(R.drawable.long_input_rectangle)
        }

        if (isInputIconEmpty) {
            iconInput.setBackgroundResource(R.drawable.long_input_rectangle_red)
            iconInput.startAnimation(shakeAnimation)
        } else {
            iconInput.setBackgroundResource(R.drawable.long_input_rectangle)
        }

        return !isInputNameEmpty && !isInputIconEmpty
    }

    private fun createCategory(name: String, icon: String, categoryType: String, onSuccess: () -> Unit) {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://f074-2a09-bac1-3ca0-00-17-334.ngrok-free.app/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val service = retrofit.create(CategoryService::class.java)

        val category = Category(
            category_id = 0, // Will be auto-generated by the server
            user_id = 1, // Replace with the actual logged-in user ID
            icon = icon,
            category_name = name,
            category_type = categoryType, // Use the dynamic categoryType
            created_at = "" // Will be set by the server
        )

        service.createCategory(category).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Category created successfully", Toast.LENGTH_SHORT).show()
                    onSuccess()
                } else {
                    Toast.makeText(requireContext(), "Failed to create category", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                Toast.makeText(requireContext(), "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

}
