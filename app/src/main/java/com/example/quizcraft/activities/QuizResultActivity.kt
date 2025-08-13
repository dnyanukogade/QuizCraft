package com.example.quizcraft.activities

import android.content.res.Configuration
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.quizcraft.R
import com.example.quizcraft.adapters.SolvedQuestionAdapter
import com.example.quizcraft.models.Question
import com.example.quizcraft.models.Quiz
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.gson.Gson

class QuizResultActivity : AppCompatActivity() {
    lateinit var quiz: Quiz
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_quiz_result)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }

        WindowCompat.getInsetsController(window, window.decorView)?.isAppearanceLightStatusBars =
            resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES

        setUpViews()
    }

    private fun setUpViews() {
        val quizJson = intent.getStringExtra("QUIZ")
        quiz = Gson().fromJson<Quiz>(quizJson, Quiz::class.java)

        setUpActionBar(quiz.title)
        setUpInfo()
        setUpRecyclerView()
    }

    private fun setUpRecyclerView() {
        val solvedQuestionRecycleView = findViewById<RecyclerView>(R.id.solvedQuestionRecycleView)
        solvedQuestionRecycleView.layoutManager = LinearLayoutManager(this)
        solvedQuestionRecycleView.adapter = SolvedQuestionAdapter(this, quiz)
        setFilters(solvedQuestionRecycleView.adapter as SolvedQuestionAdapter)

    }

    private fun setUpActionBar(quizTitle: String) {
        val toolbarResult = findViewById<MaterialToolbar>(R.id.toolbarResult)
        setSupportActionBar(toolbarResult)

        val collapsingToolbar =
            findViewById<com.google.android.material.appbar.CollapsingToolbarLayout>(R.id.collapsingToolbar)
        collapsingToolbar.title = quizTitle
    }

    private fun setUpInfo() {
        val quizTitle = findViewById<TextView>(R.id.txtQuizTitle)
        quizTitle.text = quiz.title
        val quizDifficulty = findViewById<TextView>(R.id.txtQuizDifficulty)
        quizDifficulty.text = "Difficulty Level : ${quiz.difficulty}"
        val txtAccuracyPercentage = findViewById<TextView>(R.id.txtAccuracyPercentage)
        txtAccuracyPercentage.setText("${correctAnswers()["percentage"]}%")
        val txtCorrectAnswers = findViewById<TextView>(R.id.txtCorrect)
        txtCorrectAnswers.setText("${correctAnswers()["correctAnswers"]} / ${correctAnswers()["totalQuestion"]}")
    }

    private fun correctAnswers(): Map<String, Any> {
        if (quiz != null) {
            var correctAnswers = 0
            var correctQuestions: MutableMap<String, Question> = mutableMapOf()
            var incorrectQuestions: MutableMap<String, Question> = mutableMapOf()
            for (i in quiz.questionList.entries) {
                if (i.value.answer.hashCode() == i.value.userAnswer.hashCode()) {
                    correctAnswers++
                    correctQuestions.put(i.key, i.value)
                } else {
                    incorrectQuestions.put(i.key, i.value)
                }

            }
            var totalQuestion = quiz.questionList.size

            var percentage = (correctAnswers.toDouble() / totalQuestion.toDouble()) * 100
            return mapOf(
                "correctAnswers" to correctAnswers,
                "totalQuestion" to totalQuestion,
                "percentage" to percentage.toInt(),
                "correctQuestions" to correctQuestions,
                "incorrectQuestions" to incorrectQuestions
            )
        }
        return mapOf("correctAnswers" to 0, "totalQuestion" to 0, "percentage" to 0)
    }

    private fun setFilters(SolvedQuestionAdapter: SolvedQuestionAdapter) {
        val btnToggleGroup = findViewById<MaterialButtonToggleGroup>(R.id.btnToggleGroup)

        btnToggleGroup.addOnButtonCheckedListener { group, checkedId, isChecked ->
            if (isChecked) {
                when (checkedId) {
                    R.id.btnAll -> {
                        Toast.makeText(this@QuizResultActivity, "All", Toast.LENGTH_SHORT).show()
                        SolvedQuestionAdapter.getFilterList(quiz.questionList)
                    }

                    R.id.btnCorrect -> {
                        Toast.makeText(this@QuizResultActivity, "Correct", Toast.LENGTH_SHORT)
                            .show()
                        val correct = correctAnswers()["correctQuestions"]
                        if (correct is MutableMap<*, *>) {
                            SolvedQuestionAdapter.getFilterList(correct as MutableMap<String, Question>)
                        }
                    }

                    R.id.btnIncorrect -> {
                        Toast.makeText(this@QuizResultActivity, "Incorrect", Toast.LENGTH_SHORT)
                            .show()
                        val incorrect = correctAnswers()["incorrectQuestions"]
                        if (incorrect is MutableMap<*, *>) {
                            SolvedQuestionAdapter.getFilterList(incorrect as MutableMap<String, Question>)
                        }
                    }
                }
            }
        }


    }


}