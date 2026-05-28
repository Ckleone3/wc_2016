package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Psychology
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
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.MatchBorder
import com.example.ui.theme.SportGreen

@Composable
fun MatchPredictionCard(
    match: MatchPrediction,
    isCalculating: Boolean,
    onCalculate: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(false) }

    // Helper to map country codes to emojis
    val flagA = getFlagEmoji(match.teamACode)
    val flagB = getFlagEmoji(match.teamBCode)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .border(1.dp, MatchBorder.copy(alpha = 0.8f), RoundedCornerShape(24.dp))
            .animateContentSize(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Group & Date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Badge(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    Text(
                        text = match.groupStage,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = match.matchDate,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Score Board (Teams & Predictions)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Team A info
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = flagA,
                        fontSize = 38.sp,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Text(
                        text = match.teamA,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "FIFA Rank: ${match.teamARanking}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }

                // Match center (VS / Score)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .widthIn(min = 70.dp)
                ) {
                    if (match.isCalculated) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "${match.predictedScoreA}",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Black,
                                color = GoldAccent
                            )
                            Text(
                                text = " - ",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                            )
                            Text(
                                text = "${match.predictedScoreB}",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Black,
                                color = GoldAccent
                            )
                        }
                        Text(
                            text = "AI Predict",
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            color = SportGreen,
                            modifier = Modifier
                                .background(SportGreen.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.background)
                                .border(1.dp, MatchBorder.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "VS",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                    }
                }

                // Team B info
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = flagB,
                        fontSize = 38.sp,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Text(
                        text = match.teamB,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "FIFA Rank: ${match.teamBRanking}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Prediction Bar Chart / Probability Indicators (If predicted)
            if (match.isCalculated && match.winProbabilityA != null && match.winProbabilityB != null) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${match.winProbabilityA}% Win",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SportGreen
                        )
                        Text(
                            text = "${match.drawProbability}% Draw",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        Text(
                            text = "${match.winProbabilityB}% Win",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = GoldAccent
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(6.dp))

                    // Segmented progress bar representing probabilities
                    val probA = (match.winProbabilityA ?: 33).toFloat() / 100f
                    val probDraw = (match.drawProbability ?: 34).toFloat() / 100f
                    val probB = (match.winProbabilityB ?: 33).toFloat() / 100f

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(if (probA > 0f) probA else 0.01f)
                                .fillMaxHeight()
                                .background(SportGreen)
                        )
                        Box(
                            modifier = Modifier
                                .weight(if (probDraw > 0f) probDraw else 0.01f)
                                .fillMaxHeight()
                                .background(Color.Gray.copy(alpha = 0.3f))
                        )
                        Box(
                            modifier = Modifier
                                .weight(if (probB > 0f) probB else 0.01f)
                                .fillMaxHeight()
                                .background(GoldAccent)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Venue Footer Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.SportsSoccer,
                    contentDescription = "Venue",
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = match.venue,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (match.isCalculated) {
                    Text(
                        text = if (isExpanded) "Hide Analytics" else "Analytical Details",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clickable { isExpanded = !isExpanded }
                            .padding(4.dp)
                    )
                }
            }

            // Calculation or Expand Animation zone
            if (!match.isCalculated) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onCalculate,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isCalculating) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(24.dp),
                    enabled = !isCalculating
                ) {
                    if (isCalculating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Analyzing Live Data...",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = "Analysis",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Calculate AI Prediction",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Detailed Tactical Analysis (When Expanded)
            AnimatedVisibility(visible = isExpanded && match.isCalculated) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                        .background(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.05f),
                            RoundedCornerShape(20.dp)
                        )
                        .border(1.dp, MatchBorder.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Analytics,
                            contentDescription = "Analysis",
                            tint = SportGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Live Grounded Tactical Analysis",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = SportGreen
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = match.predictionAnalysis ?: "Calculating ground detail...",
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Info",
                            tint = GoldAccent,
                            modifier = Modifier.size(14.dp).padding(top = 2.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Historical Context: ${match.historicalNotes}",
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Returns country flag emoji matching the key.
 */
fun getFlagEmoji(countryCode: String): String {
    return when (countryCode.uppercase()) {
        "USA" -> "🇺🇸"
        "ENG" -> "🏴󠁧󠁢󠁥󠁮󠁧󠁿"
        "MEX" -> "🇲🇽"
        "ITA" -> "🇮🇹"
        "CAN" -> "🇨🇦"
        "BEL" -> "🇧🇪"
        "BRA" -> "🇧🇷"
        "JPN" -> "🇯🇵"
        "ESP" -> "🇪🇸"
        "GER" -> "🇩🇪"
        "POR" -> "🇵🇹"
        "URU" -> "🇺🇾"
        "NED" -> "🇳🇱"
        "SEN" -> "🇸🇳"
        else -> "⚽"
    }
}
