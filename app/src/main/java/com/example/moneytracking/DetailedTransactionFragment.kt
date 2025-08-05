package com.example.moneytracking

import android.app.Dialog
import android.content.DialogInterface
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope // Added this import
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import kotlinx.coroutines.launch // Added this import

class DetailedTransactionFragment : DialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_detailed_transaction, container, false)

        val type = view.findViewById<TextView>(R.id.type)
        val category = view.findViewById<TextView>(R.id.category)
        val date = view.findViewById<TextView>(R.id.date)
        val amount = view.findViewById<TextView>(R.id.amount)
        val icon = view.findViewById<TextView>(R.id.icon)
        val description = view.findViewById<TextView>(R.id.description)


        // Retrieve data from arguments and set them
        val transaction = arguments?.getParcelable<Transaction>("transaction")
        transaction?.let {
            category.text = it.category_name.toString()
            date.text = it.transaction_date
            amount.text = "$${String.format("%.2f", it.amount)}" // Add "$" and format to 2 decimal places
            icon.text = it.icon
            description.text = it.description
            type.text = it.transaction_type
        }


        // Handle button clicks
        view.findViewById<LinearLayout>(R.id.delete_button).setOnClickListener {
            val transactionId = transaction?.transaction_id
            if (transactionId != null) {
                deleteTransaction(transactionId)
            } else {
                Toast.makeText(requireContext(), "Transaction ID is missing!", Toast.LENGTH_SHORT).show()
            }
        }


        view.findViewById<LinearLayout>(R.id.edit_button).setOnClickListener {
            val bundle = Bundle().apply {
                putParcelable("transaction", transaction)
            }

            // Log the values to ensure they're correct
            Log.d("DetailedTransactionFragment", "Bundle contains: $bundle")

            // Hide the navigation bar and navigate
            activity?.findViewById<View>(R.id.bottom_navigation)?.visibility = View.GONE
            dismiss()
            (activity as? MainActivity)?.findNavController(R.id.nav_host_fragment)?.navigate(R.id.editTransactionFragment, bundle)
        }



        // Close button
        view.findViewById<View>(R.id.close_button).setOnClickListener {
            dismiss() // Close the pop-up
        }

        // Set the dialog's window background to transparent
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        return view
    }

    // Added the deleteTransaction function here
    private fun deleteTransaction(transactionId: Int) {
        val apiService = RetrofitInstance.getInstance().create(TransactionService::class.java)

        lifecycleScope.launch { // Launch a coroutine
            try {
                val response = apiService.deleteTransaction(transactionId) // Call the Retrofit delete API
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Transaction deleted successfully!", Toast.LENGTH_SHORT).show()
                    dismiss() // Close the dialog
                    refreshFragment() // Refresh the current fragment after deletion
                } else {
                    Toast.makeText(requireContext(), "Failed to delete transaction", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "An error occurred: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Function to refresh the current fragment
    private fun refreshFragment() {
        val navController = activity?.findNavController(R.id.nav_host_fragment)
        navController?.run {
            val currentDestinationId = currentDestination?.id
            if (currentDestinationId != null) {
                navigate(currentDestinationId) // Reload the current fragment
            }
        }
    }

    companion object {
        fun newInstance(transaction: Transaction): DetailedTransactionFragment {
            val dialog = DetailedTransactionFragment()
            val args = Bundle()
            args.putParcelable("transaction", transaction)
            dialog.arguments = args
            return dialog
        }
    }
}
