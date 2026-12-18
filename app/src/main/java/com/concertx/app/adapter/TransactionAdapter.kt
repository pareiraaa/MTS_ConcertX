package com.concertx.app.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.concertx.app.R
import com.concertx.app.model.TransactionDetail
import com.concertx.app.utils.ConcertHelper

class TransactionAdapter(
    private var transactions: List<TransactionDetail>,
    private val onUpdateClick: (TransactionDetail, Int) -> String?,
    private val onDeleteClick: (TransactionDetail) -> Unit
) : RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

    class TransactionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val posterIV: ImageView = itemView.findViewById(R.id.posterIV)
        val orderTV: TextView = itemView.findViewById(R.id.orderTV)
        val titleTV: TextView = itemView.findViewById(R.id.titleTV)
        val venueTV: TextView = itemView.findViewById(R.id.venueTV)
        val dateTV: TextView = itemView.findViewById(R.id.dateTV)
        val quantityTV: TextView = itemView.findViewById(R.id.quantityTV)
        val newQuantityET: EditText = itemView.findViewById(R.id.newQuantityET)
        val updateBTN: Button = itemView.findViewById(R.id.updateBTN)
        val deleteBTN: Button = itemView.findViewById(R.id.deleteBTN)
        val ticketTop: View = itemView.findViewById(R.id.ticketTop)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction, parent, false)
        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val item = transactions[position]
        val context = holder.itemView.context

        holder.posterIV.setImageResource(ConcertHelper.getPosterResId(context, item.image))
        holder.orderTV.text = "Order #${item.transactionId}"
        holder.titleTV.text = item.title
        holder.venueTV.text = item.venue
        holder.dateTV.text = ConcertHelper.formatDate(item.date)
        holder.quantityTV.text = "Quantity: ${item.quantity}"

        // Bagian atas tiket berwarna sesuai poster konser
        holder.ticketTop.setBackgroundColor(
            context.getColor(ConcertHelper.getPosterColors(item.image).tile)
        )

        holder.newQuantityET.text.clear()
        holder.newQuantityET.error = null

        holder.updateBTN.setOnClickListener { handleUpdate(holder, item) }
        holder.deleteBTN.setOnClickListener { onDeleteClick(item) }
    }

    override fun getItemCount(): Int = transactions.size

    private fun handleUpdate(holder: TransactionViewHolder, item: TransactionDetail) {
        val editText = holder.newQuantityET
        val input = editText.text.toString().trim()

        if (input.isEmpty()) {
            editText.error = "Quantity must be filled"
            editText.requestFocus()
            return
        }

        val newQuantity = input.toIntOrNull()
        if (newQuantity == null || newQuantity <= 0) {
            editText.error = "Quantity must be a number greater than 0"
            editText.requestFocus()
            return
        }

        val errorMessage = onUpdateClick(item, newQuantity)
        if (errorMessage != null) {
            editText.error = errorMessage
            editText.requestFocus()
            return
        }

        editText.text.clear()
        editText.error = null
    }

    fun updateData(newTransactions: List<TransactionDetail>) {
        transactions = newTransactions
        notifyDataSetChanged()
    }
}