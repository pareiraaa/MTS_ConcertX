package com.concertx.app.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.concertx.app.R
import com.concertx.app.model.Concert
import com.concertx.app.utils.ConcertHelper
import com.google.android.material.card.MaterialCardView

class ConcertAdapter(
    private var concerts: List<Concert>,
    private val onItemClick: (Concert) -> Unit
) : RecyclerView.Adapter<ConcertAdapter.ConcertViewHolder>() {

    class ConcertViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val posterIV: ImageView = itemView.findViewById(R.id.posterIV)
        val titleTV: TextView = itemView.findViewById(R.id.titleTV)
        val venueTV: TextView = itemView.findViewById(R.id.venueTV)
        val cityTV: TextView = itemView.findViewById(R.id.cityTV)
        val dateTV: TextView = itemView.findViewById(R.id.dateTV)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ConcertViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_concert, parent, false)
        return ConcertViewHolder(view)
    }

    override fun onBindViewHolder(holder: ConcertViewHolder, position: Int) {
        val concert = concerts[position]
        val context = holder.itemView.context

        holder.posterIV.setImageResource(ConcertHelper.getPosterResId(context, concert.image))
        holder.titleTV.text = concert.title
        holder.venueTV.text = concert.venue
        holder.cityTV.text = concert.city
        holder.dateTV.text = ConcertHelper.formatDate(concert.date)

        // Warna kartu mengikuti poster konser
        val tileColor = context.getColor(ConcertHelper.getPosterColors(concert.image).tile)
        (holder.itemView as MaterialCardView).setCardBackgroundColor(tileColor)

        holder.itemView.setOnClickListener { onItemClick(concert) }
    }

    override fun getItemCount(): Int = concerts.size

    fun updateData(newConcerts: List<Concert>) {
        concerts = newConcerts
        notifyDataSetChanged()
    }

}