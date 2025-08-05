package com.example.moneytracking

import android.app.DatePickerDialog
import android.graphics.Typeface
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.util.Calendar

class EditTransactionFragment : Fragment() {

    private lateinit var save_button: LinearLayout
    private lateinit var cancel_button: LinearLayout
    private lateinit var noteInput: EditText
    private lateinit var amountInput: EditText
    private lateinit var dateInput: EditText // For transaction date

    var transactionDescription: String? = null
    var transactionAmount: Double? = null
    var transactionDate: String? = null // Transaction date

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_edit_transaction, container, false)

        save_button = view.findViewById(R.id.save_button)
        cancel_button = view.findViewById(R.id.cancel_button)
        noteInput = view.findViewById(R.id.noteInput)
        amountInput = view.findViewById(R.id.amountInput)
        dateInput = view.findViewById(R.id.dateInput) // Initialize date input

        val transaction = arguments?.getParcelable<Transaction>("transaction")
        transaction?.let {
            transactionDescription = it.description
            transactionAmount = it.amount
            transactionDate = it.transaction_date // Load transaction date
        }

        noteInput.setText(transactionDescription)
        amountInput.setText(transactionAmount?.toString() ?: "") // Set amount as a string
        dateInput.setText(transactionDate ?: "") // Set date as a string

        // Date Picker Listener
        dateInput.setOnClickListener {
            showDatePickerDialog()
        }

        // Save Button
        save_button.setOnClickListener {
            val updatedDescription = noteInput.text.toString()
            val updatedAmountText = amountInput.text.toString()
            val updatedDate = dateInput.text.toString()

            // Validate inputs
            if (updatedDescription.isEmpty() || updatedAmountText.isEmpty() || updatedDate.isEmpty()) {
                val shakeAnimation = AnimationUtils.loadAnimation(requireContext(), R.anim.shake)

                if (updatedDescription.isEmpty()) {
                    noteInput.setBackgroundResource(R.drawable.long_input_rectangle_red)
                    noteInput.startAnimation(shakeAnimation)
                } else {
                    noteInput.setBackgroundResource(R.drawable.long_input_rectangle)
                }

                if (updatedAmountText.isEmpty()) {
                    amountInput.setBackgroundResource(R.drawable.long_input_rectangle_red)
                    amountInput.startAnimation(shakeAnimation)
                } else {
                    amountInput.setBackgroundResource(R.drawable.long_input_rectangle)
                }

                if (updatedDate.isEmpty()) {
                    dateInput.setBackgroundResource(R.drawable.long_input_rectangle_red)
                    dateInput.startAnimation(shakeAnimation)
                } else {
                    dateInput.setBackgroundResource(R.drawable.long_input_rectangle)
                }

                return@setOnClickListener
            }

            // Convert amount to Double
            val updatedAmount = updatedAmountText.toDoubleOrNull()
            if (updatedAmount == null) {
                Toast.makeText(requireContext(), "Invalid amount entered!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val transactionId = transaction?.transaction_id
            if (transactionId != null) {
                val updatedTransaction = mapOf(
                    "description" to updatedDescription,
                    "amount" to updatedAmount.toString(), // Send amount as a string
                    "transaction_date" to updatedDate // Include date in the update
                )
                updateTransaction(transactionId, updatedTransaction)
            } else {
                Toast.makeText(requireContext(), "Transaction ID is missing!", Toast.LENGTH_SHORT).show()
            }
        }

        // Cancel Button
        cancel_button.setOnClickListener {
            findNavController().navigateUp()
        }

        return view
    }

    private fun showDatePickerDialog() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, selectedYear, selectedMonth, selectedDay ->
                // Format the selected date as YYYY-MM-DD
                val formattedDate = String.format("%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay)
                dateInput.setText(formattedDate)
            },
            year, month, day
        )
        datePickerDialog.show()
    }

    private fun updateTransaction(transactionId: Int, updatedTransaction: Map<String, String>) {
        val TransactionService = RetrofitInstance.getInstance().create(TransactionService::class.java)

        lifecycleScope.launch {
            try {
                Log.d("updateTransaction", "Updating transaction with ID: $transactionId")
                val response = TransactionService.updateTransaction(transactionId, updatedTransaction)
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Transaction updated successfully!", Toast.LENGTH_SHORT).show()
                    findNavController().navigateUp()
                } else {
                    Log.e("updateTransaction", "Failed with code: ${response.code()}, body: ${response.errorBody()?.string()}")
                    Toast.makeText(requireContext(), "Failed to update transaction", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e("updateTransaction", "Error: ${e.message}")
                Toast.makeText(requireContext(), "An error occurred: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
