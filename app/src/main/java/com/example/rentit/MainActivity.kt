package com.example.rentit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil3.compose.AsyncImage
import com.example.rentit.data.model.repository.RentalItem
import com.example.rentit.data.model.repository.sampleRentals
import com.example.rentit.ui.theme.RentItTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            RentItTheme {
                RentItApp()
            }
        }
    }
}

@Composable
fun RentItApp() {

    val navController = rememberNavController()

    val context =
        androidx.compose.ui.platform.LocalContext.current

    val preferences = remember {
        RentItPreferences(context)
    }

    val authPreferences = remember {
        AuthPreferences(context)
    }

    val scope = rememberCoroutineScope()

    var userName by remember {
        mutableStateOf("RentIt User")
    }

    var userEmail by remember {
        mutableStateOf("")
    }

    val favoriteIds by preferences.favoriteIds.collectAsState(
        initial = emptySet()
    )

    val bookingIds by preferences.bookingIds.collectAsState(
        initial = emptySet()
    )

    val startDestination =
        if (authPreferences.isLoggedIn()) {
            "home"
        } else {
            "welcome"
        }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

        // ------------------------------------------------
        // WELCOME
        // ------------------------------------------------

        composable("welcome") {

            WelcomeScreen(
                onLoginClick = {
                    navController.navigate("login")
                },
                onSignUpClick = {
                    navController.navigate("signup")
                }
            )
        }

        // ------------------------------------------------
        // LOGIN
        // ------------------------------------------------

        composable("login") {

            LoginScreen(
                onBack = {
                    navController.popBackStack()
                },
                onLoginSuccess = { email, _ ->

                    val loginName = email.substringBefore("@")

                    userName = loginName
                    userEmail = email

                    authPreferences.saveUser(
                        name = loginName,
                        email = email
                    )

                    navController.navigate("home") {
                        popUpTo("welcome") {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onSignUpClick = {
                    navController.navigate("signup")
                }
            )
        }

        // ------------------------------------------------
        // SIGN UP
        // ------------------------------------------------

        composable("signup") {

            SignUpScreen(
                onBack = {
                    navController.popBackStack()
                },
                onSignUpSuccess = { name, email ->

                    userName = name
                    userEmail = email

                    authPreferences.saveUser(
                        name = name,
                        email = email
                    )

                    navController.navigate("home") {
                        popUpTo("welcome") {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onLoginClick = {
                    navController.navigate("login") {
                        popUpTo("signup") {
                            inclusive = true
                        }
                    }
                }
            )
        }

        // ------------------------------------------------
        // HOME
        // ------------------------------------------------

        composable("home") {

            HomeScreen(
                favoriteIds = favoriteIds,

                onRentalClick = { id ->
                    navController.navigate("details/$id")
                },

                onFavoriteClick = { id ->
                    scope.launch(Dispatchers.IO) {
                        preferences.toggleFavorite(id)
                    }
                },

                onFavoritesClick = {
                    navController.navigate("favorites")
                },

                onBookingsClick = {
                    navController.navigate("bookings")
                },

                onProfileClick = {
                    navController.navigate("profile")
                },

                onLogoutClick = {

                    authPreferences.logout()

                    navController.navigate("welcome") {
                        popUpTo(0) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        // ------------------------------------------------
        // PROFILE
        // ------------------------------------------------

        composable("profile") {

            ProfileScreen(
                name = userName,
                email = userEmail,
                onBack = {
                    navController.popBackStack()
                },
                onEditProfile = {
                    navController.navigate("editProfile")
                },
                onLogout = {
                    authPreferences.logout()

                    navController.navigate("welcome") {
                        popUpTo(0) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        // ------------------------------------------------
        // EDIT PROFILE
        // ------------------------------------------------

        composable("editProfile") {

            EditProfileScreen(
                currentName = userName,
                currentEmail = userEmail,
                onBack = {
                    navController.popBackStack()
                },
                onSave = { name, email ->

                    userName = name
                    userEmail = email

                    authPreferences.saveUser(
                        name = name,
                        email = email
                    )

                    navController.popBackStack()
                }
            )
        }

        // ------------------------------------------------
        // FAVORITES
        // ------------------------------------------------

        composable("favorites") {

            FavoritesScreen(
                favoriteIds = favoriteIds,

                onBackClick = {
                    navController.popBackStack()
                },

                onRentalClick = { id ->
                    navController.navigate("details/$id")
                },

                onFavoriteClick = { id ->
                    scope.launch(Dispatchers.IO) {
                        preferences.toggleFavorite(id)
                    }
                }
            )
        }

        // ------------------------------------------------
        // MY RENTALS
        // ------------------------------------------------

        composable("bookings") {

            MyRentalsScreen(
                bookingIds = bookingIds,

                onBackClick = {
                    navController.popBackStack()
                },

                onRentalClick = { id ->
                    navController.navigate("details/$id")
                }
            )
        }

        // ------------------------------------------------
        // RENTAL DETAILS
        // ------------------------------------------------

        composable("details/{rentalId}") { entry ->

            val rentalId =
                entry.arguments
                    ?.getString("rentalId")
                    ?.toIntOrNull()

            val rental =
                sampleRentals.find {
                    it.id == rentalId
                }

            if (rental != null) {

                RentalDetailsScreen(
                    rental = rental,

                    isFavorite =
                        favoriteIds.contains(rental.id),

                    onFavoriteClick = {
                        scope.launch(Dispatchers.IO) {
                            preferences.toggleFavorite(rental.id)
                        }
                    },

                    onBackClick = {
                        navController.popBackStack()
                    },

                    onRentClick = {
                        navController.navigate(
                            "booking/${rental.id}"
                        )
                    }
                )
            }
        }

        // ------------------------------------------------
        // BOOKING
        // ------------------------------------------------

        composable("booking/{rentalId}") { entry ->

            val rentalId =
                entry.arguments
                    ?.getString("rentalId")
                    ?.toIntOrNull()

            val rental =
                sampleRentals.find {
                    it.id == rentalId
                }

            if (rental != null) {

                BookingScreen(
                    rental = rental,

                    onBackClick = {
                        navController.popBackStack()
                    },

                    onBookingComplete = {

                        scope.launch(Dispatchers.IO) {
                            preferences.addBooking(
                                rental.id
                            )
                        }

                        navController.navigate("success")
                    }
                )
            }
        }

        // ------------------------------------------------
        // BOOKING SUCCESS
        // ------------------------------------------------

        composable("success") {

            BookingSuccessScreen(
                onBackClick = {
                    navController.navigate("home") {
                        popUpTo("home") {
                            inclusive = false
                        }
                    }
                }
            )
        }
    }
}

/* ------------------------------------------------ */
/* HOME */
/* ------------------------------------------------ */


@Composable
fun HomeScreen(
    favoriteIds: Set<Int>,
    onRentalClick: (Int) -> Unit,
    onFavoriteClick: (Int) -> Unit,
    onFavoritesClick: () -> Unit,
    onBookingsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onLogoutClick: () -> Unit
) {

    var searchText by remember {
        mutableStateOf("")
    }

    var selectedCategory by remember {
        mutableStateOf("All")
    }

    val filteredRentals =
        sampleRentals.filter { rental ->

            val matchesSearch =
                rental.title.contains(
                    searchText,
                    ignoreCase = true
                ) ||
                        rental.location.contains(
                            searchText,
                            ignoreCase = true
                        )

            val matchesCategory =
                selectedCategory == "All" ||
                        rental.category == selectedCategory

            matchesSearch && matchesCategory
        }

    Scaffold(

        bottomBar = {

            NavigationBar {

                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = {
                        Icon(
                            Icons.Default.Home,
                            contentDescription = "Home"
                        )
                    },
                    label = {
                        Text("Home")
                    }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = onFavoritesClick,
                    icon = {
                        Icon(
                            Icons.Default.Favorite,
                            contentDescription = "Favorites"
                        )
                    },
                    label = {
                        Text("Favorites")
                    }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = onBookingsClick,
                    icon = {
                        Text(
                            text = "📋",
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = {
                        Text("My Rentals")
                    }
                )
            }
        }
    ) { paddingValues ->

        LazyColumn(

            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),

            contentPadding = PaddingValues(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(18.dp)
        ) {

            item {

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.SpaceBetween,
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(
                        text = "RentIt",
                        style =
                            MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            text = "Profile",
                            modifier = Modifier
                                .clickable {
                                    onProfileClick()
                                }
                                .padding(
                                    horizontal = 8.dp,
                                    vertical = 6.dp
                                ),
                            fontWeight = FontWeight.SemiBold,
                            color =
                                MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = "Logout",
                            modifier = Modifier
                                .clickable {
                                    onLogoutClick()
                                }
                                .padding(
                                    horizontal = 8.dp,
                                    vertical = 6.dp
                                ),
                            fontWeight = FontWeight.SemiBold,
                            color =
                                MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(
                    text =
                        "Find what you need. Rent with ease.",
                    style =
                        MaterialTheme.typography.bodyMedium,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(
                    modifier = Modifier.height(18.dp)
                )

                OutlinedTextField(

                    value = searchText,

                    onValueChange = {
                        searchText = it
                    },

                    modifier =
                        Modifier.fillMaxWidth(),

                    placeholder = {
                        Text("Search cars, bikes, homes...")
                    },

                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Search"
                        )
                    },

                    singleLine = true,

                    shape =
                        RoundedCornerShape(16.dp)
                )
            }

            item {

                Text(
                    text = "Categories",
                    style =
                        MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                LazyRow(
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    val categories = listOf(
                        "All",
                        "Cars",
                        "Bikes",
                        "Homes",
                        "Villas"
                    )

                    items(categories) { category ->

                        CategoryChip(
                            category = category,
                            selected =
                                selectedCategory == category,
                            onClick = {
                                selectedCategory = category
                            }
                        )
                    }
                }
            }

            item {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.SpaceBetween,
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(
                        text = "Popular Rentals",
                        style =
                            MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text =
                            "${filteredRentals.size} available",
                        style =
                            MaterialTheme.typography.bodySmall,
                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(filteredRentals) { rental ->

                RentalCard(
                    rental = rental,

                    isFavorite =
                        favoriteIds.contains(rental.id),

                    onClick = {
                        onRentalClick(rental.id)
                    },

                    onFavoriteClick = {
                        onFavoriteClick(rental.id)
                    }
                )
            }

            if (filteredRentals.isEmpty()) {

                item {

                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(40.dp),

                        contentAlignment =
                            Alignment.Center
                    ) {

                        Text(
                            text = "No rentals found",
                            style =
                                MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }
}

/* ------------------------------------------------ */
/* CATEGORY CHIP */
/* ------------------------------------------------ */

@Composable
fun CategoryChip(
    category: String,
    selected: Boolean,
    onClick: () -> Unit
) {

    Box(

        modifier = Modifier
            .clip(
                RoundedCornerShape(22.dp)
            )
            .background(

                if (selected)
                    MaterialTheme.colorScheme.onSurface
                else
                    MaterialTheme.colorScheme.surfaceVariant
            )
            .clickable {
                onClick()
            }
            .padding(
                horizontal = 18.dp,
                vertical = 10.dp
            )
    ) {

        Text(

            text = category,

            color =
                if (selected)
                    MaterialTheme.colorScheme.surface
                else
                    MaterialTheme.colorScheme.onSurfaceVariant,

            fontWeight = FontWeight.Medium
        )
    }
}

/* ------------------------------------------------ */
/* RENTAL CARD */
/* ------------------------------------------------ */

@Composable
fun RentalCard(
    rental: RentalItem,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {

    Card(

        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onClick()
            },

        shape =
            RoundedCornerShape(20.dp),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.surface
            ),

        elevation =
            CardDefaults.cardElevation(
                defaultElevation = 2.dp
            )
    ) {

        Column {

            Box {

                AsyncImage(

                    model = rental.imageUrl,

                    contentDescription =
                        rental.title,

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(
                            RoundedCornerShape(
                                topStart = 20.dp,
                                topEnd = 20.dp
                            )
                        ),

                    contentScale =
                        ContentScale.Crop
                )

                IconButton(

                    onClick = onFavoriteClick,

                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .background(
                            Color.White.copy(
                                alpha = 0.92f
                            ),
                            RoundedCornerShape(50)
                        )
                ) {

                    Icon(

                        imageVector =
                            if (isFavorite)
                                Icons.Default.Favorite
                            else
                                Icons.Default.FavoriteBorder,

                        contentDescription =
                            "Favorite",

                        tint =
                            if (isFavorite)
                                Color.Black
                            else
                                Color.DarkGray
                    )
                }
            }

            Column(
                modifier =
                    Modifier.padding(16.dp)
            ) {

                Row(
                    modifier =
                        Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.SpaceBetween,
                    verticalAlignment =
                        Alignment.Top
                ) {

                    Column(
                        modifier =
                            Modifier.weight(1f)
                    ) {

                        Text(
                            text = rental.title,
                            style =
                                MaterialTheme
                                    .typography
                                    .titleMedium,
                            fontWeight =
                                FontWeight.Bold
                        )

                        Spacer(
                            modifier =
                                Modifier.height(5.dp)
                        )

                        Text(
                            text =
                                "📍 ${rental.location}",
                            style =
                                MaterialTheme
                                    .typography
                                    .bodyMedium,
                            color =
                                MaterialTheme
                                    .colorScheme
                                    .onSurfaceVariant
                        )
                    }

                    Text(
                        text = "★ 4.8",
                        fontWeight =
                            FontWeight.SemiBold
                    )
                }

                Spacer(
                    modifier =
                        Modifier.height(14.dp)
                )

                Row(
                    modifier =
                        Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.SpaceBetween,
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(
                        text =
                            "₹${rental.pricePerDay}",
                        style =
                            MaterialTheme
                                .typography
                                .titleMedium,
                        fontWeight =
                            FontWeight.Bold
                    )

                    Text(
                        text = "/ day",
                        style =
                            MaterialTheme
                                .typography
                                .bodySmall,
                        color =
                            MaterialTheme
                                .colorScheme
                                .onSurfaceVariant
                    )
                }
            }
        }
    }
}

/* ------------------------------------------------ */
/* FAVORITES */
/* ------------------------------------------------ */

@Composable
fun FavoritesScreen(
    favoriteIds: Set<Int>,
    onBackClick: () -> Unit,
    onRentalClick: (Int) -> Unit,
    onFavoriteClick: (Int) -> Unit
) {

    val favorites =
        sampleRentals.filter {
            favoriteIds.contains(it.id)
        }

    Scaffold(

        topBar = {

            Row(

                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(8.dp),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                IconButton(
                    onClick = onBackClick
                ) {

                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Back"
                    )
                }

                Text(
                    text = "Favorites",
                    style =
                        MaterialTheme
                            .typography
                            .headlineSmall,
                    fontWeight =
                        FontWeight.Bold
                )
            }
        }
    ) { paddingValues ->

        LazyColumn(

            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues),

            contentPadding =
                PaddingValues(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            if (favorites.isEmpty()) {

                item {

                    EmptyState(
                        title =
                            "No favorites yet",
                        subtitle =
                            "Save rentals you want to come back to."
                    )
                }

            } else {

                items(favorites) { rental ->

                    RentalCard(

                        rental = rental,

                        isFavorite = true,

                        onClick = {
                            onRentalClick(rental.id)
                        },

                        onFavoriteClick = {
                            onFavoriteClick(rental.id)
                        }
                    )
                }
            }
        }
    }
}

/* ------------------------------------------------ */
/* MY RENTALS */
/* ------------------------------------------------ */

@Composable
fun MyRentalsScreen(
    bookingIds: Set<Int>,
    onBackClick: () -> Unit,
    onRentalClick: (Int) -> Unit
) {

    val bookings =
        sampleRentals.filter {
            bookingIds.contains(it.id)
        }

    Scaffold(

        topBar = {

            Row(

                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(8.dp),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                IconButton(
                    onClick = onBackClick
                ) {

                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Back"
                    )
                }

                Text(
                    text = "My Rentals",
                    style =
                        MaterialTheme
                            .typography
                            .headlineSmall,
                    fontWeight =
                        FontWeight.Bold
                )
            }
        }
    ) { paddingValues ->

        LazyColumn(

            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues),

            contentPadding =
                PaddingValues(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            if (bookings.isEmpty()) {

                item {

                    EmptyState(
                        title =
                            "No rentals yet",
                        subtitle =
                            "Your confirmed rentals will appear here."
                    )
                }

            } else {

                items(bookings) { rental ->

                    RentalCard(

                        rental = rental,

                        isFavorite = false,

                        onClick = {
                            onRentalClick(rental.id)
                        },

                        onFavoriteClick = {}
                    )
                }
            }
        }
    }
}

/* ------------------------------------------------ */
/* EMPTY STATE */
/* ------------------------------------------------ */

@Composable
fun EmptyState(
    title: String,
    subtitle: String
) {

    Box(

        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    top = 70.dp,
                    bottom = 70.dp
                ),

        contentAlignment =
            Alignment.Center
    ) {

        Column(
            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Text(
                text = "♡",
                style =
                    MaterialTheme
                        .typography
                        .displayMedium
            )

            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )

            Text(
                text = title,
                style =
                    MaterialTheme
                        .typography
                        .titleLarge,
                fontWeight =
                    FontWeight.Bold
            )

            Spacer(
                modifier =
                    Modifier.height(6.dp)
            )

            Text(
                text = subtitle,
                style =
                    MaterialTheme
                        .typography
                        .bodyMedium,
                color =
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant
            )
        }
    }
}

/* ------------------------------------------------ */
/* DETAILS SCREEN */
/* ------------------------------------------------ */

@Composable
fun RentalDetailsScreen(
    rental: RentalItem,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    onBackClick: () -> Unit,
    onRentClick: () -> Unit
) {

    Scaffold { paddingValues ->

        LazyColumn(

            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues),

            verticalArrangement =
                Arrangement.spacedBy(18.dp)
        ) {

            item {

                Box {

                    AsyncImage(

                        model =
                            rental.imageUrl,

                        contentDescription =
                            rental.title,

                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(300.dp),

                        contentScale =
                            ContentScale.Crop
                    )

                    IconButton(

                        onClick =
                            onBackClick,

                        modifier =
                            Modifier
                                .padding(14.dp)
                                .background(
                                    Color.White.copy(
                                        alpha = 0.92f
                                    ),
                                    RoundedCornerShape(
                                        50
                                    )
                                )
                    ) {

                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription =
                                "Back"
                        )
                    }

                    IconButton(

                        onClick =
                            onFavoriteClick,

                        modifier =
                            Modifier
                                .align(
                                    Alignment.TopEnd
                                )
                                .padding(14.dp)
                                .background(
                                    Color.White.copy(
                                        alpha = 0.92f
                                    ),
                                    RoundedCornerShape(
                                        50
                                    )
                                )
                    ) {

                        Icon(

                            imageVector =
                                if (isFavorite)
                                    Icons.Default.Favorite
                                else
                                    Icons.Default.FavoriteBorder,

                            contentDescription =
                                "Favorite"
                        )
                    }
                }
            }

            item {

                Column(
                    modifier =
                        Modifier.padding(
                            horizontal = 18.dp
                        )
                ) {

                    Text(
                        text = rental.title,
                        style =
                            MaterialTheme
                                .typography
                                .headlineMedium,
                        fontWeight =
                            FontWeight.Bold
                    )

                    Spacer(
                        modifier =
                            Modifier.height(8.dp)
                    )

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(
                            text =
                                "📍 ${rental.location}",
                            color =
                                MaterialTheme
                                    .colorScheme
                                    .onSurfaceVariant
                        )

                        Spacer(
                            modifier =
                                Modifier.size(12.dp)
                        )

                        Text(
                            text = "★ 4.8",
                            fontWeight =
                                FontWeight.SemiBold
                        )
                    }
                }
            }

            item {

                Column(
                    modifier =
                        Modifier.padding(
                            horizontal = 18.dp
                        )
                ) {

                    Text(
                        text = "About this rental",
                        style =
                            MaterialTheme
                                .typography
                                .titleLarge,
                        fontWeight =
                            FontWeight.Bold
                    )

                    Spacer(
                        modifier =
                            Modifier.height(8.dp)
                    )

                    Text(
                        text = rental.description,
                        style =
                            MaterialTheme
                                .typography
                                .bodyLarge,
                        color =
                            MaterialTheme
                                .colorScheme
                                .onSurfaceVariant
                    )
                }
            }

            item {

                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = 18.dp
                            ),
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Column(
                        modifier =
                            Modifier.weight(1f)
                    ) {

                        Text(
                            text =
                                "₹${rental.pricePerDay}",
                            style =
                                MaterialTheme
                                    .typography
                                    .headlineSmall,
                            fontWeight =
                                FontWeight.Bold
                        )

                        Text(
                            text = "per day",
                            color =
                                MaterialTheme
                                    .colorScheme
                                    .onSurfaceVariant
                        )
                    }

                    Button(
                        onClick =
                            onRentClick,

                        shape =
                            RoundedCornerShape(14.dp)
                    ) {

                        Text(
                            text = "Rent Now"
                        )
                    }
                }

                Spacer(
                    modifier =
                        Modifier.height(10.dp)
                )
            }
        }
    }
}

/* ------------------------------------------------ */
/* BOOKING */
/* ------------------------------------------------ */

@Composable
fun BookingScreen(
    rental: RentalItem,
    onBackClick: () -> Unit,
    onBookingComplete: () -> Unit
) {

    var days by remember {
        mutableIntStateOf(1)
    }

    val totalPrice =
        rental.pricePerDay * days

    Scaffold { paddingValues ->

        LazyColumn(

            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues),

            contentPadding =
                PaddingValues(20.dp),

            verticalArrangement =
                Arrangement.spacedBy(20.dp)
        ) {

            item {

                Row(
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    IconButton(
                        onClick =
                            onBackClick
                    ) {

                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription =
                                "Back"
                        )
                    }

                    Text(
                        text = "Book Rental",
                        style =
                            MaterialTheme
                                .typography
                                .titleLarge,
                        fontWeight =
                            FontWeight.Bold
                    )
                }
            }

            item {

                AsyncImage(

                    model =
                        rental.imageUrl,

                    contentDescription =
                        rental.title,

                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(
                                RoundedCornerShape(18.dp)
                            ),

                    contentScale =
                        ContentScale.Crop
                )
            }

            item {

                Text(
                    text = rental.title,
                    style =
                        MaterialTheme
                            .typography
                            .headlineSmall,
                    fontWeight =
                        FontWeight.Bold
                )

                Text(
                    text =
                        "📍 ${rental.location}",
                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant
                )
            }

            item {

                Text(
                    text = "Rental Duration",
                    style =
                        MaterialTheme
                            .typography
                            .titleMedium,
                    fontWeight =
                        FontWeight.Bold
                )

                Row(

                    modifier =
                        Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.SpaceBetween,

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Button(
                        onClick = {
                            if (days > 1) days--
                        }
                    ) {
                        Text("-")
                    }

                    Text(
                        text =
                            "$days day${if (days > 1) "s" else ""}",
                        style =
                            MaterialTheme
                                .typography
                                .titleMedium,
                        fontWeight =
                            FontWeight.Bold
                    )

                    Button(
                        onClick = {
                            if (days < 30) days++
                        }
                    ) {
                        Text("+")
                    }
                }
            }

            item {

                Card(

                    modifier =
                        Modifier.fillMaxWidth(),

                    shape =
                        RoundedCornerShape(18.dp),

                    colors =
                        CardDefaults.cardColors(
                            containerColor =
                                MaterialTheme
                                    .colorScheme
                                    .surfaceVariant
                        )
                ) {

                    Column(
                        modifier =
                            Modifier.padding(20.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(14.dp)
                    ) {

                        PriceRow(
                            label = "Price per day",
                            value =
                                "₹${rental.pricePerDay}"
                        )

                        PriceRow(
                            label = "Duration",
                            value =
                                "$days day${if (days > 1) "s" else ""}"
                        )

                        Row(
                            modifier =
                                Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.SpaceBetween
                        ) {

                            Text(
                                text = "Total",
                                fontWeight =
                                    FontWeight.Bold
                            )

                            Text(
                                text = "₹$totalPrice",
                                fontWeight =
                                    FontWeight.Bold
                            )
                        }
                    }
                }
            }

            item {

                Button(

                    onClick =
                        onBookingComplete,

                    modifier =
                        Modifier.fillMaxWidth(),

                    shape =
                        RoundedCornerShape(14.dp)
                ) {

                    Text(
                        text = "Confirm Rental"
                    )
                }
            }
        }
    }
}

@Composable
fun PriceRow(
    label: String,
    value: String
) {

    Row(
        modifier =
            Modifier.fillMaxWidth(),

        horizontalArrangement =
            Arrangement.SpaceBetween
    ) {

        Text(label)

        Text(value)
    }
}

/* ------------------------------------------------ */
/* SUCCESS */
/* ------------------------------------------------ */

@Composable
fun BookingSuccessScreen(
    onBackClick: () -> Unit
) {

    Column(

        modifier =
            Modifier
                .fillMaxSize()
                .padding(24.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally,

        verticalArrangement =
            Arrangement.Center
    ) {

        Text(
            text = "✓",
            style =
                MaterialTheme
                    .typography
                    .displayLarge,
            fontWeight =
                FontWeight.Bold
        )

        Spacer(
            modifier =
                Modifier.height(16.dp)
        )

        Text(
            text = "Rental Confirmed!",
            style =
                MaterialTheme
                    .typography
                    .headlineMedium,
            fontWeight =
                FontWeight.Bold
        )

        Spacer(
            modifier =
                Modifier.height(8.dp)
        )

        Text(
            text =
                "Your rental has been successfully booked.",
            color =
                MaterialTheme
                    .colorScheme
                    .onSurfaceVariant
        )

        Spacer(
            modifier =
                Modifier.height(28.dp)
        )

        Button(

            onClick =
                onBackClick,

            modifier =
                Modifier.fillMaxWidth(),

            shape =
                RoundedCornerShape(14.dp)
        ) {

            Text(
                text = "Back to Home"
            )
        }
    }
}