package com.example.campus360

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.campus360.data.Room
import com.example.campus360.ui.*
import com.example.campus360.ui.theme.Campus360Theme
import org.json.JSONObject
import java.nio.charset.Charset

class MainActivity : ComponentActivity() {

    private enum class Tab {
        HOME, SEARCH, FAVORITES, RECENTS, DETAILS, MAP
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val initialRooms = try {
            loadRoomsFromAssets()
        } catch (e: Exception) {
            emptyList()
        }

        setContent {
            Campus360Theme {

                var currentTab by remember { mutableStateOf(Tab.HOME) }
                var searchQuery by remember { mutableStateOf("") }
                var quickAccessFilter by remember { mutableStateOf<String?>(null) }

                val rooms = remember { mutableStateListOf<Room>().apply { addAll(initialRooms) } }
                val favorites = remember { mutableStateListOf<String>() }
                val recents = remember { mutableStateListOf<Room>() }

                var selectedRoom by remember { mutableStateOf<Room?>(null) }

                Scaffold(
                    bottomBar = {
                        if (currentTab != Tab.DETAILS && currentTab != Tab.MAP) {
                            NavigationBar(
                                containerColor = Color(0xFF64B5F6) // light blue bar
                            ) {
                                val selectedIconColor = Color(0xFF2196F3) // light blue icon
                                val unselectedColor = Color.White         // white icon & text

                                NavigationBarItem(
                                    selected = currentTab == Tab.HOME,
                                    onClick = { currentTab = Tab.HOME },
                                    icon = {
                                        Icon(
                                            Icons.Default.Home,
                                            contentDescription = "Home"
                                        )
                                    },
                                    label = {
                                        Text("Home", color = Color.White) // 🔒 text always white
                                    },
                                    alwaysShowLabel = true,
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = selectedIconColor,
                                        unselectedIconColor = unselectedColor,
                                        selectedTextColor = unselectedColor,   // keep text white
                                        unselectedTextColor = unselectedColor, // keep text white
                                        indicatorColor = Color.White            // white hover for ICON only
                                    )
                                )

                                NavigationBarItem(
                                    selected = currentTab == Tab.SEARCH,
                                    onClick = { currentTab = Tab.SEARCH },
                                    icon = {
                                        Icon(
                                            Icons.Default.Search,
                                            contentDescription = "Search"
                                        )
                                    },
                                    label = {
                                        Text("Search", color = Color.White)
                                    },
                                    alwaysShowLabel = true,
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = selectedIconColor,
                                        unselectedIconColor = unselectedColor,
                                        selectedTextColor = unselectedColor,
                                        unselectedTextColor = unselectedColor,
                                        indicatorColor = Color.White
                                    )
                                )

                                NavigationBarItem(
                                    selected = currentTab == Tab.FAVORITES,
                                    onClick = { currentTab = Tab.FAVORITES },
                                    icon = {
                                        Icon(
                                            Icons.Default.Favorite,
                                            contentDescription = "Saved"
                                        )
                                    },
                                    label = {
                                        Text("Saved", color = Color.White)
                                    },
                                    alwaysShowLabel = true,
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = selectedIconColor,
                                        unselectedIconColor = unselectedColor,
                                        selectedTextColor = unselectedColor,
                                        unselectedTextColor = unselectedColor,
                                        indicatorColor = Color.White
                                    )
                                )

                                NavigationBarItem(
                                    selected = currentTab == Tab.RECENTS,
                                    onClick = { currentTab = Tab.RECENTS },
                                    icon = {
                                        Icon(
                                            Icons.Default.History,
                                            contentDescription = "Recents"
                                        )
                                    },
                                    label = {
                                        Text("Recents", color = Color.White)
                                    },
                                    alwaysShowLabel = true,
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = selectedIconColor,
                                        unselectedIconColor = unselectedColor,
                                        selectedTextColor = unselectedColor,
                                        unselectedTextColor = unselectedColor,
                                        indicatorColor = Color.White
                                    )
                                )
                            }

                        }
                    }
                ) { padding ->

                    Box(modifier = Modifier.padding(padding)) {

                        when (currentTab) {

                            Tab.HOME -> HomeScreen(
                                rooms = if (quickAccessFilter != null)
                                    rooms.filter { it.type.contains(quickAccessFilter!!, true) }
                                else emptyList(),
                                favorites = favorites.toSet(),
                                onRoomClick = {
                                    selectedRoom = it
                                    recents.remove(it)
                                    recents.add(0, it)
                                    currentTab = Tab.DETAILS
                                },
                                onToggleFav = {
                                    if (favorites.contains(it.id)) favorites.remove(it.id)
                                    else favorites.add(it.id)
                                },
                                onSearchClick = { currentTab = Tab.SEARCH },
                                onQuickAccess = { quickAccessFilter = it }
                            )

                            Tab.SEARCH -> SearchScreen(
                                rooms = rooms.filter {
                                    searchQuery.isBlank() ||
                                            it.name.contains(searchQuery, true) ||
                                            it.id.contains(searchQuery, true)
                                },
                                favorites = favorites.toSet(),
                                onSearch = { searchQuery = it },
                                initialQuery = searchQuery,
                                onRoomClick = {
                                    selectedRoom = it
                                    recents.remove(it)
                                    recents.add(0, it)
                                    currentTab = Tab.DETAILS
                                },
                                onToggleFav = {
                                    if (favorites.contains(it.id)) favorites.remove(it.id)
                                    else favorites.add(it.id)
                                },
                                onBack = { currentTab = Tab.HOME }
                            )

                            Tab.FAVORITES -> FavoritesScreen(
                                rooms = rooms.filter { favorites.contains(it.id) },
                                favorites = favorites.toSet(),
                                onRoomClick = {
                                    selectedRoom = it
                                    currentTab = Tab.DETAILS
                                },
                                onToggleFav = {
                                    if (favorites.contains(it.id)) favorites.remove(it.id)
                                    else favorites.add(it.id)
                                },
                                onNavigate = {
                                    selectedRoom = it
                                    currentTab = Tab.MAP
                                },
                                onRemove = { favorites.remove(it.id) },
                                onBack = { currentTab = Tab.HOME }
                            )

                            Tab.RECENTS -> RecentsScreen(
                                rooms = recents,
                                favorites = favorites.toSet(),
                                onRoomClick = {
                                    selectedRoom = it
                                    currentTab = Tab.DETAILS
                                },
                                onToggleFav = {
                                    if (favorites.contains(it.id)) favorites.remove(it.id)
                                    else favorites.add(it.id)
                                },
                                onNavigate = {
                                    selectedRoom = it
                                    currentTab = Tab.MAP
                                },
                                onRemove = { recents.remove(it) },
                                onClearAll = { recents.clear() },
                                onBack = { currentTab = Tab.HOME }
                            )

                            Tab.DETAILS -> DetailsScreen(
                                room = selectedRoom,
                                onBack = { currentTab = Tab.HOME },
                                onNavigate = {
                                    selectedRoom = it
                                    currentTab = Tab.MAP
                                }
                            )

                            Tab.MAP -> {
                                selectedRoom?.let { room ->
                                    DirectionsUI(
                                        room = room,
                                        onBack = { currentTab = Tab.DETAILS }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // ---------- DIRECTIONS UI ----------
    @Composable
    private fun DirectionsUI(room: Room, onBack: () -> Unit) {

        val steps = listOf(
            "Enter Building ${room.building}.",
            "Go to Floor ${room.floor} using stairs or elevator.",
            "Walk along the main corridor.",
            "Look for room ${room.id}.",
            "You have arrived at your destination."
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Back Button
            TextButton(onClick = onBack) {
                Text("Back")
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Room Details
            Text(
                text = room.id,
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Navigation Steps
            Text(
                text = "Directions:",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            steps.forEachIndexed { index, step ->
                Row(modifier = Modifier.padding(bottom = 12.dp)) {
                    Text(
                        text = "${index + 1}.",
                        modifier = Modifier.width(28.dp)
                    )
                    Text(text = step)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Campus Map Image
            Text(
                text = "Campus Map",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            AsyncImage(
                model = "file:///android_asset/campus_map.png",
                contentDescription = "Campus Map",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.7f),
                contentScale = ContentScale.FillWidth
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // ---------- LOAD ROOMS ----------
    private fun loadRoomsFromAssets(): List<Room> {
        val list = mutableListOf<Room>()
        val files = listOf("Rooms.json", "special_rooms.json")

        files.forEach { file ->
            try {
                val input = assets.open(file)
                val buffer = ByteArray(input.available())
                input.read(buffer)
                input.close()

                val json = JSONObject(String(buffer, Charset.forName("UTF-8")))
                val arr = json.getJSONArray("rooms")

                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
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
            } catch (_: Exception) {}
        }
        return list
    }
}