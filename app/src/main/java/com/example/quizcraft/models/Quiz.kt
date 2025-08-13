package com.example.quizcraft.models


data class Quiz(
    var id: String = "",
    var title: String = "",
    var questionList: MutableMap<String, Question> = mutableMapOf<String, Question>(),
    var completed: String = "",
    var difficulty: String = "Easy"
)