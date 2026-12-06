package com.example.codebloom.data.model

data class QuestionModel(
    val id: String,
    val chapter: Int,
    val stageOrder: Int,
    val topicBadge: String,
    val codeSnippet: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)