package com.zomfas.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class LessonAdapter(
    private val lessons: MutableList<Lesson>,
    private val onClick: (Lesson) -> Unit,
    private val onLongClick: (Lesson, Int) -> Unit
) : RecyclerView.Adapter<LessonAdapter.LessonViewHolder>() {

    class LessonViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val subjectText: TextView = view.findViewById(R.id.subjectText)
        val linkText: TextView = view.findViewById(R.id.linkText)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LessonViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_lesson, parent, false)
        return LessonViewHolder(view)
    }

    override fun onBindViewHolder(holder: LessonViewHolder, position: Int) {
        val lesson = lessons[position]
        holder.subjectText.text = lesson.subject
        holder.linkText.text = lesson.link

        holder.itemView.setOnClickListener { onClick(lesson) }
        holder.itemView.setOnLongClickListener {
            onLongClick(lesson, holder.adapterPosition)
            true
        }
    }

    override fun getItemCount(): Int = lessons.size
}
