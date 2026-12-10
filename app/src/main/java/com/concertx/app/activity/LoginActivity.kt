package com.concertx.app.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.concertx.app.R
import com.concertx.app.database.DatabaseHelper

class LoginActivity : AppCompatActivity() {

    private lateinit var usernameET: EditText
    private lateinit var passwordET: EditText
    private lateinit var loginBTN: Button
    private lateinit var registerTV: TextView
    private lateinit var dbHelper: DatabaseHelper


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        initViews()
        dbHelper = DatabaseHelper(this)

        loginBTN.setOnClickListener {
            handleLogin()
        }

        registerTV.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun initViews(){
        usernameET = findViewById<EditText>(R.id.usernameET)
        passwordET = findViewById<EditText>(R.id.passwordET)
        loginBTN = findViewById<Button>(R.id.loginBTN)
        registerTV = findViewById<TextView>(R.id.registerTV)
    }

    private fun handleLogin(){
        val username = usernameET.text.toString().trim()
        val password = passwordET.text.toString()

        if(username.isEmpty()){
            showToast("Username must be filled!")
            return
        }

        if(password.isEmpty()){
            showToast("Password must be filled!")
            return
        }

        val user = dbHelper.checkLogin(username, password)
        if(user == null){
            showToast("Username or password is incorrect!")
            return
        }

        showToast("Login success! Hi, ${user.username}")
    }

    private fun showToast(message: String){
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
