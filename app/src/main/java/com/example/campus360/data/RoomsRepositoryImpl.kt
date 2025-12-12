package com.example.campus360.data

import android.content.Context
import org.json.JSONObject
import java.nio.charset.Charset

class RoomsRepositoryImpl(private val context: Context) {
    suspend fun getAllRooms(): List<Room> {
        return try {
            val input = context.assets.open("rooms.json")
            val size = input.available()
            val buffer = ByteArray(size)
            input.read(buffer)
            input.close()
            val jsonStr = String(buffer, Charset.forName("UTF-8"))
            val root = JSONObject(jsonStr)
            val arr = root.getJSONArray("rooms")
            val list = mutableListOf<Room>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val id = o.optString("id", "unknown-$i")
                val name = o.optString("name", id)
                val building = o.optString("building", "")
                val floor = o.optInt("floor", 0)
                val type = o.optString("type", "other")
                val description = o.optString("description", "")
                // Matches the Room shape used in your activities (id, name, building, floor, type, description)
                list.add(Room(id = id, name = name, building = building, floor = floor, type = type, description = description))
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getRoomById(id: String): Room? {
        return getAllRooms().firstOrNull { it.id == id }
    }

    suspend fun searchRooms(query: String): List<Room> {
        if (query.isBlank()) return getAllRooms()
        val q = query.lowercase()
        return getAllRooms().filter {
            it.name.lowercase().contains(q) ||
                    it.id.lowercase().contains(q) ||
                    it.building.lowercase().contains(q) ||
                    it.type.lowercase().contains(q)
        }
    }
}
