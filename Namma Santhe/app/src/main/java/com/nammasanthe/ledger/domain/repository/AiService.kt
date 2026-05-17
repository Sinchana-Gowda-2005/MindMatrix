package com.nammasanthe.ledger.domain.repository

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.nammasanthe.ledger.AiConfig

class AiService {
    private val generativeModel = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = AiConfig.GEMINI_API_KEY
    )

    suspend fun getAnswer(query: String, context: String): String {
        return try {
            val prompt = """
                You are an AI assistant for the Namma-Santhe Ledger App, helping a village vendor.
                Answer the user's question concisely based on the following ledger context.
                Context:
                $context
                
                Question: $query
            """.trimIndent()
            
            val response = generativeModel.generateContent(
                content {
                    text(prompt)
                }
            )
            response.text ?: "I'm sorry, I couldn't generate an answer."
        } catch (e: Exception) {
            "Error: Please make sure you have added a valid Gemini API Key in AiConfig.kt. Details: ${e.message}"
        }
    }
}
