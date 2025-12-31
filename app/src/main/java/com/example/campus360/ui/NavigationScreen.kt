package com.example.campus360.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.campus360.domain.model.Room

@Composable
fun NavigationScreen(
    room: Room,
    onBack: () -> Unit
) {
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
        TextButton(onClick = onBack) {
            Text("Back")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = room.id,
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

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
