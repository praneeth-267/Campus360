mainactivit.kt

package com.example.campus360

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.campus360.data.Room
import com.example.campus360.ui.HomeScreen
import com.example.campus360.ui.SearchScreen
import com.example.campus360.ui.theme.Campus360Theme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // sample rooms (small set) — you can replace with loaded JSON later
        val sampleRooms = listOf(
            Room(id = "G210", name = "G210", building = "G", floor = 2, type = "classroom", description = ""),
            Room(id = "C313A", name = "C313A", building = "C", floor = 3, type = "classroom", description = ""),
            Room(id = "J1BC", name = "Bistro J Restaurant", building = "J", floor = 1, type = "cafeteria", description = ""),
            Room(id = "G020", name = "Innovation Labs", building = "G", floor = 0, type = "innovation", description = ""),
            Room(id = "H3BBTK", name = "Library Upper Floor", building = "H", floor = 3, type = "library", description = "")
        )

        setContent {
            Campus360Theme {
                // screen state: "home" or "search"
                var currentScreen by remember { mutableStateOf("home") }

                // favorites stored as a mutable list of room ids
                val favorites = remember { mutableStateListOf<String>() }

                // query typed in SearchScreen (we filter rooms shown in SearchScreen by this)
                var searchQuery by remember { mutableStateOf("") }

                // compute which rooms to pass to the SearchScreen based on searchQuery
                val searchRooms = remember(searchQuery) {
                    if (searchQuery.isBlank()) {
                        sampleRooms
                    } else {
                        sampleRooms.filter { r ->
                            r.name.contains(searchQuery, ignoreCase = true)
                                    || r.id.contains(searchQuery, ignoreCase = true)
                                    || r.building.contains(searchQuery, ignoreCase = true)
                                    || r.type.contains(searchQuery, ignoreCase = true)
                        }
                    }
                }

                when (currentScreen) {
                    "home" -> {
                        HomeScreen(
                            onRoomClick = { room ->
                                // simple feedback: show toast on room click
                                Toast.makeText(this@MainActivity, "Clicked: ${room.name}", Toast.LENGTH_SHORT).show()
                            },
                            rooms = sampleRooms,
                            favorites = favorites.toSet(),
                            onToggleFav = { room ->
                                if (favorites.contains(room.id)) {
                                    favorites.remove(room.id)
                                } else {
                                    favorites.add(room.id)
                                }
                            },
                            onSearchClick = {
                                // open the search screen
                                currentScreen = "search"
                            },
                            onQuickAccess = { id ->
                                Toast.makeText(this@MainActivity, "Quick access: $id", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }

                    "search" -> {
                        SearchScreen(
                            onRoomClick = { room ->
                                Toast.makeText(this@MainActivity, "Clicked: ${room.name}", Toast.LENGTH_SHORT).show()
                            },
                            rooms = searchRooms,
                            onSearch = { query ->
                                // SearchScreen's TextField calls this as text changes.
                                // Update searchQuery so the SearchScreen receives a filtered list.
                                searchQuery = query
                            },
                            favorites = favorites.toSet(),
                            onToggleFav = { room ->
                                if (favorites.contains(room.id)) favorites.remove(room.id) else favorites.add(room.id)
                            },
                            onBack = {
                                // go back to home
                                currentScreen = "home"
                                // clear search query if you want:
                                searchQuery = ""
                            }
                        )
                    }
                }
            }
        }
    }
}