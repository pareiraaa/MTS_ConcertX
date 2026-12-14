package com.concertx.app.activity

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.concertx.app.R
import com.concertx.app.utils.OtpHelper
import com.concertx.app.utils.SessionManager

class OtpActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_USER_ID = "extra_user_id"
        const val EXTRA_PHONE = "extra_phone"
        const val EXTRA_OTP = "extra_otp"
        const val EXTRA_SENT_AT = "extra_sent_at"

        // Sama dengan res/values/colors.xml (text_secondary, text_tertiary, accent, danger)
        private val COLOR_GRAY = Color.parseColor("#B5B3AE")
        private val COLOR_DISABLED = Color.parseColor("#7D7B77")
        private val COLOR_DARK = Color.parseColor("#F2B33D")
        private val COLOR_RED = Color.parseColor("#F05252")
    }

    // Komponen
    private lateinit var phoneInfoTV: TextView
    private lateinit var expiryTV: TextView
    private lateinit var otpET: EditText
    private lateinit var verifyBTN: Button
    private lateinit var resendTV: TextView
    private lateinit var resendInfoTV: TextView
    private lateinit var warningTV: TextView
    private lateinit var backToLoginBTN: Button
    private lateinit var sessionManager: SessionManager

    // Data titipan dari Login
    private var userId = -1
    private var phoneNumber = ""
    private var currentOtp = ""
    private var sentAt = 0L

    // Status halaman
    private var resendCount = 0
    private var expiryTimer: CountDownTimer? = null
    private var cooldownTimer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_otp)

        initViews()
        sessionManager = SessionManager(this)
        readIntentData()

        phoneInfoTV.text = "Enter the code sent to $phoneNumber"
        updateResendInfo()
        startExpiryTimer()
        startCooldownTimer()

        verifyBTN.setOnClickListener { handleVerify() }
        resendTV.setOnClickListener { handleResend() }
        backToLoginBTN.setOnClickListener { finish() }
    }

    private fun initViews() {
        phoneInfoTV = findViewById(R.id.phoneInfoTV)
        expiryTV = findViewById(R.id.expiryTV)
        otpET = findViewById(R.id.otpET)
        verifyBTN = findViewById(R.id.verifyBTN)
        resendTV = findViewById(R.id.resendTV)
        resendInfoTV = findViewById(R.id.resendInfoTV)
        warningTV = findViewById(R.id.warningTV)
        backToLoginBTN = findViewById(R.id.backToLoginBTN)
    }

    private fun readIntentData() {
        userId = intent.getIntExtra(EXTRA_USER_ID, -1)
        phoneNumber = intent.getStringExtra(EXTRA_PHONE) ?: ""
        currentOtp = intent.getStringExtra(EXTRA_OTP) ?: ""
        sentAt = intent.getLongExtra(EXTRA_SENT_AT, 0L)
    }

    private fun handleVerify() {
        val input = otpET.text.toString().trim()

        if (input.isEmpty()) {
            showToast("OTP code must be filled!")
            return
        }

        if (isOtpExpired()) {
            showToast("OTP code has expired! Please resend a new code.")
            return
        }

        if (input != currentOtp) {
            showToast("Invalid OTP code!")
            return
        }

        // Semua lolos → mulai session → ke Home
        stopAllTimers()
        sessionManager.saveUserId(userId)
        showToast("Verification success!")

        val intent = Intent(this, HomeActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
    }

    private fun isOtpExpired(): Boolean {
        return System.currentTimeMillis() - sentAt > OtpHelper.OTP_EXPIRY_MILLIS
    }

    private fun startExpiryTimer() {
        expiryTimer?.cancel()
        expiryTV.setTextColor(COLOR_GRAY)

        val remaining = OtpHelper.OTP_EXPIRY_MILLIS - (System.currentTimeMillis() - sentAt)

        expiryTimer = object : CountDownTimer(remaining, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                expiryTV.text = "Code expires in ${formatTime(millisUntilFinished)}"
            }

            override fun onFinish() {
                onOtpExpired()
            }
        }.start()
    }

    private fun onOtpExpired() {
        expiryTV.setTextColor(COLOR_RED)

        if (resendCount >= OtpHelper.MAX_RESEND) {
            expiryTV.text = "Code expired."
            warningTV.text = "Maximum resend attempts reached. Please login again."
            warningTV.visibility = View.VISIBLE
            backToLoginBTN.visibility = View.VISIBLE
        } else {
            expiryTV.text = "Code expired. Please resend."
        }
    }

    private fun startCooldownTimer() {
        cooldownTimer?.cancel()
        resendTV.isEnabled = false
        resendTV.setTextColor(COLOR_DISABLED)

        cooldownTimer = object : CountDownTimer(OtpHelper.RESEND_COOLDOWN_MILLIS, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val seconds = (millisUntilFinished + 999) / 1000
                resendTV.text = "Resend Code (${seconds}s)"
            }

            override fun onFinish() {
                resendTV.text = "Resend Code"
                resendTV.isEnabled = true
                resendTV.setTextColor(COLOR_DARK)
            }
        }.start()
    }

    private fun handleResend() {
        if (resendCount >= OtpHelper.MAX_RESEND) return

        val newOtp = OtpHelper.generateOtp()
        val isSent = OtpHelper.sendOtpSms(this, phoneNumber, newOtp)
        if (!isSent) {
            showToast("Failed to resend OTP, please try again!")
            return
        }

        currentOtp = newOtp
        sentAt = System.currentTimeMillis()
        resendCount++
        otpET.text.clear()
        showToast("A new OTP code has been sent!")

        startExpiryTimer()
        updateResendInfo()

        if (resendCount >= OtpHelper.MAX_RESEND) {
            cooldownTimer?.cancel()
            resendTV.visibility = View.GONE
            resendInfoTV.visibility = View.GONE
            warningTV.text = "Maximum resend attempts reached."
            warningTV.visibility = View.VISIBLE
        } else {
            startCooldownTimer()
        }
    }

    private fun updateResendInfo() {
        val left = OtpHelper.MAX_RESEND - resendCount
        resendInfoTV.text = if (left == 1) "1 resend left" else "$left resends left"
    }

    private fun formatTime(millis: Long): String {
        val totalSeconds = (millis + 999) / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return "%02d:%02d".format(minutes, seconds)
    }

    private fun stopAllTimers() {
        expiryTimer?.cancel()
        cooldownTimer?.cancel()
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        stopAllTimers()
        super.onDestroy()
    }
}