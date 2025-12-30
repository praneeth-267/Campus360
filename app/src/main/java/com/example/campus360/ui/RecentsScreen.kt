package com.example.campus360.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.campus360.domain.model.Room

@Composable
fun RecentsScreen(
    onRoomClick: (Room) -> Unit = {},
    rooms: List<Room> = emptyList(),
    favorites: Set<String> = emptySet(),
    onToggleFav: (Room) -> Unit = {},
    onNavigate: (Room) -> Unit = {},
    onRemove: (Room) -> Unit = {},
    onClearAll: () -> Unit = {},
    onBack: () -> Unit = {}
) {
    Column(modifier = Modifier
        .fillMaxSize()
        .background(Color.White)) {
        // header
        Box(modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF2196F3), RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White) }
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Recent", color = Color.White, style = MaterialTheme.typography.titleLarge)
                    Text(text = "Your search history", color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodySmall)
                }
                Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.12f)) {
                    Box(modifier = Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                        Text(text = "⏱", color = Color.White)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = "${rooms.size} recent searches", style = MaterialTheme.typography.bodySmall)
                if (rooms.isNotEmpty()) TextButton(onClick = onClearAll) { Text(text = "Clear All", color = Color(0xFF2196F3)) }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (rooms.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "No recent searches", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Your recent locations will appear here.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    items(rooms) { room ->
                        RecentDetailCard(room = room, favorites = favorites, onClick = onRoomClick, onToggleFav = onToggleFav, onNavigate = onNavigate, onRemove = onRemove)
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentDetailCard(
    room: Room,
    favorites: Set<String> = emptySet(),
    onClick: (Room) -> Unit = {},
    onToggleFav: (Room) -> Unit = {},
    onNavigate: (Room) -> Unit = {},
    onRemove: (Room) -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFE3F2FD)), contentAlignment = Alignment.Center) {
                    Text(text = "⏱", color = Color(0xFF2196F3))
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(text = room.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "${room.building} • ${room.floor} Floor", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = room.description.ifBlank { "No description available." }, style = MaterialTheme.typography.bodySmall)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text(text = "📍 350m  ~5 mins walk", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
                Row {
                    IconButton(onClick = { onToggleFav(room) }) {
                        Text(text = if (favorites.contains(room.id)) "❤" else "♡")
                    }
                    Button(onClick = { onNavigate(room) }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3))) {
                        Text(text = "Navigate Again")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = { onRemove(room) }) { Icon(Icons.Default.Delete, contentDescription = "Remove") }
                }
            }
        }
    }
}