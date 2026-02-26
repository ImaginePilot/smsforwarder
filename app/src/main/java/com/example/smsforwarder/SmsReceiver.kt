package com.example.smsforwarder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            for (message in messages) {
                val sender = message.displayOriginatingAddress
                val body = message.displayMessageBody
                val content = "From: $sender\nMessage: $body"
                
                forwardEmail(context, content)
            }
        }
    }

    private fun forwardEmail(context: Context, content: String) {
        val prefs = context.getSharedPreferences("Settings", Context.MODE_PRIVATE)
        val host = prefs.getString("smtp_host", "") ?: ""
        val port = prefs.getString("smtp_port", "587") ?: "587"
        val user = prefs.getString("email_user", "") ?: ""
        val pass = prefs.getString("email_pass", "") ?: ""
        val target = prefs.getString("target_email", "") ?: ""

        if (host.isNotEmpty() && user.isNotEmpty() && pass.isNotEmpty() && target.isNotEmpty()) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    EmailSender.sendEmail(host, port, user, pass, target, "Forwarded SMS", content)
                } catch (e: Exception) {
                    Log.e("SmsReceiver", "Failed to send email", e)
                }
            }
        }
    }
}
