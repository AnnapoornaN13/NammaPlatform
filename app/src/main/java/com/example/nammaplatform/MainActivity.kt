package com.example.nammaplatform

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.*
import kotlinx.coroutines.delay
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.*

val NammaBlue = Color(0xFF1A237E)
val NammaYellow = Color(0xFFFFD600)
val GeneralOrange = Color(0xFFFF5722)

val favoriteTrains = mutableStateListOf<Train>()

data class Train(
    val name: String,
    val from: String,
    val to: String,
    val time: String,
    val platform: Int,
    val coaches: List<String>
)

fun loadTrains(context: Context): List<Train> {

    return try {

        val jsonString =
            context.assets.open("trains.json")
                .bufferedReader()
                .use { it.readText() }

        val jsonArray = JSONArray(jsonString)

        val trainList = mutableListOf<Train>()

        for (i in 0 until jsonArray.length()) {

            val obj = jsonArray.getJSONObject(i)

            val coachesArray =
                obj.getJSONArray("coaches")

            val coaches =
                List(coachesArray.length()) {
                    coachesArray.getString(it)
                }

            trainList.add(
                Train(
                    obj.getString("name"),
                    obj.getString("from"),
                    obj.getString("to"),
                    obj.getString("time"),
                    obj.getInt("platform"),
                    coaches
                )
            )
        }

        trainList

    } catch (e: Exception) {

        emptyList()
    }
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContent {

            MaterialTheme {

                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {

    val navController =
        rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {

        composable("login") {
            LoginScreen(navController)
        }

        composable("home") {
            HomeScreen(navController)
        }

        composable("trainList") {
            TrainListScreen(navController)
        }

        composable("listen") {
            ListenScreen(navController)
        }

        composable("favorites") {
            FavoritesScreen(navController)
        }

        composable(
            "trainDetail/{name}/{platform}"
        ) {

            val name =
                it.arguments?.getString("name")
                    ?: ""

            val platform =
                it.arguments?.getString("platform")
                    ?.toIntOrNull() ?: 1

            val context = LocalContext.current

            val trains = remember {
                loadTrains(context)
            }

            val selectedTrain =
                trains.find { train ->
                    train.name == name
                }

            TrainDetailScreen(
                navController,
                name,
                platform,
                selectedTrain?.coaches ?: emptyList()
            )
        }
    }
}

@Composable
fun LoginScreen(navController: NavController) {

    var userId by remember {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .background(NammaBlue)
        )

        Spacer(modifier = Modifier.height(60.dp))

        Text(
            "🚆",
            style = MaterialTheme.typography.displayLarge
        )

        Text(
            "NAMMA PLATFORM",
            color = NammaBlue,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(40.dp))

        OutlinedTextField(
            value = userId,
            onValueChange = {
                userId = it
            },
            label = {
                Text("USER ID")
            },
            modifier =
                Modifier.fillMaxWidth(0.8f)
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
            },
            label = {
                Text("PASSWORD")
            },
            modifier =
                Modifier.fillMaxWidth(0.8f)
        )

        Spacer(modifier = Modifier.height(30.dp))

        Button(

            onClick = {

                if (
                    userId.isNotBlank() &&
                    password.isNotBlank()
                ) {

                    navController.navigate("home")

                } else {

                    Toast.makeText(
                        context,
                        "Enter ID and Password",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },

            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(60.dp),

            colors = ButtonDefaults.buttonColors(
                containerColor = NammaYellow
            )
        ) {

            Text(
                "LOGIN",
                color = Color.Black,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {

    var currentTime by remember {
        mutableStateOf("")
    }

    LaunchedEffect(Unit) {

        while (true) {

            currentTime =
                SimpleDateFormat(
                    "hh:mm:ss a",
                    Locale.getDefault()
                ).format(Date())

            delay(1000)
        }
    }

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("HOME")
                },

                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = NammaBlue,
                        titleContentColor = Color.White
                    )
            )
        }

    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(NammaBlue)
                .padding(20.dp)
        ) {

            Text(
                "WELCOME",
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                currentTime,
                color = NammaYellow,
                style = MaterialTheme.typography.headlineLarge
            )

            Spacer(modifier = Modifier.height(40.dp))

            Button(
                onClick = {
                    navController.navigate("trainList")
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = NammaYellow
                )
            ) {

                Text(
                    "VIEW NEXT TRAINS",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    navController.navigate("listen")
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White
                )
            ) {

                Text(
                    "🎧 LISTEN MODE",
                    color = NammaBlue,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    navController.navigate("favorites")
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.LightGray
                )
            ) {

                Text(
                    "❤️ FAVORITE TRAINS",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainListScreen(
    navController: NavController
) {

    val context = LocalContext.current

    val trains = remember {
        loadTrains(context)
    }

    var searchText by remember {
        mutableStateOf("")
    }

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("NEXT TRAINS")
                },

                navigationIcon = {

                    IconButton(
                        onClick = {
                            navController.popBackStack()
                        }
                    ) {

                        Icon(
                            imageVector =
                                Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "",
                            tint = Color.White
                        )
                    }
                },

                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = NammaBlue,
                        titleContentColor = Color.White
                    )
            )
        }

    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color.White)
        ) {

            OutlinedTextField(
                value = searchText,
                onValueChange = {
                    searchText = it
                },

                label = {
                    Text("Search Train")
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
            )

            LazyColumn {

                items(
                    trains.filter {
                        it.name.contains(
                            searchText,
                            ignoreCase = true
                        )
                    }
                ) { train ->

                    val favorite =
                        favoriteTrains.contains(train)

                    Card(

                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                            .clickable {

                                navController.navigate(
                                    "trainDetail/${train.name}/${train.platform}"
                                )
                            },

                        colors =
                            CardDefaults.cardColors(
                                containerColor = NammaYellow
                            )
                    ) {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {

                                Text(
                                    train.name,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    "${train.from} ➜ ${train.to}"
                                )

                                Text(
                                    "Time: ${train.time}"
                                )

                                Text(
                                    "Platform: ${train.platform}"
                                )
                            }

                            IconButton(
                                onClick = {

                                    if (favorite) {

                                        favoriteTrains.remove(train)

                                    } else {

                                        favoriteTrains.add(train)
                                    }
                                }
                            ) {

                                Icon(
                                    imageVector =
                                        if (favorite)
                                            Icons.Default.Favorite
                                        else
                                            Icons.Default.FavoriteBorder,

                                    contentDescription = ""
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(navController: NavController) {

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("Favorite Trains")
                },

                navigationIcon = {

                    IconButton(
                        onClick = {
                            navController.popBackStack()
                        }
                    ) {

                        Icon(
                            imageVector =
                                Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "",
                            tint = Color.White
                        )
                    }
                },

                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = NammaBlue,
                        titleContentColor = Color.White
                    )
            )
        }

    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color.White)
                .padding(16.dp)
        ) {

            if (favoriteTrains.isEmpty()) {

                Text(
                    "No favorite trains added",
                    style = MaterialTheme.typography.titleLarge
                )

            } else {

                favoriteTrains.forEach { train ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),

                        colors = CardDefaults.cardColors(
                            containerColor = NammaYellow
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(
                                train.name,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                "${train.from} ➜ ${train.to}"
                            )

                            Text(
                                "Time: ${train.time}"
                            )

                            Text(
                                "Platform: ${train.platform}"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ListenScreen(navController: NavController) {

    val context = LocalContext.current

    var tts by remember {
        mutableStateOf<TextToSpeech?>(null)
    }

    DisposableEffect(Unit) {

        tts = TextToSpeech(context) {

            if (it == TextToSpeech.SUCCESS) {

                tts?.language = Locale("kn", "IN")

                tts?.speak(
                    "ಪ್ರಿಯ ಪ್ರಯಾಣಿಕರೇ, ಕರ್ನಾಟಕ ಎಕ್ಸ್‌ಪ್ರೆಸ್ ಎರಡನೇ ಪ್ಲಾಟ್‌ಫಾರ್ಮ್‌ಗೆ ಬರುತ್ತಿದೆ",
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "listen_mode"
                )
            }
        }

        onDispose {
            tts?.shutdown()
        }
    }

    val infiniteTransition =
        rememberInfiniteTransition(label = "")

    val scale by infiniteTransition.animateFloat(

        initialValue = 1f,

        targetValue = 1.5f,

        animationSpec = infiniteRepeatable(
            animation = tween(700),
            repeatMode = RepeatMode.Reverse
        ),

        label = ""
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212)),

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .background(Color.Red)
        ) {

            Text(
                "Listening Mode",
                color = Color.White,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Spacer(modifier = Modifier.height(120.dp))

        Text(
            "🎤",
            modifier = Modifier.scale(scale),
            style = MaterialTheme.typography.displayLarge
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            "LISTENING TO ANNOUNCEMENT...",
            color = Color.White,
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                navController.popBackStack()
            },

            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .height(60.dp),

            colors = ButtonDefaults.buttonColors(
                containerColor = Color.DarkGray
            )
        ) {

            Text(
                "GO BACK",
                color = Color.White
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainDetailScreen(
    navController: NavController,
    name: String,
    platform: Int,
    coaches: List<String>
) {

    val context = LocalContext.current

    var tts by remember {
        mutableStateOf<TextToSpeech?>(null)
    }

    DisposableEffect(Unit) {

        tts = TextToSpeech(context) {

            if (it == TextToSpeech.SUCCESS) {

                tts?.language = Locale("kn", "IN")

                tts?.setSpeechRate(0.8f)

                tts?.setPitch(1.0f)
            }
        }

        onDispose {
            tts?.shutdown()
        }
    }

    val platformColor = when (platform) {
        1 -> Color.Green
        2 -> Color.Blue
        3 -> Color.Magenta
        4 -> Color(0xFFFF9800)
        else -> Color.Red
    }

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text(name)
                },

                navigationIcon = {

                    IconButton(
                        onClick = {
                            navController.popBackStack()
                        }
                    ) {

                        Icon(
                            imageVector =
                                Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "",
                            tint = Color.White
                        )
                    }
                },

                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = NammaBlue,
                        titleContentColor = Color.White
                    )
            )
        }

    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color.White)
                .padding(16.dp)
        ) {

            Surface(
                color = platformColor,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {

                Column(
                    modifier = Modifier.padding(18.dp),

                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Text(
                        "PLATFORM $platform",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        "Train Arriving Soon",
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                "Coach Position",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.horizontalScroll(
                    rememberScrollState()
                )
            ) {

                coaches.forEach { coach ->

                    val isGeneral =
                        coach.contains(
                            "General",
                            ignoreCase = true
                        )

                    Surface(

                        color =
                            if (isGeneral)
                                GeneralOrange
                            else
                                Color.Gray,

                        modifier =
                            Modifier.padding(5.dp),

                        shape =
                            RoundedCornerShape(8.dp)
                    ) {

                        Column(
                            modifier =
                                Modifier.padding(20.dp),

                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            Text(
                                coach,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(
                                modifier = Modifier.height(5.dp)
                            )

                            if (isGeneral) {

                                Text(
                                    "GENERAL",
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            Button(

                onClick = {

                    val platformKannada = when (platform) {

                        1 -> "ಮೊದಲನೇ"

                        2 -> "ಎರಡನೇ"

                        3 -> "ಮೂರನೇ"

                        4 -> "ನಾಲ್ಕನೇ"

                        5 -> "ಐದನೇ"

                        else -> "${platform}ನೇ"
                    }

                    try {

                        val vibrator =
                            context.getSystemService(
                                Context.VIBRATOR_SERVICE
                            ) as Vibrator

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

                            vibrator.vibrate(
                                VibrationEffect.createWaveform(
                                    longArrayOf(0, 400, 200, 400),
                                    -1
                                )
                            )

                        } else {

                            @Suppress("DEPRECATION")
                            vibrator.vibrate(800)
                        }

                    } catch (_: Exception) {
                    }

                    tts?.speak(
                        "ಪ್ರಿಯ ಪ್ರಯಾಣಿಕರೇ, $name ರೈಲು $platformKannada ಪ್ಲಾಟ್‌ಫಾರ್ಮ್‌ಗೆ ಬರುತ್ತಿದೆ. ದಯವಿಟ್ಟು ಸುರಕ್ಷಿತ ಅಂತರವನ್ನು ಕಾಯ್ದುಕೊಳ್ಳಿ",
                        TextToSpeech.QUEUE_FLUSH,
                        null,
                        "train_announcement"
                    )
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = NammaYellow
                )
            ) {

                Text(
                    "🔊 SPEAK ANNOUNCEMENT",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(

                onClick = {

                    try {

                        val vibrator =
                            context.getSystemService(
                                Context.VIBRATOR_SERVICE
                            ) as Vibrator

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

                            vibrator.vibrate(
                                VibrationEffect.createWaveform(
                                    longArrayOf(
                                        0,
                                        300,
                                        150,
                                        300,
                                        150,
                                        500
                                    ),
                                    -1
                                )
                            )

                        } else {

                            @Suppress("DEPRECATION")
                            vibrator.vibrate(1200)
                        }

                    } catch (_: Exception) {
                    }

                    Toast.makeText(
                        context,
                        "Emergency Help Called",
                        Toast.LENGTH_SHORT
                    ).show()

                    tts?.speak(
                        "ತುರ್ತು ಸಹಾಯವನ್ನು ಕರೆ ಮಾಡಲಾಗಿದೆ",
                        TextToSpeech.QUEUE_FLUSH,
                        null,
                        "emergency"
                    )
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Red
                )
            ) {

                Text(
                    "🚨 EMERGENCY HELP",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}