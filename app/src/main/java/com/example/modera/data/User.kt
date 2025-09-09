package com.example.modera.data

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class User(
    @DocumentId
    val id: String = "",
    val email: String = "",
    val name: String = "",
    val age: Int = 0,
    val height: Int = 0, // in cm
    val weight: Int = 0, // in kg
    val bodyShape: String = "",
    val stylePreferences: List<String> = emptyList(),
    val country: String = "",
    val profileImageUrl: String = "",
    @ServerTimestamp
    val createdAt: Date? = null,
    @ServerTimestamp
    val updatedAt: Date? = null
)
data class UserMeasurements(
    val chest: Int = 0, // in cm
    val waist: Int = 0,
    val hips: Int = 0,
    val shoulders: Int = 0,
    val inseam: Int = 0,
    val armLength: Int = 0
)

data class UserPreferences(
    val notificationsEnabled: Boolean = true,
    val language: String = "en",
    val currency: String = "USD",
    val measurementUnit: String = "metric" // metric or imperial
)