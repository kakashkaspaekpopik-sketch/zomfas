package com.zomfas.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Простое хранилище уроков в SharedPreferences в виде JSON-массива.
 * Никакого сервера и базы данных не нужно - всё хранится локально на телефоне.
 */
object LessonStorage {

    private const val PREFS_NAME = "zomfas_prefs"
    private const val KEY_LESSONS = "lessons_json"

    fun getLessons(context: Context): MutableList<Lesson> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_LESSONS, null) ?: return mutableListOf()

        val result = mutableListOf<Lesson>()
        val array = JSONArray(json)
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            result.add(
                Lesson(
                    subject = obj.getString("subject"),
                    link = obj.getString("link")
                )
            )
        }
        return result
    }

    fun saveLessons(context: Context, lessons: List<Lesson>) {
        val array = JSONArray()
        for (lesson in lessons) {
            val obj = JSONObject()
            obj.put("subject", lesson.subject)
            obj.put("link", lesson.link)
            array.put(obj)
        }
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LESSONS, array.toString()).apply()
    }
}
