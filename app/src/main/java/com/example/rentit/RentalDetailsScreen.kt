package com.example.rentit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.rentit.data.model.repository.RentalItem

@Composable
fun RentalDetailsScreen(
    rental: RentalItem,
    onBack: () -> Unit,
    onRentNow: () -> Unit,
    onReviewsClick: () -> Unit
) {

    var isFavorite by remember {
        mutableStateOf(rental.isFavorite)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(MaterialTheme.colorScheme.background)
    ) {

        // ---------------------------------------------------------
        // TOP BAR
        // ---------------------------------------------------------

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 8.dp,
                    vertical = 8.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(
                onClick = onBack
            ) {

                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back"
                )
            }

            Text(
                text = "Rental Details",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )

            // FAVORITE BUTTON
            IconButton(
                onClick = {

                    isFavorite = !isFavorite

                    rental.isFavorite = isFavorite
                }
            ) {

                Icon(
                    imageVector =
                        if (isFavorite) {
                            Icons.Filled.Favorite
                        } else {
                            Icons.Outlined.FavoriteBorder
                        },

                    contentDescription = "Favorite",

                    tint =
                        if (isFavorite) {
                            Color.Red
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                )
            }
        }


        // ---------------------------------------------------------
        // RENTAL IMAGE
        // ---------------------------------------------------------

        AsyncImage(
            model = rental.imageUrl,

            contentDescription = rental.title,

            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .padding(horizontal = 16.dp)
                .clip(
                    RoundedCornerShape(20.dp)
                ),

            contentScale = ContentScale.Crop
        )


        Spacer(
            modifier = Modifier.height(20.dp)
        )


        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {

            // -----------------------------------------------------
            // TITLE
            // -----------------------------------------------------

            Text(
                text = rental.title,

                style =
                    MaterialTheme
                        .typography
                        .headlineSmall,

                fontWeight = FontWeight.Bold
            )


            Spacer(
                modifier = Modifier.height(8.dp)
            )


            // -----------------------------------------------------
            // CATEGORY
            // -----------------------------------------------------

            Text(
                text = rental.category,

                style =
                    MaterialTheme
                        .typography
                        .bodyLarge,

                color =
                    MaterialTheme
                        .colorScheme
                        .primary,

                fontWeight = FontWeight.Medium
            )


            Spacer(
                modifier = Modifier.height(8.dp)
            )


            // -----------------------------------------------------
            // LOCATION
            // -----------------------------------------------------

            Row(
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Icon(
                    imageVector =
                        Icons.Default.LocationOn,

                    contentDescription =
                        "Location",

                    modifier =
                        Modifier.size(20.dp)
                )

                Spacer(
                    modifier = Modifier.width(4.dp)
                )

                Text(
                    text = rental.location,

                    style =
                        MaterialTheme
                            .typography
                            .bodyMedium
                )
            }


            Spacer(
                modifier = Modifier.height(20.dp)
            )


            // -----------------------------------------------------
            // PRICE CARD
            // -----------------------------------------------------

            Card(
                modifier =
                    Modifier.fillMaxWidth(),

                shape =
                    RoundedCornerShape(16.dp),

                colors =
                    CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme
                                .colorScheme
                                .primaryContainer
                    )
            ) {

                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(18.dp),

                    horizontalArrangement =
                        Arrangement.SpaceBetween,

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(
                        text = "Rental Price",

                        fontWeight =
                            FontWeight.Medium
                    )

                    Text(
                        text =
                            "₹${rental.pricePerDay}/day",

                        fontSize = 20.sp,

                        fontWeight =
                            FontWeight.Bold
                    )
                }
            }


            Spacer(
                modifier = Modifier.height(24.dp)
            )


            // -----------------------------------------------------
            // DESCRIPTION
            // -----------------------------------------------------

            Text(
                text = "Description",

                style =
                    MaterialTheme
                        .typography
                        .titleMedium,

                fontWeight =
                    FontWeight.Bold
            )


            Spacer(
                modifier = Modifier.height(8.dp)
            )


            Text(
                text = rental.description,

                style =
                    MaterialTheme
                        .typography
                        .bodyLarge,

                lineHeight = 24.sp
            )


            Spacer(
                modifier = Modifier.height(24.dp)
            )


            // -----------------------------------------------------
            // REVIEWS BUTTON
            // -----------------------------------------------------

            OutlinedButton(
                onClick = onReviewsClick,

                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(55.dp),

                shape =
                    RoundedCornerShape(14.dp)
            ) {

                Text(
                    text = "⭐ View Reviews",

                    fontSize = 16.sp,

                    fontWeight =
                        FontWeight.Bold
                )
            }


            Spacer(
                modifier = Modifier.height(12.dp)
            )


            // -----------------------------------------------------
            // RENT NOW BUTTON
            // -----------------------------------------------------

            Button(
                onClick = onRentNow,

                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(55.dp),

                shape =
                    RoundedCornerShape(14.dp)
            ) {

                Icon(
                    imageVector =
                        Icons.Default.ShoppingCart,

                    contentDescription =
                        "Rent Now"
                )

                Spacer(
                    modifier = Modifier.width(8.dp)
                )

                Text(
                    text = "Rent Now",

                    fontSize = 17.sp,

                    fontWeight =
                        FontWeight.Bold
                )
            }


            Spacer(
                modifier = Modifier.height(30.dp)
            )
        }
    }
}