package com.example.campus360.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.clickable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.campus360.domain.model.Room

@Composable
fun HomeScreen(
    onRoomClick: (Room) -> Unit = {},
    rooms: List<Room> = emptyList(),
    favorites: Set<String> = emptySet(),
    onToggleFav: (Room) -> Unit = {},
    onSearchClick: () -> Unit = {},
    onQuickAccess: (String) -> Unit = {}
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp)
    ) {

        item {
            TopHeader(title = "Campus360")

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFF2F6FF),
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
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Quick Access",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickAccessCard(
                        modifier = Modifier.weight(1f),
                        name = "Innovation Library",
                        building = "Building A",
                        distance = "200m",
                        onClick = { onQuickAccess("library") }
                    )
                    QuickAccessCard(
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
                    QuickAccessCard(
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
                    style = MaterialTheme.typography.titleMedium,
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
                    RoomGridCard(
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

@Composable
private fun TopHeader(title: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF2196F3), RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun RoomGridCard(
    room: Room,
    modifier: Modifier = Modifier,
    onClick: (Room) -> Unit = {},
    onToggleFav: (Room) -> Unit = {},
    isFavorite: Boolean = false
) {
    Card(
        modifier = modifier
            .height(110.dp)
            .padding(4.dp)
            .clickable { onClick(room) },
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F8FF))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth(0.8f)) {
                Text(text = room.name, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = room.building,
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            val heart = if (isFavorite) "❤" else "♡"

            IconButton(
                onClick = { onToggleFav(room) },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(32.dp)
            ) {
                Text(text = heart, fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun QuickAccessCard(
    modifier: Modifier = Modifier,
    name: String,
    building: String,
    distance: String,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(140.dp)
            .border(2.dp, Color(0xFF2196F3), RoundedCornerShape(12.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Text(text = "📍", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = name, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = building, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "📍 $distance", color = Color.Gray)
            }
        }
    }
}