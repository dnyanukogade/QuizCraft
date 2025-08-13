package com.example.quizcraft.activities

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.quizcraft.R
import com.example.quizcraft.models.Quiz
import com.example.quizcraft.utils.FixedListManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.gson.Gson
import kotlinx.coroutines.launch
import kotlin.random.Random

class AddQuiz : AppCompatActivity() {

    var generatedQuizObject: Quiz? = null
    var dialog: AlertDialog? = null
    lateinit var fixedListManager: FixedListManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_quiz)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setUpViews()


    }

    private fun setUpViews() {
        val btnCreateQuiz = findViewById<MaterialButton>(R.id.btnCreateQuiz)
        val edtTopics = findViewById<EditText>(R.id.edtTopics)
        val btnSelection = findViewById<MaterialButtonToggleGroup>(R.id.btnQuestionsNumberSelection)
        val btnDifficulty = findViewById<RadioGroup>(R.id.btnSetDifficulty)
        val chipGroup = findViewById<ChipGroup>(R.id.chipGroupSuggestions)

        fixedListManager = FixedListManager(this)
         var quizTopics = fixedListManager.getList()

        for (topic in quizTopics) {
            chipGroup.addChips(topic)
        }

        chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isNotEmpty()) {
                edtTopics.setText(chipGroup.findViewById<Chip>(checkedIds[0]).text)
            }
        }

        var numberOfQuestions = 5
        btnSelection.addOnButtonCheckedListener { group, checkedId, isChecked ->
            if (isChecked) {
                when (checkedId) {
                    R.id.btnFive -> {
                        numberOfQuestions = 5
                    }

                    R.id.btnTen -> {
                        numberOfQuestions = 10
                    }

                    R.id.btnFifteen -> {
                        numberOfQuestions = 15
                    }

                    R.id.btnTwenty -> {
                        numberOfQuestions = 20
                    }
                }
            }

        }

        var difficultyLevel = "Easy"
        btnDifficulty.setOnCheckedChangeListener { group, checkedId ->
            when (checkedId) {
                R.id.btnEasy -> {
                    Log.d("TAG", "setUpViews: Easy")
                    difficultyLevel = "Easy"
                }

                R.id.btnMedium -> {
                    Log.d("TAG", "setUpViews: Medium")
                    difficultyLevel = "Medium"
                }

                R.id.btnHard -> {
                    Log.d("TAG", "setUpViews: Hard")
                    difficultyLevel = "Hard"
                }
            }
        }

        btnCreateQuiz.setOnClickListener {

            if (edtTopics.text.toString().isEmpty()) {
                edtTopics.setError("Please enter a topic")
                Toast.makeText(this, "Please enter a topic", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!isInternetAvailable(this)){
                Toast.makeText(this, "No internet connection", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            fixedListManager.addItem(edtTopics.text.toString())
            dialog = showProgressDialog(this)



            generateQuiz(edtTopics.text.toString(), numberOfQuestions, difficultyLevel) {
                dialog?.dismiss()

                generatedQuizObject = Gson().fromJson(it, Quiz::class.java)

                if (generatedQuizObject != null) {
                    addQuizToFirestore(generatedQuizObject!!)
                }

            }

        }
    }

    private fun generateQuiz(
        inputPrompt: String,
        numberOfQuestions: Int = 5,
        difficulty: String = "Easy",
        onResult: (String) -> Unit
    ) {



        val formattedInput = formatInput(inputPrompt, numberOfQuestions, difficulty)

        val model = Firebase.ai(backend = GenerativeBackend.googleAI())
            .generativeModel("gemini-2.5-flash", generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = buildSchemaForResponse(numberOfQuestions, difficulty)
            })

        lifecycleScope.launch {
            try {
                val response = model.generateContent(formattedInput)
                onResult(response.text ?: "No response")
            } catch (e: FirebaseException) {
                Toast.makeText(this@AddQuiz, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                dialog?.dismiss()
            }
        }


    }

    private fun buildSchemaForResponse(numberOfQuestions: Int, difficulty: String): Schema {
        val questionSchema: Schema = Schema.obj(
            mapOf(
                "description" to Schema.string(),
                "option1" to Schema.string(),
                "option2" to Schema.string(),
                "option3" to Schema.string(),
                "option4" to Schema.string(),
                "answer" to Schema.string(),
                "userAnswer" to Schema.string("it should be null string because it comes from user") // <-- always an empty string
            )
        )

        val quizSchema: Schema = Schema.obj(
            mapOf(
                "id" to Schema.string(),
                "title" to Schema.string(),
                "questionList" to buildQuestionListSchema(numberOfQuestions, questionSchema),
                "completed" to Schema.string("always not completed"),
                "difficulty" to Schema.string("always $difficulty")
            )
        )

        return quizSchema
    }

    private fun buildQuestionListSchema(count: Int, questionSchema: Schema): Schema {
        val questionMap = (1..count).associate { index ->
            "Question $index" to questionSchema
        }
        return Schema.obj(questionMap)
    }

    private fun formatInput(
        input: String,
        numberOfQuestions: Int,
        difficulty: String = "Medium"
    ): String {
        return "You are an AI quiz generator. Return one valid JSON object only.\n" +
                "\n" +
                "The JSON must contain:\n" +
                "- id (unique string)\n" +
                "- title (short and simple based on topic)\n" +
                "- questionList: object with $numberOfQuestions questions\n" +
                "    - Keys: \"Question 1\", ..., each with: description, option1–4, answer, userAnswer (\"\")\n" +
                "- completed: \"not\"\n" +
                "\n" +
                "Topic: \"$input\"\n" +
                "Difficulty level: \"$difficulty\"\n".trimIndent()
    }

    private fun addQuizToFirestore(quiz: Quiz) {
        FirebaseFirestore.getInstance().collection(FirebaseAuth.getInstance().currentUser!!.uid)
            .add(quiz).addOnSuccessListener {
                if (it != null) {
                    it.update("id", it.id)
                  //  Toast.makeText(this, "Quiz added successfully", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this@AddQuiz, QuestionActivity::class.java)
                    intent.putExtra("ID", it.id)
                    startActivity(intent)
                    finish()
                    generatedQuizObject = null
                } else {
                    Toast.makeText(this, "Error adding quiz", Toast.LENGTH_SHORT).show()
                }

            }.addOnFailureListener {
                Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
            }
    }

    private fun ChipGroup.addChips(text: String) {
        // Wrap context with the desired Chip style
        val chip = LayoutInflater.from(this@AddQuiz).inflate(R.layout.chip_item, null) as Chip
        chip.id = Random.nextInt()
        chip.text = text

        this.addView(chip)
    }

    fun showProgressDialog(context: Context): AlertDialog {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_progress, null)

        val builder = AlertDialog.Builder(context)
        builder.setView(dialogView)
        builder.setCancelable(false)

        val dialog = builder.create()
        dialog.show()
        return dialog
    }

    fun isInternetAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }





}