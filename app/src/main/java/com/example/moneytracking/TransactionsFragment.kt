package com.example.moneytracking

import android.graphics.Typeface
import android.icu.text.SimpleDateFormat
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointForward
import com.google.android.material.datepicker.MaterialDatePicker
import java.util.Date
import java.util.Locale
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [TransactionsFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class TransactionsFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null
    private lateinit var clearAllButton: LinearLayout
    private lateinit var dateButton: View
    private lateinit var dateRangeText: TextView
    private lateinit var sortButton: LinearLayout
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TransactionAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_transactions, container, false)

//        val transactions = listOf(
//            Transaction("Clothes", "Tuesday, 30 Dec 2024", "-$9.99", "\uD83D\uDC54", "Shirt", "Expense"),
//            Transaction("Drink", "Tuesday, 30 Dec 2024", "-$5.00", "\uD83C\uDF79", "Milk Tea", "Expense"),
//            Transaction("Groceries", "Monday, 29 Dec 2024", "-$15.25", "\uD83C\uDF6F", "Fruits and Vegetables", "Expense"),
//            Transaction("Books", "Sunday, 28 Dec 2024", "-$12.99", "\uD83D\uDCDA", "The Alchemist", "Expense"),
//            Transaction("Electronics", "Saturday, 27 Dec 2024", "-$199.99", "\uD83D\uDCBB", "Smartphone", "Expense"),
//            Transaction("Movie Tickets", "Friday, 26 Dec 2024", "-$25.00", "\uD83C\uDFAC", "Avengers: Endgame", "Expense"),
//            Transaction("Taxi", "Thursday, 25 Dec 2024", "-$10.50", "\uD83D\uDE96", "To the airport", "Expense"),
//            Transaction("Coffee", "Wednesday, 24 Dec 2024", "-$3.99", "\u2615", "Latte", "Expense"),
//            Transaction("Fast Food", "Tuesday, 23 Dec 2024", "-$8.49", "\uD83C\uDF54", "Burger and Fries", "Expense"),
//            Transaction("Gym Membership", "Monday, 22 Dec 2024", "-$30.00", "\uD83E\uDD38", "Monthly fee", "Expense"),
//            Transaction("Gifts", "Sunday, 21 Dec 2024", "-$50.00", "\uD83C\uDF81", "Birthday present", "Expense"),
//            Transaction("Travel", "Saturday, 20 Dec 2024", "-$300.00", "\uD83D\uDEEB", "Flight ticket", "Expense"),
//            Transaction("Rent", "Friday, 19 Dec 2024", "-$1200.00", "\uD83C\uDFE0", "Monthly payment", "Expense"),
//            Transaction("Utilities", "Thursday, 18 Dec 2024", "-$150.00", "\u26A1", "Electricity and water", "Expense"),
//            Transaction("Music Subscription", "Wednesday, 17 Dec 2024", "-$9.99", "\uD83C\uDFA7", "Monthly fee", "Expense"),
//            Transaction("Donation", "Tuesday, 16 Dec 2024", "-$20.00", "\uD83D\uDE4F", "Charity", "Expense"),
//            Transaction("Stationery", "Monday, 15 Dec 2024", "-$6.75", "\uD83D\uDCC4", "Pens and paper", "Expense"),
//            Transaction("Snacks", "Sunday, 14 Dec 2024", "-$2.50", "\uD83C\uDF6A", "Chips", "Expense"),
//            Transaction("Insurance", "Saturday, 13 Dec 2024", "-$100.00", "\uD83D\uDCB3", "Monthly payment", "Expense"),
//            Transaction("Bike Repair", "Friday, 12 Dec 2024", "-$25.00", "\uD83D\uDEB2", "Flat tire", "Expense"),
//        )


        clearAllButton = view.findViewById(R.id.clear_all_button)
        dateButton = view.findViewById(R.id.date_button)
        dateRangeText = view.findViewById(R.id.date_range_text)
        sortButton = view.findViewById(R.id.sort_button)

        recyclerView = view.findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(context)

        val retrofit = Retrofit.Builder()
            .baseUrl("https://f074-2a09-bac1-3ca0-00-17-334.ngrok-free.app/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val service = retrofit.create(TransactionService::class.java)
        val call = service.gettransaction()

        call.enqueue(object : Callback<List<Transaction>> {
            override fun onResponse(call: Call<List<Transaction>>, response: Response<List<Transaction>>) {
                if (response.isSuccessful) {
                    val transactionList = response.body()!! // Ensure the API response is not null
                    val adapter = TransactionAdapter(transactionList) // Pass the fetched transaction list
                    recyclerView.adapter = adapter // Set the adapter to the RecyclerView
                } else {
                    // Handle API error response
                    Log.e("API Error", "Response code: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<List<Transaction>>, t: Throwable) {
                t.printStackTrace() // Log the error
            }
        })



        // Setup sort button
        val sortButton = view.findViewById<LinearLayout>(R.id.sort_button)
        sortButton.setOnClickListener {
            // Create a PopupMenu
            val popupMenu = PopupMenu(requireContext(), sortButton)

            // Inflate menu items from string-array
            val sortOptions = resources.getStringArray(R.array.sort_options)
            for (i in sortOptions.indices) {
                popupMenu.menu.add(0, i, i, sortOptions[i])
            }

            // Set click listener for menu items
            popupMenu.setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    0 -> sortByDateLatest() // Date (Latest)
                    1 -> sortByDateOldest() // Date (Oldest)
                    2 -> sortByAmountHighest() // Amount (Highest)
                    3 -> sortByAmountLowest() // Amount (Lowest)
                    4 -> sortByCategoryNameAZ() // Category Name (A-Z)
                    5 -> sortByCategoryNameZA() // Category Name (Z-A)
                    6 -> resetSort() // Reset
                }
                true
            }

            // Show the PopupMenu
            popupMenu.show()
        }

        // Setup clear all button
//        clearAllButton.setOnClickListener {
//            clearAllFilters(recyclerView, transactions)
//            Toast.makeText(requireContext(), "All filters cleared", Toast.LENGTH_SHORT).show()
//        }



            // Setup date range button
        val dateButton: View = view.findViewById(R.id.date_button)
        val dateRangeText: TextView = view.findViewById(R.id.date_range_text)

        dateButton.setOnClickListener {
            // Create Date Range Picker
            val builder = MaterialDatePicker.Builder.dateRangePicker()
            builder.setTitleText("Select Date Range")

            val constraintsBuilder = CalendarConstraints.Builder()
            constraintsBuilder.setValidator(DateValidatorPointForward.now())
            builder.setCalendarConstraints(constraintsBuilder.build())

            val datePicker = builder.build()

            // Show the date picker
            datePicker.show(parentFragmentManager, "DATE_PICKER")

            // Handle positive button (OK) click
            datePicker.addOnPositiveButtonClickListener { selection ->
                val dateRange = selection as androidx.core.util.Pair<Long, Long>
                if (dateRange != null) {
                    val sdf = SimpleDateFormat("dd MMM yy", Locale.getDefault())
                    val startDate = sdf.format(Date(dateRange.first))
                    val endDate = sdf.format(Date(dateRange.second))

                    // Update the TextView with the selected date range
                    dateRangeText.text = String.format("%s - %s", startDate, endDate)

                    // Update the appearance of the date button
                    dateButton.findViewById<TextView>(R.id.date_range_text)?.apply {
                        setTextColor(ContextCompat.getColor(requireContext(), R.color.md_theme_onPrimary))
                    }
                    dateButton.findViewById<ImageView>(R.id.calendar_icon)?.apply {
                        setColorFilter(ContextCompat.getColor(requireContext(), R.color.md_theme_onPrimary))
                    }
                    dateButton.apply {
                        setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.md_theme_primary))
                        background = ContextCompat.getDrawable(requireContext(), R.drawable.secondary_sort_button_background)
                    }
                    showClearAllButton()
                }
            }

//            // Add a negative button for clearing the date range
//            datePicker.addOnNegativeButtonClickListener {
//                // Clear the selected date range
//                dateRangeText.text = "Select Date Range"
//
//                // Update the appearance of the date button
//                dateButton.findViewById<TextView>(R.id.date_range_text)?.apply {
//                    setTextColor(ContextCompat.getColor(requireContext(), R.color.md_theme_onSecondaryContainer))
//                }
//
//                // Reset the appearance of the date button
//                dateButton.apply {
//                    setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.md_theme_secondaryContainer))
//                    background = ContextCompat.getDrawable(requireContext(), R.drawable.primary_sort_button_background)
//                }
//            }
        }


        // Setup filter button
        val toggleGroup = view.findViewById<MaterialButtonToggleGroup>(R.id.toggleGroup)
        val expenseButton = view.findViewById<MaterialButton>(R.id.expenseButton)
        val incomeButton = view.findViewById<MaterialButton>(R.id.incomeButton)

        val customFont = resources.getFont(R.font.abhaya_libre_family)

        toggleGroup.addOnButtonCheckedListener { group, checkedId, isChecked ->
            when (checkedId) {
                R.id.expenseButton -> {
                    if (isChecked) {
                        expenseButton.setBackgroundColor(resources.getColor(R.color.md_theme_secondaryContainer)) // selected color
                        expenseButton.setTypeface(customFont, Typeface.BOLD) // bold text
                        incomeButton.setBackgroundColor(resources.getColor(R.color.md_theme_background)) // unselected color
                        incomeButton.setTypeface(customFont, Typeface.NORMAL) // normal text
                    }
                }
                R.id.incomeButton -> {
                    if (isChecked) {
                        incomeButton.setBackgroundColor(resources.getColor(R.color.md_theme_secondaryContainer)) // selected color
                        incomeButton.setTypeface(customFont, Typeface.BOLD) // bold text
                        expenseButton.setBackgroundColor(resources.getColor(R.color.md_theme_background)) // unselected color
                        expenseButton.setTypeface(customFont, Typeface.NORMAL) // normal text
                    }
                }
            }
        }

        // Add Expense button
        val addExpenseButton: LinearLayout = view.findViewById(R.id.expense_button)
        addExpenseButton.setOnClickListener {
            activity?.findViewById<View>(R.id.bottom_navigation)?.visibility = View.GONE
            val action = HomeFragmentDirections.actionHomeFragmentToNewTransactionFragment("expense")
            findNavController().navigate(action)
        }

        // Add Income button
        val addIncomeButton: LinearLayout = view.findViewById(R.id.income_button)
        addIncomeButton.setOnClickListener {
            activity?.findViewById<View>(R.id.bottom_navigation)?.visibility = View.GONE
            val action = HomeFragmentDirections.actionHomeFragmentToNewTransactionFragment("income")
            findNavController().navigate(action)
        }

        return view
        // Inflate the layout for this fragment
//        return inflater.inflate(R.layout.fragment_transactions, container, false)
    }

    override fun onResume() {
        super.onResume()
        // Show the navigation bar
        activity?.findViewById<View>(R.id.bottom_navigation)?.visibility = View.VISIBLE
    }

    // In TransactionsFragment.kt

    // Add a method to clear all filters
    private fun clearAllFilters(recyclerView: RecyclerView, transactions: List<Transaction>) {
        // Clear date range
        dateRangeText.text = "Select Date Range"
        dateButton.findViewById<TextView>(R.id.date_range_text)?.apply {
            setTextColor(ContextCompat.getColor(requireContext(), R.color.md_theme_onSecondaryContainer))
        }
        dateButton.findViewById<ImageView>(R.id.calendar_icon)?.apply {
            setColorFilter(ContextCompat.getColor(requireContext(), R.color.md_theme_onSecondaryContainer))
        }
        dateButton.apply {
            setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.md_theme_secondaryContainer))
            background = ContextCompat.getDrawable(requireContext(), R.drawable.primary_sort_button_background)
        }

        // Reset sort option
        resetSort()

        // Update RecyclerView to show all transactions
        recyclerView.adapter = TransactionAdapter(transactions)

        // Hide the clear all button
        clearAllButton.visibility = View.GONE
    }

    // Method to show the clear all button when filters are applied
    private fun showClearAllButton() {
        clearAllButton.visibility = View.VISIBLE
    }

    private fun sortByDateLatest() {
        val sortButton = view?.findViewById<LinearLayout>(R.id.sort_button)
        sortButton?.findViewById<TextView>(R.id.sort_button_text)?.apply {
            text = "Date (Latest)"
            setTextColor(ContextCompat.getColor(requireContext(), R.color.md_theme_onPrimary))
        }
        sortButton?.apply {
            setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.md_theme_primary))
            background = ContextCompat.getDrawable(requireContext(), R.drawable.secondary_sort_button_background)
        }
        showClearAllButton()
        // Add your sorting logic here
    }

    private fun sortByDateOldest() {
        val sortButton = view?.findViewById<LinearLayout>(R.id.sort_button)
        sortButton?.findViewById<TextView>(R.id.sort_button_text)?.apply {
            text = "Date (Oldest)"
            setTextColor(ContextCompat.getColor(requireContext(), R.color.md_theme_onPrimary))
        }
        sortButton?.apply {
            setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.md_theme_primary))
            background = ContextCompat.getDrawable(requireContext(), R.drawable.secondary_sort_button_background)
        }
        showClearAllButton()
        // Add your sorting logic here
    }

    private fun sortByAmountHighest() {
        val sortButton = view?.findViewById<LinearLayout>(R.id.sort_button)
        sortButton?.findViewById<TextView>(R.id.sort_button_text)?.apply {
            text = "Amount (Highest)"
            setTextColor(ContextCompat.getColor(requireContext(), R.color.md_theme_onPrimary))
        }
        sortButton?.apply {
            setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.md_theme_primary))
            background = ContextCompat.getDrawable(requireContext(), R.drawable.secondary_sort_button_background)
        }
        showClearAllButton()
        // Add your sorting logic here
    }

    private fun sortByAmountLowest() {
        val sortButton = view?.findViewById<LinearLayout>(R.id.sort_button)
        sortButton?.findViewById<TextView>(R.id.sort_button_text)?.apply {
            text = "Amount (Lowest)"
            setTextColor(ContextCompat.getColor(requireContext(), R.color.md_theme_onPrimary))
        }
        sortButton?.apply {
            setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.md_theme_primary))
            background = ContextCompat.getDrawable(requireContext(), R.drawable.secondary_sort_button_background)
        }
        showClearAllButton()
        // Add your sorting logic here
    }

    private fun sortByCategoryNameAZ() {
        val sortButton = view?.findViewById<LinearLayout>(R.id.sort_button)
        sortButton?.findViewById<TextView>(R.id.sort_button_text)?.apply {
            text = "Category (A-Z)"
            setTextColor(ContextCompat.getColor(requireContext(), R.color.md_theme_onPrimary))
        }
        sortButton?.apply {
            setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.md_theme_primary))
            background = ContextCompat.getDrawable(requireContext(), R.drawable.secondary_sort_button_background)
        }
        showClearAllButton()
        // Add your sorting logic here
    }

    private fun sortByCategoryNameZA() {
        val sortButton = view?.findViewById<LinearLayout>(R.id.sort_button)
        sortButton?.findViewById<TextView>(R.id.sort_button_text)?.apply {
            text = "Category (Z-A)"
            setTextColor(ContextCompat.getColor(requireContext(), R.color.md_theme_onPrimary))
        }
        sortButton?.apply {
            setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.md_theme_primary))
            background = ContextCompat.getDrawable(requireContext(), R.drawable.secondary_sort_button_background)
        }
        showClearAllButton()
        // Add your sorting logic here
    }

    private fun resetSort() {
        val sortButton = view?.findViewById<LinearLayout>(R.id.sort_button)
        sortButton?.findViewById<TextView>(R.id.sort_button_text)?.apply {
            text = "Sort"
            setTextColor(ContextCompat.getColor(requireContext(), R.color.md_theme_onSecondaryContainer))
        }
        sortButton?.apply {
            setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.md_theme_secondaryContainer))
            background = ContextCompat.getDrawable(requireContext(), R.drawable.primary_sort_button_background)
        }
        // Hide the clear all button
        if (dateRangeText.text == "Select Date Range") {
            clearAllButton.visibility = View.GONE
        }
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment TransactionsFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            TransactionsFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}