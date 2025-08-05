package com.example.moneytracking

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.FragmentTransaction
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.navigation.fragment.findNavController
import android.widget.TextView
import retrofit2.*
import retrofit2.http.GET

interface TotalsService {
    @GET("totals.php") // Replace with the actual endpoint
    fun getTotals(): Call<TotalsResponse>
}

data class TotalsResponse(
    val Total: Double,
    val Total_income: Double,
    val Total_expense: Double
)

class HomeFragment : Fragment() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TransactionAdapter



    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        recyclerView = view.findViewById(R.id.transactionRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(context)

        val balanceAmount = view.findViewById<TextView>(R.id.balance_amount)
        val incomeAmount = view.findViewById<TextView>(R.id.income_amount)
        val expenseAmount = view.findViewById<TextView>(R.id.expense_amount)

        // Fetch transactions
        val retrofit = Retrofit.Builder()
            .baseUrl("https://f074-2a09-bac1-3ca0-00-17-334.ngrok-free.app/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val transactionService = retrofit.create(TransactionService::class.java)
        val transactionCall = transactionService.gettransaction()

        transactionCall.enqueue(object : Callback<List<Transaction>> {
            override fun onResponse(call: Call<List<Transaction>>, response: Response<List<Transaction>>) {
                if (response.isSuccessful) {
                    val transactionList = response.body()!!
                    adapter = TransactionAdapter(transactionList)
                    recyclerView.adapter = adapter
                } else {
                    Log.e("API Error", "Response code: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<List<Transaction>>, t: Throwable) {
                t.printStackTrace()
            }
        })

        // Fetch totals
        val totalsService = retrofit.create(TotalsService::class.java)
        val totalsCall = totalsService.getTotals()

        totalsCall.enqueue(object : Callback<TotalsResponse> {
            override fun onResponse(call: Call<TotalsResponse>, response: Response<TotalsResponse>) {
                if (response.isSuccessful) {
                    val totals = response.body()
                    if (totals != null) {
                        balanceAmount.text = getString(R.string.balance_amount, totals.Total)
                        incomeAmount.text = getString(R.string.income_amount, totals.Total_income)
                        expenseAmount.text = getString(R.string.expense_amount, totals.Total_expense)
                    }
                }
            }

            override fun onFailure(call: Call<TotalsResponse>, t: Throwable) {
                t.printStackTrace()
            }
        })

        // Expense button: Set transaction type to "expense" and navigate to NewTransactionFragment
        val AddExpenseButton: LinearLayout = view.findViewById(R.id.expense_button)
        AddExpenseButton.setOnClickListener {
            activity?.findViewById<View>(R.id.bottom_navigation)?.visibility = View.GONE
            val action = HomeFragmentDirections.actionHomeFragmentToNewTransactionFragment("expense")
            findNavController().navigate(action)
        }

        // Income button: Set transaction type to "income" and navigate to NewTransactionFragment
        val AddIncomeButton: LinearLayout = view.findViewById(R.id.income_button)
        AddIncomeButton.setOnClickListener {
            activity?.findViewById<View>(R.id.bottom_navigation)?.visibility = View.GONE
            val action = HomeFragmentDirections.actionHomeFragmentToNewTransactionFragment("income")
            findNavController().navigate(action)
        }

        return view
    }

    override fun onResume() {
        super.onResume()
        activity?.findViewById<View>(R.id.bottom_navigation)?.visibility = View.VISIBLE
    }
}
