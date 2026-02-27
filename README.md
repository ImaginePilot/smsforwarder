# SMS Forwarder for Android

A lightweight and efficient Android application that automatically forwards incoming SMS messages to a designated email address using the SMTP protocol. Built with Jetpack Compose and JavaMail.

## 🚀 Features

*   **Automatic Forwarding:** Forwards all received SMS messages in real-time.
*   **SMTP Configuration:** Fully configurable SMTP settings (Host, Port, Username, Password).
*   **Target Email:** Choose any recipient email address.
*   **Connection Verification:** Built-in "Verify & Send Test Email" button to ensure your configuration is correct.
*   **Permission Management:** Modern runtime permission handling for SMS access.
*   **Security:** Supports both SSL (Port 465) and STARTTLS (Port 587/other).

## 🛠 Tech Stack

*   **Language:** Kotlin
*   **UI Framework:** Jetpack Compose
*   **Email Library:** [JavaMail (Android Edition)](https://javaee.github.io/javamail/)
*   **Background Processing:** BroadcastReceiver & Coroutines

## 📋 Prerequisites

To use this app, you will need:
1.  An Android device running Android 7.0 (API 24) or higher.
2.  An email account with SMTP access enabled.
3.  **Important:** If using Gmail or Outlook, you must generate an **App Password**. Regular account passwords will likely be blocked for security reasons.

## ⚙️ Configuration

1.  **SMTP Host:** e.g., `smtp.gmail.com` or `smtp.office365.com`.
2.  **SMTP Port:** Usually `587` for STARTTLS or `465` for SSL.
3.  **Sender Email:** The email address that will send the messages.
4.  **App Password:** The specialized password generated from your email provider's security settings.
5.  **Forward to Email:** The destination address where you want to receive the SMS logs.

## 🔒 Permissions

The app requires the following permissions to function:
*   `RECEIVE_SMS`: To detect when a new message arrives.
*   `READ_SMS`: To read the content and sender of the message.
*   `INTERNET`: To send the email via SMTP.
*   `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`: (Optional) Recommended to prevent the system from killing the background receiver.

## ⚠️ Disclaimer

This application handles sensitive personal data (SMS messages). 
*   **Privacy:** Messages are sent directly from your device to your SMTP server. No third-party servers are involved.
*   **Security:** Ensure you use an App Password and keep your credentials safe.
*   **Google Play:** Note that SMS forwarding apps are subject to strict policies on the Google Play Store. This app is primarily intended for personal use and sideloading.

## 📜 License

This project is licensed under the MIT License - see the LICENSE file for details.
