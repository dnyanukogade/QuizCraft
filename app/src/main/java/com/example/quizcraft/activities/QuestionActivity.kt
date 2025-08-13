package com.example.quizcraft.activities

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.core.graphics.toColorInt
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.quizcraft.R
import com.example.quizcraft.adapters.OptionsAdapter
import com.example.quizcraft.models.Question
import com.example.quizcraft.models.Quiz
import com.example.quizcraft.utils.ColorPicker
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.gson.Gson


class QuestionActivity : AppCompatActivity() {

    lateinit var optionsAdapter: OptionsAdapter
    lateinit var optionsRecycleView: RecyclerView
    var currentQuiz: Quiz? = null
    var index: Int = 1
    var questions: MutableMap<String, Question>? = null
    var currentQuizDocument: DocumentSnapshot? = null
    lateinit var btnPrevious: MaterialButton
    lateinit var btnNext: MaterialButton
    lateinit var btnSubmit: MaterialButton

    val firebaseFirestore = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_question)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_question)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }



        setSupportActionBar(findViewById(R.id.appBarQuestion))
        WindowCompat.getInsetsController(window, window.decorView)?.isAppearanceLightStatusBars =
            resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES

        setUpFirestore()

        setUpListener()
    }

    private fun setUpListener() {

        btnPrevious = findViewById(R.id.btnPrevious)
        btnNext = findViewById(R.id.btnNext)
        btnSubmit = findViewById(R.id.btnSubmit)

        btnPrevious.setOnClickListener {
            index--
            setUpQuestion()
        }

        btnNext.setOnClickListener {
            if (questions!!["Question $index"]!!.userAnswer.isEmpty()) {
                Toast.makeText(this, "Please select an option", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            index++
            setUpQuestion()
        }

        btnSubmit.setOnClickListener {
            updateQuestionsAnswer()
            quizCompleteDialog()
        }
    }

    private fun setUpFirestore() {
        val quizID: String? = intent.getStringExtra("ID")
        if (quizID != null) {
            firebaseFirestore.collection(FirebaseAuth.getInstance().currentUser!!.uid)
                .whereEqualTo("id", quizID)
                .get().addOnSuccessListener {
                    if (it != null && !it.isEmpty) {
                        currentQuizDocument = it.documents[0]
                        Log.d("Data", it.toString())
                        Log.d("Data1", currentQuizDocument.toString())
                        currentQuiz = currentQuizDocument!!.toObject(Quiz::class.java)
                        if (currentQuiz!!.completed.equals("Completed")) {
                            Toast.makeText(this, "Quiz is already completed", Toast.LENGTH_SHORT)
                                .show()
                            redirectToResult()
                        }
                        questions = currentQuiz!!.questionList
                        setUpQuestion()
                    }
                }
        }

    }

    private fun setUpQuestion() {
        btnPrevious.visibility = View.GONE
        btnNext.visibility = View.GONE
        btnSubmit.visibility = View.GONE

        if (index == 1) {
            btnNext.visibility = View.VISIBLE
        } else if (index == questions!!.size) {
            btnSubmit.visibility = View.VISIBLE
            btnPrevious.visibility = View.VISIBLE
        } else {
            btnPrevious.visibility = View.VISIBLE
            btnNext.visibility = View.VISIBLE
        }

        var question = questions!!["Question $index"]
        findViewById<TextView>(R.id.txtQuestionNumber).text = "Question $index/${this.questions!!.size}"
        findViewById<CardView>(R.id.questionCardView).setCardBackgroundColor(ColorPicker.getColor().toColorInt())

        question?.let {
            var questionDescription = findViewById<TextView>(R.id.txtQuestionDescription)
            questionDescription.text = it.description
            optionsAdapter = OptionsAdapter(this, it)
            optionsRecycleView = findViewById(R.id.questionOptionsRecycleView)
            optionsRecycleView.layoutManager = LinearLayoutManager(this)
            optionsRecycleView.adapter = optionsAdapter
            optionsRecycleView.setHasFixedSize(true)
        }


    }

    private fun updateQuestionsAnswer() {
        val document: DocumentReference =
            firebaseFirestore.collection(FirebaseAuth.getInstance().currentUser!!.uid)
                .document(currentQuizDocument!!.id) // documentId is a String
        document.update("completed", "Completed")
        document.update("questionList", questions)

    }

    private fun redirectToResult() {
        val intent = Intent(this@QuestionActivity, QuizResultActivity::class.java)
        val quizJson: String? = Gson().toJson(currentQuiz!!)
        intent.putExtra("QUIZ", quizJson)
        startActivity(intent)
        finish()
    }

    private fun quizCompleteDialog() {
        val dialogView = layoutInflater.inflate(R.layout.quiz_completed_dialog, null)
        val builder = AlertDialog.Builder(this)
            .setView(dialogView)

        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setCancelable(true)
        dialog.setCanceledOnTouchOutside(true)
        dialog.show()

        dialog.findViewById<TextView>(R.id.txtScore)
            ?.setText("${correctAnswers()["percentage"]}% Score")
        dialog.findViewById<TextView>(R.id.txtQuizSummery)?.setText(spannableString(this))

        val btnDialogClose = dialog.findViewById<ImageView>(R.id.btnDialogClose)
        btnDialogClose?.setOnClickListener {
            dialog.cancel()
        }


        dialog.setOnCancelListener {
            //   Toast.makeText(this, "${correctAnswers()}% Score", Toast.LENGTH_SHORT).show()
            redirectToResult()
            currentQuiz = null
            questions = null
            index = 1
        }


    }

    private fun correctAnswers(): Map<String, Int> {
        if (currentQuiz != null) {
            var correctAnswers = 0
            for (i in currentQuiz!!.questionList.entries) {
                if (i.value.answer.hashCode() == i.value.userAnswer.hashCode()) {
                    correctAnswers++
                }

            }
            var totalQuestion = currentQuiz!!.questionList.size
            var percentage = (correctAnswers.toDouble() / totalQuestion.toDouble()) * 100
            return mapOf(
                "correctAnswers" to correctAnswers,
                "totalQuestion" to totalQuestion,
                "percentage" to percentage.toInt()
            )
        }
        return mapOf("correctAnswers" to 0, "totalQuestion" to 0, "percentage" to 0)
    }

    private fun spannableString(context: Context): SpannableString {
        val total = correctAnswers()["totalQuestion"]
        val correct = correctAnswers()["correctAnswers"]
        val text = "You attempt $total questions and \n from that $correct answers is correct."

        val spannableString = SpannableString(text)
        val start = text.indexOf("$total questions")
        val end = start + "$total questions".length

        val start1 = text.indexOf("$correct answers")
        val end1 = start1 + "$correct answers".length

        spannableString.setSpan(
            ForegroundColorSpan(ContextCompat.getColor(context, R.color.md_theme_primary_day)),
            start,
            end,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        spannableString.setSpan(
            StyleSpan(Typeface.BOLD),
            start,
            end,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        spannableString.setSpan(
            ForegroundColorSpan(ContextCompat.getColor(context, R.color.correctAnswerColor)),
            start1,
            end1,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        spannableString.setSpan(
            StyleSpan(Typeface.BOLD),
            start1,
            end1,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        return spannableString
    }



}