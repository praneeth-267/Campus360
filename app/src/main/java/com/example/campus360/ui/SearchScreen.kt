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
    initialQuery: String = "",
    onNavigate: (String, String) -> Unit = { _, _ -> }
) {
    var fromLocation by remember { mutableStateOf("") }
    var toLocation by remember { mutableStateOf("") }
    var activeField by remember { mutableStateOf<String?>(null) }
    
    LaunchedEffect(initialQuery) {
        if (initialQuery.isNotEmpty() && fromLocation.isEmpty()) {
            fromLocation = initialQuery
        }
    }
    
    val showFilters = remember { mutableStateOf(false) }
    val selectedCategory = remember { mutableStateOf<String?>(null) }
    val selectedBuilding = remember { mutableStateOf<String?>(null) }

    val filteredRooms = remember(rooms, fromLocation, toLocation, activeField, selectedCategory.value, selectedBuilding.value) {
        val searchQuery = when (activeField) {
            "from" -> fromLocation
            "to" -> toLocation
            else -> ""
        }
        
        val hasCategoryFilter = selectedCategory.value != null && !selectedCategory.value.equals("All", ignoreCase = true)
        val hasBuildingFilter = selectedBuilding.value != null && !selectedBuilding.value.equals("All", ignoreCase = true)
        
        if (searchQuery.isBlank() && !hasCategoryFilter && !hasBuildingFilter) {
            emptyList()
        } else {
            rooms.filter { room ->
                val matchesSearch = if (searchQuery.isBlank()) true else {
                    room.name.contains(searchQuery, ignoreCase = true) || 
                    room.id.contains(searchQuery, ignoreCase = true)
                }
                matchesSearch && matchesCategory(room, selectedCategory.value) && matchesBuilding(room, selectedBuilding.value)
            }
        }
    }

    Column(modifier = Modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background)) {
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
                    Text(text = "Indoor Navigation", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.titleLarge)
                }
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(24.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextField(
                        value = fromLocation,
                        onValueChange = {
                            fromLocation = it
                            activeField = "from"
                        },
                        placeholder = {
                            Text(
                                "From: Room",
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

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(24.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextField(
                        value = toLocation,
                        onValueChange = {
                            toLocation = it
                            activeField = "to"
                        },
                        placeholder = {
                            Text(
                                "To: Room",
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

                Button(
                    onClick = {
                        onNavigate(fromLocation, toLocation)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    enabled = fromLocation.isNotBlank() && toLocation.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Navigate", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))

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
                            fromLocation = ""
                            toLocation = ""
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

            if (filteredRooms.isNotEmpty()) {
                Text(
                    text = "${filteredRooms.size} Result${if (filteredRooms.size != 1) "s" else ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filteredRooms) { room ->
                        RoomResultCard(
                            room = room, 
                            onClick = { selectedRoom ->
                                when (activeField) {
                                    "from" -> fromLocation = selectedRoom.name
                                    "to" -> toLocation = selectedRoom.name
                                }
                            }, 
                            favorites = favorites, 
                            onToggleFav = onToggleFav
                        )
                    }
                }
            } else if (activeField != null) {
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
                            text = "No matching room found for '${if (activeField == "from") fromLocation else toLocation}'",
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
            }
        }
    }
}

fun matchesCategory(room: Room, selectedCategory: String?): Boolean {
    if (selectedCategory == null || selectedCategory.equals("All", ignoreCase = true)) return true
    return room.type.lowercase() == selectedCategory.lowercase()
}

fun matchesBuilding(room: Room, selectedBuilding: String?): Boolean {
    if (selectedBuilding == null || selectedBuilding.equals("All", ignoreCase = true)) return true
    return room.building.equals(selectedBuilding, ignoreCase = true)
}