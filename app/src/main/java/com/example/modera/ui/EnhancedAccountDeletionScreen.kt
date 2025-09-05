@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.modera.ui.account

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay

enum class DeletionStep {
    INITIAL_WARNING,
    DATA_EXPORT,
    CONFIRMATION,
    COUNTDOWN,
    PROCESSING,
    COMPLETED
}

data class UserDataSummary(
    val orders: Int = 0,
    val reviews: Int = 0,
    val wishlistItems: Int = 0,
    val addresses: Int = 0,
    val paymentMethods: Int = 0,
    val photos: Int = 0
)

@Composable
fun EnhancedAccountDeletionScreen(
    viewModel: AccountDeletionViewModel = viewModel(),
    onNavigateBack: () -> Unit,
    onAccountDeleted: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var currentStep by remember { mutableStateOf(DeletionStep.INITIAL_WARNING) }
    var showExportDialog by remember { mutableStateOf(false) }
    var countdownSeconds by remember { mutableStateOf(30) }
    var isExported by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    // Sample user data - replace with actual data from ViewModel
    val userDataSummary = remember {
        UserDataSummary(
            orders = 12,
            reviews = 8,
            wishlistItems = 25,
            addresses = 3,
            paymentMethods = 2,
            photos = 15
        )
    }

    LaunchedEffect(currentStep) {
        if (currentStep == DeletionStep.COUNTDOWN && countdownSeconds > 0) {
            delay(1000)
            countdownSeconds -= 1
        } else if (currentStep == DeletionStep.COUNTDOWN && countdownSeconds == 0) {
            currentStep = DeletionStep.PROCESSING
            delay(3000) // Simulate processing time
            viewModel.deleteAccount()
            onAccountDeleted()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onNavigateBack,
                enabled = currentStep != DeletionStep.PROCESSING && currentStep != DeletionStep.COUNTDOWN
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = if (currentStep != DeletionStep.PROCESSING && currentStep != DeletionStep.COUNTDOWN)
                        Color.Black else Color.Gray
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "MODERA",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                letterSpacing = 1.sp
            )
        }

        // Progress Indicator
        LinearProgressIndicator(
            progress = when (currentStep) {
                DeletionStep.INITIAL_WARNING -> 0.2f
                DeletionStep.DATA_EXPORT -> 0.4f
                DeletionStep.CONFIRMATION -> 0.6f
                DeletionStep.COUNTDOWN -> 0.8f
                DeletionStep.PROCESSING, DeletionStep.COMPLETED -> 1.0f
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            color = Color.Red,
            trackColor = Color.Gray.copy(alpha = 0.3f)
        )

        // Content based on current step
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            when (currentStep) {
                DeletionStep.INITIAL_WARNING -> {
                    InitialWarningStep(
                        userDataSummary = userDataSummary,
                        onContinue = { currentStep = DeletionStep.DATA_EXPORT },
                        onCancel = onNavigateBack
                    )
                }

                DeletionStep.DATA_EXPORT -> {
                    DataExportStep(
                        userDataSummary = userDataSummary,
                        onExport = { showExportDialog = true },
                        onSkipExport = {
                            isExported = false
                            currentStep = DeletionStep.CONFIRMATION
                        },
                        onContinue = {
                            isExported = true
                            currentStep = DeletionStep.CONFIRMATION
                        },
                        isExported = isExported
                    )
                }

                DeletionStep.CONFIRMATION -> {
                    ConfirmationStep(
                        onConfirm = {
                            countdownSeconds = 30
                            currentStep = DeletionStep.COUNTDOWN
                        },
                        onCancel = onNavigateBack
                    )
                }

                DeletionStep.COUNTDOWN -> {
                    CountdownStep(
                        secondsRemaining = countdownSeconds,
                        onCancel = {
                            currentStep = DeletionStep.INITIAL_WARNING
                            countdownSeconds = 30
                        }
                    )
                }

                DeletionStep.PROCESSING -> {
                    ProcessingStep()
                }

                DeletionStep.COMPLETED -> {
                    // This won't be shown as user will be navigated away
                }
            }
        }
    }

    // Export Dialog
    if (showExportDialog) {
        DataExportDialog(
            userDataSummary = userDataSummary,
            onExportConfirm = {
                showExportDialog = false
                viewModel.exportUserData()
                isExported = true
            },
            onDismiss = { showExportDialog = false }
        )
    }
}

@Composable
private fun InitialWarningStep(
    userDataSummary: UserDataSummary,
    onContinue: () -> Unit,
    onCancel: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Warning Icon
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = null,
            tint = Color.Red,
            modifier = Modifier.size(64.dp)
        )

        Text(
            text = "Delete Account",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            textAlign = TextAlign.Center
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.Red.copy(alpha = 0.1f)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "⚠️ Warning",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Red,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Text(
                    text = "Are you sure you want to delete your account and erase all related data?",
                    fontSize = 14.sp,
                    color = Color.Black,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Text(
                    text = "This action cannot be reversed.",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Red
                )
            }
        }

        // Data Summary
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "Data to be deleted:",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                DataSummaryRow("Order History", "${userDataSummary.orders} orders")
                DataSummaryRow("Reviews", "${userDataSummary.reviews} reviews")
                DataSummaryRow("Wishlist", "${userDataSummary.wishlistItems} items")
                DataSummaryRow("Saved Addresses", "${userDataSummary.addresses} addresses")
                DataSummaryRow("Payment Methods", "${userDataSummary.paymentMethods} cards")
                DataSummaryRow("Photos", "${userDataSummary.photos} images")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Action Buttons
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onContinue,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Red,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Continue with Deletion",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Keep My Account",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun DataExportStep(
    userDataSummary: UserDataSummary,
    onExport: () -> Unit,
    onSkipExport: () -> Unit,
    onContinue: () -> Unit,
    isExported: Boolean
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Download,
            contentDescription = null,
            tint = Color.Black,
            modifier = Modifier.size(48.dp)
        )

        Text(
            text = "Export Your Data",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Before we delete your account, would you like to download a copy of your data?",
            fontSize = 14.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFF8F9FA)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "Your data includes:",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                ExportDataRow("Order history and receipts", Icons.Default.Receipt)
                ExportDataRow("Reviews and ratings", Icons.Default.Star)
                ExportDataRow("Wishlist items", Icons.Default.Favorite)
                ExportDataRow("Address book", Icons.Default.LocationOn)
                ExportDataRow("Try-on photos", Icons.Default.Photo)
                ExportDataRow("Account preferences", Icons.Default.Settings)
            }
        }

        if (isExported) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.Green.copy(alpha = 0.1f)
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color.Green,
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "Data export completed successfully!",
                        fontSize = 14.sp,
                        color = Color.Black,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Action Buttons
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!isExported) {
                Button(
                    onClick = onExport,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Black,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = "Export My Data",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                Button(
                    onClick = onContinue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Red,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Continue to Delete Account",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            OutlinedButton(
                onClick = if (isExported) onContinue else onSkipExport,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (isExported) Color.Black else Color.Gray
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = if (isExported) "Continue" else "Skip Export",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun ConfirmationStep(
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Icon(
            imageVector = Icons.Default.DeleteForever,
            contentDescription = null,
            tint = Color.Red,
            modifier = Modifier.size(64.dp)
        )

        Text(
            text = "Final Confirmation",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            textAlign = TextAlign.Center
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.Red.copy(alpha = 0.1f)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "⚠️ Last Chance",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Red,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Text(
                    text = "Once you confirm, we will immediately begin the account deletion process. This action is permanent and cannot be undone.",
                    fontSize = 14.sp,
                    color = Color.Black,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Final Confirmation Buttons
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onConfirm,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Red,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Yes, Delete My Account Permanently",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }

            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Cancel - Keep My Account",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun CountdownStep(
    secondsRemaining: Int,
    onCancel: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Countdown Circle
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(120.dp)
        ) {
            CircularProgressIndicator(
                progress = (30 - secondsRemaining) / 30f,
                modifier = Modifier.size(120.dp),
                color = Color.Red,
                strokeWidth = 8.dp
            )

            Text(
                text = secondsRemaining.toString(),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Red
            )
        }

        Text(
            text = "Account Deletion Starting",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Your account will be permanently deleted in $secondsRemaining seconds.",
            fontSize = 16.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.Orange.copy(alpha = 0.1f)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "This is your final opportunity to cancel the deletion process.",
                fontSize = 14.sp,
                color = Color.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(16.dp),
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onCancel,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = "STOP DELETION - KEEP MY ACCOUNT",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ProcessingStep() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(48.dp),
            color = Color.Red,
            strokeWidth = 4.dp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Deleting Your Account...",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Text(
            text = "Please wait while we securely delete all your data.",
            fontSize = 14.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
private fun DataSummaryRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = Color.Gray
        )
        Text(
            text = value,
            fontSize = 14.sp,
            color = Color.Black,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun ExportDataRow(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.Gray,
            modifier = Modifier.size(16.dp)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = label,
            fontSize = 14.sp,
            color = Color.Black
        )
    }
}

@Composable
private fun DataExportDialog(
    userDataSummary: UserDataSummary,
    onExportConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp)
            ) {
                Text(
                    text = "Export Data",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "We'll create a ZIP file containing all your account data. This may take a few moments.",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color.Gray
                        )
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = onExportConfirm,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Black,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Export")
                    }
                }
            }
        }
    }
}