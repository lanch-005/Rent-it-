package com.example.rentit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class RentalReview(
    val userName: String,
    val rating: Int,
    val comment: String
)

@Composable
fun ReviewsScreen(
    rentalTitle: String,
    onBackClick: () -> Unit
) {

    val reviews = remember {
        mutableStateListOf(
            RentalReview(
                userName = "Rahul",
                rating = 5,
                comment = "Excellent rental experience!"
            ),
            RentalReview(
                userName = "Priya",
                rating = 4,
                comment = "Vehicle was clean and well maintained."
            )
        )
    }

    var selectedRating by remember {
        mutableStateOf(0)
    }

    var comment by remember {
        mutableStateOf("")
    }

    val averageRating =
        if (reviews.isNotEmpty()) {
            reviews.map { it.rating }.average()
        } else {
            0.0
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        // TOP BAR
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(
                onClick = onBackClick
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back"
                )
            }

            Text(
                text = "Reviews",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        Text(
            text = rentalTitle,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        // AVERAGE RATING
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.primaryContainer
            )
        ) {

            Column(
                modifier = Modifier.padding(18.dp)
            ) {

                Text(
                    text = "Average Rating",
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(6.dp)
                )

                Text(
                    text = String.format(
                        "%.1f / 5.0",
                        averageRating
                    ),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "${reviews.size} reviews"
                )
            }
        }

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        // WRITE REVIEW
        Text(
            text = "Write a Review",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        // STAR SELECTOR
        Row {

            for (star in 1..5) {

                IconButton(
                    onClick = {
                        selectedRating = star
                    }
                ) {

                    Icon(
                        imageVector =
                            if (star <= selectedRating) {
                                Icons.Default.Star
                            } else {
                                Icons.Default.StarBorder
                            },
                        contentDescription =
                            "$star star rating"
                    )
                }
            }
        }

        OutlinedTextField(
            value = comment,
            onValueChange = {
                comment = it
            },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("Your review")
            },
            minLines = 3
        )

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        Button(
            onClick = {

                if (
                    selectedRating > 0 &&
                    comment.trim().isNotEmpty()
                ) {

                    reviews.add(
                        RentalReview(
                            userName = "You",
                            rating = selectedRating,
                            comment = comment.trim()
                        )
                    )

                    selectedRating = 0
                    comment = ""
                }
            },
            enabled =
                selectedRating > 0 &&
                        comment.trim().isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) {

            Text(
                text = "Submit Review"
            )
        }

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        // REVIEW LIST
        Text(
            text = "Customer Reviews",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            items(reviews) { review ->

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        Text(
                            text = review.userName,
                            fontWeight = FontWeight.Bold
                        )

                        Row {

                            for (star in 1..5) {

                                Icon(
                                    imageVector =
                                        if (star <= review.rating) {
                                            Icons.Default.Star
                                        } else {
                                            Icons.Default.StarBorder
                                        },
                                    contentDescription = null
                                )
                            }
                        }

                        Spacer(
                            modifier = Modifier.height(4.dp)
                        )

                        Text(
                            text = review.comment
                        )
                    }
                }
            }
        }
    }
}