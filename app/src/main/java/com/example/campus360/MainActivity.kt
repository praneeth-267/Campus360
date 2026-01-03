package com.example.campus360

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.campus360.domain.model.Room
import com.example.campus360.domain.model.CampusService
import com.example.campus360.ui.*
import com.example.campus360.ui.theme.Campus360Theme
import com.example.campus360.ui.theme.ThemeMode
import com.example.campus360.ui.theme.ThemePreferences
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private enum class Tab {
        HOME, SEARCH, FAVORITES, RECENTS, DETAILS, MAP, EXPLORE, SERVICES, DIRECTIONS
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val initialRooms = try {
            val repo = com.example.campus360.data.repository.RoomsRepositoryImpl(this)
            val getAllRooms = com.example.campus360.domain.usecase.FetchAllRoomsUseCase(repo)
            getAllRooms()
        } catch (e: Exception) {
            emptyList()
        }

        val initialServices = try {
            val repo = com.example.campus360.data.repository.RoomsRepositoryImpl(this)
            repo.getAllServices()
        } catch (e: Exception) {
            emptyList()
        }

        setContent {
            val themePreferences = remember { ThemePreferences(this@MainActivity) }
            val currentThemeMode = themePreferences.themeMode.collectAsState(initial = ThemeMode.SYSTEM)
            val coroutineScope = rememberCoroutineScope()

            // Force app palette instead of device dynamic colors so mobile devices match design
            Campus360Theme(themeMode = currentThemeMode.value, dynamicColor = false) {

                var currentTab by remember { mutableStateOf(Tab.HOME) }
                var previousTab by remember { mutableStateOf(Tab.HOME) }
                var searchQuery by remember { mutableStateOf("") }
                var quickAccessFilter by remember { mutableStateOf<String?>(null) }

                val rooms = remember { mutableStateListOf<Room>().apply { addAll(initialRooms) } }
                val services = remember { mutableStateListOf<CampusService>().apply { addAll(initialServices) } }
                val favorites = remember { mutableStateListOf<String>() }
                val recents = remember { mutableStateListOf<Room>() }

                var selectedRoom by remember { mutableStateOf<Room?>(null) }
                var navigationFrom by remember { mutableStateOf("") }
                var navigationTo by remember { mutableStateOf("") }

                Scaffold(
                    bottomBar = {
                        if (currentTab != Tab.DETAILS && currentTab != Tab.MAP && currentTab != Tab.EXPLORE && currentTab != Tab.SERVICES && currentTab != Tab.DIRECTIONS) {
                            val colors = MaterialTheme.colorScheme
                            NavigationBar(
                                containerColor = colors.surface
                            ) {
                                val selectedIconColor = colors.primary
                                val unselectedColor = colors.onSurfaceVariant

                                NavigationBarItem(
                                    selected = currentTab == Tab.HOME,
                                    onClick = { currentTab = Tab.HOME },
                                    icon = {
                                        Icon(
                                            Icons.Default.Home,
                                            contentDescription = "Home"
                                        )
                                    },
                                    label = { Text("Home") },
                                    alwaysShowLabel = true,
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = selectedIconColor,
                                        unselectedIconColor = unselectedColor,
                                        selectedTextColor = selectedIconColor,
                                        unselectedTextColor = unselectedColor,
                                        indicatorColor = colors.surfaceVariant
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
                                    label = { Text("Search") },
                                    alwaysShowLabel = true,
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = selectedIconColor,
                                        unselectedIconColor = unselectedColor,
                                        selectedTextColor = selectedIconColor,
                                        unselectedTextColor = unselectedColor,
                                        indicatorColor = colors.surfaceVariant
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
                                    label = { Text("Saved") },
                                    alwaysShowLabel = true,
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = selectedIconColor,
                                        unselectedIconColor = unselectedColor,
                                        selectedTextColor = selectedIconColor,
                                        unselectedTextColor = unselectedColor,
                                        indicatorColor = colors.surfaceVariant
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
                                    label = { Text("Recents") },
                                    alwaysShowLabel = true,
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = selectedIconColor,
                                        unselectedIconColor = unselectedColor,
                                        selectedTextColor = selectedIconColor,
                                        unselectedTextColor = unselectedColor,
                                        indicatorColor = colors.surfaceVariant
                                    )
                                )

                                NavigationBarItem(
                                    selected = currentTab == Tab.SERVICES,
                                    onClick = { currentTab = Tab.SERVICES },
                                    icon = {
                                        Icon(
                                            Icons.Default.Info,
                                            contentDescription = "Services"
                                        )
                                    },
                                    label = { Text("Services") },
                                    alwaysShowLabel = true,
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = selectedIconColor,
                                        unselectedIconColor = unselectedColor,
                                        selectedTextColor = selectedIconColor,
                                        unselectedTextColor = unselectedColor,
                                        indicatorColor = colors.surfaceVariant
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
                                    previousTab = Tab.HOME
                                    currentTab = Tab.DETAILS
                                },
                                onToggleFav = {
                                    if (favorites.contains(it.id)) favorites.remove(it.id)
                                    else favorites.add(it.id)
                                },
                                onQuickAccess = { quickAccessFilter = it },
                                onExploreClick = {
                                    previousTab = Tab.HOME
                                    currentTab = Tab.EXPLORE
                                },
                                currentTheme = currentThemeMode.value,
                                onThemeChanged = { newTheme ->
                                    coroutineScope.launch {
                                        themePreferences.setThemeMode(newTheme)
                                    }
                                }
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
                                    previousTab = Tab.SEARCH
                                    currentTab = Tab.DETAILS
                                },
                                onToggleFav = {
                                    if (favorites.contains(it.id)) favorites.remove(it.id)
                                    else favorites.add(it.id)
                                },
                                onBack = { currentTab = Tab.HOME },
                                onNavigate = { from, to ->
                                    navigationFrom = from
                                    navigationTo = to
                                    previousTab = Tab.SEARCH
                                    currentTab = Tab.DIRECTIONS
                                }
                            )

                            Tab.FAVORITES -> SavedRoomsScreen(
                                rooms = rooms.filter { favorites.contains(it.id) },
                                favorites = favorites.toSet(),
                                onRoomClick = {
                                    selectedRoom = it
                                    previousTab = Tab.FAVORITES
                                    currentTab = Tab.DETAILS
                                },
                                onToggleFav = {
                                    if (favorites.contains(it.id)) favorites.remove(it.id)
                                    else favorites.add(it.id)
                                },
                                onNavigate = {
                                    selectedRoom = it
                                    previousTab = Tab.FAVORITES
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
                                    previousTab = Tab.RECENTS
                                    currentTab = Tab.DETAILS
                                },
                                onToggleFav = {
                                    if (favorites.contains(it.id)) favorites.remove(it.id)
                                    else favorites.add(it.id)
                                },
                                onNavigate = {
                                    selectedRoom = it
                                    previousTab = Tab.RECENTS
                                    currentTab = Tab.MAP
                                },
                                onRemove = { recents.remove(it) },
                                onClearAll = { recents.clear() },
                                onBack = { currentTab = Tab.HOME }
                            )

                            Tab.DETAILS -> RoomDetailsScreen(
                                context = this@MainActivity,
                                roomId = selectedRoom?.id,
                                onBack = { currentTab = previousTab },
                                onNavigate = {
                                    selectedRoom = it
                                    currentTab = Tab.MAP
                                }
                            )

                            Tab.MAP -> {
                                selectedRoom?.let { room ->
                                    NavigationScreen(
                                        room = room,
                                        onBack = { currentTab = previousTab }
                                    )
                                }
                            }

                            Tab.EXPLORE -> ExploreScreen(
                                context = this@MainActivity,
                                onBack = { currentTab = Tab.HOME },
                                onNavigateToPOI = { poi ->
                                    // Find room by ID and navigate
                                    poi.roomId?.let { roomId ->
                                        selectedRoom = rooms.find { it.id == roomId }
                                        selectedRoom?.let {
                                            recents.remove(it)
                                            recents.add(0, it)
                                            previousTab = Tab.EXPLORE
                                            currentTab = Tab.MAP
                                        }
                                    }
                                },
                                onPOIDetails = { poi ->
                                    // Show room details
                                    poi.roomId?.let { roomId ->
                                        selectedRoom = rooms.find { it.id == roomId }
                                        previousTab = Tab.EXPLORE
                                        currentTab = Tab.DETAILS
                                    }
                                }
                            )

                            Tab.SERVICES -> ServiceDirectoryScreen(
                                services = services,
                                onBack = { currentTab = Tab.HOME }
                            )

                            Tab.DIRECTIONS -> {
                                val repo = com.example.campus360.data.repository.RoomsRepositoryImpl(this@MainActivity)
                                val graph = repo.getNavigationGraph()
                                val findPathUseCase = com.example.campus360.domain.usecase.FindPathUseCase()

                                val fromRoom = rooms.find { it.name.equals(navigationFrom, true) || it.id.equals(navigationFrom, true) }
                                val toRoom = rooms.find { it.name.equals(navigationTo, true) || it.id.equals(navigationTo, true) }

                                if (fromRoom != null && toRoom != null && graph != null) {
                                    val path = findPathUseCase.findPath(graph, fromRoom.id, toRoom.id)
                                    val roomNames = rooms.associate { it.id to it.name }

                                    if (path != null) {
                                        val steps = findPathUseCase.generateDirections(path, roomNames)
                                        val estimatedTime = findPathUseCase.calculateEstimatedTime(path.size)

                                        NavigationScreen(
                                            fromLocation = navigationFrom,
                                            toLocation = navigationTo,
                                            steps = steps,
                                            estimatedTimeSec = estimatedTime,
                                            onBack = { currentTab = previousTab }
                                        )
                                    } else {
                                        currentTab = previousTab
                                    }
                                } else {
                                    currentTab = previousTab
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}