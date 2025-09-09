package com.example.modera.domain

import com.example.modera.data.User

// Enhanced Auth UI State with better error handling and validation
data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val error: AuthError? = null,
    val user: User? = null,
    val isLoginMode: Boolean = true, // true = Login, false = Register

    // Form fields
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val name: String = "",
    val age: String = "",

    // Enhanced validation with specific error messages
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val nameError: String? = null,
    val ageError: String? = null,

    // UI states
    val showPassword: Boolean = false,
    val showConfirmPassword: Boolean = false,

    // Additional features
    val rememberMe: Boolean = false,
    val isEmailVerificationSent: Boolean = false,
    val isPasswordResetSent: Boolean = false,
    val showForgotPassword: Boolean = false,
    val canResendVerification: Boolean = true,
    val verificationCooldown: Int = 0, // seconds

    // Social login states
    val isGoogleSignInLoading: Boolean = false,
    val isFacebookSignInLoading: Boolean = false,
    val isAppleSignInLoading: Boolean = false
) {
    // Computed properties for form validation
    val isFormValid: Boolean
        get() = if (isLoginMode) {
            email.isNotBlank() && password.isNotBlank() &&
                    emailError == null && passwordError == null
        } else {
            email.isNotBlank() && password.isNotBlank() &&
                    confirmPassword.isNotBlank() && name.isNotBlank() && age.isNotBlank() &&
                    emailError == null && passwordError == null &&
                    confirmPasswordError == null && nameError == null && ageError == null
        }

    val showLoadingIndicator: Boolean
        get() = isLoading || isGoogleSignInLoading || isFacebookSignInLoading || isAppleSignInLoading
}

// Enhanced error types for better UX
sealed class AuthError(val message: String, val isRetryable: Boolean = true) {
    object NetworkError : AuthError("Check your internet connection and try again", true)
    object InvalidCredentials : AuthError("Invalid email or password", false)
    object EmailAlreadyExists : AuthError("An account with this email already exists", false)
    object WeakPassword : AuthError("Password must be at least 8 characters with letters and numbers", false)
    object InvalidEmail : AuthError("Please enter a valid email address", false)
    object EmailNotVerified : AuthError("Please verify your email before signing in", false)
    object AccountDisabled : AuthError("Your account has been disabled. Contact support.", false)
    object TooManyAttempts : AuthError("Too many failed attempts. Try again later.", true)
    object ServerError : AuthError("Server error. Please try again later.", true)
    data class UnknownError(val msg: String) : AuthError(msg, true)
}

// Enhanced Profile UI State with more features
data class ProfileUiState(
    val user: User = User(),
    val isLoading: Boolean = false,
    val error: ProfileError? = null,

    // Order Status Counts with loading states
    val orderCounts: OrderCounts = OrderCounts(),
    val isOrderCountsLoading: Boolean = false,

    // Profile sections and actions
    val showDeleteConfirmation: Boolean = false,
    val isEditingProfile: Boolean = false,
    val isDeletingAccount: Boolean = false,
    val isLoggingOut: Boolean = false,

    // Additional features
    val showChangePasswordDialog: Boolean = false,
    val showNotificationSettings: Boolean = false,
    val showPrivacySettings: Boolean = false,
    val showLanguageSettings: Boolean = false,

    // Profile completion
    val profileCompletionPercentage: Int = 0,
    val missingProfileFields: List<String> = emptyList(),
    val showProfileCompletionBanner: Boolean = false,

    // Recent activities
    val recentActivities: List<ProfileActivity> = emptyList(),
    val isActivitiesLoading: Boolean = false,

    // Statistics
    val profileStats: ProfileStats = ProfileStats(),
    val isStatsLoading: Boolean = false,

    // Settings
    val notificationSettings: NotificationSettings = NotificationSettings(),
    val privacySettings: PrivacySettings = PrivacySettings()
)

// Enhanced Order Counts with more details
data class OrderCounts(
    val toPay: Int = 0,
    val toShip: Int = 0,
    val toReceive: Int = 0,
    val toRate: Int = 0,
    val completed: Int = 0,
    val cancelled: Int = 0,
    val returned: Int = 0,
    val total: Int = 0
) {
    val activeOrders: Int
        get() = toPay + toShip + toReceive
}

// Profile activity for recent actions
data class ProfileActivity(
    val id: String,
    val type: ActivityType,
    val title: String,
    val description: String,
    val timestamp: Long,
    val iconEmoji: String
)

enum class ActivityType {
    ORDER_PLACED, ORDER_DELIVERED, REVIEW_POSTED, PROFILE_UPDATED, TRY_ON_UPLOADED
}

// Profile statistics
data class ProfileStats(
    val totalOrders: Int = 0,
    val totalSpent: Double = 0.0,
    val reviewsWritten: Int = 0,
    val tryOnsShared: Int = 0,
    val likesReceived: Int = 0,
    val joinDate: String = "",
    val favoriteCategory: String = "",
    val averageRating: Double = 0.0
)

// Notification preferences
data class NotificationSettings(
    val orderUpdates: Boolean = true,
    val promotions: Boolean = true,
    val newArrivals: Boolean = true,
    val priceDrops: Boolean = true,
    val communityActivity: Boolean = true,
    val emailNotifications: Boolean = true,
    val pushNotifications: Boolean = true,
    val smsNotifications: Boolean = false
)

// Privacy settings
data class PrivacySettings(
    val showProfileToPublic: Boolean = true,
    val showOrderHistory: Boolean = false,
    val showTryOnHistory: Boolean = true,
    val allowDataCollection: Boolean = true,
    val shareDataWithPartners: Boolean = false
)

// Profile errors
sealed class ProfileError(val message: String, val isRetryable: Boolean = true) {
    object NetworkError : ProfileError("Unable to load profile. Check your connection.", true)
    object Unauthorized : ProfileError("Session expired. Please log in again.", false)
    object UpdateFailed : ProfileError("Failed to update profile. Try again.", true)
    object DeleteFailed : ProfileError("Failed to delete account. Try again.", true)
    data class ServerError(val msg: String) : ProfileError(msg, true)
}

// Enhanced Edit Profile State with better validation and features
data class EditProfileUiState(
    // Basic info
    val name: String = "",
    val age: String = "",
    val email: String = "",
    val phone: String = "",
    val country: String = "",
    val city: String = "",

    // Body measurements
    val height: String = "",
    val weight: String = "",
    val bodyShape: String = "",
    val shoeSize: String = "",
    val bra_size: String = "",

    // Preferences
    val stylePreferences: List<String> = emptyList(),
    val favoriteColors: List<String> = emptyList(),
    val favoriteBrands: List<String> = emptyList(),
    val budgetRange: String = "",

    // Profile picture
    val profilePictureUrl: String = "",
    val isUploadingPicture: Boolean = false,

    // Loading and error states
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val error: EditProfileError? = null,
    val successMessage: String? = null,

    // Field validation errors
    val nameError: String? = null,
    val ageError: String? = null,
    val emailError: String? = null,
    val phoneError: String? = null,
    val heightError: String? = null,
    val weightError: String? = null,

    // UI states
    val showBodyShapeHelper: Boolean = false,
    val showStylePreferencesDialog: Boolean = false,
    val showColorPicker: Boolean = false,
    val showCountryPicker: Boolean = false,
    val showDeleteProfilePicture: Boolean = false,

    // Data for dropdowns
    val availableBodyShapes: List<String> = listOf(
        "Apple", "Pear", "Hourglass", "Rectangle", "Inverted Triangle", "Oval"
    ),
    val availableStylePreferences: List<String> = listOf(
        "Casual", "Formal", "Sporty", "Bohemian", "Minimalist", "Vintage",
        "Streetwear", "Preppy", "Glamorous", "Alternative"
    ),
    val availableColors: List<String> = listOf(
        "Black", "White", "Gray", "Blue", "Red", "Green", "Pink",
        "Yellow", "Purple", "Orange", "Brown", "Navy", "Beige"
    ),
    val availableBudgetRanges: List<String> = listOf(
        "Under $50", "$50-$100", "$100-$200", "$200-$500", "Over $500"
    )
) {
    val isFormValid: Boolean
        get() = name.isNotBlank() && nameError == null &&
                age.isNotBlank() && ageError == null &&
                (email.isBlank() || emailError == null) &&
                (phone.isBlank() || phoneError == null) &&
                (height.isBlank() || heightError == null) &&
                (weight.isBlank() || weightError == null)

    val hasUnsavedChanges: Boolean
        get() = name.isNotBlank() || age.isNotBlank() || height.isNotBlank() ||
                weight.isNotBlank() || bodyShape.isNotBlank() ||
                stylePreferences.isNotEmpty() || favoriteColors.isNotEmpty()
}

// Edit profile errors
sealed class EditProfileError(val message: String, val field: String? = null) {
    object NetworkError : EditProfileError("Check your connection and try again")
    object SaveFailed : EditProfileError("Failed to save changes. Try again.")
    object ImageUploadFailed : EditProfileError("Failed to upload image. Try again.")
    data class ValidationError(val msg: String, val fieldName: String) : EditProfileError(msg, fieldName)
    data class ServerError(val msg: String) : EditProfileError(msg)
}

// Enhanced Write Review State with more features
data class WriteReviewUiState(
    // Review content
    val productId: String = "",
    val rating: Int = 0,
    val title: String = "",
    val comment: String = "",
    val sizePurchased: String = "",
    val fitRating: FitRating = FitRating.PERFECT_FIT,
    val recommend: Boolean = true,

    // Images
    val selectedImages: List<String> = emptyList(),
    val isUploadingImages: Boolean = false,
    val uploadProgress: Float = 0f,

    // Additional details
    val pros: List<String> = emptyList(),
    val cons: List<String> = emptyList(),
    val wearOccasions: List<String> = emptyList(),
    val qualityRating: Int = 0,
    val valueRating: Int = 0,
    val comfortRating: Int = 0,

    // States
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: ReviewError? = null,
    val isDraft: Boolean = false,
    val showExitConfirmation: Boolean = false,

    // Validation
    val ratingError: String? = null,
    val commentError: String? = null,
    val titleError: String? = null,

    // UI helpers
    val showFitGuide: Boolean = false,
    val showImagePicker: Boolean = false,
    val showProsConsHelper: Boolean = false,
    val characterCount: Int = 0,
    val maxCharacters: Int = 500
) {
    val isFormValid: Boolean
        get() = rating > 0 && comment.isNotBlank() &&
                ratingError == null && commentError == null && titleError == null

    val canSubmit: Boolean
        get() = isFormValid && !isLoading && !isUploadingImages

    val hasContent: Boolean
        get() = rating > 0 || comment.isNotBlank() || title.isNotBlank() ||
                selectedImages.isNotEmpty()
}

// Review errors
sealed class ReviewError(val message: String, val isRetryable: Boolean = true) {
    object NetworkError : ReviewError("Check your connection and try again", true)
    object SubmissionFailed : ReviewError("Failed to submit review. Try again.", true)
    object ImageUploadFailed : ReviewError("Failed to upload images. Try again.", true)
    object DuplicateReview : ReviewError("You've already reviewed this product", false)
    object InvalidProduct : ReviewError("Product not found", false)
    data class ValidationError(val msg: String) : ReviewError(msg, false)
    data class ServerError(val msg: String) : ReviewError(msg, true)
}

// Extension functions for common operations
fun AuthUiState.clearErrors(): AuthUiState = copy(
    error = null,
    emailError = null,
    passwordError = null,
    confirmPasswordError = null,
    nameError = null,
    ageError = null
)

fun EditProfileUiState.clearErrors(): EditProfileUiState = copy(
    error = null,
    nameError = null,
    ageError = null,
    emailError = null,
    phoneError = null,
    heightError = null,
    weightError = null
)

fun WriteReviewUiState.clearErrors(): WriteReviewUiState = copy(
    error = null,
    ratingError = null,
    commentError = null,
    titleError = null
)