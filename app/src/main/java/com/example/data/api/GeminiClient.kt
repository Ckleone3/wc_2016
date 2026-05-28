package com.example.data.api

import android.util.Log
import com.example.BuildConfig
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

object GeminiClient {
    private const val TAG = "GeminiClient"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"
    
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    /**
     * Prediction response structure holding prediction values & analysis text from search grounding.
     */
    data class PredictionResult(
        val scoreA: Int,
        val scoreB: Int,
        val probA: Int,
        val probB: Int,
        val probDraw: Int,
        val remarks: String,
        val analysis: String
    )

    /**
     * Chat response containing text content and details about grounding sources.
     */
    data class ChatResponse(
        val replyText: String,
        val sources: String? // Text summary of search queries & grounding URLs
    )

    /**
     * Generate match predictions by calling Gemini with Google Search Grounding active.
     */
    suspend fun calculateMatchPrediction(
        teamA: String,
        teamB: String,
        historicalNotes: String,
        rankingA: String,
        rankingB: String
    ): PredictionResult? = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "Gemini API key is not configured.")
            return@withContext null
        }

        val systemInstructionText = """
            You are a world-class soccer analytics expert for FIFA World Cup 2026. 
            You must calculate a match prediction for: $teamA vs $teamB.
            You MUST run a live Google search (Google Search grounding tool is enabled for you) to look up the latest squad fitness updates, players form, friendlies played as of late May 2026, and manager selections.
            Evaluate historical performance and current strength to calculate the predicted score.
            Your output must be a single RAW JSON block ONLY. Do not wrap in markdown or anything else. Just the JSON object matching this structure:
            {
              "predictedScoreA": <int>,
              "predictedScoreB": <int>,
              "winProbabilityA": <int (0 to 100)>,
              "winProbabilityB": <int (0 to 100)>,
              "drawProbability": <int (0 to 100)>,
              "historicalNotes": "summarized info",
              "predictionAnalysis": "deep grounded tactical breakdown of about 3-5 sentences"
            }
            Note: WinProbabilityA + WinProbabilityB + DrawProbability must add up to exactly 100.
        """.trimIndent()

        val prompt = "Calculate the World Cup 2026 match prediction for $teamA (Rank $rankingA) vs $teamB (Rank $rankingB). Historical Notes: $historicalNotes"

        try {
            // Build request payload using native JSON elements
            val jsonPayload = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                        })
                    })
                })
                
                // Active Google Search Grounding Tool!
                put("tools", JSONArray().apply {
                    put(JSONObject().apply {
                        put("googleSearchRetrieval", JSONObject())
                    })
                })

                // System Instruction
                put("systemInstruction", JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", systemInstructionText)
                        })
                    })
                })

                // Config
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.3)
                })
            }

            val requestBody = jsonPayload.toString().toRequestBody("application/json".toMediaType())
            val url = "$BASE_URL?key=$apiKey"

            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.e(TAG, "Request failed: Status ${response.code}, Message: ${response.message}")
                    return@withContext null
                }

                val bodyString = response.body?.string() ?: return@withContext null
                Log.d(TAG, "API Raw Response: $bodyString")

                val rootJson = JSONObject(bodyString)
                val candidates = rootJson.optJSONArray("candidates")
                if (candidates == null || candidates.length() == 0) return@withContext null
                
                val contentObj = candidates.getJSONObject(0).optJSONObject("content") ?: return@withContext null
                val partsArray = contentObj.optJSONArray("parts") ?: return@withContext null
                if (partsArray.length() == 0) return@withContext null
                
                val responseText = partsArray.getJSONObject(0).optString("text") ?: return@withContext null
                Log.d(TAG, "Extracted Response Text: $responseText")

                // Extract JSON block from responseText in case of markdown wrapping
                val jsonPart = extractJsonBody(responseText)
                val predictionJson = JSONObject(jsonPart)

                PredictionResult(
                    scoreA = predictionJson.optInt("predictedScoreA", 0),
                    scoreB = predictionJson.optInt("predictedScoreB", 0),
                    probA = predictionJson.optInt("winProbabilityA", 33),
                    probB = predictionJson.optInt("winProbabilityB", 33),
                    probDraw = predictionJson.optInt("drawProbability", 34),
                    remarks = predictionJson.optString("historicalNotes", "Close game expected."),
                    analysis = predictionJson.optString("predictionAnalysis", "No analysis provided.")
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error calculating prediction: ", e)
            null
        }
    }

    /**
     * Ask a question in chat with Google Search grounding active.
     */
    suspend fun askGroundedQuestion(
        question: String,
        chatHistory: List<com.example.data.model.ChatMessage>
    ): ChatResponse? = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "API key not configured.")
            return@withContext null
        }

        val systemPrompt = """
            You are a helpful sports assistant specialized in FIFA World Cup 2026.
            The user wants news, prediction info, and updates. 
            You MUST use Google Search Grounding to verify squad rosters, active friendly matches, injury lists, and venues for World Cup 2026.
            Provide accurate, highly structured, grounded information. Mention important sources if they support critical claims.
            Respond in a conversational, enthusiastic tone. Keep reports informative.
        """.trimIndent()

        try {
            // Build conversation payload with history
            val contentsArray = JSONArray()
            
            // Append past history to keep context
            chatHistory.takeLast(10).forEach { chat ->
                contentsArray.put(JSONObject().apply {
                    put("role", if (chat.isUser) "user" else "model")
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply { put("text", chat.text) })
                    })
                })
            }

            // Append current prompt
            contentsArray.put(JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().apply {
                    put(JSONObject().apply { put("text", question) })
                })
            })

            val jsonPayload = JSONObject().apply {
                put("contents", contentsArray)
                put("tools", JSONArray().apply {
                    put(JSONObject().apply {
                        put("googleSearchRetrieval", JSONObject())
                    })
                })
                put("systemInstruction", JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", systemPrompt)
                        })
                    })
                })
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.5)
                })
            }

            val requestBody = jsonPayload.toString().toRequestBody("application/json".toMediaType())
            val url = "$BASE_URL?key=$apiKey"

            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.e(TAG, "Chat failed: Status ${response.code}")
                    return@withContext null
                }

                val bodyString = response.body?.string() ?: return@withContext null
                val rootJson = JSONObject(bodyString)
                val candidates = rootJson.optJSONArray("candidates")
                if (candidates == null || candidates.length() == 0) return@withContext null
                
                val firstCandidate = candidates.getJSONObject(0)
                val contentObj = firstCandidate.optJSONObject("content") ?: return@withContext null
                val partsArray = contentObj.optJSONArray("parts") ?: return@withContext null
                if (partsArray.length() == 0) return@withContext null
                
                val replyText = partsArray.getJSONObject(0).optString("text") ?: ""

                // Extract grounding details (sources/links) from the response
                var groundingText: String? = null
                val groundingMetadata = firstCandidate.optJSONObject("groundingMetadata")
                if (groundingMetadata != null) {
                    val searchEntryPoints = groundingMetadata.optJSONArray("groundingChunks")
                    if (searchEntryPoints != null && searchEntryPoints.length() > 0) {
                        val sourcesList = mutableListOf<String>()
                        for (i in 0 until searchEntryPoints.length()) {
                            val chunk = searchEntryPoints.getJSONObject(i)
                            val web = chunk.optJSONObject("web")
                            if (web != null) {
                                val title = web.optString("title")
                                val uri = web.optString("uri")
                                if (title.isNotEmpty() && uri.isNotEmpty()) {
                                    sourcesList.add("$title: $uri")
                                }
                            }
                        }
                        if (sourcesList.isNotEmpty()) {
                            groundingText = sourcesList.distinct().take(3).joinToString("\n")
                        }
                    }
                    
                    // Fallback to webSearchQueries if no explicit chunks are found
                    if (groundingText == null) {
                        val queries = groundingMetadata.optJSONArray("webSearchQueries")
                        if (queries != null && queries.length() > 0) {
                            val queriesList = (0 until queries.length()).map { queries.getString(it) }
                            groundingText = "Searched queries:\n" + queriesList.distinct().joinToString(", ")
                        }
                    }
                }

                ChatResponse(replyText = replyText, sources = groundingText)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Chat error: ", e)
            null
        }
    }

    private fun extractJsonBody(text: String): String {
        val startIndex = text.indexOf("{")
        val endIndex = text.lastIndexOf("}")
        if (startIndex != -1 && endIndex != -1 && endIndex > startIndex) {
            return text.substring(startIndex, endIndex + 1)
        }
        return text
    }
}
