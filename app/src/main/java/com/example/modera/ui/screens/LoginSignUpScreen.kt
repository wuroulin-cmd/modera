@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.modera.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.modera.ui.viewmodels.AuthViewModel

@Composable
fun LoginSignUpScreen(
    viewModel: AuthViewModel = viewModel(),
    onNavigateToProfile: () -> Unit,
    onNavigateToLogin:()->Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    // Check if user is authenticated
    LaunchedEffect(uiState.isLoggedIn) {
        if (uiState.isLoggedIn) {
            onNavigateToProfile()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "MODERA",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                letterSpacing = 2.sp
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Toggle between Login and Sign Up
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            TextButton(
                onClick = {
                    if (!uiState.isLoginMode) viewModel.toggleMode()
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Log In",
                    color = if (uiState.isLoginMode) Color.Black else Color.Gray,
                    fontSize = 18.sp,
                    fontWeight = if (uiState.isLoginMode) FontWeight.Bold else FontWeight.Normal
                )
            }

            TextButton(
                onClick = {
                    if (uiState.isLoginMode) viewModel.toggleMode()
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Sign Up",
                    color = if (!uiState.isLoginMode) Color.Black else Color.Gray,
                    fontSize = 18.sp,
                    fontWeight = if (!uiState.isLoginMode) FontWeight.Bold else FontWeight.Normal
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        if (uiState.isLoginMode) {
            // Login Form
            LoginForm(
                email = uiState.email,
                password = uiState.password,
                onEmailChange = viewModel::updateEmail,
                onPasswordChange = viewModel::updatePassword,
                onLogin = viewModel::login,
                isLoading = uiState.isLoading,
                error = uiState.error
            )
        } else {
            // Sign Up Form
            SignUpForm(
                email = uiState.email,
                password = uiState.password,
                confirmPassword = uiState.confirmPassword,
                name = uiState.name,
                age = uiState.age,
                selectedStyles = uiState.stylePreferences.toSet(),
                styleOptions = listOf("Feminine", "Masculine", "Kids", "Casual", "Formal", "Unisex"),
                onEmailChange = viewModel::updateEmail,
                onPasswordChange = viewModel::updatePassword,
                onConfirmPasswordChange = viewModel::updateConfirmPassword,
                onNameChange = viewModel::updateName,
                onAgeChange = viewModel::updateAge,
                onStyleToggle = { style ->
                    val currentStyles = uiState.stylePreferences.toMutableList()
                    if (currentStyles.contains(style)) {
                        currentStyles.remove(style)
                    } else {
                        currentStyles.add(style)
                    }
                    viewModel.updateStylePreferences(currentStyles)
                },
                onSignUp = viewModel::register,
                isLoading = uiState.isLoading,
                error = uiState.error,
                isEmailValid = uiState.isEmailValid,
                isPasswordValid = uiState.isPasswordValid,
                isNameValid = uiState.isNameValid,
                isAgeValid = uiState.isAgeValid,
                passwordsMatch = uiState.passwordsMatch
            )
        }
    }
}

@Composable
private fun LoginForm(
    email: String,
    password: String,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLogin: () -> Unit,
    isLoading: Boolean,
    error: String?
) {
    Column {
        // Email Input
        OutlinedTextField(
            value = email,
            onValueChange = onEmailChange,
            label = { Text("EMAIL ADDRESS", fontSize = 12.sp, color = Color.Gray) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Black,
                unfocusedBorderColor = Color.Gray,
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color.Gray
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Password Input
        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = { Text("PASSWORD", fontSize = 12.sp, color = Color.Gray) },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Black,
                unfocusedBorderColor = Color.Gray,
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color.Gray
            )
        )

        Spacer(modifier = Modifier.height(40.dp))

        // Login Button
        Button(
            onClick = onLogin,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(4.dp),
            enabled = !isLoading && email.isNotBlank() && password.isNotBlank()
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.White
                )
            } else {
                Text(
                    text = "Log In",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // OR Divider
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = Color.Gray)
            Text(
                text = "OR",
                modifier = Modifier.padding(horizontal = 16.dp),
                color = Color.Gray,
                fontSize = 14.sp
            )
            HorizontalDivider(modifier = Modifier.weight(1f), color = Color.Gray)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Google Sign In Button
        OutlinedButton(
            onClick = { /* TODO: Google Sign In */ },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = Color.Black
            ),
            border = BorderStroke(
                width = 1.dp,
                brush = SolidColor(Color.Gray)
            ),
            shape = RoundedCornerShape(4.dp)
        ) {
            // Google Icon placeholder
            Text("G", modifier = Modifier.padding(end = 8.dp))
            Text("Continue with Google")
        }

        // Error Display
        if (error != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SignUpForm(
    email: String,
    password: String,
    confirmPassword: String,
    name: String,
    age: String,
    selectedStyles: Set<String>,
    styleOptions: List<String>,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onAgeChange: (String) -> Unit,
    onStyleToggle: (String) -> Unit,
    onSignUp: () -> Unit,
    isLoading: Boolean,
    error: String?,
    isEmailValid: Boolean,
    isPasswordValid: Boolean,
    isNameValid: Boolean,
    isAgeValid: Boolean,
    passwordsMatch: Boolean
) {
    Column {
        // Name Input
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text("FULL NAME", fontSize = 12.sp, color = Color.Gray) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Black,
                unfocusedBorderColor = Color.Gray
            ),
            isError = !isNameValid && name.isNotBlank()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Age Input
        OutlinedTextField(
            value = age,
            onValueChange = onAgeChange,
            label = { Text("AGE", fontSize = 12.sp, color = Color.Gray) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Black,
                unfocusedBorderColor = Color.Gray
            ),
            isError = !isAgeValid && age.isNotBlank()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Email Input
        OutlinedTextField(
            value = email,
            onValueChange = onEmailChange,
            label = { Text("EMAIL ADDRESS", fontSize = 12.sp, color = Color.Gray) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Black,
                unfocusedBorderColor = Color.Gray
            ),
            isError = !isEmailValid && email.isNotBlank()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Password Input
        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = { Text("PASSWORD", fontSize = 12.sp, color = Color.Gray) },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Black,
                unfocusedBorderColor = Color.Gray
            ),
            isError = !isPasswordValid && password.isNotBlank()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Confirm Password Input
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = onConfirmPasswordChange,
            label = { Text("CONFIRM PASSWORD", fontSize = 12.sp, color = Color.Gray) },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Black,
                unfocusedBorderColor = Color.Gray
            ),
            isError = !passwordsMatch && confirmPassword.isNotBlank()
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Style Preferences
        Text(
            text = "YOUR STYLE",
            fontSize = 12.sp,
            color = Color.Gray,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Style Options Grid
        val chunkedStyles = styleOptions.chunked(2)
        chunkedStyles.forEach { rowStyles ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowStyles.forEach { style ->
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = selectedStyles.contains(style),
                            onCheckedChange = { onStyleToggle(style) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = Color.Black,
                                uncheckedColor = Color.Gray
                            )
                        )
                        Text(
                            text = style,
                            fontSize = 14.sp,
                            color = Color.Black,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }
                // Add empty space if odd number of items in row
                if (rowStyles.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Create Account Button
        Button(
            onClick = onSignUp,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(4.dp),
            enabled = !isLoading &&
                    name.isNotBlank() &&
                    age.isNotBlank() &&
                    email.isNotBlank() &&
                    password.isNotBlank() &&
                    confirmPassword.isNotBlank() &&
                    passwordsMatch &&
                    isNameValid &&
                    isAgeValid &&
                    isEmailValid &&
                    isPasswordValid
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.White
                )
            } else {
                Text(
                    text = "Create Account",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // OR Divider
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = Color.Gray)
            Text(
                text = "OR",
                modifier = Modifier.padding(horizontal = 16.dp),
                color = Color.Gray,
                fontSize = 14.sp
            )
            HorizontalDivider(modifier = Modifier.weight(1f), color = Color.Gray)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Google Sign Up Button
        OutlinedButton(
            onClick = { /* TODO: Google Sign Up */ },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = Color.Black
            ),
            border = BorderStroke(
                width = 1.dp,
                brush = SolidColor(Color.Gray)
            ),
            shape = RoundedCornerShape(4.dp)
        ) {
            Text("G", modifier = Modifier.padding(end = 8.dp))
            Text("Continue with Google")
        }

        // Error Display
        if (error != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }
}