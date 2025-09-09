package com.example.modera.data

import android.content.Context
import android.content.SharedPreferences
import com.example.modera.domain.UserRepository
import com.example.modera.domain.Constants
import com.example.modera.domain.ValidationUseCases
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : UserRepository {

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences(Constants.USER_PREFS, Context.MODE_PRIVATE)

    // Authentication Methods
    override suspend fun loginWithEmail(email: String, password: String): Result<User> {
        return try {
            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user ?: throw Exception("Login failed")

            // Get user data from Firestore
            val userData = try {
                getUserById(firebaseUser.uid).getOrThrow()
            } catch (e: Exception) {
                val newUser = User(
                    id = firebaseUser.uid,
                    email = firebaseUser.email ?: "",
                    name = firebaseUser.displayName ?: ""
                )
                createUser(newUser).getOrThrow()
            }

            saveUserSession(userData)
            Result.success(userData)
        } catch (e: FirebaseAuthInvalidUserException) {
            Result.failure(Exception("User not found, Please Register!"))
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            Result.failure(Exception("Email or Password Wrong!"))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Login Unsuccessful"))
        }
    }

    override suspend fun registerWithEmail(email: String, password: String, user: User): Result<User> {
        return try {
            if (!ValidationUseCases().validateEmail(email)) {
                return Result.failure(Exception(Constants.Errors.INVALID_EMAIL))
            }

            if (password.length < Constants.MIN_PASSWORD_LENGTH) {
                return Result.failure(Exception(Constants.Errors.PASSWORD_TOO_SHORT))
            }
            // Create Firebase Auth user
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user ?: throw Exception("Registration failed")

            // Create user document in Firestore
            val newUser = user.copy(id = firebaseUser.uid)
            val createdUser = createUser(newUser).getOrThrow()

            // Save user session locally
            saveUserSession(createdUser)

            Result.success(createdUser)
        }catch (e: FirebaseAuthUserCollisionException) {
                Result.failure(Exception("This email already register!"))

        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Register Unsuccessful"))
        }
    }

    override suspend fun loginWithGoogle(idToken: String): Result<User> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = firebaseAuth.signInWithCredential(credential).await()
            val firebaseUser = result.user ?: throw Exception("Google sign in failed")

            // Check if user exists in Firestore
            val existingUser = try {
                getUserById(firebaseUser.uid).getOrNull()
            } catch (e: Exception) {
                null
            }

            val userData = if (existingUser != null) {
                // Existing user
                existingUser
            } else {
                // New user - create profile
                val newUser = User(
                    id = firebaseUser.uid,
                    email = firebaseUser.email ?: "",
                    name = firebaseUser.displayName ?: "",
                    profileImageUrl = firebaseUser.photoUrl?.toString() ?: ""
                )
                createUser(newUser).getOrThrow()
            }

            // Save user session locally
            saveUserSession(userData)

            Result.success(userData)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout(): Result<Unit> {
        return try {
            firebaseAuth.signOut()
            clearUserSession()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCurrentUser(): User? {
        return try {
            val firebaseUser = firebaseAuth.currentUser
            if (firebaseUser != null) {
                getUserById(firebaseUser.uid).getOrNull()
            } else {
                // Try to get from local session
                getUserSession()
            }
        } catch (e: Exception) {
            null
        }
    }

    override fun isUserLoggedIn(): Flow<Boolean> = flow {
        emit(firebaseAuth.currentUser != null)
    }

    // User CRUD Operations
    override suspend fun createUser(user: User): Result<User> {
        return try {
            firestore.collection(Constants.USERS_COLLECTION)
                .document(user.id)
                .set(user)
                .await()

            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getUserById(userId: String): Result<User> {
        return try {
            val document = firestore.collection(Constants.USERS_COLLECTION)
                .document(userId)
                .get()
                .await()

            if (document.exists()) {
                val user = document.toObject(User::class.java)
                    ?: throw Exception("Failed to parse user data")
                Result.success(user)
            } else {
                throw Exception("User not found")
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateUser(user: User): Result<User> {
        return try {
            firestore.collection(Constants.USERS_COLLECTION)
                .document(user.id)
                .set(user)
                .await()

            // Update local session
            saveUserSession(user)

            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteUser(userId: String): Result<Unit> {
        return try {
            // Delete from Firestore
            firestore.collection(Constants.USERS_COLLECTION)
                .document(userId)
                .delete()
                .await()

            // Delete Firebase Auth account
            firebaseAuth.currentUser?.delete()?.await()

            // Clear local session
            clearUserSession()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // User Preferences
    override suspend fun getUserPreferences(userId: String): Result<UserPreferences> {
        return try {
            val document = firestore.collection(Constants.USERS_COLLECTION)
                .document(userId)
                .collection("preferences")
                .document("settings")
                .get()
                .await()

            if (document.exists()) {
                val preferences = document.toObject(UserPreferences::class.java)
                    ?: UserPreferences()
                Result.success(preferences)
            } else {
                // Return default preferences
                Result.success(UserPreferences())
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateUserPreferences(userId: String, preferences: UserPreferences): Result<UserPreferences> {
        return try {
            firestore.collection(Constants.USERS_COLLECTION)
                .document(userId)
                .collection("preferences")
                .document("settings")
                .set(preferences)
                .await()

            Result.success(preferences)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Local Session Management
    override suspend fun saveUserSession(user: User) {
        with(sharedPreferences.edit()) {
            putBoolean(Constants.IS_LOGGED_IN, true)
            putString(Constants.USER_EMAIL, user.email)
            putString(Constants.USER_ID, user.id)
            apply()
        }
    }

    override suspend fun clearUserSession() {
        with(sharedPreferences.edit()) {
            clear()
            apply()
        }
    }

    override suspend fun getUserSession(): User? {
        return try {
            val isLoggedIn = sharedPreferences.getBoolean(Constants.IS_LOGGED_IN, false)
            val userId = sharedPreferences.getString(Constants.USER_ID, null)

            if (isLoggedIn && userId != null) {
                getUserById(userId).getOrNull()
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
}