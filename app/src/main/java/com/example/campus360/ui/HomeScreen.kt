package com.example.campus360.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.campus360.domain.model.Room
import com.example.campus360.ui.components.TopHeader
import com.example.campus360.ui.components.QuickAccessButton
import com.example.campus360.ui.components.RoomGridItem
import com.example.campus360.ui.theme.ThemeMode

@Composable
fun HomeScreen(
    onRoomClick: (Room) -> Unit = {},
    rooms: List<Room> = emptyList(),
    favorites: Set<String> = emptySet(),
    onToggleFav: (Room) -> Unit = {},
    onSearchClick: () -> Unit = {},
    onQuickAccess: (String) -> Unit = {},
    onExploreClick: () -> Unit = {},
    currentTheme: ThemeMode = ThemeMode.SYSTEM,
    onThemeChanged: (ThemeMode) -> Unit = {}
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {

        item {
            TopHeader(
                title = "Campus360",
                currentTheme = currentTheme,
                onThemeChanged = onThemeChanged
            )

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSearchClick() }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Search buildings, rooms, facilities...",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Quick Access",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                TextButton(onClick = onExploreClick) {
                    Text(
                        text = "Explore All →",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickAccessButton(
                        modifier = Modifier.weight(1f),
                        name = "Innovation Library",
                        building = "Building A",
                        distance = "200m",
                        onClick = { onQuickAccess("library") }
                    )
                    QuickAccessButton(
                        modifier = Modifier.weight(1f),
                        name = "Main Cafeteria",
                        building = "Student Center",
                        distance = "150m",
                        onClick = { onQuickAccess("cafeteria") }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickAccessButton(
                        modifier = Modifier.weight(1f),
                        name = "Computer Lab 301",
                        building = "Building C",
                        distance = "350m",
                        onClick = { onQuickAccess("lab") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (rooms.isNotEmpty()) {
                Text(
                    text = "Available Rooms",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        items(rooms.chunked(2).size) { rowIndex ->
            val rowList = rooms.chunked(2)[rowIndex]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowList.forEach { room ->
                    val isFav = favorites.contains(room.id)
                    RoomGridItem(
                        room = room,
                        modifier = Modifier.weight(1f),
                        onClick = onRoomClick,
                        onToggleFav = onToggleFav,
                        isFavorite = isFav
                    )
                }

                if (rowList.size == 1)
                    Spacer(modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
