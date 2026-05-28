package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "match_predictions")
data class MatchPrediction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val teamA: String,
    val teamB: String,
    val teamACode: String, // e.g., USA, MEX, ARG, ENG
    val teamBCode: String, // e.g., BRA, GER, FRA, ITA
    val groupStage: String, // e.g., Group A, Group B, Round of 16
    val matchDate: String, // e.g., June 11, 2026
    val venue: String, // e.g., Azteca, Mexico City
    val predictedScoreA: Int? = null,
    val predictedScoreB: Int? = null,
    val winProbabilityA: Int? = null, // percentage 0-100
    val winProbabilityB: Int? = null, // percentage 0-100
    val drawProbability: Int? = null,  // percentage 0-100
    val predictionAnalysis: String? = null,
    val isCalculated: Boolean = false,
    val historicalNotes: String = "",
    val teamARanking: String = "N/A",
    val teamBRanking: String = "N/A"
)
