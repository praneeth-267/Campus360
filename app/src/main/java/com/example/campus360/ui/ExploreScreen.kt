package com.example.campus360.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.campus360.data.repository.RoomsRepositoryImpl
import com.example.campus360.domain.model.PointOfInterest
import com.example.campus360.ui.components.PointOfInterestCard

// Icon mapping for different types
private fun getIconForType(type: String): String = when (type.lowercase()) {
    "service" -> "🛎️"
    "wellness" -> "🧘"
    "academic" -> "🎓"
    "innovation" -> "💡"
    "support" -> "🤝"
    "library" -> "📚"
    "cafeteria" -> "🍽️"
    "sports" -> "🏋️"
    "events" -> "🎭"
    "social" -> "☕"
    "study" -> "📖"
    else -> "📍"
}

// Distance mapping based on building
private fun getDistanceForBuilding(building: String): String = when (building) {
    "A" -> "250m away"
    "B" -> "300m away"
    "C" -> "200m away"
    "D" -> "350m away"
    "G" -> "400m away"
    "H" -> "280m away"
    "J" -> "180m away"
    else -> "~150-400m away"
}

@Composable
fun ExploreScreen(
    context: Context? = null,
    onBack: () -> Unit = {},
    onNavigateToPOI: (PointOfInterest) -> Unit = {},
    onPOIDetails: (PointOfInterest) -> Unit = {}
) {
    val pointsOfInterest = remember {
        if (context != null) {
            try {
                val repository = RoomsRepositoryImpl(context)
                val specialRooms = repository.getSpecialRooms()
                
                // Convert Room objects to POI objects
                specialRooms.map { room ->
                    PointOfInterest(
                        id = room.id,
                        name = room.name,
                        description = room.description,
                        category = room.type.replaceFirstChar { it.uppercase() },
                        building = room.building,
                        floor = room.floor,
                        icon = getIconForType(room.type),
                        distance = getDistanceForBuilding(room.building),
                        roomId = room.id
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
                emptyList()
            }
        } else {
            emptyList()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    MaterialTheme.colorScheme.primary,
                    RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                )
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Explore Campus",
                        color = MaterialTheme.colorScheme.onPrimary,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Discover campus points of interest",
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.12f)
                ) {
                    Box(
                        modifier = Modifier.size(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🗺️", color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // POI List
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "${pointsOfInterest.size} places to explore",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            items(pointsOfInterest) { poi ->
                PointOfInterestCard(
                    poi = poi,
                    onNavigate = onNavigateToPOI,
                    onMoreInfo = onPOIDetails
                )
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
