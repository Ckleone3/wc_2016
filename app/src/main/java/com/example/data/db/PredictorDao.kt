package com.example.data.db

import androidx.room.*
import com.example.data.model.ChatMessage
import com.example.data.model.MatchPrediction
import com.example.data.model.NewsArticle
import kotlinx.coroutines.flow.Flow

@Dao
interface PredictorDao {
    // Matches
    @Query("SELECT * FROM match_predictions ORDER BY id ASC")
    fun getAllMatches(): Flow<List<MatchPrediction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatches(matches: List<MatchPrediction>)

    @Update
    suspend fun updateMatch(match: MatchPrediction)

    @Query("SELECT * FROM match_predictions WHERE id = :matchId LIMIT 1")
    suspend fun getMatchById(matchId: Int): MatchPrediction?

    // News
    @Query("SELECT * FROM news_articles ORDER BY id DESC")
    fun getAllNews(): Flow<List<NewsArticle>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNews(articles: List<NewsArticle>)

    // Chat
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getChatHistory(): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessage)

    @Query("DELETE FROM chat_messages")
    suspend fun clearChatHistory()
}
