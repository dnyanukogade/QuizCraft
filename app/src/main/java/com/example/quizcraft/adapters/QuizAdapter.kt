package com.example.quizcraft.adapters

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat.startActivity
import androidx.recyclerview.widget.RecyclerView
import com.example.quizcraft.models.Quiz
import com.example.quizcraft.R
import com.example.quizcraft.utils.ColorPicker
import androidx.core.graphics.toColorInt
import com.example.quizcraft.activities.Login
import com.example.quizcraft.activities.QuestionActivity
import com.example.quizcraft.activities.Signup
import com.example.quizcraft.utils.IconPicker

class QuizAdapter(val context: Context, val quizzes: MutableList<Quiz>) : RecyclerView.Adapter<QuizAdapter.QuizViewHolder>(){
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuizViewHolder {
        return QuizViewHolder(LayoutInflater.from(context).inflate(R.layout.quiz_item, parent, false))
    }

    override fun onBindViewHolder(holder: QuizViewHolder, position: Int) {
        holder.quizTitle.text = quizzes[position].title
        holder.cardContainer.setCardBackgroundColor(ColorPicker.getColor().toColorInt())
        holder.quizIcon.setImageResource(IconPicker.getIcon())
        holder.itemView.setOnClickListener {
            val intent = Intent(context, QuestionActivity::class.java)
            intent.putExtra("ID", quizzes[position].id)
            context.startActivity(intent)

        }
    }

    override fun getItemCount(): Int {
        return quizzes.size
    }

    inner class QuizViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        var quizTitle = itemView.findViewById<TextView>(R.id.quiz_title)
        var quizIcon = itemView.findViewById<ImageView>(R.id.quiz_icon)
        var cardContainer = itemView.findViewById<CardView>(R.id.cardview_container)
    }

}