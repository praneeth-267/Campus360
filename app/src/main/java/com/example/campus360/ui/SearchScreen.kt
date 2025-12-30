package com.example.campus360.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.campus360.domain.model.Room
import com.example.campus360.ui.components.FilterButton
import com.example.campus360.ui.components.RoomResultCard

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    onRoomClick: (Room) -> Unit = {},
    rooms: List<Room> = emptyList(),
    onSearch: (String) -> Unit = {},
    favorites: Set<String> = emptySet(),
    onToggleFav: (Room) -> Unit = {},
    onBack: () -> Unit = {},
    initialQuery: String = ""
) {
    val query = remember(initialQuery) { mutableStateOf(initialQuery) }
    LaunchedEffect(initialQuery) {
        query.value = initialQuery
    }
    val showFilters = remember { mutableStateOf(false) }
    val selectedCategory = remember { mutableStateOf<String?>(null) }
    val selectedBuilding = remember { mutableStateOf<String?>(null) }

    val filteredRooms = remember(rooms, query.value, selectedCategory.value, selectedBuilding.value) {
        rooms.filter { room ->
            val matchesSearch = query.value.isBlank() || 
                room.name.contains(query.value, ignoreCase = true) || 
                room.id.contains(query.value, ignoreCase = true)
            matchesSearch && matchesCategory(room, selectedCategory.value) && matchesBuilding(room, selectedBuilding.value)
        }
    }

    Column(modifier = Modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background)) {
        // header with search bar
        Box(modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            .padding(16.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                    Text(text = "Search", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.titleLarge)
                }
                Spacer(modifier = Modifier.height(12.dp))

                // search input with icon
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(24.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(end = 8.dp)
                    )

                    TextField(
                        value = query.value,
                        onValueChange = {
                            query.value = it
                            onSearch(it)
                        },
                        placeholder = {
                            Text(
                                "Search buildings, rooms, facilities",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Transparent),
                        textStyle = androidx.compose.ui.text.TextStyle(color = MaterialTheme.colorScheme.onSurface),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            cursorColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }


                Spacer(modifier = Modifier.height(12.dp))

                // Filters button
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(
                        selected = showFilters.value,
                        onClick = { showFilters.value = !showFilters.value },
                        label = { Text("Filters") },
                        modifier = Modifier.padding(end = 8.dp),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = showFilters.value,
                            borderColor = MaterialTheme.colorScheme.onPrimary,
                            selectedBorderColor = MaterialTheme.colorScheme.onPrimary
                        ),


                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.Transparent,
                            selectedContainerColor = Color.Transparent,
                            labelColor = MaterialTheme.colorScheme.onPrimary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )

                    val activeFilters = listOf(selectedCategory.value, selectedBuilding.value).count { it != null }
                    if (activeFilters > 0) {
                        Surface(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                                .padding(4.dp),
                            color = Color.Transparent
                        ) {
                            Text(
                                "$activeFilters",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }

                    TextButton(
                        onClick = {
                            selectedCategory.value = null
                            selectedBuilding.value = null
                            query.value = ""
                            onSearch("")
                        },
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Text("Clear", color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            }
        }

        if (showFilters.value) {
            FilterButton(
                selectedCategory = selectedCategory.value,
                onCategorySelected = { selectedCategory.value = it },
                selectedBuilding = selectedBuilding.value,
                onBuildingSelected = { selectedBuilding.value = it },
                onApply = { showFilters.value = false },
                onClearAll = {
                    selectedCategory.value = null
                    selectedBuilding.value = null
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(modifier = Modifier
            .padding(horizontal = 16.dp)
            .weight(1f)) {

            if (filteredRooms.isEmpty() && query.value.isNotBlank()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Text(
                            text = "🔍",
                            style = MaterialTheme.typography.displaySmall,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        Text(
                            text = "Room Not Found",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No matching room found for '${query.value}'",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Try searching with a different room name or number",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                Text(
                    text = "${filteredRooms.size} Result${if (filteredRooms.size != 1) "s" else ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filteredRooms) { room ->
                        RoomResultCard(room, onClick = onRoomClick, favorites = favorites, onToggleFav = onToggleFav)
                    }
                }
            }
        }
    }
}

private fun matchesCategory(room: Room, selectedCategory: String?): Boolean {
    if (selectedCategory == null || selectedCategory.equals("All", ignoreCase = true)) return true
    return room.type.lowercase() == selectedCategory.lowercase()
}

private fun matchesBuilding(room: Room, selectedBuilding: String?): Boolean {
    if (selectedBuilding == null || selectedBuilding.equals("All", ignoreCase = true)) return true
    return room.building.equals(selectedBuilding, ignoreCase = true)
}