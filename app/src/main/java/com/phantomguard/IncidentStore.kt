package com.phantomguard

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object IncidentStore {
    private const val PREFS = "phantomguard_incidents"
    private const val KEY = "items"

    @Synchronized
    fun add(context: Context, type: String, detail: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val old = runCatching { JSONArray(prefs.getString(KEY, "[]")) }.getOrElse { JSONArray() }
        val item = JSONObject().apply {
            put("time", System.currentTimeMillis())
            put("type", type)
            put("detail", detail)
        }
        val updated = JSONArray()
        updated.put(item)
        for (i in 0 until minOf(old.length(), 99)) {
            old.optJSONObject(i)?.let { updated.put(it) }
        }
        prefs.edit().putString(KEY, updated.toString()).apply()
        NotificationHelper.showIncident(context, type, detail)
    }

    fun read(context: Context): List<String> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val array = runCatching { JSONArray(prefs.getString(KEY, "[]")) }.getOrElse { JSONArray() }
        val formatter = SimpleDateFormat("dd MMM, hh:mm:ss a", Locale.getDefault())
        return (0 until array.length()).mapNotNull { i ->
            val obj = array.optJSONObject(i) ?: return@mapNotNull null
            val time = formatter.format(Date(obj.optLong("time")))
            "$time  •  ${obj.optString("type")}\n${obj.optString("detail")}"
        }
    }

    fun count(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return runCatching { JSONArray(prefs.getString(KEY, "[]")).length() }.getOrDefault(0)
    }
}
