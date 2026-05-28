package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RssFeed
import androidx.compose.material.icons.outlined.ListAlt
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.RssFeed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.NewsScreen
import com.example.ui.screens.PredictorScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SportGreen
import com.example.ui.viewmodel.PredictorViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: PredictorViewModel = viewModel()
                var currentTab by remember { mutableStateOf(Tab.PREDICTIONS) }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        PredictorAppBar()
                    },
                    bottomBar = {
                        PredictorBottomBar(
                            currentTab = currentTab,
                            onTabSelected = { currentTab = it }
                        )
                    },
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (currentTab) {
                            Tab.PREDICTIONS -> PredictorScreen(
                                viewModel = viewModel,
                                onNavigateToChat = { currentTab = Tab.CHAT }
                            )
                            Tab.CHAT -> ChatScreen(viewModel = viewModel)
                            Tab.NEWS -> NewsScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}

enum class Tab {
    PREDICTIONS, CHAT, NEWS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PredictorAppBar() {
    CenterAlignedTopAppBar(
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "WC 2026 PREDICTOR",
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color.Green)
                    )
                }
                Text(
                    text = "AI GROUNDED ANALYTICS MATCH ENGINE",
                    fontWeight = FontWeight.Bold,
                    fontSize = 8.sp,
                    color = SportGreen,
                    letterSpacing = 0.5.sp
                )
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onBackground
        )
    )
}

@Composable
fun PredictorBottomBar(
    currentTab: Tab,
    onTabSelected: (Tab) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.background,
        tonalElevation = 8.dp,
        windowInsets = WindowInsets.navigationBars
    ) {
        NavigationBarItem(
            selected = currentTab == Tab.PREDICTIONS,
            onClick = { onTabSelected(Tab.PREDICTIONS) },
            icon = {
                Icon(
                    imageVector = if (currentTab == Tab.PREDICTIONS) Icons.Filled.ListAlt else Icons.Outlined.ListAlt,
                    contentDescription = "Predictions"
                )
            },
            label = {
                Text(
                    text = "Predictions",
                    fontSize = 11.sp,
                    fontWeight = if (currentTab == Tab.PREDICTIONS) FontWeight.Bold else FontWeight.Normal
                )
            }
        )

        NavigationBarItem(
            selected = currentTab == Tab.CHAT,
            onClick = { onTabSelected(Tab.CHAT) },
            icon = {
                Icon(
                    imageVector = if (currentTab == Tab.CHAT) Icons.Filled.Psychology else Icons.Outlined.Psychology,
                    contentDescription = "Grounded Chat"
                )
            },
            label = {
                Text(
                    text = "AI Chat",
                    fontSize = 11.sp,
                    fontWeight = if (currentTab == Tab.CHAT) FontWeight.Bold else FontWeight.Normal
                )
            }
        )

        NavigationBarItem(
            selected = currentTab == Tab.NEWS,
            onClick = { onTabSelected(Tab.NEWS) },
            icon = {
                Icon(
                    imageVector = if (currentTab == Tab.NEWS) Icons.Filled.RssFeed else Icons.Outlined.RssFeed,
                    contentDescription = "News"
                )
            },
            label = {
                Text(
                    text = "Prediction News",
                    fontSize = 11.sp,
                    fontWeight = if (currentTab == Tab.NEWS) FontWeight.Bold else FontWeight.Normal
                )
            }
        )
    }
}
