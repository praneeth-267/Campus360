package com.example.campus360

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.campus360.data.Room
import kotlin.collections.joinToString
import kotlin.text.isBlank
import kotlin.text.lowercase
import kotlin.text.replace

class RoomDetailsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_room_details)

        val room = intent.getSerializableExtra("room") as? Room ?: Room(
            id = "X999",
            name = "Sample Room",
            building = "G",
            floor = 1,
            type = "classroom",
            description = "Auto-generated sample room for navigation demo."
        )

        val tvName = findViewById<TextView>(R.id.tvDetailName)
        val tvBuilding = findViewById<TextView>(R.id.tvDetailBuilding)
        val tvFloor = findViewById<TextView>(R.id.tvDetailFloor)
        val tvType = findViewById<TextView>(R.id.tvDetailType)
        val tvDescription = findViewById<TextView>(R.id.tvDetailDescription)
        val btnNavigate = findViewById<Button>(R.id.btnNavigate)
        val tvNavigation = findViewById<TextView>(R.id.tvDetailNavigation)

        tvName.text = room.name
        tvBuilding.text = "Building: ${room.building}"
        tvFloor.text = "Floor: ${room.floor}"
        tvType.text = "Type: ${room.type.replace("-", " ")}"
        tvDescription.text =
            if (room.description.isBlank()) "No description available." else room.description

        btnNavigate.setOnClickListener {
            val steps = buildRandomNavigation(room)
            tvNavigation.text = steps
            tvNavigation.visibility = View.VISIBLE
        }
    }

    private fun buildRandomNavigation(room: Room): String {
        val steps = listOf(
            "1. Exit your current building and head north.",
            "2. Turn right at the main courtyard.",
            "3. Walk straight for 150 meters.",
            "4. Enter Building ${room.building} through the east entrance.",
            "5. Take the stairs to Floor ${room.floor}.",
            "6. Follow the corridor until you see ${room.name} on the left.",
            "7. If unsure, check the floor map near the stairwell."
        )
        return steps.joinToString("\n")
    }
}
