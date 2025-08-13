package com.example.quizcraft.utils

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class FixedListManager(context: Context) {
    private val prefs = context.getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val key = "fixed_list"
    private val maxSize = 10

    private val dummyItems = listOf(
        "General Knowledge",
        "Science",
        "Mathematics",
        "History",
        "Geography",
        "Space & Astronomy",
        "Biology",
        "Chemistry",
        "Physics",
        "Computer"
    )

    init {
        // Initialize with dummy items only if list is empty
        if (!prefs.contains(key)) {
            saveList(dummyItems.toMutableList())
        }
    }

    fun getList(): MutableList<String> {
        val json = prefs.getString(key, null)
        return if (json != null) {
            val type = object : TypeToken<MutableList<String>>() {}.type
            gson.fromJson(json, type)
        } else {
            mutableListOf()
        }
    }

    fun addItem(newItem: String) {
        val list = getList()
        // Find any existing item that matches case-insensitively
        val existingItem = list.find { it.equals(newItem, ignoreCase = true) }

        // Remove if found
        existingItem?.let { list.remove(it) }

        list.add(0, newItem)
        if (list.size > maxSize) {
            list.removeAt(list.lastIndex)
        }
        saveList(list)
    }

    private fun saveList(list: List<String>) {
        val json = gson.toJson(list)
        prefs.edit().putString(key, json).apply()
    }

    fun clearList() {
        prefs.edit().remove(key).apply()
    }
}
