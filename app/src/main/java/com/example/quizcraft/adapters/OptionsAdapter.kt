package com.example.quizcraft.adapters

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.quizcraft.R
import com.example.quizcraft.models.Question
import androidx.core.graphics.toColorInt


class OptionsAdapter(val context: Context, val question: Question) : RecyclerView.Adapter<OptionsAdapter.OptionsViewHolder>() {

    private var options = listOf<String>(question.option1, question.option2, question.option3, question.option4)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): OptionsViewHolder {
        val view : View = LayoutInflater.from(context).inflate(R.layout.option_item, parent, false)
        return OptionsViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: OptionsViewHolder,
        position: Int
    ) {
        holder.optionView.text = options[position]
        holder.itemView.setOnClickListener {
            question.userAnswer = options[position]
            notifyDataSetChanged()
        }

        if (question.userAnswer == options[position]){
            holder.optionView.setBackgroundResource(R.drawable.option_selected_bg)
            holder.optionView.setCompoundDrawablesWithIntrinsicBounds(
                null,     // start
                null,     // top
                ContextCompat.getDrawable(context, R.drawable.icon_correct), // end
                null      // bottom
            )

         //   holder.optionView.setTextColor(ContextCompat.getColor(context,R.color.correctAnswerColor))
        }
        else{
            holder.optionView.setBackgroundResource(R.drawable.option_unselected_bg)
            holder.optionView.setCompoundDrawablesWithIntrinsicBounds(
                null,     // start
                null,     // top
                ContextCompat.getDrawable(context, R.drawable.icon_circle), // end
                null      // bottom
            )
        }
    }

    override fun getItemCount(): Int {
       return options.size
    }

    inner class OptionsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var optionView = itemView.findViewById<TextView>(R.id.txtOption)
    }

    private fun setStyleForOptions(holder: OptionsViewHolder, isSelected: Boolean){
        if (isSelected){
            holder.optionView.setBackgroundResource(R.drawable.option_selected_bg)
            holder.optionView.setCompoundDrawablesWithIntrinsicBounds(
                null,     // start
                null,     // top
                ContextCompat.getDrawable(context, R.drawable.icon_correct), // end
                null      // bottom
            )

            holder.optionView.setTextColor(ContextCompat.getColor(context,R.color.correctAnswerColor))
        }
        else{
            holder.optionView.setBackgroundResource(R.drawable.option_unselected_bg)
            holder.optionView.setCompoundDrawablesWithIntrinsicBounds(
                null,     // start
                null,     // top
                ContextCompat.getDrawable(context, R.drawable.icon_circle), // end
                null      // bottom
            )
            holder.optionView.setTextColor(ContextCompat.getColor(context,R.color.correctAnswerColor))
        }
    }
}