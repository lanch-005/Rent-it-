package com.example.rentit.data.model.repository

data class RentalItem(
    val id: Int,
    val title: String,
    val category: String,
    val location: String,
    val pricePerDay: Int,
    val description: String,
    val imageUrl: String,
    var isFavorite: Boolean = false
)