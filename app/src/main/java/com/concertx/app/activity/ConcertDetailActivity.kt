package com.concertx.app.activity

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import com.concertx.app.R
import com.concertx.app.database.DatabaseHelper
import com.concertx.app.model.Concert
import com.concertx.app.model.Transaction
import com.concertx.app.utils.ConcertHelper
import com.concertx.app.utils.SessionManager
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class ConcertDetailActivity : AppCompatActivity(), OnMapReadyCallback {

    companion object {
        const val EXTRA_CONCERT_ID = "extra_concert_id"
    }

    private lateinit var backIV: ImageView
    private lateinit var posterIV: ImageView
    private lateinit var titleTV: TextView
    private lateinit var venueTV: TextView
    private lateinit var cityTV: TextView
    private lateinit var dateTV: TextView
    private lateinit var priceTV: TextView
    private lateinit var stockTV: TextView
    private lateinit var descriptionTV: TextView
    private lateinit var quantityET: EditText
    private lateinit var buyBTN: Button

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager
    private lateinit var concert: Concert

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContentView(R.layout.activity_concert_detail)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        initViews()
        dbHelper = DatabaseHelper(this)
        sessionManager = SessionManager(this)

        val concertId = intent.getIntExtra(EXTRA_CONCERT_ID, -1)
        val foundConcert = dbHelper.getConcertById(concertId)
        if (foundConcert == null) {
            showToast("Concert not found!")
            finish()
            return
        }
        concert = foundConcert
        displayConcert()

        setupMap()

        backIV.setOnClickListener { finish() }
        quantityET.doAfterTextChanged { updateBuyButtonState() }
        buyBTN.setOnClickListener { handleBuy() }
    }

    private fun initViews() {
        backIV = findViewById(R.id.backIV)
        posterIV = findViewById(R.id.posterIV)
        titleTV = findViewById(R.id.titleTV)
        venueTV = findViewById(R.id.venueTV)
        cityTV = findViewById(R.id.cityTV)
        dateTV = findViewById(R.id.dateTV)
        priceTV = findViewById(R.id.priceTV)
        stockTV = findViewById(R.id.stockTV)
        descriptionTV = findViewById(R.id.descriptionTV)
        quantityET = findViewById(R.id.quantityET)
        buyBTN = findViewById(R.id.buyBTN)
    }

    private fun displayConcert() {
        posterIV.setImageResource(ConcertHelper.getPosterResId(this, concert.image))
        titleTV.text = concert.title
        venueTV.text = concert.venue
        cityTV.text = concert.city
        dateTV.text = ConcertHelper.formatDate(concert.date)
        priceTV.text = ConcertHelper.formatPrice(concert.price)
        descriptionTV.text = concert.description

        stockTV.text = if (concert.stock > 0) {
            "${concert.stock} tickets left"
        } else {
            "Sold out"
        }

        applyPosterColors()
    }

    private fun applyPosterColors() {
        val colors = ConcertHelper.getPosterColors(concert.image)
        val accent = getColor(colors.accent)
        val bg = getColor(R.color.bg)

        // Latar: gradasi dari warna poster di atas ke warna gelap di bawah
        findViewById<View>(R.id.main).background = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(getColor(colors.tile), bg, bg)
        )
        priceTV.setTextColor(accent)
        stockTV.setTextColor(getColor(if (concert.stock > 0) colors.secondary else R.color.danger))

        // Tombol Buy: warna poster saat aktif, abu-abu saat disabled
        val disabledState = intArrayOf(-android.R.attr.state_enabled)
        buyBTN.backgroundTintList = ColorStateList(
            arrayOf(disabledState, intArrayOf()),
            intArrayOf(getColor(R.color.surface_high), accent)
        )
        buyBTN.setTextColor(
            ColorStateList(
                arrayOf(disabledState, intArrayOf()),
                intArrayOf(getColor(R.color.text_tertiary), getColor(R.color.on_accent))
            )
        )
    }

    private fun updateBuyButtonState() {
        val quantity = quantityET.text.toString().toIntOrNull()
        buyBTN.isEnabled = quantity != null && quantity > 0
    }

    private fun handleBuy() {
        val input = quantityET.text.toString().trim()

        if (input.isEmpty()) {
            showToast("Quantity must be filled!")
            return
        }

        val quantity = input.toIntOrNull()
        if (quantity == null || quantity <= 0) {
            showToast("Quantity must be a number greater than 0!")
            return
        }

        val latestConcert = dbHelper.getConcertById(concert.id) ?: return
        if (quantity > latestConcert.stock) {
            showToast("Quantity exceeds available stock! Only ${latestConcert.stock} left.")
            return
        }

        val userId = sessionManager.getUserId()
        val transaction = Transaction(
            userId = userId,
            concertId = concert.id,
            quantity = quantity
        )

        val isSuccess = dbHelper.purchaseTicket(transaction)
        if (!isSuccess) {
            showToast("Purchase failed, please try again!")
            return
        }

        showToast("Purchase success! $quantity ticket(s) for ${concert.title}.")
        quantityET.text.clear()

        concert = dbHelper.getConcertById(concert.id) ?: concert
        displayConcert()
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun setupMap() {
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapFragment) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        val venueLocation = LatLng(concert.latitude, concert.longitude)

        googleMap.addMarker(
            MarkerOptions()
                .position(venueLocation)
                .title(concert.venue)
        )?.showInfoWindow()

        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(venueLocation, 15f))
        googleMap.uiSettings.isZoomControlsEnabled = true
    }

}