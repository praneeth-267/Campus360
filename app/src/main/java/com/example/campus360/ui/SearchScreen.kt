package com.example.campus360.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.unit.dp
import com.example.campus360.data.Room
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.layout.FlowRow

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    onRoomClick: (com.example.campus360.data.Room) -> Unit = {},
    rooms: List<com.example.campus360.data.Room> = emptyList(),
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
    
    val filteredRooms = remember(rooms, selectedCategory.value, selectedBuilding.value) {
        rooms.filter { room ->
            matchesCategory(room, selectedCategory.value) && matchesBuilding(room, selectedBuilding.value)
        }
    }

    Column(modifier = Modifier
        .fillMaxSize()
        .background(Color.White)) {
        // header with search bar
        Box(modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF2196F3), RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            .padding(16.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Text(text = "Search", color = Color.White, style = MaterialTheme.typography.titleLarge)
                }
                Spacer(modifier = Modifier.height(12.dp))
                
                // search input with icon
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(24.dp)) // WHITE search bar
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = Color.Gray,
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
                                color = Color.Gray
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Transparent),
                        textStyle = androidx.compose.ui.text.TextStyle(color = Color.Black),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            cursorColor = Color.Black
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
                            borderColor = Color.White,
                            selectedBorderColor = Color.White
                        ),


                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.Transparent,
                            selectedContainerColor = Color.Transparent,
                            labelColor = Color.White,
                            selectedLabelColor = Color.White
                        )
                    )

                    val activeFilters = listOf(selectedCategory.value, selectedBuilding.value).count { it != null }
                    if (activeFilters > 0) {
                        Surface(
                            modifier = Modifier
                                .background(Color.White, RoundedCornerShape(12.dp))
                                .padding(4.dp),
                            color = Color.White
                        ) {
                            Text(
                                "$activeFilters",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                color = Color.Black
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
                        Text("Clear", color = Color.White)
                    }
                }
            }
        }

        if (showFilters.value) {
            FilterModal(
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
            
            // Results count
            Text(
                text = "${filteredRooms.size} Result${if (filteredRooms.size != 1) "s" else ""}",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filteredRooms) { room ->
                    ResultCard(room, onClick = onRoomClick, favorites = favorites, onToggleFav = onToggleFav)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun FilterModal(
    selectedCategory: String?,
    onCategorySelected: (String?) -> Unit,
    selectedBuilding: String?,
    onBuildingSelected: (String?) -> Unit,
    onApply: () -> Unit,
    onClearAll: () -> Unit
) {
    val categories = listOf("All", "classroom", "lab", "library", "cafeteria", "office", "study-room", "innovation")
    val buildings = listOf("All", "A", "B", "C", "G", "H", "J")
    
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White),
        color = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Filter Results", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                IconButton(onClick = onApply, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Black)
                }
            }
            
            Text("Refine your search by category and building", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            Spacer(modifier = Modifier.height(12.dp))
            
            // Category section
            Text("Category", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))
            
            FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.forEach { category ->
                    FilterButton(
                        label = category,
                        isSelected = selectedCategory == category,
                        onClick = { onCategorySelected(if (selectedCategory == category) null else category) }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Building section
            Text("Building", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))
            
            FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                buildings.forEach { building ->
                    FilterButton(
                        label = building,
                        isSelected = selectedBuilding == building,
                        onClick = { onBuildingSelected(if (selectedBuilding == building) null else building) }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onClearAll,
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF5F5F5))
                ) {
                    Text("Clear All", color = Color.Black)
                }
                
                Button(
                    onClick = onApply,
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
                ) {
                    Text("Apply Filters", color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun FilterButton(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier.height(36.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) Color.Black else Color(0xFFF5F5F5),
            contentColor = if (isSelected) Color.White else Color.Black
        ),
        shape = RoundedCornerShape(20.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

// Helper: category filter matching against room.type
private fun matchesCategory(room: Room, selectedCategory: String?): Boolean {
    if (selectedCategory == null || selectedCategory.equals("All", ignoreCase = true)) return true
    return room.type.lowercase() == selectedCategory.lowercase()
}

// Helper: building filter matching against room.building
private fun matchesBuilding(room: Room, selectedBuilding: String?): Boolean {
    if (selectedBuilding == null || selectedBuilding.equals("All", ignoreCase = true)) return true
    return room.building.equals(selectedBuilding, ignoreCase = true)
}


@Composable
private fun ResultCard(room: Room, onClick: (Room) -> Unit = {}, favorites: Set<String> = emptySet(), onToggleFav: (Room) -> Unit = {}) {
    Card(modifier = Modifier
        .fillMaxWidth()
        .clickable { onClick(room) },
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F8FF))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = room.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = "${room.building} • ${room.floor} Floor", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    modifier = Modifier.background(Color(0xFF2196F3), RoundedCornerShape(4.dp)).padding(4.dp),
                    color = Color(0xFF2196F3)
                ) {
                    Text(room.type, style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                }
                IconButton(onClick = { onToggleFav(room) }, modifier = Modifier.size(32.dp)) {
                    Text(text = if (favorites.contains(room.id)) "❤" else "♡", fontSize = androidx.compose.ui.unit.TextUnit(14f, androidx.compose.ui.unit.TextUnitType.Sp))
                }
            }
        }
    }
}