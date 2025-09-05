package com.example.modera.domain

// utils/Constants.kt
object Constants {
    // Navigation Routes
    object Routes {
        const val AUTH = "auth"
        const val HOME = "home"
        const val CATEGORIES = "categories"
        const val CART = "cart"
        const val PROFILE = "profile"
        const val SETTINGS = "settings"
        const val FIT_PREVIEW = "fit_preview"
        const val WISHLIST = "wishlist"
        const val RETURNS_REFUNDS = "returns_refunds"
        const val HELP_CENTER = "help_center"
    }

    // Firebase Collections
    const val USERS_COLLECTION = "users"
    const val REVIEWS_COLLECTION = "reviews"
    const val ORDERS_COLLECTION = "orders"

    // Shared Preferences
    const val USER_PREFS = "user_preferences"
    const val IS_LOGGED_IN = "is_logged_in"
    const val USER_EMAIL = "user_email"
    const val USER_ID = "user_id"

    // Validation
    const val MIN_PASSWORD_LENGTH = 6
    const val MIN_NAME_LENGTH = 2
    const val MIN_AGE = 13
    const val MAX_AGE = 120
    const val EMAIL_PATTERN = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\$"

    // Error Messages
    object Errors {
        const val INVALID_EMAIL = "Please enter a valid email address"
        const val PASSWORD_TOO_SHORT = "Password must be at least 6 characters"
        const val NAME_TOO_SHORT = "Name must be at least 2 characters"
        const val INVALID_AGE = "Age must be between 13 and 120"
        const val PASSWORDS_DONT_MATCH = "Passwords don't match"
        const val NETWORK_ERROR = "Network error. Please try again."
        const val AUTH_FAILED = "Authentication failed"
    }

    // UI Constants
    const val ANIMATION_DURATION = 300
    const val SPLASH_DELAY = 2000L

    // Body Measurements
    object Body {
        val SHAPES = listOf("Apple", "Pear", "Hourglass", "Rectangle", "Inverted Triangle")
        val HEIGHTS_CM = (140..200).step(5).map { "$it cm" }
        val WEIGHTS_KG = (40..120).step(5).map { "$it kg" }
        val SIZES = listOf("XS", "S", "M", "L", "XL", "XXL")
    }

    // Style Preferences
    val STYLE_OPTIONS = listOf("Feminine", "Masculine", "Kids", "Casual", "Formal", "Unisex")

    // Order Status
    object OrderStatus {
        const val TO_PAY = "To Pay"
        const val TO_SHIP = "To Ship"
        const val TO_RECEIVE = "To Receive"
        const val TO_RATE = "To Rate"
    }

    // Fit Ratings
    object FitRating {
        const val TOO_SMALL = "Too Small"
        const val SLIGHTLY_SMALL = "Runs Small"
        const val PERFECT_FIT = "Perfect Fit"
        const val SLIGHTLY_LARGE = "Runs Large"
        const val TOO_LARGE = "Too Large"
    }

    object ProfileMenu {
        const val FIT_PREVIEW = "Fit Preview"
        const val WISHLIST = "Wishlist"
        const val RETURN_REFUND = "Return & Refund"
        const val HELP_CENTER = "Help Center"
        const val SETTINGS = "Settings"
        const val LOGOUT = "Logout"
    }


}