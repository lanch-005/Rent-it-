# 🚗 RentIt – Rental Marketplace Android App

RentIt is a modern Android rental marketplace application built using **Kotlin** and **Jetpack Compose**.

The application allows users to browse rental items such as bikes, cars, homes, and villas, view detailed information, add items to favorites, and book rental items through a simple mobile interface.

---

## 📱 Features

### 🔐 Authentication
- User Login
- User Signup
- Authentication-based entry into the application

### 🏠 Home Screen
- Browse available rental items
- Category-based rental browsing
- Rental cards with images, prices, and locations
- Clean and responsive Jetpack Compose UI

### 🔍 Rental Details
- Rental item image
- Item title and category
- Location
- Price per day
- Detailed description
- Favorite functionality
- Rent Now option

### ❤️ Favorites
- Add rental items to favorites
- Remove items from favorites
- View favorite rental items separately

### 📅 Booking
- Select rental duration
- View rental start date
- Automatic total price calculation
- Booking confirmation

### ⭐ Reviews & Ratings
- View customer reviews
- Submit a review
- 1–5 star rating system
- Average rating calculation

### 👤 Profile
- User profile section
- Access to application features from the profile area

---

## 🛠️ Technologies Used

- **Kotlin**
- **Android Studio**
- **Jetpack Compose**
- **Material 3**
- **Coil**
- **Kotlin Collections**
- **Android Navigation**
- **Git & GitHub**

---

## 🏗️ Project Structure

```text
RentIt/
│
├── app/
│   └── src/
│       └── main/
│           ├── java/
│           │   └── com.example.rentit/
│           │       │
│           │       ├── MainActivity.kt
│           │       ├── LoginScreen.kt
│           │       ├── SignupScreen.kt
│           │       ├── RentalDetailsScreen.kt
│           │       ├── BookingScreen.kt
│           │       ├── ReviewsScreen.kt
│           │       │
│           │       └── data/
│           │           └── model/
│           │               └── repository/
│           │                   ├── RentalItem.kt
│           │                   └── RentalRepository.kt
│           │
│           └── AndroidManifest.xml
│
└── README.md
