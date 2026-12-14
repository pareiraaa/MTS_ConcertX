package com.concertx.app.activity

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.concertx.app.R
import com.concertx.app.adapter.ConcertAdapter
import com.concertx.app.database.DatabaseHelper
import com.concertx.app.model.Concert

class SearchActivity : AppCompatActivity() {

    private lateinit var backIV: ImageView
    private lateinit var searchET: EditText
    private lateinit var resultRV: RecyclerView
    private lateinit var emptyTV: TextView
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var concertAdapter: ConcertAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContentView(R.layout.activity_search)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        backIV = findViewById(R.id.backIV)
        searchET = findViewById(R.id.searchET)
        resultRV = findViewById(R.id.resultRV)
        emptyTV = findViewById(R.id.emptyTV)
        dbHelper = DatabaseHelper(this)

        concertAdapter = ConcertAdapter(emptyList()) { concert ->
            openConcertDetail(concert)
        }
        resultRV.layoutManager = LinearLayoutManager(this)
        resultRV.adapter = concertAdapter

        backIV.setOnClickListener { finish() }
        searchET.doAfterTextChanged { text ->
            performSearch(text.toString())
        }

        performSearch("")
        searchET.requestFocus()
    }

    private fun performSearch(keyword: String) {
        val trimmed = keyword.trim()

        // Belum ngetik apa-apa → tampilkan petunjuk
        if (trimmed.isEmpty()) {
            concertAdapter.updateData(emptyList())
            emptyTV.text = "Type to search concerts"
            emptyTV.visibility = View.VISIBLE
            resultRV.visibility = View.GONE
            return
        }

        val results = dbHelper.searchConcerts(trimmed)
        concertAdapter.updateData(results)

        if (results.isEmpty()) {
            emptyTV.text = "No concerts found"
            emptyTV.visibility = View.VISIBLE
            resultRV.visibility = View.GONE
        } else {
            emptyTV.visibility = View.GONE
            resultRV.visibility = View.VISIBLE
        }
    }

    private fun openConcertDetail(concert: Concert) {
        val intent = Intent(this, ConcertDetailActivity::class.java)
        intent.putExtra(ConcertDetailActivity.EXTRA_CONCERT_ID, concert.id)
        startActivity(intent)
    }
}