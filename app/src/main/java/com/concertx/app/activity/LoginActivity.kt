package com.concertx.app.activity

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.concertx.app.R
import com.concertx.app.database.DatabaseHelper
import com.concertx.app.model.User
import com.concertx.app.utils.OtpHelper

class LoginActivity : AppCompatActivity() {

    private lateinit var usernameET: EditText
    private lateinit var passwordET: EditText
    private lateinit var loginBTN: Button
    private lateinit var registerTV: TextView
    private lateinit var dbHelper: DatabaseHelper
    private var pendingUser: User? = null

    private val smsPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        val user = pendingUser ?: return@registerForActivityResult
        if (isGranted) {
            sendOtpAndGoToOtpPage(user)
        } else {
            showToast("SMS permission is required to send OTP code!")
        }
    }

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

        startOtpFlow(user)
    }

    private fun startOtpFlow(user: User) {
        val hasPermission = ContextCompat.checkSelfPermission(
            this, Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            sendOtpAndGoToOtpPage(user)
        } else {
            pendingUser = user
            smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
        }
    }

    private fun sendOtpAndGoToOtpPage(user: User) {
        val otp = OtpHelper.generateOtp()
        val isSent = OtpHelper.sendOtpSms(this, user.phoneNumber, otp)

        if (!isSent) {
            showToast("Failed to send OTP, please try again!")
            return
        }

        val intent = Intent(this, OtpActivity::class.java).apply {
            putExtra(OtpActivity.EXTRA_USER_ID, user.id)
            putExtra(OtpActivity.EXTRA_PHONE, user.phoneNumber)
            putExtra(OtpActivity.EXTRA_OTP, otp)
            putExtra(OtpActivity.EXTRA_SENT_AT, System.currentTimeMillis())
        }
        startActivity(intent)
    }

    private fun showToast(message: String){
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
