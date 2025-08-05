package com.example.moneytracking

import android.app.DatePickerDialog
import android.icu.text.SimpleDateFormat
import android.icu.util.Calendar
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.button.MaterialButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Locale

class NewTransactionFragment : Fragment() {
    private lateinit var dateInput: EditText
    private lateinit var amountInput: EditText
    private lateinit var categorySpinner: Spinner
    private lateinit var noteInput: EditText
    private var categoryMap = mutableMapOf<String, Int>() // To map category names to IDs
    private var transactionType = "expense" // Default type is "expense"

    private var selectedDate: String = "" // Store dynamic date in "yyyy-MM-dd 00:00:00" format

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Retrieve transaction type from arguments
        arguments?.let {
            transactionType = NewTransactionFragmentArgs.fromBundle(it).transactionType
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_new_transaction, container, false)

        // Initialize views
        dateInput = view.findViewById(R.id.dateInput)
        amountInput = view.findViewById(R.id.amountInput)
        categorySpinner = view.findViewById(R.id.categorySpinner)
        noteInput = view.findViewById(R.id.noteInput)

        // Retrieve the buttons
        val incomeButton = view.findViewById<MaterialButton>(R.id.incomeButton)
        val expenseButton = view.findViewById<MaterialButton>(R.id.expenseButton)

        // Pre-select the button based on the transactionType
        if (transactionType == "income") {
            incomeButton.isChecked = true
        } else {
            expenseButton.isChecked = true
        }

        // Set onClick listeners for the buttons
        incomeButton.setOnClickListener {
            transactionType = "income"
            Log.d("TransactionType", "Transaction type set to: $transactionType")
        }

        expenseButton.setOnClickListener {
            transactionType = "expense"
            Log.d("TransactionType", "Transaction type set to: $transactionType")
        }

        // Fetch categories and populate the spinner
        fetchCategories()

        // Show the date picker dialog when the date input is clicked
        dateInput.setOnClickListener { showDatePickerDialog() }

        // Cancel button
        view.findViewById<View>(R.id.cancel_button).setOnClickListener {
            findNavController().navigateUp() // Navigate back to the previous fragment
        }

        // Save button (Post the dynamic data when clicked)
        view.findViewById<View>(R.id.save_button).setOnClickListener {
            postTransaction()  // Call the post function to send data when save button is clicked
        }

        return view
    }

    private fun fetchCategories() {
        val categoryService = RetrofitClient.getInstance().create(CategoryService::class.java)

        categoryService.getCategories().enqueue(object : Callback<List<Category>> {
            override fun onResponse(
                call: Call<List<Category>>,
                response: Response<List<Category>>
            ) {
                if (response.isSuccessful) {
                    val categories = response.body()
                    if (categories != null) {
                        // Prepare category names for the spinner
                        val categoryNames = mutableListOf("Select a category")
                        for (category in categories) {
                            categoryNames.add(category.category_name)
                            categoryMap[category.category_name] = category.category_id
                        }

                        // Setup the spinner
                        val adapter = ArrayAdapter(
                            requireContext(),
                            android.R.layout.simple_spinner_item,
                            categoryNames
                        )
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        categorySpinner.adapter = adapter
                    }
                } else {
                    Log.e("Fetch Categories", "Error: ${response.message()}")
                }
            }

            override fun onFailure(call: Call<List<Category>>, t: Throwable) {
                Log.e("Fetch Categories", "Failure: ${t.message}")
            }
        })
    }

    private fun postTransaction() {
        // Get the dynamic amount input by the user
        val amount = amountInput.text.toString().toDoubleOrNull() ?: 0.0
        if (amount <= 0.0) {
            Log.e("PostTransaction", "Invalid amount: $amount")
            return // Exit if the amount is invalid
        }

        // Get the selected category from the spinner
        val selectedCategoryName = categorySpinner.selectedItem.toString()
        if (selectedCategoryName == "Select a category") {
            Log.e("PostTransaction", "No category selected")
            return // Exit if no valid category is selected
        }

        val selectedCategoryId = categoryMap[selectedCategoryName] ?: 0

        // Get the dynamic description input by the user
        val description = noteInput.text.toString()

        // Use the dynamically selected date or default to today
        val transactionDate = selectedDate.ifEmpty {
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().time)
            "$today 00:00:00"
        }

        // Build the transaction object
        val transaction = Transaction(
            transaction_id = 0, // Assume 0 for new transaction
            user_id = 1,
            category_id = selectedCategoryId, // Dynamic category ID
            category_name = selectedCategoryName, // Dynamic category name
            amount = amount, // Dynamic amount input
            icon = "category_icon", // Static icon
            transaction_date = transactionDate, // Dynamic date
            transaction_type = transactionType, // Dynamic type
            description = description, // Dynamic description input
            created_at = transactionDate // Use the same date for created_at
        )

        // Post the transaction
        val transactionService = RetrofitClient.getInstance().create(TransactionService::class.java)
        transactionService.postTransaction(transaction).enqueue(object : Callback<Unit> {
            override fun onResponse(call: Call<Unit>, response: Response<Unit>) {
                if (response.isSuccessful) {
                    Log.d("PostTransaction", "Transaction posted successfully")
                    findNavController().navigateUp()
                } else {
                    Log.e("PostTransaction", "Error: ${response.message()}")
                }
            }

            override fun onFailure(call: Call<Unit>, t: Throwable) {
                Log.e("PostTransaction", "Failure: ${t.message}")
            }
        })
    }

    private fun showDatePickerDialog() {
        val calendar = Calendar.getInstance()
        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                // Format the selected date as "yyyy-MM-dd 00:00:00"
                val selectedDateRaw = Calendar.getInstance()
                selectedDateRaw.set(year, month, dayOfMonth)
                val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                selectedDate = "${formatter.format(selectedDateRaw.time)} 00:00:00"
                dateInput.setText(formatter.format(selectedDateRaw.time)) // Show only date in input
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePickerDialog.show()
    }
}
