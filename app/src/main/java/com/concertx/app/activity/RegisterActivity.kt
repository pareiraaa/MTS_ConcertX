package com.concertx.app.activity

import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.concertx.app.R
import com.concertx.app.database.DatabaseHelper
import com.concertx.app.model.User

class RegisterActivity : AppCompatActivity() {

    private lateinit var usernameET: EditText
    private lateinit var passwordET: EditText
    private lateinit var emailET: EditText
    private lateinit var phoneET: EditText
    private lateinit var registerBTN: Button
    private lateinit var loginTV: TextView
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        initViews()
        dbHelper = DatabaseHelper(this)

        registerBTN.setOnClickListener {
            handleRegister()
        }

        loginTV.setOnClickListener {
            finish()
        }

    }


    private fun handleRegister() {
        val username = usernameET.text.toString().trim()
        val password = passwordET.text.toString()
        val email = emailET.text.toString().trim()
        val phone = phoneET.text.toString().trim()

        // a. Semua field wajib diisi
        if (username.isEmpty() || password.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            showToast("All fields must be filled!")
            return
        }

        // b. Username harus unik
        if (dbHelper.isUsernameExists(username)) {
            showToast("Username is already taken!")
            return
        }

        // c. Password minimal 5 karakter
        if (password.length < 5) {
            showToast("Password must be at least 5 characters!")
            return
        }

        // d. Format email valid
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showToast("Invalid email format!")
            return
        }

        // e. Phone cuma angka, panjang 10–13
        if (!phone.all { it.isDigit() }) {
            showToast("Phone number must contain only digits!")
            return
        }
        if (phone.length !in 10..13) {
            showToast("Phone number must be 10-13 digits!")
            return
        }

        // Semua lolos → simpan
        val newUser = User(
            email = email,
            username = username,
            phoneNumber = phone,
            password = password
        )
        val result = dbHelper.insertUser(newUser)

        if (result == -1L) {
            showToast("Register failed, please try again!")
            return
        }

        showToast("Register success! Please login.")
        finish()
    }

    private fun initViews() {
        usernameET = findViewById(R.id.usernameET)
        passwordET = findViewById(R.id.passwordET)
        emailET = findViewById(R.id.emailET)
        phoneET = findViewById(R.id.phoneET)
        registerBTN = findViewById(R.id.registerBTN)
        loginTV = findViewById(R.id.loginTV)
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
