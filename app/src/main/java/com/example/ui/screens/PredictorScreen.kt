package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MatchPrediction
import com.example.ui.components.MatchPredictionCard
import com.example.ui.theme.*
import com.example.ui.viewmodel.PredictorViewModel

@Composable
fun PredictorScreen(
    viewModel: PredictorViewModel,
    onNavigateToChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val matches by viewModel.matches.collectAsState()
    val isCalculatingId = viewModel.isCalculatingMatchId

    var selectedFilter by remember { mutableStateOf("All Fixtures") }
    val filters = listOf("All Fixtures", "Group Stage", "Simulation Showdown")

    val filteredMatches = remember(matches, selectedFilter) {
        when (selectedFilter) {
            "Group Stage" -> matches.filter { !it.groupStage.contains("Simulation") }
            "Simulation Showdown" -> matches.filter { it.groupStage.contains("Simulation") }
            else -> matches
        }
    }

    val simulatedCount = remember(matches) { matches.count { it.isCalculated } }
    val totalCount = matches.size

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp)
    ) {
        // ----------------------------------------------------
        // BENTO GRID DASHBOARD HEADER ZONE
        // ----------------------------------------------------
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                // Header Label Text
                Text(
                    text = "WORLD CUP 2026",
                    style = MaterialTheme.typography.labelSmall,
                    color = BentoSlateText,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
                Text(
                    text = "Predictor AI Dashboard",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    fontSize = 24.sp,
                    color = BentoDeepPurple,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // 1. Bento Card Row 1: Featured Highlight Live Analysis (col-span-2)
                BentoLiveAnalysisCard()

                Spacer(modifier = Modifier.height(10.dp))

                // 2. Bento Card Row 2: Asymmetric Split Cards (col-span-1 each)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BentoHistoricalStatsCard(
                        simulatedCount = simulatedCount,
                        totalCount = totalCount,
                        modifier = Modifier.weight(1f)
                    )
                    BentoSquadAvailabilityCard(
                        modifier = Modifier.weight(1.1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 3. Bento Card Row 3: Google Grounding search status
                BentoGroundingBar()

                Spacer(modifier = Modifier.height(10.dp))

                // 4. Bento Card Row 4: Quick Interactive Vocal Speech block (Redirects to Chat)
                BentoSpeechBar(onClick = onNavigateToChat)

                Spacer(modifier = Modifier.height(20.dp))

                // Feed Section Divider
                Text(
                    text = "LIVE MATCH PREDICTOR FIXTURES",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Black,
                    color = BentoSlateText,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }
        }

        // Filter Tabs
        item {
            ScrollableTabRow(
                selectedTabIndex = filters.indexOf(selectedFilter),
                edgePadding = 0.dp,
                containerColor = Color.Transparent,
                divider = {},
                indicator = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                filters.forEach { filter ->
                    val isSelected = filter == selectedFilter
                    Tab(
                        selected = isSelected,
                        onClick = { selectedFilter = filter },
                        text = {
                            Text(
                                text = filter,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) BentoDeepPurple else BentoSlateText
                            )
                        },
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (isSelected) BentoHighlightBg.copy(alpha = 0.5f)
                                else BentoSubtleBg
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) BentoHighlightBg else MatchBorder,
                                shape = RoundedCornerShape(20.dp)
                            )
                    )
                }
            }
        }

        // Match List
        if (filteredMatches.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No fixtures found for category: $selectedFilter",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BentoSlateText,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(
                items = filteredMatches,
                key = { it.id }
            ) { match ->
                MatchPredictionCard(
                    match = match,
                    isCalculating = isCalculatingId == match.id,
                    onCalculate = { viewModel.calculatePrediction(match) }
                )
            }
        }
    }
}

// =========================================================
// BENTO GRID CARD SUBCOMPONENTS
// =========================================================

@Composable
fun BentoLiveAnalysisCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MatchBorder, RoundedCornerShape(28.dp)),
        colors = CardDefaults.cardColors(containerColor = BentoHighlightBg),
        shape = RoundedCornerShape(28.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // Header row with "LIVE ANALYSIS" custom glass banner
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(Color.White.copy(alpha = 0.35f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "LIVE ANALYSIS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = BentoDeepPurple,
                        letterSpacing = 0.8.sp
                    )
                }
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "AI Simulation",
                    tint = BentoDeepPurple,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Score match prediction preview blocks (ARG vs FRA)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Argentina Block
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White)
                            .border(1.dp, Color.White, RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "ARG",
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = BentoDeepPurple
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "54%",
                        fontSize = 13.sp,
                        color = BentoDeepPurple,
                        fontWeight = FontWeight.Black
                    )
                }

                // VS text
                Text(
                    text = "VS",
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    color = BentoDeepPurple.copy(alpha = 0.6f)
                )

                // France Block
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White)
                            .border(1.dp, Color.White, RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "FRA",
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = Color(0xFF1E3A8A)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "46%",
                        fontSize = 13.sp,
                        color = BentoDeepPurple,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tagline detail analysis paragraph
            Text(
                text = "AI predicts Argentina victory based on recent qualifiers and Mbappe's injury status.",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                lineHeight = 17.sp,
                color = BentoDeepPurple
            )
        }
    }
}

@Composable
fun BentoHistoricalStatsCard(
    simulatedCount: Int,
    totalCount: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(154.dp)
            .border(1.dp, MatchBorder, RoundedCornerShape(28.dp)),
        colors = CardDefaults.cardColors(containerColor = BentoSubtleBg),
        shape = RoundedCornerShape(28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Icon(
                    imageVector = Icons.Default.Analytics,
                    contentDescription = "Historical",
                    tint = SportGreen,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Historical Data",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = BentoDeepPurple
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$simulatedCount / $totalCount Simulated.",
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    color = BentoSlateText,
                    fontWeight = FontWeight.Medium
                )
            }

            // Dual stacked line markers mimicking the HTML bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(SportGreen)
                )
                Box(
                    modifier = Modifier
                        .weight(0.5f)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(BentoPaleBg)
                )
            }
        }
    }
}

@Composable
fun BentoSquadAvailabilityCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .height(154.dp)
            .border(1.dp, MatchBorder, RoundedCornerShape(28.dp)),
        colors = CardDefaults.cardColors(containerColor = BentoPaleBg),
        shape = RoundedCornerShape(28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Squad Availability",
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                    color = BentoDeepPurple,
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "24 sources verified",
                    fontSize = 9.sp,
                    color = BentoSlateText,
                    fontWeight = FontWeight.Bold
                )
            }

            // Overlapping list circles mimicking user avatars inside verification flow
            Row(
                modifier = Modifier.padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy((-10).dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val avatars = listOf(
                    "LM" to Color(0xFF6750A4),
                    "KM" to Color(0xFF7D5260),
                    "+22" to Color(0xFF625B71)
                )
                avatars.forEach { (label, color) ->
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(1.5.dp, BentoPaleBg, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BentoGroundingBar() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MatchBorder, RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Simulated search graphic block matching the HTML logo
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(BentoSubtleBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = SportGreen,
                    modifier = Modifier.size(18.dp)
                )
            }

            Text(
                text = "Grounding search verified: USA late May roster details, upcoming friendlies, and injury updates matched.",
                fontSize = 11.sp,
                lineHeight = 14.sp,
                style = MaterialTheme.typography.bodySmall,
                color = BentoSlateText,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun BentoSpeechBar(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .border(1.dp, Color.Transparent, RoundedCornerShape(28.dp)),
        colors = CardDefaults.cardColors(containerColor = BentoDeepPurple),
        shape = RoundedCornerShape(28.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Interactive microphone block
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(SportGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Vocal Request",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Text(
                    text = "What's the prediction for Spain?",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.Default.Equalizer,
                contentDescription = "Speech active",
                tint = BentoHighlightBg,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
