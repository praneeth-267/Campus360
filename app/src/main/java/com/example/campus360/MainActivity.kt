package com.example.campus360

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.example.campus360.data.Room
import com.example.campus360.ui.HomeScreen
import com.example.campus360.ui.SearchScreen
import com.example.campus360.ui.theme.Campus360Theme
import org.json.JSONObject
import java.nio.charset.Charset

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Load rooms once (from assets/rooms.json if available)
        val initialRooms = try {
            loadRoomsFromAssets()
        } catch (e: Exception) {
            // fallback small sample
            listOf(
                Room("A101", "Reception", "A", 0, "service", "Reception area"),
                Room("C247", "Serenity Room C247", "C", 2, "wellness", "Quiet room"),
                Room("G010", "Makerspace", "G", 0, "innovation", "Makerspace")
            )
        }

        setContent {
            Campus360Theme {
                // screen state: "home" or "search"
                var screen by remember { mutableStateOf("home") }

                // rooms state and favorites (ids)
                val rooms = remember { mutableStateListOf<Room>().also { it.addAll(initialRooms) } }
                val favorites = remember { mutableStateListOf<String>() }

                when (screen) {
                    "home" -> {
                        HomeScreen(
                            rooms = rooms,
                            favorites = favorites.toSet(),
                            onRoomClick = { room ->
                                Toast.makeText(this, "Clicked: ${room.name}", Toast.LENGTH_SHORT).show()
                            },
                            onToggleFav = { room ->
                                if (favorites.contains(room.id)) {
                                    favorites.remove(room.id)
                                } else {
                                    favorites.add(room.id)
                                }
                            },
                            onSearchClick = {
                                screen = "search"
                            },
                            onQuickAccess = { key ->
                                Toast.makeText(this, "Quick access: $key", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }

                    "search" -> {
                        // provide minimal callbacks for SearchScreen
                        SearchScreen(
                            rooms = rooms,
                            favorites = favorites.toSet(),
                            onRoomClick = { room ->
                                Toast.makeText(this, "Open room from search: ${room.name}", Toast.LENGTH_SHORT).show()
                            },
                            onSearch = { query ->
                                // simple filter in-place (not modifying rooms list)
                            },
                            onToggleFav = { room ->
                                if (favorites.contains(room.id)) favorites.remove(room.id) else favorites.add(room.id)
                            },
                            onBack = {
                                screen = "home"
                            }
                        )
                    }
                }
            }
        }
    }

    /**
     * Try to load assets/rooms.json and parse it into List<Room>.
     * Expects JSON of shape: { "rooms": [ { "id": "...", "name": "...", "building": "...", "floor": 1, "type":"", "description":"" }, ... ] }
     */
    private fun loadRoomsFromAssets(): List<Room> {
        val input = assets.open("rooms.json")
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
            list.add(Room(id, name, building, floor, type, description))
        }
        return list
    }
}