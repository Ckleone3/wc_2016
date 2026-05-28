package com.example.data.repository

import com.example.data.db.PredictorDao
import com.example.data.model.ChatMessage
import com.example.data.model.MatchPrediction
import com.example.data.model.NewsArticle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class PredictorRepository(private val dao: PredictorDao) {

    val allMatches: Flow<List<MatchPrediction>> = dao.getAllMatches()
    val allNews: Flow<List<NewsArticle>> = dao.getAllNews()
    val chatHistory: Flow<List<ChatMessage>> = dao.getChatHistory()

    suspend fun insertChatMessage(message: ChatMessage) {
        dao.insertChatMessage(message)
    }

    suspend fun clearChatHistory() {
        dao.clearChatHistory()
    }

    suspend fun updateMatch(match: MatchPrediction) {
        dao.updateMatch(match)
    }

    suspend fun getMatchById(id: Int): MatchPrediction? {
        return dao.getMatchById(id)
    }

    suspend fun seedInitialDataIfNeeded() {
        // Seeding matches if table is empty
        val currentMatches = allMatches.first()
        if (currentMatches.isEmpty()) {
            val initialMatches = listOf(
                MatchPrediction(
                    teamA = "United States",
                    teamB = "England",
                    teamACode = "USA",
                    teamBCode = "ENG",
                    groupStage = "Group B",
                    matchDate = "June 15, 2026",
                    venue = "SoFi Stadium, Los Angeles",
                    teamARanking = "13",
                    teamBRanking = "4",
                    historicalNotes = "USA famously drew 1-1 with England in World Cup 2010 and held them to a 0-0 draw in Qatar 2022. USA is unbeaten in competitive WC head-to-heads."
                ),
                MatchPrediction(
                    teamA = "Mexico",
                    teamB = "Italy",
                    teamACode = "MEX",
                    teamBCode = "ITA",
                    groupStage = "Group A",
                    matchDate = "June 11, 2026",
                    venue = "Estadio Azteca, Mexico City",
                    teamARanking = "15",
                    teamBRanking = "9",
                    historicalNotes = "Azteca Stadium hosts the opener. Past encounters have been closely contested, including a 1-1 draw in Group stage in 1994 and 2002."
                ),
                MatchPrediction(
                    teamA = "Argentina",
                    teamB = "France",
                    teamACode = "ARG",
                    teamBCode = "FRA",
                    groupStage = "Simulation Showdown",
                    matchDate = "June 20, 2026",
                    venue = "MetLife Stadium, New York/New Jersey",
                    teamARanking = "1",
                    teamBRanking = "2",
                    historicalNotes = "A rematch of the legendary 2022 World Cup Final in Qatar, which Argentina won on penalties after an unforgettable 3-3 draw."
                ),
                MatchPrediction(
                    teamA = "Canada",
                    teamB = "Belgium",
                    teamACode = "CAN",
                    teamBCode = "BEL",
                    groupStage = "Group D",
                    matchDate = "June 12, 2026",
                    venue = "BMO Field, Toronto",
                    teamARanking = "40",
                    teamBRanking = "6",
                    historicalNotes = "Canada faced Belgium in Qatar 2022, playing outstanding physical football but narrowly losing 1-0 due to a Batshuayi strike."
                ),
                MatchPrediction(
                    teamA = "Brazil",
                    teamB = "Japan",
                    teamACode = "BRA",
                    teamBCode = "JPN",
                    groupStage = "Group E",
                    matchDate = "June 18, 2026",
                    venue = "Hard Rock Stadium, Miami",
                    teamARanking = "5",
                    teamBRanking = "18",
                    historicalNotes = "Brazil has dominated head-to-heads historically, but Japan's rapid structural improvements and technical pace present a threat."
                ),
                MatchPrediction(
                    teamA = "Spain",
                    teamB = "Germany",
                    teamACode = "ESP",
                    teamBCode = "GER",
                    groupStage = "Group C",
                    matchDate = "June 22, 2026",
                    venue = "Arrowhead Stadium, Kansas City",
                    teamARanking = "3",
                    teamBRanking = "11",
                    historicalNotes = "Two European giants of soccer. They shared a tense 1-1 draw in the Qatar 2022 group stage; Spain won 1-0 in the 2010 WC semi-finals."
                ),
                MatchPrediction(
                    teamA = "Portugal",
                    teamB = "Uruguay",
                    teamACode = "POR",
                    teamBCode = "URU",
                    groupStage = "Group H",
                    matchDate = "June 25, 2026",
                    venue = "Levi's Stadium, Santa Clara",
                    teamARanking = "7",
                    teamBRanking = "12",
                    historicalNotes = "Uruguay knocked Portugal out in 2018 (2-1), but Portugal gained revenge with a 2-0 win in the Qatar 2022 group stage."
                )
            )
            dao.insertMatches(initialMatches)
        }

        // Seeding news if table is empty
        val currentNews = allNews.first()
        if (currentNews.isEmpty()) {
            val initialNews = listOf(
                NewsArticle(
                    title = "Unveiling the AI World Cup 2026 Engine",
                    summary = "How deep analytical calculations and live Grounding Google Search are revolutionizing soccer predictions.",
                    content = "Welcome to the ultimate FIFA World Cup 2026 Predictor. Our system uses Google Gemini's advanced modeling powered by real-time Grounding Search. Traditionally, models suffer from training cutoff locks, missing critical injuries, sudden tactical shifts, and pre-tournament friendly results. By integrating live search queries directly into predictions, we get up-to-the-minute updates on player statuses, friendly results, and team compositions directly from the open web, simulating matches with unprecedented resolution.",
                    imagePath = "ai_engine_promo",
                    category = "AI System",
                    publishedAt = "May 28, 2026",
                    isFeatured = true
                ),
                NewsArticle(
                    title = "Late May Soccer Injury Updates & Rosters",
                    summary = "How physical fitness reviews are shaping group-stage probabilities.",
                    content = "As late May 2026 progresses, team managers are in the final stages of cementing their official 26-man squads for North America. Several high-profile injury reports have surface in European leagues, shifting the team margins in Group B and G. Argentina's midfield rotation continues to excel, while the United States depends on the physical recovery of their core English-based wingers. Keep watching this space for direct search predictions.",
                    imagePath = "squad_news",
                    category = "Squad News",
                    publishedAt = "May 27, 2026"
                ),
                NewsArticle(
                    title = "The Power of Grounding: Real-Time Team Form",
                    summary = "Live search retrieval lets our predictor analyze recent warm-up game data.",
                    content = "Why does grounding matter? During May and June, world cup contenders play key warm-up matches. Normal offline engines cannot account for these games because they occurred after their pretraining cycle. By choosing to use real-time Google search tools inside our model request payload, our app automatically checks what has been posted on news sites, extracts current form lines, and feeds those facts into our prediction analysis block.",
                    imagePath = "grounding_advantage",
                    category = "Grounding Advantage",
                    publishedAt = "May 26, 2026"
                )
            )
            dao.insertNews(initialNews)
        }
    }
}
