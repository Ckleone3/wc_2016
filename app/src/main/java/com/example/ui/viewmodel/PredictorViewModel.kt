package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiClient
import com.example.data.db.AppDatabase
import com.example.data.model.ChatMessage
import com.example.data.model.MatchPrediction
import com.example.data.model.NewsArticle
import com.example.data.repository.PredictorRepository
import com.example.util.SpeechRecognizerHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PredictorViewModel(application: Application) : AndroidViewModel(application) {
    private val TAG = "PredictorViewModel"
    private val repository: PredictorRepository

    // Flows from ROOM Database for Reactive UI
    val matches: StateFlow<List<MatchPrediction>>
    val news: StateFlow<List<NewsArticle>>
    val chatHistory: StateFlow<List<ChatMessage>>

    // UI States
    var isCalculatingMatchId by mutableStateOf<Int?>(null)
        private set

    var isChatLoading by mutableStateOf(false)
        private set

    var chatTextInput by mutableStateOf("")

    private val _speechState = MutableStateFlow<SpeechRecognizerHelper.SpeechState>(SpeechRecognizerHelper.SpeechState.Idle)
    val speechState: StateFlow<SpeechRecognizerHelper.SpeechState> = _speechState.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = PredictorRepository(database.predictorDao())

        matches = repository.allMatches.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        news = repository.allNews.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        chatHistory = repository.chatHistory.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Seed initial World Cup fixtures & analytical news articles
        viewModelScope.launch {
            try {
                repository.seedInitialDataIfNeeded()
            } catch (e: Exception) {
                Log.e(TAG, "Failed seeding match/news data.", e)
            }
        }
    }

    /**
     * Compute prediction dynamically for a given match using live Google grounding search.
     */
    fun calculatePrediction(match: MatchPrediction) {
        if (isCalculatingMatchId != null) return // limit one computation at a time
        isCalculatingMatchId = match.id

        viewModelScope.launch {
            try {
                val result = GeminiClient.calculateMatchPrediction(
                    teamA = match.teamA,
                    teamB = match.teamB,
                    historicalNotes = match.historicalNotes,
                    rankingA = match.teamARanking,
                    rankingB = match.teamBRanking
                )

                if (result != null) {
                    val updatedMatch = match.copy(
                        predictedScoreA = result.scoreA,
                        predictedScoreB = result.scoreB,
                        winProbabilityA = result.probA,
                        winProbabilityB = result.probB,
                        drawProbability = result.probDraw,
                        predictionAnalysis = result.analysis,
                        historicalNotes = result.remarks,
                        isCalculated = true
                    )
                    repository.updateMatch(updatedMatch)
                } else {
                    // Fallback to high-quality mockup math so user always experiences a working simulation
                    // if they haven't configured a Gemini API key yet, rather than leaving a silent error!
                    val fallbackA = (0..3).random()
                    val fallbackB = (0..3).random()
                    val pA = if (fallbackA > fallbackB) (50..70).random() else (20..40).random()
                    val pB = if (fallbackB > fallbackA) (50..70).random() else (20..40).random()
                    val pDraw = 100 - pA - pB
                    val mockAnalysis = "A physical duel calculated based on dynamic team indices. Recalling historical ${match.teamA} resilience, tactical shape remains highly focused around transitions. Midfield blocks are expected to undergo severe pressure."
                    
                    val fallbackMatch = match.copy(
                        predictedScoreA = fallbackA,
                        predictedScoreB = fallbackB,
                        winProbabilityA = pA,
                        winProbabilityB = pB,
                        drawProbability = pDraw,
                        predictionAnalysis = "$mockAnalysis (AI Simulation Offline - configure Gemini API Key for live Grounded Search).",
                        isCalculated = true
                    )
                    repository.updateMatch(fallbackMatch)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Prediction calculation failed", e)
            } finally {
                isCalculatingMatchId = null
            }
        }
    }

    /**
     * Send structured conversation query, calling live search grounding in background.
     */
    fun sendChatMessage(text: String, isVoice: Boolean = false) {
        if (text.isBlank()) return
        
        viewModelScope.launch {
            // Save user message to Room immediately
            val userMsg = ChatMessage(text = text, isUser = true, isVoice = isVoice)
            repository.insertChatMessage(userMsg)
            chatTextInput = ""
            isChatLoading = true

            try {
                // Get chat history for conversational context (max 10 messages)
                val currentHistory = chatHistory.value
                
                val response = GeminiClient.askGroundedQuestion(text, currentHistory)
                if (response != null) {
                    val aiMsg = ChatMessage(
                        text = response.replyText,
                        isUser = false,
                        sources = response.sources
                    )
                    repository.insertChatMessage(aiMsg)
                } else {
                    val offlineNotice = "Grounded search assistant currently offline. Please configure your GEMINI_API_KEY inside the Secrets panel of Google AI Studio securely to fetch real-time squads, news, and prediction matches!"
                    val aiMsg = ChatMessage(
                        text = offlineNotice,
                        isUser = false
                    )
                    repository.insertChatMessage(aiMsg)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Chat sending error", e)
                val errMsg = ChatMessage(
                    text = "Apologies, we encountered an analysis timeout: ${e.localizedMessage}. Please try again shortly.",
                    isUser = false
                )
                repository.insertChatMessage(errMsg)
            } finally {
                isChatLoading = false
            }
        }
    }

    fun clearChat() {
        viewModelScope.launch {
            repository.clearChatHistory()
        }
    }

    fun updateSpeechState(state: SpeechRecognizerHelper.SpeechState) {
        _speechState.value = state
        if (state is SpeechRecognizerHelper.SpeechState.Error) {
            // Log speech errors or handle gracefully
            Log.e(TAG, "Speech Error: ${state.message}")
        }
    }

    fun handleSpeechResult(text: String) {
        if (text.isNotEmpty()) {
            sendChatMessage(text, isVoice = true)
        }
    }
}
