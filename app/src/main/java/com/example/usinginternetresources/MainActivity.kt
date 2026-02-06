package com.example.usinginternetresources

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.usinginternetresources.ui.theme.UsingInternetResourcesTheme
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.Response
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlin.random.Random

// --- DATA MODEL ---
data class Post(
    val id: Int,
    val title: String
)

// --- API INTERFACE ---
interface ApiService {
    @GET("posts/{id}")
    suspend fun getPost(@Path("id") id: Int): Response<Post>
}

// --- NETWORK SETUP ---
val moshi = Moshi.Builder()
    .add(KotlinJsonAdapterFactory())
    .build()

val retrofit = Retrofit.Builder()
    .baseUrl("https://jsonplaceholder.typicode.com/")
    .addConverterFactory(MoshiConverterFactory.create(moshi))
    .build()

val apiService = retrofit.create(ApiService::class.java)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UsingInternetResourcesTheme {
                Surface(color = Color(0xFFF5F5F5)) {
                    PostScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostScreen() {
    var displayContent by remember { mutableStateOf("Ready to Fetch...") }
    var currentId by remember { mutableIntStateOf(1) }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val deepBlue = Color(0xFF0D47A1)
    val gold = Color(0xFFC49000)

    fun performFetch() {
        scope.launch {
            isLoading = true
            displayContent = "Connecting to Server..."
            try {
                // Generate a random ID between 1 and 100 to show different data
                val randomId = Random.nextInt(1, 101)
                val response = apiService.getPost(randomId)
                if (response.isSuccessful) {
                    currentId = randomId
                    displayContent = response.body()?.title ?: "No Data Found"
                } else {
                    displayContent = "Server Busy: ${response.code()}"
                }
            } catch (e: Exception) {
                displayContent = "Network Failure: Check Connection"
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) { performFetch() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SDPD CS 7 - Live Data Demo", color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = deepBlue)
            )
        },
        bottomBar = {
            BottomAppBar(containerColor = deepBlue) {
                Text(
                    "BITS Pilani - WILP",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    color = Color.White
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                elevation = CardDefaults.cardElevation(6.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("LIVE INTERNET FEED", color = gold, fontWeight = FontWeight.Bold)
                    Text("Post ID: $currentId", style = MaterialTheme.typography.labelSmall)
                    Spacer(modifier = Modifier.height(12.dp))

                    if (isLoading) {
                        CircularProgressIndicator(color = deepBlue)
                    } else {
                        Text(
                            text = displayContent,
                            textAlign = TextAlign.Center,
                            color = deepBlue,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = { performFetch() },
                        colors = ButtonDefaults.buttonColors(containerColor = deepBlue),
                        enabled = !isLoading
                    ) {
                        Text("Fetch New Random Post", color = Color.White)
                    }
                }
            }
        }
    }
}