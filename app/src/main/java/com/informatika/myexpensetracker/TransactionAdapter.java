package com.example.myexpensetracker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.*

class TransactionAdapter(
        private val transactions: List<Transaction>,
        private val onEdit: (Transaction) -> Unit,
private val onDelete: (Transaction) -> Unit
        ) : RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

        inner class TransactionViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cardView: CardView = view.findViewById(R.id.cardView)
        val tvName: TextView = view.findViewById(R.id.tvTransactionName)
        val tvAmount: TextView = view.findViewById(R.id.tvAmount)
        val tvCategory: TextView = view.findViewById(R.id.tvCategory)
        val tvDate: TextView = view.findViewById(R.id.tvDate)
        val btnEdit: ImageButton = view.findViewById(R.id.btnEdit)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDelete)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context)
        .inflate(R.layout.item_transaction, parent, false)
        return TransactionViewHolder(view)
        }

        override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val transaction = transactions[position]
        val format = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

        holder.tvName.text = transaction.name
        holder.tvAmount.text = format.format(transaction.amount)
        holder.tvCategory.text = transaction.category
        holder.tvDate.text = transaction.date

        holder.btnEdit.setOnClickListener { onEdit(transaction) }
        holder.btnDelete.setOnClickListener { onDelete(transaction) }
        }

        override fun getItemCount() = transactions.size
        }