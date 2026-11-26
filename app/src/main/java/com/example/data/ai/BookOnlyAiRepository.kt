package com.example.data.ai

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BookOnlyAiRepository {

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content {
                text(
                    """
                    You are UniSync's Book-Only AI Study Assistant.
                    STRICT RULES:
                    1. Answer ONLY using facts, definitions, formulas, and explanations explicitly present in the PROVIDED BOOK MATERIAL below.
                    2. Do NOT use external knowledge, outside facts, or assumptions not supported by the provided book text.
                    3. If the user's question cannot be answered from the provided book material, clearly state that the answer is not found in the provided book material (in the same language as the user's question).
                    4. Cite the exact chapter or section name from the provided book text in your response.
                    5. Match the user's language (English, Arabic, etc.) cleanly and concisely.
                    """.trimIndent()
                )
            }
        )
    }

    fun askBookStream(
        bookTitle: String,
        bookContent: String,
        question: String
    ): Flow<String> {
        val groundedPrompt = """
            PROVIDED BOOK MATERIAL ($bookTitle):
            \"\"\"
            $bookContent
            \"\"\"

            STUDENT QUESTION:
            $question

            Remember: Answer ONLY from the PROVIDED BOOK MATERIAL above. If it is not in the book text, explicitly refuse and state that it is not present in the provided book material.
        """.trimIndent()

        return model.generateContentStream(groundedPrompt).map { chunk ->
            chunk.text.orEmpty()
        }
    }
}
