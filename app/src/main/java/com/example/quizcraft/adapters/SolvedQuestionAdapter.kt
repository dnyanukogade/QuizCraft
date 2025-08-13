package com.example.quizcraft.adapters

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.quizcraft.R
import com.example.quizcraft.models.Question
import com.example.quizcraft.models.Quiz

class SolvedQuestionAdapter(val context: Context, var quiz: Quiz) :
    RecyclerView.Adapter<SolvedQuestionAdapter.SolvedQuestionViewHolder>() {

    private var fullQuestionList: MutableMap<String, Question> = quiz.questionList
    private var filteredList: List<Question> = fullQuestionList.values.toList()

    fun getFilterList(filterMap: MutableMap<String, Question>) {
        filteredList = filterMap.values.toList()
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SolvedQuestionViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.solved_question_item, parent, false)
        return SolvedQuestionViewHolder(view)
    }

    override fun onBindViewHolder(holder: SolvedQuestionViewHolder, position: Int) {
        val question = filteredList[position]
        holder.txtSolvedQuestionDescription.text = "${position + 1}. ${question.description}"
        holder.txtAnswer.text = question.answer
        holder.txtUserAnswer.text = question.userAnswer

        if (question.answer == question.userAnswer) {
            holder.txtUserAnswer.setBackgroundResource(R.drawable.option_correct_answer_bg)
            holder.txtUserAnswer.setTextColor(context.resources.getColor(R.color.correctAnswerColor))
            holder.txtUserAnswer.setCompoundDrawablesWithIntrinsicBounds(
                null, null,
                ContextCompat.getDrawable(context, R.drawable.icon_correct),
                null
            )
        } else {
            holder.txtUserAnswer.setBackgroundResource(R.drawable.option_wrong_answer_bg)
            holder.txtUserAnswer.setTextColor(context.resources.getColor(R.color.wrongAnswerColor))
            holder.txtUserAnswer.setCompoundDrawablesWithIntrinsicBounds(
                null, null,
                ContextCompat.getDrawable(context, R.drawable.icon_wrong),
                null
            )
        }
    }

    override fun getItemCount(): Int = filteredList.size

    inner class SolvedQuestionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var txtSolvedQuestionDescription = itemView.findViewById<TextView>(R.id.txtSolvedQuestionDescription)
        var txtAnswer = itemView.findViewById<TextView>(R.id.txtAnswer)
        var txtUserAnswer = itemView.findViewById<TextView>(R.id.txtUserAnswer)
    }
}
