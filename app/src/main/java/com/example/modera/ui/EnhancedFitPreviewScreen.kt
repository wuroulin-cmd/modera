@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.modera.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

data class CommunityTryOn(
    val id: String,
    val userId: String,
    val userName: String,
    val height: String,
    val weight: String,
    val bodyShape: String,
    val size: String,
    val rating: Int, // 1-5 stars
    val comment: String,
    val imageUrl: String,
    val isVerified: Boolean = false,
    val likes: Int = 0,
    val timestamp: String
)

data class FitData(
    val height: String,
    val weight: String,
    val bodyShape: String,
    val size: String
)

@Composable
fun EnhancedFitPreviewScreen(
    productId: String,
    viewModel: EnhancedFitPreviewViewModel = viewModel(),
    onNavigateBack: () -> Unit,
    onUploadTryOn: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedTab by remember { mutableStateOf("preview") }
    var filterByBodyType by remember { mutableStateOf(false) }
    var userFitData by remember {
        mutableStateOf(FitData("160 cm", "50 kg", "Apple", "M"))
    }

    // Sample community data
    val communityTryOns = remember {
        listOf(
            CommunityTryOn(
                id = "1",
                userId = "user1",
                userName = "Sarah M.",
                height = "160 cm",
                weight = "50 kg",
                bodyShape = "Apple",
                size = "M",
                rating = 5,
                comment = "Perfect fit! The fabric is soft and comfortable. True to size.",
                imageUrl = "",
                isVerified = true,
                likes = 24,
                timestamp = "2 days ago"
            ),
            CommunityTryOn(
                id = "2",
                userId = "user2",
                userName = "Emma K.",
                height = "165 cm",
                weight = "55 kg",
                bodyShape = "Hourglass",
                size = "M",
                rating = 4,
                comment = "Looks great! Slightly loose around the waist but overall happy with the purchase.",
                imageUrl = "",
                isVerified = false,
                likes = 18,
                timestamp = "1 week ago"
            ),
            CommunityTryOn(
                id = "3",
                userId = "user3",
                userName = "Lisa R.",
                height = "158 cm",
                weight = "48 kg",
                bodyShape = "Pear",
                size = "S",
                rating = 5,
                comment = "Love it! Perfect for my body type. The upper body fits just right.",
                imageUrl = "",
                isVerified = true,
                likes = 31,
                timestamp = "3 days ago"
            )
        )
    }

    val filteredTryOns = if (filterByBodyType) {
        communityTryOns.filter {
            it.height == userFitData.height &&
                    it.bodyShape == userFitData.bodyShape
        }
    } else {
        communityTryOns
    }

    LaunchedEffect(productId) {
        viewModel.loadFitData(productId)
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
            IconButton(onClick = onNavigateBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.Black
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

        // Tab Navigation
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TabButton(
                text = "Fit Preview",
                isSelected = selectedTab == "preview",
                onClick = { selectedTab = "preview" }
            )

            TabButton(
                text = "Community Try-Ons",
                isSelected = selectedTab == "community",
                onClick = { selectedTab = "community" }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (selectedTab) {
            "preview" -> {
                FitPreviewTab(
                    fitData = userFitData,
                    onFitDataChange = { userFitData = it },
                    onUploadTryOn = onUploadTryOn
                )
            }
            "community" -> {
                CommunityTryOnsTab(
                    tryOns = filteredTryOns,
                    userFitData = userFitData,
                    filterByBodyType = filterByBodyType,
                    onFilterToggle = { filterByBodyType = it },
                    onLikeTryOn = { tryOnId -> viewModel.likeTryOn(tryOnId) }
                )
            }
        }
    }
}

@Composable
private fun TabButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = if (isSelected) {
            ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                contentColor = Color.White
            )
        } else {
            ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = Color.Gray
            )
        },
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = if (isSelected) 2.dp else 0.dp
        ),
        shape = RoundedCornerShape(20.dp)
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun FitPreviewTab(
    fitData: FitData,
    onFitDataChange: (FitData) -> Unit,
    onUploadTryOn: () -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Body Measurements
        Text(
            text = "Your Measurements",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        DropdownField(
            label = "Height",
            value = fitData.height,
            onValueChange = { onFitDataChange(fitData.copy(height = it)) },
            options = listOf("150 cm", "155 cm", "160 cm", "165 cm", "170 cm", "175 cm", "180 cm")
        )

        DropdownField(
            label = "Weight",
            value = fitData.weight,
            onValueChange = { onFitDataChange(fitData.copy(weight = it)) },
            options = listOf("40 kg", "45 kg", "50 kg", "55 kg", "60 kg", "65 kg", "70 kg", "75 kg")
        )

        DropdownField(
            label = "Body Shape",
            value = fitData.bodyShape,
            onValueChange = { onFitDataChange(fitData.copy(bodyShape = it)) },
            options = listOf("Apple", "Pear", "Hourglass", "Rectangle", "Inverted Triangle")
        )

        DropdownField(
            label = "Recommended Size",
            value = fitData.size,
            onValueChange = { onFitDataChange(fitData.copy(size = it)) },
            options = listOf("XS", "S", "M", "L", "XL", "XXL")
        )

        // Fit Prediction
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFF5F5F5)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Fit Prediction",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(5) { index ->
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = if (index < 4) Color(0xFFFFC107) else Color.Gray.copy(alpha = 0.3f),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "Excellent Fit",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Black
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Based on similar body types, this item should fit you perfectly!",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Upload Try-On Button
        Button(
            onClick = onUploadTryOn,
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
                imageVector = Icons.Default.CameraAlt,
                contentDescription = null,
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(
                text = "Upload Your Try-On",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun CommunityTryOnsTab(
    tryOns: List<CommunityTryOn>,
    userFitData: FitData,
    filterByBodyType: Boolean,
    onFilterToggle: (Boolean) -> Unit,
    onLikeTryOn: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        // Filter Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Community Try-Ons",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Switch(
                    checked = filterByBodyType,
                    onCheckedChange = onFilterToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Color.Black,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = Color.Gray
                    )
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "Similar to me",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }

        if (filterByBodyType) {
            Text(
                text = "Showing: ${userFitData.height}, ${userFitData.bodyShape}",
                fontSize = 12.sp,
                color = Color.Gray,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Try-Ons List
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(tryOns) { tryOn ->
                CommunityTryOnCard(
                    tryOn = tryOn,
                    onLike = { onLikeTryOn(tryOn.id) }
                )
            }

            if (tryOns.isEmpty()) {
                item {
                    EmptyTryOnsState(filterByBodyType)
                }
            }
        }
    }
}

@Composable
private fun CommunityTryOnCard(
    tryOn: CommunityTryOn,
    onLike: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // User Info Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.Gray.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tryOn.userName.first().toString(),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tryOn.userName,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.Black
                            )

                            if (tryOn.isVerified) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Verified",
                                    tint = Color(0xFF2196F3),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Text(
                            text = "${tryOn.height} • ${tryOn.weight} • ${tryOn.bodyShape} • Size ${tryOn.size}",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }

                Text(
                    text = tryOn.timestamp,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Try-On Image Placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Gray.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(40.dp)
                    )
                    Text(
                        text = "Try-on Photo",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Rating and Comment
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                repeat(5) { index ->
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = if (index < tryOn.rating) Color(0xFFFFC107) else Color.Gray.copy(alpha = 0.3f),
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "${tryOn.rating}/5",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            Text(
                text = tryOn.comment,
                fontSize = 14.sp,
                color = Color.Black,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onLike() }
                ) {
                    Icon(
                        imageVector = Icons.Default.FavoriteBorder,
                        contentDescription = "Like",
                        tint = Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    Text(
                        text = tryOn.likes.toString(),
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }

                Text(
                    text = "Helpful?",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.clickable { /* TODO: Mark as helpful */ }
                )
            }
        }
    }
}

@Composable
private fun EmptyTryOnsState(filterByBodyType: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Group,
            contentDescription = null,
            tint = Color.Gray,
            modifier = Modifier.size(48.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (filterByBodyType) {
                "No try-ons found for your body type"
            } else {
                "No community try-ons yet"
            },
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black,
            textAlign = TextAlign.Center
        )

        Text(
            text = if (filterByBodyType) {
                "Try turning off the filter to see all try-ons"
            } else {
                "Be the first to share your try-on!"
            },
            fontSize = 14.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
private fun DropdownField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    options: List<String>
) {
    var expanded by remember { mutableStateOf(false) }

    Column {
        Text(
            text = label,
            fontSize = 14.sp,
            color = Color.Black,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = { },
                readOnly = true,
                trailingIcon = {
                    Icon(
                        imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = Color.Black
                    )
                },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Black,
                    unfocusedBorderColor = Color.Gray,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black
                )
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(Color.White)
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = option,
                                color = Color.Black
                            )
                        },
                        onClick = {
                            onValueChange(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}