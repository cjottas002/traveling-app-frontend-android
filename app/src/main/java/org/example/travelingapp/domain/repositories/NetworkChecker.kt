package org.example.travelingapp.domain.repositories

interface NetworkChecker {
    fun isInternetAvailable(): Boolean
}
