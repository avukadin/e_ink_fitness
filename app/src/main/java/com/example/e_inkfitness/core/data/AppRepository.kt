package com.example.e_inkfitness.core.data

import android.content.Context
import androidx.core.content.edit
import com.example.e_inkfitness.core.model.RideHistoryEntry
import com.example.e_inkfitness.core.model.Units
import com.example.e_inkfitness.core.model.User
import org.json.JSONArray
import org.json.JSONObject

class AppRepository(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadUser(): User {
        val unitsName = prefs.getString(KEY_UNITS, Units.METRIC.name) ?: Units.METRIC.name
        val units = runCatching { Units.valueOf(unitsName) }.getOrDefault(Units.METRIC)
        val weightKg = prefs.getFloat(KEY_WEIGHT_KG, DEFAULT_WEIGHT_KG)
        return User(units = units, weightKG = weightKg)
    }

    fun saveUser(user: User) {
        prefs.edit {
            putString(KEY_UNITS, user.units.name)
            putFloat(KEY_WEIGHT_KG, user.weightKG)
        }
    }

    fun loadRideHistory(): List<RideHistoryEntry> {
        val json = prefs.getString(KEY_RIDE_HISTORY, null) ?: return emptyList()
        val array = JSONArray(json)
        return (0 until array.length()).map { i ->
            val obj = array.getJSONObject(i)
            RideHistoryEntry(
                dateMillis = obj.getLong("dateMillis"),
                avgSpeedMs = obj.getDouble("avgSpeedMs").toFloat(),
                durationSeconds = obj.getDouble("durationSeconds").toFloat(),
                calories = obj.getDouble("calories").toFloat(),
                distanceMeters = obj.optDouble("distanceMeters", 0.0).toFloat(),
            )
        }
    }

    fun addRideHistoryEntry(entry: RideHistoryEntry) {
        val history = listOf(entry) + loadRideHistory()
        saveRideHistory(history)
    }

    fun deleteRideHistoryEntry(dateMillis: Long) {
        val history = loadRideHistory().filterNot { it.dateMillis == dateMillis }
        saveRideHistory(history)
    }

    private fun saveRideHistory(history: List<RideHistoryEntry>) {
        val array = JSONArray()
        history.forEach { entry ->
            val obj = JSONObject()
            obj.put("dateMillis", entry.dateMillis)
            obj.put("avgSpeedMs", entry.avgSpeedMs.toDouble())
            obj.put("durationSeconds", entry.durationSeconds.toDouble())
            obj.put("calories", entry.calories.toDouble())
            obj.put("distanceMeters", entry.distanceMeters.toDouble())
            array.put(obj)
        }
        prefs.edit {
            putString(KEY_RIDE_HISTORY, array.toString())
        }
    }

    companion object {
        private const val PREFS_NAME = "e_ink_fitness_prefs"
        private const val KEY_UNITS = "units"
        private const val KEY_WEIGHT_KG = "weight_kg"
        private const val KEY_RIDE_HISTORY = "ride_history"
        private const val DEFAULT_WEIGHT_KG = 75f
    }
}
