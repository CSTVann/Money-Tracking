package com.example.moneytracking

import android.view.LayoutInflater
import android.view.View
import android.util.Log
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.Navigation.findNavController
import androidx.recyclerview.widget.RecyclerView

class TransactionAdapter(private val transactions: List<Transaction>) :
    RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

    class TransactionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val category: TextView = itemView.findViewById(R.id.transactionCategory)
        val date: TextView = itemView.findViewById(R.id.transactionDate)
        val amount: TextView = itemView.findViewById(R.id.transactionAmount)
        val icon: TextView = itemView.findViewById(R.id.categoryIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction, parent, false)
        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val transaction = transactions[position]

        Log.d("TransactionAdapter", "Transaction: $transaction")

        holder.category.text = transaction.category_name?.toString() ?: "Unknown"
        holder.date.text = transaction.transaction_date ?: "No Date"
        holder.amount.text = transaction.amount?.toString() ?: "0.0"
        holder.icon.text = transaction.icon ?: "No Icon"


    // detailed transaction dialog
        holder.itemView.setOnClickListener {
            val dialog = DetailedTransactionFragment.newInstance(transaction)
            dialog.show((holder.itemView.context as AppCompatActivity).supportFragmentManager, "DetailedTransactionDialog")
        }
    }

    override fun getItemCount(): Int = transactions.size
}
