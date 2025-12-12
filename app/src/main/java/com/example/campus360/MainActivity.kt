package com.example.campus360

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.campus360.data.Room
import com.example.campus360.ui.*
import com.example.campus360.ui.theme.Campus360Theme
import org.json.JSONObject
import java.nio.charset.Charset

class MainActivity : ComponentActivity() {

    private enum class Tab { HOME, SEARCH, FAVORITES, RECENTS, DETAILS }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val initialRooms = try {
            loadRoomsFromAssets()
        } catch (e: Exception) {
            listOf(
                Room("G210", "G210", "G", 2, "classroom", ""),
                Room("C313A", "C313A", "C", 3, "classroom", ""),
                Room("J1BC", "Bistro J Restaurant", "J", 1, "cafeteria", ""),
                Room("G020", "Innovation Labs", "G", 0, "innovation", ""),
                Room("H3BBTK", "Library Upper Floor", "H", 3, "library", "")
            )
        }

        setContent {
            Campus360Theme {
                var currentTab by remember { mutableStateOf(Tab.HOME) }
                var searchQuery by remember { mutableStateOf("") }
                var quickAccessFilter by remember { mutableStateOf<String?>(null) }

                val rooms = remember { mutableStateListOf<Room>().also { it.addAll(initialRooms) } }
                val favorites = remember { mutableStateListOf<String>() }
                val recents = remember { mutableStateListOf<Room>() }

                var selectedRoom by remember { mutableStateOf<Room?>(null) }

                Scaffold(
                    bottomBar = {
                        if (currentTab != Tab.DETAILS) {
                            NavigationBar(
                                containerColor = androidx.compose.ui.graphics.Color(0xFF64B5F6)
                            ) {
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                                    label = { Text("Home") },
                                    selected = currentTab == Tab.HOME,
                                    onClick = { currentTab = Tab.HOME }
                                )
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.Search, contentDescription = null) },
                                    label = { Text("Search") },
                                    selected = currentTab == Tab.SEARCH,
                                    onClick = { currentTab = Tab.SEARCH }
                                )
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.Favorite, contentDescription = null) },
                                    label = { Text("Saved") },
                                    selected = currentTab == Tab.FAVORITES,
                                    onClick = { currentTab = Tab.FAVORITES }
                                )
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.History, contentDescription = null) },
                                    label = { Text("Recents") },
                                    selected = currentTab == Tab.RECENTS,
                                    onClick = { currentTab = Tab.RECENTS }
                                )
                            }
                        }
                    }
                ) { padding ->
                    Box(modifier = Modifier.padding(padding)) {
                        when (currentTab) {

                            Tab.HOME -> HomeScreen(
                                rooms = if (quickAccessFilter != null) {
                                    rooms.filter { it.type.contains(quickAccessFilter!!, ignoreCase = true) }
                                } else {
                                    emptyList()
                                },
                                favorites = favorites.toSet(),
                                onRoomClick = { room ->
                                    selectedRoom = room
                                    recents.remove(room)
                                    recents.add(0, room)
                                    currentTab = Tab.DETAILS
                                },
                                onToggleFav = { room ->
                                    if (favorites.contains(room.id)) favorites.remove(room.id) else favorites.add(room.id)
                                },
                                onSearchClick = { currentTab = Tab.SEARCH },
                                onQuickAccess = { key ->
                                    quickAccessFilter = when(key) {
                                        "library" -> "library"
                                        "cafeteria" -> "cafeteria"
                                        "lab" -> "lab"
                                        else -> key
                                    }
                                }
                            )

                            Tab.SEARCH -> {
                                val filteredRooms = remember(searchQuery) {
                                    if (searchQuery.isBlank()) rooms
                                    else rooms.filter {
                                        it.name.contains(searchQuery, true) ||
                                                it.id.contains(searchQuery, true) ||
                                                it.building.contains(searchQuery, true) ||
                                                it.type.contains(searchQuery, true)
                                    }
                                }

                                SearchScreen(
                                    rooms = filteredRooms,
                                    favorites = favorites.toSet(),
                                    onSearch = { searchQuery = it },
                                    initialQuery = searchQuery,
                                    onRoomClick = { room ->
                                        selectedRoom = room
                                        recents.remove(room)
                                        recents.add(0, room)
                                        currentTab = Tab.DETAILS
                                    },
                                    onToggleFav = { room ->
                                        if (favorites.contains(room.id)) favorites.remove(room.id) else favorites.add(room.id)
                                    },
                                    onBack = { currentTab = Tab.HOME }
                                )
                            }

                            Tab.FAVORITES -> FavoritesScreen(
                                rooms = rooms.filter { favorites.contains(it.id) },
                                favorites = favorites.toSet(),
                                onRoomClick = { room ->
                                    selectedRoom = room
                                    recents.remove(room)
                                    recents.add(0, room)
                                    currentTab = Tab.DETAILS
                                },
                                onToggleFav = { room ->
                                    if (favorites.contains(room.id)) favorites.remove(room.id) else favorites.add(room.id)
                                },
                                onNavigate = { room ->
                                    // Some FavoritesScreen implementations may pass the Room here.
                                    // Use the passed room when available.
                                    Toast.makeText(this@MainActivity, "Navigating to ${room.name}", Toast.LENGTH_SHORT).show()
                                },
                                onRemove = { room ->
                                    favorites.remove(room.id)
                                },
                                onBack = { currentTab = Tab.HOME }
                            )

                            Tab.RECENTS -> RecentsScreen(
                                rooms = recents,
                                favorites = favorites.toSet(),
                                onRoomClick = { room ->
                                    selectedRoom = room
                                    currentTab = Tab.DETAILS
                                },
                                onToggleFav = { room ->
                                    if (favorites.contains(room.id)) favorites.remove(room.id) else favorites.add(room.id)
                                },
                                onNavigate = { room ->
                                    Toast.makeText(this@MainActivity, "Navigating again to ${room.name}", Toast.LENGTH_SHORT).show()
                                },
                                onRemove = { room -> recents.remove(room) },
                                onClearAll = { recents.clear() },
                                onBack = { currentTab = Tab.HOME }
                            )

                            Tab.DETAILS -> DetailsScreen(
                                room = selectedRoom,
                                onBack = { currentTab = Tab.HOME },
                                onNavigate = { room ->
                                    try {
                                        val safeRoom = room ?: Room(
                                            id = "X999",
                                            name = "Sample Room",
                                            building = "G",
                                            floor = 1,
                                            type = "classroom",
                                            description = "Auto-generated sample room for navigation demo."
                                        )
                                        val intent = android.content.Intent(this@MainActivity, RoomDetailsActivity::class.java)
                                        intent.putExtra("room", safeRoom)
                                        startActivity(intent)
                                    } catch (e: Exception) {
                                        Toast.makeText(this@MainActivity, "Unable to open navigation screen: ${e.message}", Toast.LENGTH_LONG).show()
                                    }
                                }
                            )

                        }
                    }
                }
            }
        }
    }

    private fun loadRoomsFromAssets(): List<Room> {
        val list = mutableListOf<Room>()
        try {
            val input1 = assets.open("Rooms.json")
            val buffer1 = ByteArray(input1.available())
            input1.read(buffer1)
            input1.close()
            val json1 = JSONObject(String(buffer1, Charset.forName("UTF-8")))
            val arr1 = json1.getJSONArray("rooms")
            for (i in 0 until arr1.length()) {
                val o = arr1.getJSONObject(i)
                list.add(
                    Room(
                        id = o.getString("id"),
                        name = o.getString("name"),
                        building = o.getString("building"),
                        floor = o.getInt("floor"),
                        type = o.getString("type"),
                        description = o.optString("description", "")
                    )
                )
            }
        } catch (e: Exception) { }
        try {
            val input2 = assets.open("special_rooms.json")
            val buffer2 = ByteArray(input2.available())
            input2.read(buffer2)
            input2.close()
            val json2 = JSONObject(String(buffer2, Charset.forName("UTF-8")))
            val arr2 = json2.getJSONArray("rooms")
            for (i in 0 until arr2.length()) {
                val o = arr2.getJSONObject(i)
                list.add(
                    Room(
                        id = o.getString("id"),
                        name = o.getString("name"),
                        building = o.getString("building"),
                        floor = o.getInt("floor"),
                        type = o.getString("type"),
                        description = o.optString("description", "")
                    )
                )
            }
        } catch (e: Exception) { }
        return list
    }
}