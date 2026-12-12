package com.concertx.app.utils

import android.annotation.SuppressLint
import android.content.Context
import com.concertx.app.R
import java.text.SimpleDateFormat
import java.util.Locale

object ConcertHelper {

    @SuppressLint("DiscouragedApi")
    fun getPosterResId(context: Context, imageName: String): Int {
        val resId = context.resources.getIdentifier(imageName, "drawable", context.packageName)
        return if (resId != 0) resId else R.drawable.bg_poster_placeholder
    }

    fun formatDate(rawDate: String): String {
        return try {
            val input = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val output = SimpleDateFormat("dd MMM yyyy", Locale.US)
            output.format(input.parse(rawDate)!!)
        } catch (e: Exception) {
            rawDate
        }
    }

    fun formatPrice(price: Int): String {
        return String.format(Locale.forLanguageTag("id-ID"), "Rp %,d", price)
    }
}