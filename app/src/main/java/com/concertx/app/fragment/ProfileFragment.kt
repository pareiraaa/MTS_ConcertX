package com.concertx.app.fragment

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.concertx.app.R
import com.concertx.app.activity.LoginActivity
import com.concertx.app.database.DatabaseHelper
import com.concertx.app.utils.SessionManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ProfileFragment : Fragment(R.layout.fragment_profile) {

    private lateinit var avatarTV: TextView
    private lateinit var usernameTV: TextView
    private lateinit var emailTV: TextView
    private lateinit var phoneTV: TextView
    private lateinit var logoutBTN: Button
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        avatarTV = view.findViewById(R.id.avatarTV)
        usernameTV = view.findViewById(R.id.usernameTV)
        emailTV = view.findViewById(R.id.emailTV)
        phoneTV = view.findViewById(R.id.phoneTV)
        logoutBTN = view.findViewById(R.id.logoutBTN)

        dbHelper = DatabaseHelper(requireContext())
        sessionManager = SessionManager(requireContext())

        loadProfile()
        logoutBTN.setOnClickListener { showLogoutConfirmation() }
    }

    private fun loadProfile() {
        val user = dbHelper.getUserById(sessionManager.getUserId()) ?: return

        avatarTV.text = user.username.first().uppercase()
        usernameTV.text = user.username
        emailTV.text = user.email
        phoneTV.text = user.phoneNumber
    }

    private fun showLogoutConfirmation() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to log out?")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Logout") { _, _ ->
                performLogout()
            }
            .show()
    }

    private fun performLogout() {
        sessionManager.logout()
        Toast.makeText(requireContext(), "Logged out successfully", Toast.LENGTH_SHORT).show()

        val intent = Intent(requireContext(), LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
    }
}