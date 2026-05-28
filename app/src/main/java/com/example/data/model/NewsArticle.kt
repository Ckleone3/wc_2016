package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "news_articles")
data class NewsArticle(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val summary: String,
    val content: String,
    val imagePath: String, // can be resource name or url
    val category: String, // e.g., AI Analysis, Squad News, Predictions
    val publishedAt: String, // e.g., "May 28, 2026"
    val isFeatured: Boolean = false
)
