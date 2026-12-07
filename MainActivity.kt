package com.zomfas.app

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {

    private lateinit var lessons: MutableList<Lesson>
    private lateinit var adapter: LessonAdapter
    private lateinit var emptyText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        lessons = LessonStorage.getLessons(this)
        emptyText = findViewById(R.id.emptyText)

        val recyclerView: RecyclerView = findViewById(R.id.lessonsRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = LessonAdapter(
            lessons = lessons,
            onClick = { lesson -> openZoomLink(lesson.link) },
            onLongClick = { lesson, position -> confirmDelete(lesson, position) }
        )
        recyclerView.adapter = adapter

        val addButton: FloatingActionButton = findViewById(R.id.addButton)
        addButton.setOnClickListener { showAddLessonDialog() }

        updateEmptyState()
    }

    private fun updateEmptyState() {
        emptyText.visibility = if (lessons.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun openZoomLink(link: String) {
        try {
            var url = link.trim()
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                url = "https://$url"
            }
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.cannot_open_link, Toast.LENGTH_SHORT).show()
        }
    }

    private fun showAddLessonDialog() {
        val view = layoutInflater.inflate(R.layout.dialog_add_lesson, null)
        val subjectInput: TextInputEditText = view.findViewById(R.id.subjectInput)
        val linkInput: TextInputEditText = view.findViewById(R.id.linkInput)

        AlertDialog.Builder(this)
            .setTitle(R.string.add_lesson_title)
            .setView(view)
            .setPositiveButton(R.string.btn_add) { _, _ ->
                val subject = subjectInput.text?.toString()?.trim().orEmpty()
                val link = linkInput.text?.toString()?.trim().orEmpty()

                if (subject.isEmpty() || link.isEmpty()) {
                    Toast.makeText(this, R.string.error_empty_fields, Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val lesson = Lesson(subject, link)
                lessons.add(lesson)
                LessonStorage.saveLessons(this, lessons)
                adapter.notifyItemInserted(lessons.size - 1)
                updateEmptyState()
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    private fun confirmDelete(lesson: Lesson, position: Int) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_confirm_title)
            .setMessage(getString(R.string.delete_confirm_message, lesson.subject))
            .setPositiveButton(R.string.btn_delete) { _, _ ->
                if (position >= 0 && position < lessons.size) {
                    lessons.removeAt(position)
                    LessonStorage.saveLessons(this, lessons)
                    adapter.notifyItemRemoved(position)
                    updateEmptyState()
                }
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }
}
