package com.example.campus360.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.campus360.data.repository.RoomsRepositoryImpl
import com.example.campus360.domain.usecase.FetchRoomByIdUseCase
import com.example.campus360.domain.model.Room

@Composable
fun RoomDetailsScreen(
    context: Context,
    roomId: String? = null,
    onBack: () -> Unit = {},
    onNavigate: (Room) -> Unit = {}
) {
   
    val repository = remember { RoomsRepositoryImpl(context) }
    val getRoomByIdUseCase = remember { FetchRoomByIdUseCase(repository) }
    
    val room = remember(roomId) {
        if (roomId != null) getRoomByIdUseCase(roomId) else null
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
            TextButton(
                onClick = onBack,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(text = "Back")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(text = room?.name ?: "Location", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = room?.description ?: "No description.", color = MaterialTheme.colorScheme.onBackground)

        Spacer(modifier = Modifier.height(16.dp))
        if (room != null) {
            Button(
                onClick = { onNavigate(room) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(text = "Start Navigation", color = MaterialTheme.colorScheme.onPrimary)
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