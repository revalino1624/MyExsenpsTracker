package com.example.myexpensetracker

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.widget.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

// Data Class untuk Transaksi
data class Transaction(
        val id: String = UUID.randomUUID().toString(),
        var name: String,
        var amount: Double,
        var category: String,
        var date: String
        )

class MainActivity : AppCompatActivity() {
private lateinit var recyclerView: RecyclerView
private lateinit var adapter: TransactionAdapter
private lateinit var tvTotal: TextView
private lateinit var btnAdd: Button
private val transactions = mutableListOf<Transaction>()
private val sharedPrefs by lazy {
        getSharedPreferences("ExpenseTracker", Context.MODE_PRIVATE)
        }

        override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        loadData()
        setupRecyclerView()
        updateTotal()

        btnAdd.setOnClickListener {
        showAddEditDialog()
        }
        }

private fun initViews() {
        recyclerView = findViewById(R.id.rvTransactions)
        tvTotal = findViewById(R.id.tvTotal)
        btnAdd = findViewById(R.id.btnAddTransaction)
        }

private fun setupRecyclerView() {
        adapter = TransactionAdapter(
        transactions,
        onEdit = { transaction -> showAddEditDialog(transaction) },
        onDelete = { transaction -> deleteTransaction(transaction) }
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
        }

private fun showAddEditDialog(transaction: Transaction? = null) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_edit, null)
        val etName = dialogView.findViewById<EditText>(R.id.etTransactionName)
        val etAmount = dialogView.findViewById<EditText>(R.id.etAmount)
        val spinnerCategory = dialogView.findViewById<Spinner>(R.id.spinnerCategory)
        val etDate = dialogView.findViewById<EditText>(R.id.etDate)

        // Setup Category Spinner
        val categories = arrayOf("Makanan", "Transportasi", "Hiburan", "Belanja", "Kesehatan", "Lainnya")
        spinnerCategory.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories)

        // Fill data if editing
        transaction?.let {
        etName.setText(it.name)
        etAmount.setText(it.amount.toString())
        etDate.setText(it.date)
        spinnerCategory.setSelection(categories.indexOf(it.category))
        } ?: run {
        // Set default date to today
        etDate.setText(SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date()))
        }

        AlertDialog.Builder(this)
        .setTitle(if (transaction == null) "Tambah Transaksi" else "Edit Transaksi")
        .setView(dialogView)
        .setPositiveButton("Simpan") { _, _ ->
        val name = etName.text.toString()
        val amount = etAmount.text.toString().toDoubleOrNull()
        val category = spinnerCategory.selectedItem.toString()
        val date = etDate.text.toString()

        if (name.isBlank() || amount == null || amount <= 0) {
        Toast.makeText(this, "Data tidak valid!", Toast.LENGTH_SHORT).show()
        return@setPositiveButton
                }

                        if (transaction == null) {
                        // Add new
                        val newTransaction = Transaction(
                        name = name,
                        amount = amount,
                        category = category,
                        date = date
                        )
                        transactions.add(0, newTransaction)
                        } else {
                        // Update existing
                        transaction.name = name
                        transaction.amount = amount
                        transaction.category = category
                        transaction.date = date
                        }

                        saveData()
                        adapter.notifyDataSetChanged()
                        updateTotal()
                        Toast.makeText(this, "Data berhasil disimpan", Toast.LENGTH_SHORT).show()
                        }
                        .setNegativeButton("Batal", null)
                        .show()
                        }

private fun deleteTransaction(transaction: Transaction) {
        AlertDialog.Builder(this)
        .setTitle("Hapus Transaksi")
        .setMessage("Yakin ingin menghapus transaksi '${transaction.name}'?")
        .setPositiveButton("Hapus") { _, _ ->
        transactions.remove(transaction)
        saveData()
        adapter.notifyDataSetChanged()
        updateTotal()
        Toast.makeText(this, "Transaksi berhasil dihapus", Toast.LENGTH_SHORT).show()
        }
        .setNegativeButton("Batal", null)
        .show()
        }

private fun updateTotal() {
        val total = transactions.sumOf { it.amount }
        val format = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        tvTotal.text = "Total Pengeluaran: ${format.format(total)}"
        }

private fun saveData() {
        val gson = Gson()
        val json = gson.toJson(transactions)
        sharedPrefs.edit().putString("transactions", json).apply()
        }

private fun loadData() {
        val json = sharedPrefs.getString("transactions", null)
        if (json != null) {
        val gson = Gson()
        val type = object : TypeToken<MutableList<Transaction>>() {}.type
        val loadedTransactions: MutableList<Transaction> = gson.fromJson(json, type)
        transactions.clear()
        transactions.addAll(loadedTransactions)
        }
        }
        }