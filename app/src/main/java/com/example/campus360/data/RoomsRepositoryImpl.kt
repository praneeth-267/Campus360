package com.example.campus360.data.repository

import android.content.Context
import com.example.campus360.domain.model.Room
import com.example.campus360.domain.model.CampusService
import com.example.campus360.domain.repository.RoomsRepository
import com.example.campus360.domain.usecase.*
import org.json.JSONObject
import java.nio.charset.Charset


class RoomsRepositoryImpl(private val context: Context) : RoomsRepository {
    override fun getAllRooms(): List<Room> {
        val results = mutableListOf<Room>()
        val files = listOf("Rooms.json", "special_rooms.json")
        files.forEach { file ->
            try {
                val input = context.assets.open(file)
                val buffer = ByteArray(input.available())
                input.read(buffer)
                input.close()

                val json = JSONObject(String(buffer, Charset.forName("UTF-8")))
                val arr = json.getJSONArray("rooms")

                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    results.add(
                        Room(
                            id = o.optString("id", "unknown-$i"),
                            name = o.optString("name", "Room $i"),
                            building = o.optString("building", ""),
                            floor = o.optInt("floor", 0),
                            type = o.optString("type", "classroom"),
                            description = o.optString("description", ""),
                            directions = o.optString("directions", "")
                        )
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return results
    }

    override fun getRoomById(id: String): Room? =
        getAllRooms().find { it.id == id }

    override fun searchRooms(query: String): List<Room> {
        val allRooms = getAllRooms()
        return allRooms.filter {
            it.name.contains(query, ignoreCase = true) ||
                    it.building.contains(query, ignoreCase = true) ||
                    it.description.contains(query, ignoreCase = true) ||
                    it.type.contains(query, ignoreCase = true)
        }
    }

    fun getSpecialRooms(): List<Room> {
        val results = mutableListOf<Room>()
        try {
            val input = context.assets.open("special_rooms.json")
            val buffer = ByteArray(input.available())
            input.read(buffer)
            input.close()

            val json = JSONObject(String(buffer, Charset.forName("UTF-8")))
            val arr = json.getJSONArray("rooms")

            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                results.add(
                    Room(
                        id = o.optString("id", "unknown-$i"),
                        name = o.optString("name", "Room $i"),
                        building = o.optString("building", ""),
                        floor = o.optInt("floor", 0),
                        type = o.optString("type", "classroom"),
                        description = o.optString("description", ""),
                        directions = o.optString("directions", "")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return results
    }

    fun getAllServices(): List<CampusService> {
        val results = mutableListOf<CampusService>()
        try {
            val input = context.assets.open("services.json")
            val buffer = ByteArray(input.available())
            input.read(buffer)
            input.close()

            val json = JSONObject(String(buffer, Charset.forName("UTF-8")))
            val arr = json.getJSONArray("services")

            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                results.add(
                    CampusService(
                        id = o.optString("id", "unknown-$i"),
                        name = o.optString("name", "Service $i"),
                        description = o.optString("description", ""),
                        serviceType = o.optString("serviceType", ""),
                        building = o.optString("building", ""),
                        floor = o.optInt("floor", 0),
                        phone = o.optString("phone", ""),
                        email = o.optString("email", ""),
                        hours = o.optString("hours", ""),
                        icon = o.optString("icon", "")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return results
    }

    fun getNavigationGraph(): NavigationGraph? {
        return try {
            val input = context.assets.open("indoor_navigation.json")
            val buffer = ByteArray(input.available())
            input.read(buffer)
            input.close()

            val json = JSONObject(String(buffer, Charset.forName("UTF-8")))
            val buildingsArray = json.getJSONArray("buildings")
            
            val buildings = mutableListOf<Building>()
            for (i in 0 until buildingsArray.length()) {
                val buildingObj = buildingsArray.getJSONObject(i)
                val buildingName = buildingObj.optString("building", "")
                
                val nodesArray = buildingObj.getJSONArray("nodes")
                val nodes = mutableListOf<String>()
                for (j in 0 until nodesArray.length()) {
                    nodes.add(nodesArray.getString(j))
                }
                
                val edgesArray = buildingObj.getJSONArray("edges")
                val edges = mutableListOf<Edge>()
                for (j in 0 until edgesArray.length()) {
                    val edgeObj = edgesArray.getJSONObject(j)
                    edges.add(
                        Edge(
                            from = edgeObj.getString("from"),
                            to = edgeObj.getString("to")
                        )
                    )
                }
                
                buildings.add(Building(buildingName, nodes, edges))
            }
            
            NavigationGraph(buildings)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}