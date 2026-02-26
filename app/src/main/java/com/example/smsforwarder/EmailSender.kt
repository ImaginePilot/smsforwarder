package com.example.smsforwarder

import android.util.Log
import java.util.Properties
import javax.mail.Authenticator
import javax.mail.Message
import javax.mail.PasswordAuthentication
import javax.mail.Session
import javax.mail.Transport
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeMessage

object EmailSender {
    private const val TAG = "EmailSender"

    fun sendEmail(host: String, port: String, user: String, pass: String, target: String, subject: String, body: String) {
        Log.d(TAG, "Starting email send process...")
        Log.d(TAG, "Host: $host, Port: $port, User: $user")
        
        val props = Properties()
        props["mail.smtp.auth"] = "true"
        props["mail.smtp.host"] = host
        props["mail.smtp.port"] = port
        
        // Handle common port configurations
        if (port == "465") {
            Log.d(TAG, "Configuring for SSL (Port 465)")
            props["mail.smtp.socketFactory.port"] = port
            props["mail.smtp.socketFactory.class"] = "javax.net.ssl.SSLSocketFactory"
            props["mail.smtp.socketFactory.fallback"] = "false"
            props["mail.smtp.ssl.enable"] = "true"
        } else {
            Log.d(TAG, "Configuring for STARTTLS (Port $port)")
            props["mail.smtp.starttls.enable"] = "true"
            props["mail.smtp.starttls.required"] = "true"
        }
        
        // Enable detailed JavaMail debug output
        // This output will appear in Logcat under the 'System.out' tag
        props["mail.debug"] = "true"
        
        // Timeouts to prevent hanging indefinitely
        props["mail.smtp.connectiontimeout"] = "15000"
        props["mail.smtp.timeout"] = "15000"

        val session = Session.getInstance(props, object : Authenticator() {
            override fun getPasswordAuthentication(): PasswordAuthentication {
                return PasswordAuthentication(user, pass)
            }
        })

        try {
            val message = MimeMessage(session)
            message.setFrom(InternetAddress(user))
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(target))
            message.setSubject(subject)
            message.setText(body)

            Log.d(TAG, "Attempting to send message...")
            Transport.send(message)
            Log.d(TAG, "Message sent successfully!")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send email: ${e.message}")
            Log.e(TAG, "Stack trace follows:")
            Log.e(TAG, Log.getStackTraceString(e))
            throw e
        }
    }
}
