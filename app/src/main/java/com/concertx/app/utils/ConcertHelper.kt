package com.concertx.app.utils

import android.annotation.SuppressLint
import android.content.Context
import com.concertx.app.R
import java.text.SimpleDateFormat
import java.util.Locale

// Warna yang diambil dari poster masing-masing konser (resource ID warna):
// tile = warna gelap untuk kartu & gradasi, accent = warna terang untuk harga & tombol Buy
data class PosterColors(
    val tile: Int,
    val accent: Int,
    val secondary: Int
)

object ConcertHelper {

    fun getPosterColors(imageName: String): PosterColors {
        return when (imageName) {
            "lany" -> PosterColors(R.color.lany_tile, R.color.lany_accent, R.color.lany_secondary)
            "niki" -> PosterColors(R.color.niki_tile, R.color.niki_accent, R.color.niki_secondary)
            "tulus" -> PosterColors(R.color.tulus_tile, R.color.tulus_accent, R.color.tulus_secondary)
            else -> PosterColors(R.color.default_tile, R.color.accent, R.color.success)
        }
    }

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