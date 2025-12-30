package com.example.campus360.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.campus360.domain.model.Room

@Composable
fun DetailsScreen(
    room: Room? = null,
    onBack: () -> Unit = {},
    onNavigate: (Room) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
            TextButton(
                onClick = onBack,
                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF64B5F6))
            ) {
                Text(text = "Back")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(text = room?.name ?: "Location", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = room?.description ?: "No description.")

        Spacer(modifier = Modifier.height(16.dp))
        if (room != null) {
            Button(
                onClick = { onNavigate(room) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3))
            ) {
                Text(text = "Start Navigation")
            }

            Spacer(modifier = Modifier.height(16.dp))

            AsyncImage(
                model = "file:///android_asset/campus_map.png",
                contentDescription = "Campus map",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.7f),
                contentScale = ContentScale.FillWidth
            )
        }
    }
}