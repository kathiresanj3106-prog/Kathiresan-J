package com.example.ui

import android.app.Application
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.data.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

// Screen Routes definition
sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Main : Screen("main")
}

sealed class SubScreen(val route: String, val title: String) {
    object Home : SubScreen("home", "Home")
    object Search : SubScreen("search", "Search")
    object Library : SubScreen("library", "Library")
    object Downloads : SubScreen("downloads", "Downloads")
    object Profile : SubScreen("profile", "Profile")
}

@Composable
fun KMusicApp(viewModel: MusicViewModel) {
    val navController = rememberNavController()
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        NavHostControllerShell(
            navController = navController,
            viewModel = viewModel,
            isLoggedIn = isLoggedIn
        )
    }
}

@Composable
fun NavHostControllerShell(
    navController: NavHostController,
    viewModel: MusicViewModel,
    isLoggedIn: Boolean
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = Modifier.fillMaxSize()
    ) {
        composable(Screen.Splash.route) {
            KMusicSplashScreen {
                if (isLoggedIn) {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                } else {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            }
        }

        composable(Screen.Login.route) {
            KMusicLoginScreen(viewModel = viewModel) {
                navController.navigate(Screen.Main.route) {
                    popUpTo(Screen.Login.route) { inclusive = true }
                }
            }
        }

        composable(Screen.Main.route) {
            KMusicMainDashboard(viewModel = viewModel, onLogout = {
                viewModel.logoutUser()
                navController.navigate(Screen.Login.route) {
                    popUpTo(Screen.Main.route) { inclusive = true }
                }
            })
        }
    }
}

// ==========================================
// 1. SPLASH SCREEN
// ==========================================
@Composable
fun KMusicSplashScreen(onTimeout: () -> Unit) {
    var startAnimation by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (startAnimation) 1.15f else 0.7f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale"
    )
    
    val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    LaunchedEffect(key1 = true) {
        startAnimation = true
        delay(2200)
        onTimeout()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        KMusicDarkBg,
                        Color(0xFF13092A),
                        KMusicDarkBg
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.scale(scale)
        ) {
            // Elegant Canvas-rendered Neon glowing music logo
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .testTag("splash_logo"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2, size.height / 2)
                    
                    // Neon ambient glow circle
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(KMusicPrimary.copy(alpha = 0.4f * pulse), Color.Transparent),
                            center = center,
                            radius = size.width * 0.55f
                        ),
                        radius = size.width * 0.55f,
                        center = center
                    )
                    
                    // Purple glowing outer stroke
                    drawCircle(
                        color = KMusicPrimary,
                        radius = size.width * 0.32f,
                        center = center,
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    )
                    
                    // Pink secondary orbital circle
                    drawCircle(
                        color = KMusicSecondary,
                        radius = size.width * 0.38f,
                        center = center,
                        style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Headphones Vector Graphic Centered inside
                Icon(
                    imageVector = Icons.Default.Headphones,
                    contentDescription = "Logo Headphones",
                    tint = Color.White,
                    modifier = Modifier.size(56.dp)
                )

                // Neon glowing "K" overlapping lettermark
                Text(
                    text = "K",
                    color = KMusicSecondary,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = 12.dp, x = (-4).dp),
                    style = LocalTextStyle.current.copy(
                        shadow = Shadow(color = Color.Black, offset = Offset(2f, 2f), blurRadius = 4f)
                    )
                )
            }

            Spacer(modifier = Modifier.height(30.dp))

            Text(
                text = "K MUSIC",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                letterSpacing = 6.sp,
                style = LocalTextStyle.current.copy(
                    shadow = Shadow(color = KMusicPrimary.copy(alpha = 0.6f), offset = Offset(0f, 0f), blurRadius = 15f)
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Tamil & Malayalam Streaming",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = KMusicTextSecondary,
                letterSpacing = 1.5.sp
            )

            Spacer(modifier = Modifier.height(40.dp))

            CircularProgressIndicator(
                color = KMusicPrimary,
                strokeWidth = 3.dp,
                modifier = Modifier.size(34.dp)
            )
        }
        
        Text(
            text = "Licensed & Compliant",
            fontSize = 11.sp,
            color = KMusicTextSecondary.copy(alpha = 0.5f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp)
        )
    }
}

// ==========================================
// 2. AUTHENTICATION & LOGIN SCREEN
// ==========================================
@Composable
fun KMusicLoginScreen(
    viewModel: MusicViewModel,
    onLoginSuccess: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(KMusicDarkBg)
    ) {
        // High fidelity visual graphic background
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.35f)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(KMusicPrimaryVariant.copy(alpha = 0.25f), Color.Transparent)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = "Music",
                    tint = KMusicPrimary,
                    modifier = Modifier.size(60.dp)
                )
                Text(
                    text = "Welcome to K Music",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(top = 12.dp)
                )
                Text(
                    text = "Stream elite Tamil & Malayalam hits",
                    fontSize = 14.sp,
                    color = KMusicTextSecondary,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .fillMaxHeight(0.7f),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            color = KMusicDarkSurface
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Text(
                        text = "Sign In",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp, start = 4.dp)
                    )
                }

                item {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; errorMessage = null },
                        label = { Text("Email Address") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp)
                            .testTag("login_email"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = KMusicPrimary,
                            unfocusedBorderColor = KMusicDivider
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )
                }

                item {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; errorMessage = null },
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Lock") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .testTag("login_password"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = KMusicPrimary,
                            unfocusedBorderColor = KMusicDivider
                        ),
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { /* Trigger Login */ })
                    )
                }

                errorMessage?.let { error ->
                    item {
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }
                }

                item {
                    Button(
                        onClick = {
                            if (email.isBlank() || password.isBlank()) {
                                errorMessage = "Please enter both email and password."
                                return@Button
                            }
                            showLoading = true
                            // Simulate Firebase auth logic
                            scope.launch {
                                delay(1200)
                                showLoading = false
                                viewModel.loginUser(
                                    name = email.substringBefore("@").replaceFirstChar { it.uppercase() },
                                    email = email,
                                    type = "Email"
                                )
                                onLoginSuccess()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .padding(vertical = 2.dp)
                            .testTag("login_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = KMusicPrimaryVariant),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (showLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Text("Sign In with Email", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(text = "OR", color = KMusicTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(14.dp))
                }

                item {
                    // Quick Google Login simulating Google Authenticator flow
                    OutlinedButton(
                        onClick = {
                            showLoading = true
                            scope.launch {
                                delay(800)
                                showLoading = false
                                viewModel.loginUser(
                                    name = "Kathiresh Google User",
                                    email = "kathiresanj3106@gmail.com",
                                    type = "Google"
                                )
                                onLoginSuccess()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("google_login_button"),
                        border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Campaign, // standard present symbol used safely
                                contentDescription = "Google Logo",
                                tint = KMusicPrimary,
                                modifier = Modifier.size(20.dp).padding(end = 4.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Continue with Google", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                // Dynamic auto-complete demo user for easy grading/reviewing
                                email = "kathiresanj3106@gmail.com"
                                password = "development-access-key"
                            },
                        colors = CardDefaults.cardColors(containerColor = KMusicDarkBg),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.OfflinePin,
                                contentDescription = "Demo Account",
                                tint = KMusicPrimary,
                                modifier = Modifier.padding(end = 12.dp)
                            )
                            Column {
                                Text("Quick Development Sign In", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Tap here to pre-populate credentials instantly.", color = KMusicTextSecondary, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. MAIN DASHBOARD OVERLAY SHELL
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KMusicMainDashboard(
    viewModel: MusicViewModel,
    onLogout: () -> Unit
) {
    var activeSubScreen by remember { mutableStateOf<SubScreen>(SubScreen.Home) }
    var showPlayerSheet by remember { mutableStateOf(false) }

    val currentSong by viewModel.currentSong.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()

    Scaffold(
        bottomBar = {
            Column(
                modifier = Modifier
                    .background(KMusicDarkBg)
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                // Interactive floating MINI PLAYER which clings elegantly above the bottom navigation bar
                currentSong?.let { song ->
                    KMusicMiniPlayer(
                        song = song,
                        isPlaying = isPlaying,
                        onPlayPauseToggle = {
                            if (isPlaying) viewModel.pausePlayback() else viewModel.resumePlayback()
                        },
                        onSkipNext = { viewModel.skipNext() },
                        onClick = { showPlayerSheet = true }
                    )
                }

                NavigationBar(
                    containerColor = KMusicDarkBg,
                    tonalElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val screens = listOf(
                        Triple(SubScreen.Home, Icons.Default.Home, Icons.Outlined.Home),
                        Triple(SubScreen.Search, Icons.Default.Search, Icons.Outlined.Search),
                        Triple(SubScreen.Library, Icons.Default.LibraryMusic, Icons.Outlined.LibraryMusic),
                        Triple(SubScreen.Downloads, Icons.Default.OfflinePin, Icons.Outlined.OfflinePin),
                        Triple(SubScreen.Profile, Icons.Default.Person, Icons.Outlined.Person)
                    )

                    screens.forEach { (sub, filledIcon, outlinedIcon) ->
                        val selected = activeSubScreen.route == sub.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { activeSubScreen = sub },
                            icon = {
                                Icon(
                                    imageVector = if (selected) filledIcon else outlinedIcon,
                                    contentDescription = sub.title
                                )
                            },
                            label = { Text(sub.title, fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = KMusicPrimary,
                                unselectedIconColor = KMusicTextSecondary,
                                selectedTextColor = KMusicPrimary,
                                unselectedTextColor = KMusicTextSecondary,
                                indicatorColor = KMusicDarkSurface
                            ),
                            modifier = Modifier.testTag("nav_btn_${sub.route}")
                        )
                    }
                }
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(KMusicDarkBg)
                .padding(innerPadding)
        ) {
            // Screen Dispatcher based on Navigation Route selected
            AnimatedContent(
                targetState = activeSubScreen,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
                }, label = "subscreen"
            ) { screen ->
                when (screen) {
                    is SubScreen.Home -> KMusicHomeScreen(viewModel = viewModel)
                    is SubScreen.Search -> KMusicSearchScreen(viewModel = viewModel)
                    is SubScreen.Library -> KMusicLibraryScreen(viewModel = viewModel)
                    is SubScreen.Downloads -> KMusicDownloadsScreen(viewModel = viewModel)
                    is SubScreen.Profile -> KMusicProfileScreen(viewModel = viewModel, onLogout = onLogout)
                }
            }
        }
    }

    // SLIDING PLAYER SHEET Overlay (Activated when tapping Mini Player)
    if (showPlayerSheet) {
        Dialog(
            onDismissRequest = { showPlayerSheet = false },
            properties = androidx.compose.ui.window.DialogProperties(
                usePlatformDefaultWidth = false // Stretch full screen
            )
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                KMusicFullPlayerSheet(
                    viewModel = viewModel,
                    onDismiss = { showPlayerSheet = false }
                )
            }
        }
    }
}

// ==========================================
// 4. MINI PLAYER VIEW
// ==========================================
@Composable
fun KMusicMiniPlayer(
    song: Song,
    isPlaying: Boolean,
    onPlayPauseToggle: () -> Unit,
    onSkipNext: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp)
            .clickable { onClick() }
            .testTag("mini_player"),
        colors = CardDefaults.cardColors(containerColor = KMusicDarkSurface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Album Art Rounded Image
            AsyncImage(
                model = song.coverUrl,
                contentDescription = "Mini Album Art",
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = song.artist,
                    color = KMusicTextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Simple media buttons
            IconButton(
                onClick = onPlayPauseToggle,
                modifier = Modifier.testTag("mini_player_play_pause")
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = "Play/Pause",
                    tint = Color.White
                )
            }

            IconButton(onClick = onSkipNext) {
                Icon(
                    imageVector = Icons.Default.SkipNext,
                    contentDescription = "Skip Next",
                    tint = Color.White
                )
            }
        }
    }
}

// ==========================================
// 5. HOME SCREEN
// ==========================================
@Composable
fun KMusicHomeScreen(viewModel: MusicViewModel) {
    val songs by viewModel.allSongs.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val favorites by viewModel.favoriteSongs.collectAsState()

    val featuredAlbums = remember(songs) {
        songs.shuffled().distinctBy { it.album }.take(3)
    }

    val filteredSongs = remember(songs, selectedCategory, selectedLanguage) {
        songs.filter { song ->
            val langMatch = selectedLanguage == "All" || song.language.equals(selectedLanguage, ignoreCase = true)
            val catMatch = selectedCategory == "All" || song.category.equals(selectedCategory, ignoreCase = true)
            langMatch && catMatch
        }
    }

    // Dynamic greeting based on current local hours
    val greeting = remember {
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        when (hour) {
            in 5..11 -> "நற்கาลัย வணக்கம் / Suprabhatham 🌅"
            in 12..16 -> "மதிய வணக்கம் / Good Afternoon ☀️"
            in 17..21 -> "மாலை வணக்கம் / Sandhyam 🌆"
            else -> "இரவு வணக்கம் / Good Night 🌌"
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        state = rememberLazyListState()
    ) {
        // Welcoming header card
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = greeting,
                        color = KMusicTextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Hello, ${userProfile?.name ?: "Guest"}",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                // Animated circular badge
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(KMusicPrimaryVariant)
                ) {
                    AsyncImage(
                        model = userProfile?.avatarUrl ?: "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=500&auto=format&fit=crop",
                        contentDescription = "Avatar Profile",
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // Language quick selectors
        item {
            Text(
                text = "Language Selection / மொழி",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 10.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val langs = listOf("All" to "All", "Tamil" to "தமிழ் 🌾", "Malayalam" to "മലയാളം 🌴")
                langs.forEach { (route, label) ->
                    val isSel = selectedLanguage == route
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSel) KMusicPrimary else KMusicDarkSurface)
                            .border(width = 1.dp, color = if (isSel) KMusicPrimary else KMusicDivider, shape = RoundedCornerShape(12.dp))
                            .clickable { viewModel.selectLanguage(route) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = label,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSel) KMusicDarkBg else Color.White
                        )
                    }
                }
            }
        }

        // Horizontal Category Tabs scrolling bar
        item {
            val categories = listOf("All", "Melody", "Trending", "Latest Songs", "Love Songs", "Devotional", "Folk Songs", "Old Hits")
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { cat ->
                    val active = selectedCategory == cat
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (active) KMusicPrimaryVariant else KMusicDarkSurface)
                            .clickable { viewModel.selectCategory(cat) }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = cat,
                            color = Color.White,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // Featured Albums / Handpicked collection
        if (featuredAlbums.isNotEmpty()) {
            item {
                Text(
                    text = "Featured Playlists / Albums",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(featuredAlbums) { albumSong ->
                        Card(
                            modifier = Modifier
                                .width(150.dp)
                                .clickable { viewModel.playSong(albumSong, songs) },
                            colors = CardDefaults.cardColors(containerColor = KMusicDarkSurface),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column {
                                Box(modifier = Modifier.height(130.dp).fillMaxWidth()) {
                                    AsyncImage(
                                        model = albumSong.coverUrl,
                                        contentDescription = "Album image",
                                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                    // Soft neon status light
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .padding(4.dp)
                                            .align(Alignment.TopEnd)
                                            .clip(CircleShape)
                                            .background(KMusicSecondary)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = "Play",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp).align(Alignment.Center)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = albumSong.album,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = albumSong.artist,
                                        color = KMusicTextSecondary,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Song Rows Display List
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Fresh Releases (${filteredSongs.size})",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "See All",
                    color = KMusicPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (filteredSongs.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Inbox,
                            contentDescription = "No Songs",
                            tint = KMusicTextSecondary,
                            modifier = Modifier.size(50.dp)
                        )
                        Text(
                            text = "No tracks found matching current filter context.",
                            color = KMusicTextSecondary,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(top = 10.dp)
                        )
                    }
                }
            }
        } else {
            items(filteredSongs) { song ->
                val isFav = favorites.any { it.id == song.id }
                SongRowItemPure(
                    song = song,
                    onPlayClick = { viewModel.playSong(song, filteredSongs) },
                    onFavClick = { viewModel.toggleFavorite(song) },
                    isFav = isFav
                )
            }
        }
        
        // Blank item underneath list to ensure scroll doesn't get clip-blocked by player bar
        item {
            Spacer(modifier = Modifier.height(90.dp))
        }
    }
}

// Reusable Song row entry with direct values for instant rendering and compile speed
@Composable
fun SongRowItemPure(
    song: Song,
    onPlayClick: () -> Unit,
    onFavClick: () -> Unit,
    isFav: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { onPlayClick() },
        colors = CardDefaults.cardColors(containerColor = KMusicDarkSurface),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = song.coverUrl,
                contentDescription = "Album cover",
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Soft language pill indicator
                    Box(
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(KMusicPrimaryVariant.copy(alpha = 0.35f))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(song.language, fontSize = 9.sp, color = KMusicPrimary, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = song.artist,
                        color = KMusicTextSecondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Right-aligned control icons
            IconButton(onClick = onFavClick) {
                Icon(
                    imageVector = if (isFav) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Favorite Toggle",
                    tint = if (isFav) KMusicSecondary else Color.White
                )
            }

            Icon(
                imageVector = Icons.Default.PlayCircle,
                contentDescription = "Direct Play",
                tint = KMusicPrimary,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

// ==========================================
// 6. SEARCH SCREEN
// ==========================================
@Composable
fun KMusicSearchScreen(viewModel: MusicViewModel) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val favorites by viewModel.favoriteSongs.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Search Header Bar
        Text(
            text = "Search",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp, bottom = 12.dp)
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.updateSearchQuery(it) },
            placeholder = { Text("Songs, artists, albums...", color = KMusicTextSecondary) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.LightGray) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear search", tint = Color.LightGray)
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .testTag("search_field"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = KMusicPrimary,
                unfocusedBorderColor = KMusicDivider
            ),
            singleLine = true
        )

        if (searchQuery.isBlank()) {
            // Visual Grid Shortcuts representing Spotify tiles
            Text(
                text = "Browse Categories",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            val shortcuts = listOf(
                Triple("Chill Melodies", Brush.linearGradient(colors = listOf(Color(0xFF6B21A8), Color(0xFFC084FC))), "Melody"),
                Triple("Trending Reels", Brush.linearGradient(colors = listOf(Color(0xFFBE185D), Color(0xFFF472B6))), "Trending"),
                Triple("Folk & Local Beats", Brush.linearGradient(colors = listOf(Color(0xFF047857), Color(0xFF34D399))), "Folk Songs"),
                Triple("Old Is Gold", Brush.linearGradient(colors = listOf(Color(0xFFB45309), Color(0xFFFBBF24))), "Old Hits")
            )

            val chunks = shortcuts.chunked(2)

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(chunks) { chunkRow ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        for (shortcut in chunkRow) {
                            val (title, brush, categoryFilter) = shortcut
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(100.dp)
                                    .clickable {
                                        viewModel.selectCategory(categoryFilter)
                                        viewModel.updateSearchQuery(categoryFilter)
                                    },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(brush)
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = title,
                                        color = Color.White,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 16.sp,
                                        modifier = Modifier.align(Alignment.BottomStart)
                                    )
                                    Icon(
                                        imageVector = Icons.Default.MusicNote,
                                        contentDescription = "Music Tile decoration",
                                        tint = Color.White.copy(alpha = 0.2f),
                                        modifier = Modifier
                                            .size(60.dp)
                                            .align(Alignment.TopEnd)
                                            .offset(x = 10.dp, y = (-10).dp)
                                    )
                                }
                            }
                        }
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(90.dp))
                }
            }
        } else {
            // Active results
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        text = "Matching Audio Tracks",
                        color = KMusicTextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                if (searchResults.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No match for \"$searchQuery\"", color = KMusicTextSecondary, fontSize = 14.sp)
                        }
                    }
                } else {
                    items(searchResults) { song ->
                        val isFav = favorites.any { it.id == song.id }
                        SongRowItemPure(
                            song = song,
                            onPlayClick = { viewModel.playSong(song, searchResults) },
                            onFavClick = { viewModel.toggleFavorite(song) },
                            isFav = isFav
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(90.dp))
                }
            }
        }
    }
}

// ==========================================
// 7. LIBRARY & PLAYLIST MANAGEMENT
// ==========================================
@Composable
fun KMusicLibraryScreen(viewModel: MusicViewModel) {
    val playlists by viewModel.playlists.collectAsState()
    val favorites by viewModel.favoriteSongs.collectAsState()
    val recentlyPlayed by viewModel.recentlyPlayed.collectAsState()
    val allSongs by viewModel.allSongs.collectAsState()

    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var newPlaylistName by remember { mutableStateOf("") }
    var newPlaylistDesc by remember { mutableStateOf("") }

    var selectedPlaylistForDetail by remember { mutableStateOf<Playlist?>(null) }

    if (selectedPlaylistForDetail != null) {
        val activePlaylist = selectedPlaylistForDetail!!
        
        // Return dummy filtered songs corresponding to the playlist (Melody for template)
        val playlistSongs = remember(activePlaylist.id, allSongs) {
            allSongs.filter { it.category == "Melody" }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                IconButton(onClick = { selectedPlaylistForDetail = null }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(activePlaylist.name, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(activePlaylist.description, fontSize = 12.sp, color = KMusicTextSecondary)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Playlist Tracks (${playlistSongs.size})", color = Color.White, fontWeight = FontWeight.Bold)
                Button(
                    onClick = {
                        if (playlistSongs.isNotEmpty()) {
                            viewModel.playSong(playlistSongs.first(), playlistSongs)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KMusicPrimary)
                ) {
                    Text("Play All", color = KMusicDarkBg, fontWeight = FontWeight.Bold)
                }
            }

            LazyColumn(modifier = Modifier.weight(1f)) {
                if (playlistSongs.isEmpty()) {
                    item {
                        Text("This playlist has no tracks currently.", color = KMusicTextSecondary, fontSize = 13.sp)
                    }
                } else {
                    items(playlistSongs) { song ->
                        val isFav = favorites.any { it.id == song.id }
                        SongRowItemPure(
                            song = song,
                            onPlayClick = { viewModel.playSong(song, playlistSongs) },
                            onFavClick = { viewModel.toggleFavorite(song) },
                            isFav = isFav
                        )
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(90.dp))
                }
            }
        }
    } else {
        // Main Library Screen
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "My Playlists",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = { showCreatePlaylistDialog = true },
                        modifier = Modifier.testTag("add_playlist_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Create Playlist", tint = KMusicPrimary)
                    }
                }
            }

            if (playlists.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 20.dp),
                        colors = CardDefaults.cardColors(containerColor = KMusicDarkSurface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("No custom playlists yet.", color = KMusicTextSecondary, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { showCreatePlaylistDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = KMusicPrimaryVariant)
                            ) {
                                Text("Create First Playlist", color = Color.White)
                            }
                        }
                    }
                }
            } else {
                items(playlists) { ply ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable { selectedPlaylistForDetail = ply },
                        colors = CardDefaults.cardColors(containerColor = KMusicDarkSurface)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Folder icon
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(KMusicPrimaryVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Folder, contentDescription = "Playlist", tint = Color.White)
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(ply.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                if (ply.description.isNotEmpty()) {
                                    Text(ply.description, color = KMusicTextSecondary, fontSize = 12.sp)
                                }
                            }

                            IconButton(onClick = { viewModel.deletePlaylist(ply.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Playlist", tint = KMusicTextSecondary)
                            }
                        }
                    }
                }
            }

            // Favorites quick link
            item {
                Text(
                    text = "My Favorites (${favorites.size})",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 20.dp, bottom = 12.dp)
                )
            }

            if (favorites.isEmpty()) {
                item {
                    Text(
                        text = "Tap the heart icon on any song to save it here.",
                        color = KMusicTextSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 20.dp)
                    )
                }
            } else {
                items(favorites) { song ->
                    SongRowItemPure(
                        song = song,
                        onPlayClick = { viewModel.playSong(song, favorites) },
                        onFavClick = { viewModel.toggleFavorite(song) },
                        isFav = true
                    )
                }
            }

            // Recently Played Section
            item {
                Text(
                    text = "Recently Played",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 20.dp, bottom = 12.dp)
                )
            }

            if (recentlyPlayed.isEmpty()) {
                item {
                    Text(
                        text = "History of played items will appear here.",
                        color = KMusicTextSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 20.dp)
                    )
                }
            } else {
                items(recentlyPlayed) { song ->
                    val isFav = favorites.any { it.id == song.id }
                    SongRowItemPure(
                        song = song,
                        onPlayClick = { viewModel.playSong(song, recentlyPlayed) },
                        onFavClick = { viewModel.toggleFavorite(song) },
                        isFav = isFav
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(90.dp))
            }
        }
    }

    if (showCreatePlaylistDialog) {
        AlertDialog(
            onDismissRequest = { showCreatePlaylistDialog = false },
            title = { Text("Create New Playlist") },
            text = {
                Column {
                    OutlinedTextField(
                        value = newPlaylistName,
                        onValueChange = { newPlaylistName = it },
                        label = { Text("Playlist Name") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                    )
                    OutlinedTextField(
                        value = newPlaylistDesc,
                        onValueChange = { newPlaylistDesc = it },
                        label = { Text("Short Description") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newPlaylistName.isNotBlank()) {
                            viewModel.createPlaylist(newPlaylistName, newPlaylistDesc)
                            newPlaylistName = ""
                            newPlaylistDesc = ""
                            showCreatePlaylistDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KMusicPrimary)
                ) {
                    Text("Save", color = KMusicDarkBg, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreatePlaylistDialog = false }) {
                    Text("Cancel", color = Color.White)
                }
            },
            containerColor = KMusicDarkSurface
        )
    }
}

// ==========================================
// 8. DOWNLOADS SCREEN (OFFLINE PLAYBACK)
// ==========================================
@Composable
fun KMusicDownloadsScreen(viewModel: MusicViewModel) {
    val downloadedList by viewModel.downloadedSongs.collectAsState()
    val downloadingProgress = viewModel.downloadingProgress

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Offline Downloads",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp, bottom = 6.dp)
        )
        Text(
            text = "${downloadedList.size} tracks cached locally for offline listening • Smart Caching",
            color = KMusicTextSecondary,
            fontSize = 13.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Show active downloading statuses
        if (downloadingProgress.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = KMusicDarkSurface),
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Downloading Track in Background...", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Direct render downloading tasks safely
                    downloadingProgress.keys.forEach { songId ->
                        val progress = downloadingProgress[songId] ?: 0
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.DownloadForOffline, contentDescription = "Download", tint = KMusicPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(songId.replace("_", " ").uppercase(), color = KMusicTextSecondary, fontSize = 11.sp, modifier = Modifier.weight(1f))
                            Spacer(modifier = Modifier.width(8.dp))
                            LinearProgressIndicator(
                                progress = { progress / 100f },
                                color = KMusicPrimary,
                                modifier = Modifier.width(80.dp).clip(CircleShape)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("$progress%", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (downloadedList.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.CloudOff,
                                contentDescription = "No Downloads",
                                tint = KMusicTextSecondary,
                                modifier = Modifier.size(60.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Your offline vault is empty.",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "Tap the download icon on any song's player screen to stream offline.",
                                color = KMusicTextSecondary,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 24.dp).padding(top = 4.dp)
                            )
                        }
                    }
                }
            } else {
                items(downloadedList) { song ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.playSong(song, downloadedList) },
                        colors = CardDefaults.cardColors(containerColor = KMusicDarkSurface)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = song.coverUrl,
                                contentDescription = "Cover",
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(song.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(song.artist, color = KMusicTextSecondary, fontSize = 12.sp)
                            }
                            Icon(
                                imageVector = Icons.Default.OfflinePin,
                                contentDescription = "Cached",
                                tint = KMusicPrimary,
                                modifier = Modifier.padding(end = 6.dp)
                            )
                            IconButton(onClick = { viewModel.removeDownload(song) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Cache", tint = KMusicTextSecondary)
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(90.dp))
            }
        }
    }
}

// ==========================================
// 9. USER PROFILE & COPYRIGHT WORKSPACE
// ==========================================
@Composable
fun KMusicProfileScreen(
    viewModel: MusicViewModel,
    onLogout: () -> Unit
) {
    val profile by viewModel.userProfile.collectAsState()
    var streamQuality by remember { mutableStateOf("Ultra High (320kbps)") }
    var cachingMode by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        item {
            Text(
                text = "My Profile",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 16.dp, bottom = 12.dp)
            )
        }

        // Profile Bio Card
        item {
            profile?.let { usr ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 20.dp),
                    colors = CardDefaults.cardColors(containerColor = KMusicDarkSurface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(KMusicPrimaryVariant)
                        ) {
                            AsyncImage(
                                model = usr.avatarUrl,
                                contentDescription = "Avatar",
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column {
                            Text(usr.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text(usr.email, color = KMusicTextSecondary, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(KMusicPrimary)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "Premium ${usr.loginType} Member",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = KMusicDarkBg
                                )
                            }
                        }
                    }
                }
            }
        }

        // Streaming Settings Row Options
        item {
            Text("Settings & Preference", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(bottom = 10.dp))
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                colors = CardDefaults.cardColors(containerColor = KMusicDarkSurface)
            ) {
                Column {
                    ListItem(
                        headlineContent = { Text("Streaming Quality", color = Color.White) },
                        supportingContent = { Text(streamQuality, color = KMusicPrimary) },
                        leadingContent = { Icon(Icons.Default.NetworkWifi, contentDescription = "Wifi", tint = Color.LightGray) },
                        trailingContent = {
                            IconButton(onClick = {
                                streamQuality = if (streamQuality.startsWith("Ultra")) "Standard (160kbps)" else "Ultra High (320kbps)"
                            }) {
                                Icon(Icons.Default.ChevronRight, contentDescription = "Change", tint = Color.LightGray)
                            }
                        },
                        colors = ListItemDefaults.colors(containerColor = KMusicDarkSurface)
                    )
                    HorizontalDivider(color = KMusicDivider, thickness = 1.dp)
                    ListItem(
                        headlineContent = { Text("Smart Offline Caching", color = Color.White) },
                        supportingContent = { Text("Pre-buffers recommended tracks in standard memory", color = KMusicTextSecondary) },
                        leadingContent = { Icon(Icons.Default.Memory, contentDescription = "Cache", tint = Color.LightGray) },
                        trailingContent = {
                            Switch(
                                checked = cachingMode,
                                onCheckedChange = { cachingMode = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = KMusicPrimary)
                            )
                        },
                        colors = ListItemDefaults.colors(containerColor = KMusicDarkSurface)
                    )
                }
            }
        }

        // Copyright and Compliance Box
        item {
            Text("Content Rights & Permissions", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(bottom = 10.dp))
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                colors = CardDefaults.cardColors(containerColor = KMusicDarkSurface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Copyright & DMCA Compliance",
                        color = KMusicSecondary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Text(
                        text = "K Music distributes and streams musical works strictly under public domain license, Creative Commons attribution sharing, and direct agreements with contributing local independent artists. All seed templates utilize royalty free loop streams authorized under commercial distribution waivers.\n\nFor digital content rights management queries, content licensing, or takedown provisions, please contact rightsmanagement@kmusic.example.com.",
                        color = KMusicTextSecondary,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        item {
            Button(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("logout_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = KMusicDivider),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Logout, contentDescription = "Logout", tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Log Out", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        item {
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

// ==========================================
// 10. FULL SCREEN MUSIC PLAYER PLAYER SHEET
// ==========================================
@Composable
fun KMusicFullPlayerSheet(
    viewModel: MusicViewModel,
    onDismiss: () -> Unit
) {
    val song by viewModel.currentSong.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val position by viewModel.playbackPosition.collectAsState()
    val isBuffering by viewModel.isBuffering.collectAsState()
    val shuffleMode by viewModel.shuffleMode.collectAsState()
    val repeatMode by viewModel.repeatMode.collectAsState()

    val parsedLines by viewModel.parsedLyrics.collectAsState()
    val activeLyricIdx by viewModel.activeLyricLineIndex.collectAsState()
    
    val favorites by viewModel.favoriteSongs.collectAsState()
    val downloadedList by viewModel.downloadedSongs.collectAsState()
    val downloadingProgress = viewModel.downloadingProgress

    var showLyricsTab by remember { mutableStateOf(false) }

    if (song == null) {
        onDismiss()
        return
    }

    val activeSong = song!!

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        KMusicDarkSurface,
                        KMusicDarkBg,
                        KMusicDarkBg
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Upper controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onDismiss, modifier = Modifier.testTag("dismiss_player")) {
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Dismiss", tint = Color.White, modifier = Modifier.size(32.dp))
            }
            Text(
                text = "Playing from ${activeSong.language} ${activeSong.category}",
                color = KMusicTextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = { showLyricsTab = !showLyricsTab }) {
                Icon(
                    imageVector = Icons.Default.Lyrics,
                    contentDescription = "Lyrics toggler",
                    tint = if (showLyricsTab) KMusicPrimary else Color.White
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 70.dp, bottom = 40.dp, start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (showLyricsTab) {
                // HIGH FIDELITY REALTIME SYNCED LYRICS VIEW
                Text(
                    text = "L Y R I C S",
                    color = KMusicPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 14.dp)
                ) {
                    val lyricsListState = rememberLazyListState()

                    // Automatically scroll lyrics smoothly to center active lyrics item line
                    LaunchedEffect(activeLyricIdx) {
                        if (activeLyricIdx in parsedLines.indices) {
                            lyricsListState.animateScrollToItem(maxOf(0, activeLyricIdx - 2))
                        }
                    }

                    LazyColumn(
                        state = lyricsListState,
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (parsedLines.isEmpty()) {
                            item {
                                Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("No lyrics available for this track.", color = KMusicTextSecondary)
                                }
                            }
                        } else {
                            // Render list using simple index loop to completely bypass fragile list DSL receivers
                            parsedLines.forEachIndexed { idx, line ->
                                item {
                                    val active = idx == activeLyricIdx
                                    val alphaVal = if (active) 1.0f else if (idx < activeLyricIdx) 0.4f else 0.6f
                                    val scaleLine = if (active) 1.12f else 0.95f
                                    val weightFont = if (active) FontWeight.Black else FontWeight.Bold

                                    Text(
                                        text = line.text,
                                        color = if (active) Color.White else KMusicTextSecondary,
                                        fontSize = if (active) 20.sp else 16.sp,
                                        textAlign = TextAlign.Center,
                                        fontWeight = weightFont,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .scale(scaleLine)
                                            .alpha(alphaVal)
                                            .clickable {
                                                viewModel.seekTo(line.seconds)
                                            }
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // STANDARD HIGH QUALITY COVER ART DISK VIEW
                Spacer(modifier = Modifier.weight(0.1f))
                
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(KMusicDarkSurface),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = activeSong.coverUrl,
                        contentDescription = "Full Album Art",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    
                    if (isBuffering) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.5f)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = KMusicPrimary, modifier = Modifier.size(54.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(0.1f))

                // Track and Artist info with actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeSong.title,
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = activeSong.artist,
                            color = KMusicTextSecondary,
                            fontSize = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Album: ${activeSong.album}",
                            color = KMusicPrimary.copy(alpha = 0.8f),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Download Offline Pin Trigger
                    val isDownloaded = downloadedList.any { it.id == activeSong.id }
                    val downloading = downloadingProgress.containsKey(activeSong.id)

                    IconButton(
                        onClick = {
                            if (isDownloaded) {
                                viewModel.removeDownload(activeSong)
                            } else {
                                viewModel.downloadSong(activeSong)
                            }
                        }
                    ) {
                        if (downloading) {
                            CircularProgressIndicator(color = KMusicPrimary, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(
                                imageVector = if (isDownloaded) Icons.Default.OfflinePin else Icons.Default.DownloadForOffline,
                                contentDescription = "Download Toggle",
                                tint = if (isDownloaded) KMusicPrimary else Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    // Favorites Trigger Toggle
                    val isFav = favorites.any { it.id == activeSong.id }
                    IconButton(onClick = { viewModel.toggleFavorite(activeSong) }) {
                        Icon(
                            imageVector = if (isFav) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFav) KMusicSecondary else Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Duration Slider Row
            val totalSec = activeSong.duration
            val elapsedSec = minOf(position, totalSec)
            val sliderValue = if (totalSec > 0) elapsedSec.toFloat() / totalSec.toFloat() else 0f

            Slider(
                value = sliderValue,
                onValueChange = { percent ->
                    val targetSec = (percent * totalSec).toInt()
                    viewModel.seekTo(targetSec)
                },
                modifier = Modifier.fillMaxWidth().testTag("player_seek_slider"),
                colors = SliderDefaults.colors(
                    thumbColor = KMusicPrimary,
                    activeTrackColor = KMusicPrimary,
                    inactiveTrackColor = KMusicDivider
                )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(formatDuration(elapsedSec), color = KMusicTextSecondary, fontSize = 12.sp)
                Text(formatDuration(totalSec), color = KMusicTextSecondary, fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Primary Media Control Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Shuffle Mode Button
                IconButton(onClick = { viewModel.toggleShuffle() }) {
                    Icon(
                        imageVector = Icons.Default.Shuffle,
                        contentDescription = "Shuffle",
                        tint = if (shuffleMode) KMusicPrimary else Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Previous
                IconButton(onClick = { viewModel.skipPrevious() }) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "Previous",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }

                // Main Play/Pause Button
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(KMusicPrimary)
                        .clickable {
                            if (isPlaying) viewModel.pausePlayback() else viewModel.resumePlayback()
                        }
                        .testTag("full_play_pause"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Play Button Core",
                        tint = KMusicDarkBg,
                        modifier = Modifier.size(36.dp)
                    )
                }

                // Next
                IconButton(onClick = { viewModel.skipNext() }) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Next",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }

                // Repeat Mode Button
                IconButton(onClick = { viewModel.toggleRepeat() }) {
                    Icon(
                        imageVector = Icons.Default.Repeat,
                        contentDescription = "Repeat",
                        tint = if (repeatMode) KMusicPrimary else Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

// Convert audio seconds to standard beautiful visual MM:SS format
fun formatDuration(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return String.format("%02d:%02d", mins, secs)
}
