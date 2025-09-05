@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.modera.ui.reviews

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

data class ReviewFormData(
    val rating: Int = 0,
    val title: String = "",
    val comment: String = "",
    val height: String = "",
    val weight: String = "",
    val bodyShape: String = "",
    val age: String = "",
    val purchasedSize: String = "",
    val fitRating: FitRating? = null,
    val includeBodyData: Boolean = false,
    val tags: List<String> = emptyList(),
    val photos: List<String> = emptyList()
)

@Composable
fun WriteReviewScreen(
    productId: String,
    productName: String,
    viewModel: WriteReviewViewModel = viewModel(),
    onNavigateBack: () -> Unit,
    onReviewSubmitted: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    var formData by remember { mutableStateOf(ReviewFormData()) }
    var showBodyDataDialog by remember { mutableStateOf(false) }
    var showTagSelector by remember { mutableStateOf(false) }

    val availableTags = listOf(
        "comfortable", "true-to-size", "runs-small", "runs-large", "flattering",
        "quality", "soft", "stretchy", "breathable", "stylish", "versatile",
        "size-up", "size-down", "perfect-fit", "loose", "tight"
    )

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

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Write Review",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = productName,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }

            TextButton(
                onClick = {
                    viewModel.submitReview(productId, formData)
                    onReviewSubmitted()
                },
                enabled = formData.rating > 0 && formData.title.isNotBlank() && formData.comment.isNotBlank()
            ) {
                Text(
                    text = "Post",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (formData.rating > 0 && formData.title.isNotBlank() && formData.comment.isNotBlank())
                        Color.Black else Color.Gray
                )
            }
        }

        // Form Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Rating Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Rate this product",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        repeat(5) { index ->
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Star ${index + 1}",
                                tint = if (index < formData.rating) Color(0xFFFFC107) else Color.Gray.copy(alpha = 0.3f),
                                modifier = Modifier
                                    .size(32.dp)
                                    .clickable {
                                        formData = formData.copy(rating = index + 1)
                                    }
                            )
                        }
                    }

                    if (formData.rating > 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = when (formData.rating) {
                                1 -> "Poor"
                                2 -> "Fair"
                                3 -> "Good"
                                4 -> "Very Good"
                                5 -> "Excellent"
                                else -> ""
                            },
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            // Title Input
            OutlinedTextField(
                value = formData.title,
                onValueChange = { formData = formData.copy(title = it) },
                label = { Text("Review Title") },
                placeholder = { Text("Summarize your experience") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Black,
                    unfocusedBorderColor = Color.Gray,
                    focusedLabelColor = Color.Black
                ),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences
                )
            )

            // Comment Input
            OutlinedTextField(
                value = formData.comment,
                onValueChange = { formData = formData.copy(comment = it) },
                label = { Text("Your Review") },
                placeholder = { Text("Tell others about your experience with this product...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Black,
                    unfocusedBorderColor = Color.Gray,
                    focusedLabelColor = Color.Black
                ),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences
                ),
                maxLines = 5
            )

            // Size and Fit Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F8F8)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Size & Fit Information",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Size Purchased
                    Text(
                        text = "What size did you purchase?",
                        fontSize = 14.sp,
                        color = Color.Black,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 16.dp)
                    ) {
                        listOf("XS", "S", "M", "L", "XL", "XXL").forEach { size ->
                            FilterChip(
                                onClick = { formData = formData.copy(purchasedSize = size) },
                                label = { Text(size) },
                                selected = formData.purchasedSize == size,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color.Black,
                                    selectedLabelColor = Color.White,
                                    containerColor = Color.White,
                                    labelColor = Color.Black
                                )
                            )
                        }
                    }

                    // Fit Rating
                    Text(
                        text = "How did it fit?",
                        fontSize = 14.sp,
                        color = Color.Black,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FitRating.values().forEach { rating ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { formData = formData.copy(fitRating = rating) },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = formData.fitRating == rating,
                                    onClick = { formData = formData.copy(fitRating = rating) },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = Color.Black,
                                        unselectedColor = Color.Gray
                                    )
                                )

                                Text(
                                    text = getFitRatingText(rating),
                                    fontSize = 14.sp,
                                    color = Color.Black,
                                    modifier = Modifier.padding(start = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Body Data Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Include Body Data",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                            Text(
                                text = "Help others with similar measurements",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }

                        Switch(
                            checked = formData.includeBodyData,
                            onCheckedChange = {
                                formData = formData.copy(includeBodyData = it)
                                if (it) showBodyDataDialog = true
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color.Black,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = Color.Gray
                            )
                        )
                    }

                    if (formData.includeBodyData && formData.height.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = Color.Gray.copy(alpha = 0.3f))
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (formData.height.isNotBlank()) {
                                BodyInfoChip(formData.height)
                            }
                            if (formData.weight.isNotBlank()) {
                                BodyInfoChip(formData.weight)
                            }
                            if (formData.bodyShape.isNotBlank()) {
                                BodyInfoChip(formData.bodyShape)
                            }
                        }

                        TextButton(
                            onClick = { showBodyDataDialog = true },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = Color.Black
                            )
                        ) {
                            Text("Edit Body Data")
                        }
                    }
                }
            }

            // Tags Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tags",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )

                        TextButton(
                            onClick = { showTagSelector = true },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = Color.Black
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Tags")
                        }
                    }

                    if (formData.tags.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            formData.tags.forEach { tag ->
                                TagChipRemovable(
                                    text = tag,
                                    onRemove = {
                                        formData = formData.copy(
                                            tags = formData.tags - tag
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Photo Upload Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Photos (Optional)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )

                    Text(
                        text = "Add photos of how the product looks on you",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    OutlinedButton(
                        onClick = { /* TODO: Open camera/gallery */ },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text("Add Photos")
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    // Body Data Dialog
    if (showBodyDataDialog) {
        BodyDataDialog(
            currentData = formData,
            onDataChanged = { updatedData ->
                formData = updatedData
            },
            onDismiss = { showBodyDataDialog = false }
        )
    }

    // Tag Selector Dialog
    if (showTagSelector) {
        TagSelectorDialog(
            availableTags = availableTags,
            selectedTags = formData.tags,
            onTagsChanged = { selectedTags ->
                formData = formData.copy(tags = selectedTags)
            },
            onDismiss = { showTagSelector = false }
        )
    }
}

@Composable
private fun BodyInfoChip(text: String) {
    Surface(
        color = Color(0xFFF5F5F5),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            color = Color.Black,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun TagChipRemovable(
    text: String,
    onRemove: () -> Unit
) {
    Surface(
        color = Color.Black,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = text,
                fontSize = 12.sp,
                color = Color.White,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.width(4.dp))

            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Remove",
                tint = Color.White,
                modifier = Modifier
                    .size(14.dp)
                    .clickable { onRemove() }
            )
        }
    }
}

@Composable
private fun BodyDataDialog(
    currentData: ReviewFormData,
    onDataChanged: (ReviewFormData) -> Unit,
    onDismiss: () -> Unit
) {
    var tempHeight by remember { mutableStateOf(currentData.height) }
    var tempWeight by remember { mutableStateOf(currentData.weight) }
    var tempBodyShape by remember { mutableStateOf(currentData.bodyShape) }
    var tempAge by remember { mutableStateOf(currentData.age) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text(
                text = "Body Data",
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "This information helps other shoppers with similar measurements:",
                    fontSize = 14.sp,
                    color = Color.Gray
                )

                OutlinedTextField(
                    value = tempHeight,
                    onValueChange = { tempHeight = it },
                    label = { Text("Height (optional)") },
                    placeholder = { Text("e.g., 160 cm") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = tempWeight,
                    onValueChange = { tempWeight = it },
                    label = { Text("Weight (optional)") },
                    placeholder = { Text("e.g., 50 kg") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = tempBodyShape,
                    onValueChange = { tempBodyShape = it },
                    label = { Text("Body Shape (optional)") },
                    placeholder = { Text("e.g., Apple, Pear, Hourglass") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = tempAge,
                    onValueChange = { tempAge = it },
                    label = { Text("Age Range (optional)") },
                    placeholder = { Text("e.g., 25-30") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onDataChanged(
                        currentData.copy(
                            height = tempHeight,
                            weight = tempWeight,
                            bodyShape = tempBodyShape,
                            age = tempAge
                        )
                    )
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Black,
                    contentColor = Color.White
                )
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.Gray)
            }
        }
    )
}

@Composable
private fun TagSelectorDialog(
    availableTags: List<String>,
    selectedTags: List<String>,
    onTagsChanged: (List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text(
                text = "Add Tags",
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        },
        text = {
            Column {
                Text(
                    text = "Select tags that describe your experience:",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                availableTags.chunked(2).forEach { rowTags ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        rowTags.forEach { tag ->
                            FilterChip(
                                onClick = {
                                    val newTags = if (selectedTags.contains(tag)) {
                                        selectedTags - tag
                                    } else {
                                        selectedTags + tag
                                    }
                                    onTagsChanged(newTags)
                                },
                                label = { Text(tag) },
                                selected = selectedTags.contains(tag),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color.Black,
                                    selectedLabelColor = Color.White,
                                    containerColor = Color.White,
                                    labelColor = Color.Black
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowTags.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Black,
                    contentColor = Color.White
                )
            ) {
                Text("Done")
            }
        }
    )
}