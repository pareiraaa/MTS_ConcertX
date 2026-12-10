package com.concertx.app.utils

import android.content.Context
import android.os.Build
import android.telephony.SmsManager
import android.util.Log

object OtpHelper {

    const val OTP_EXPIRY_MILLIS = 3 * 60 * 1000L
    const val RESEND_COOLDOWN_MILLIS = 30 * 1000L
    const val MAX_RESEND = 3

    fun generateOtp(): String {
        return (100000..999999).random().toString()
    }

    fun sendOtpSms(context: Context, phoneNumber: String, otp: String): Boolean {
        // Buat tes di logcat karena otp sms gabisa masuk
        Log.d("ConcertX_OTP", "OTP for $phoneNumber: $otp")

        return try {
            val smsManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(SmsManager::class.java)
            } else {
                @Suppress("DEPRECATION")
                SmsManager.getDefault()
            }

            val message = "Your ConcertX OTP code is $otp. It will expire in 3 minutes."
            smsManager.sendTextMessage(phoneNumber, null, message, null, null)
            true
        } catch (e: Exception) {
            false
        }
    }
}