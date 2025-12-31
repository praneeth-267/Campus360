package com.example.campus360.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.campus360.domain.model.Room

/**
 * RoomGridItem - A grid cell displaying room information
 * Used in grid layouts to show room details compactly
 */
@Composable
fun RoomGridItem(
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
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            contentAlignment = Alignment.TopStart
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = room.name,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Building ${room.building} | Floor ${room.floor}",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .clickable { onToggleFav(room) }
            ) {
                Text(
                    text = if (isFavorite) "★" else "☆",
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
