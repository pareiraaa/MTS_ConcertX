package com.concertx.app.fragment

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.concertx.app.R
import com.concertx.app.adapter.TransactionAdapter
import com.concertx.app.database.DatabaseHelper
import com.concertx.app.model.TransactionDetail
import com.concertx.app.utils.SessionManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class TransactionFragment : Fragment(R.layout.fragment_transaction) {

    private lateinit var transactionRV: RecyclerView
    private lateinit var emptyTV: TextView
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager
    private lateinit var transactionAdapter: TransactionAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        transactionRV = view.findViewById(R.id.transactionRV)
        emptyTV = view.findViewById(R.id.emptyTV)
        dbHelper = DatabaseHelper(requireContext())
        sessionManager = SessionManager(requireContext())

        transactionAdapter = TransactionAdapter(
            emptyList(),
            onUpdateClick = { item, newQuantity -> updateTransaction(item, newQuantity) },
            onDeleteClick = { item -> showDeleteConfirmation(item) }
        )
        transactionRV.layoutManager = LinearLayoutManager(requireContext())
        transactionRV.adapter = transactionAdapter
    }

    override fun onResume() {
        super.onResume()
        loadTransactions()
    }

    private fun loadTransactions() {
        val userId = sessionManager.getUserId()
        val transactions = dbHelper.getTransactionsByUser(userId)
        transactionAdapter.updateData(transactions)

        if (transactions.isEmpty()) {
            emptyTV.visibility = View.VISIBLE
            transactionRV.visibility = View.GONE
        } else {
            emptyTV.visibility = View.GONE
            transactionRV.visibility = View.VISIBLE
        }
    }

    private fun updateTransaction(item: TransactionDetail, newQuantity: Int): String? {
        val isSuccess = dbHelper.updateTransactionQuantity(
            item.transactionId,
            sessionManager.getUserId(),
            newQuantity
        )
        if (!isSuccess) {
            return "Not enough stock available"
        }

        showToast("Order #${item.transactionId} updated to $newQuantity ticket(s)")
        loadTransactions()
        return null
    }

    private fun showDeleteConfirmation(item: TransactionDetail) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete Transaction")
            .setMessage(
                "Are you sure you want to delete Order #${item.transactionId} " +
                        "(${item.title}, ${item.quantity} ticket(s))?\n\n" +
                        "The tickets will be returned to stock."
            )
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ ->
                deleteTransaction(item)
            }
            .show()
    }

    private fun deleteTransaction(item: TransactionDetail) {
        val isSuccess = dbHelper.deleteTransaction(
            item.transactionId,
            sessionManager.getUserId()
        )
        if (isSuccess) {
            showToast("Order #${item.transactionId} deleted")
        } else {
            showToast("Failed to delete transaction")
        }
        loadTransactions()
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

}