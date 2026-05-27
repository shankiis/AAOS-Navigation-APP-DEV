package com.example.navigationapp;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.webkit.WebView;

public class ErrorHandler {

    private final Context context;

    public ErrorHandler(Context context) {
        this.context = context;
    }

    public String getUserFriendlyMessage(int errorCode, String description) {
        if (!isNetworkAvailable()) {
            return "No internet connection. Please check your network settings.\nAuto-retrying in 5 seconds...";
        }

        // Using correct error codes from WebViewClient
        switch (errorCode) {
            case WebViewClientHelper.ERROR_TIMEOUT:
                return "Connection timeout. The server is taking too long to respond.\nRetrying...";
            case WebViewClientHelper.ERROR_CONNECT:
            case WebViewClientHelper.ERROR_FAILED_SSL_HANDSHAKE:
                return "Cannot connect to Google Maps. Please check your internet connection.\nRetrying...";
            case WebViewClientHelper.ERROR_HOST_LOOKUP:
                return "Cannot resolve host. Please check your DNS settings.\nRetrying...";
            case WebViewClientHelper.ERROR_UNSUPPORTED_SCHEME:
                return "Unsupported content type.\nRetrying...";
            default:
                return "Loading error: " + description + "\nRetrying...";
        }
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager = (ConnectivityManager)
                context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }
}