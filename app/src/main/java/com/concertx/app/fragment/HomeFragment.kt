package com.concertx.app.fragment

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import com.concertx.app.R
import com.concertx.app.activity.ConcertDetailActivity
import com.concertx.app.activity.SearchActivity
import com.concertx.app.adapter.ConcertAdapter
import com.concertx.app.database.DatabaseHelper
import com.concertx.app.model.Concert
import org.json.JSONArray
import org.json.JSONException

class HomeFragment : Fragment(R.layout.fragment_home) {

    companion object {
        private const val CONCERT_URL =
            "https://gist.githubusercontent.com/axelkrnwn/31139c9cfee4aca4acee3a36907a8c7e/raw/f4be1d6783d4331363e92b1bc450bf77259ea07c/concertx.json"
    }

    private lateinit var searchIV: ImageView
    private lateinit var concertRV: RecyclerView
    private lateinit var statusTV: TextView
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var concertAdapter: ConcertAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews(view)
        dbHelper = DatabaseHelper(requireContext())
        setupRecyclerView()

        searchIV.setOnClickListener {
            startActivity(Intent(requireContext(), SearchActivity::class.java))
        }

        loadConcertsFromDatabase("Loading concerts...")
        fetchConcertsFromApi()
    }

    private fun initViews(view: View) {
        searchIV = view.findViewById(R.id.searchIV)
        concertRV = view.findViewById(R.id.concertRV)
        statusTV = view.findViewById(R.id.statusTV)
    }

    private fun setupRecyclerView() {
        concertAdapter = ConcertAdapter(emptyList()) { concert ->
            openConcertDetail(concert)
        }
        concertRV.layoutManager = LinearLayoutManager(requireContext())
        concertRV.adapter = concertAdapter
    }

    private fun loadConcertsFromDatabase(emptyMessage: String) {
        val concerts = dbHelper.getAllConcerts()
        concertAdapter.updateData(concerts)

        if (concerts.isEmpty()) {
            statusTV.text = emptyMessage
            statusTV.visibility = View.VISIBLE
        } else {
            statusTV.visibility = View.GONE
        }
    }

    private fun fetchConcertsFromApi() {
        val request = JsonArrayRequest(
            Request.Method.GET,
            CONCERT_URL,
            null,
            { response ->
                saveConcertsToDatabase(response)
                if (isAdded) {
                    loadConcertsFromDatabase("No concerts available.")
                }
            },
            { _ ->
                if (isAdded && concertAdapter.itemCount == 0) {
                    statusTV.text = "Failed to load concerts. Please check your connection."
                    statusTV.visibility = View.VISIBLE
                }
            }
        )

        Volley.newRequestQueue(requireContext()).add(request)
    }

    private fun saveConcertsToDatabase(array: JSONArray) {
        try {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val concert = Concert(
                    id = obj.getInt("concertId"),
                    title = obj.getString("title"),
                    artist = obj.getString("artist"),
                    venue = obj.getString("venue"),
                    city = obj.getString("city"),
                    latitude = obj.getDouble("latitude"),
                    longitude = obj.getDouble("longitude"),
                    date = obj.getString("date"),
                    price = obj.getInt("price"),
                    image = obj.optString("image", ""),
                    description = obj.optString("description", ""),
                    stock = obj.getInt("stock")
                )
                dbHelper.insertConcert(concert)
            }
        } catch (e: JSONException) {
            e.printStackTrace()
        }
    }

    private fun openConcertDetail(concert: Concert) {
        val intent = Intent(requireContext(), ConcertDetailActivity::class.java)
        intent.putExtra(ConcertDetailActivity.EXTRA_CONCERT_ID, concert.id)
        startActivity(intent)
    }

}