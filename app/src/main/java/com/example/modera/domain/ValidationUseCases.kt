package com.example.modera.domain

class ValidationUseCases {

    companion object {
        // Move constants here or create a separate Constants object
        const val EMAIL_PATTERN = "[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+"
        const val MIN_PASSWORD_LENGTH = 8
    }

    fun validateEmail(email: String): Boolean {
        return email.matches(EMAIL_PATTERN.toRegex())
    }

    fun validatePassword(password: String): Boolean {
        return password.length >= MIN_PASSWORD_LENGTH
    }

    fun validateName(name: String): Boolean {
        return name.trim().length >= 2
    }

    fun validateAge(age: String): Boolean {
        return try {
            val ageInt = age.toInt()
            ageInt in 13..120
        } catch (e: NumberFormatException) {
            false
        }
    }

    fun validateHeight(height: String): Boolean {
        return try {
            val heightInt = height.toInt()
            heightInt in 50..300 // cm
        } catch (e: NumberFormatException) {
            false
        }
    }

    fun validateWeight(weight: String): Boolean {
        return try {
            val weightInt = weight.toInt()
            weightInt in 20..500 // kg
        } catch (e: NumberFormatException) {
            false
        }
    }
}
