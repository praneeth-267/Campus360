package com.example.campus360.domain.usecase

import java.util.*

data class NavigationGraph(
    val buildings: List<Building>
)

data class Building(
    val building: String,
    val nodes: List<String>,
    val edges: List<Edge>
)

data class Edge(
    val from: String,
    val to: String
)

class FindPathUseCase {
    
    fun findPath(graph: NavigationGraph, start: String, end: String): List<String>? {
        val adjacencyList = mutableMapOf<String, MutableList<String>>()
        
        graph.buildings.forEach { building ->
            building.edges.forEach { edge ->
                adjacencyList.getOrPut(edge.from) { mutableListOf() }.add(edge.to)
                adjacencyList.getOrPut(edge.to) { mutableListOf() }.add(edge.from)
            }
        }
        val queue: Queue<String> = LinkedList()
        val visited = mutableSetOf<String>()
        val parent = mutableMapOf<String, String>()
        
        queue.offer(start)
        visited.add(start)
        
        while (queue.isNotEmpty()) {
            val current = queue.poll()
            
            if (current == end) {
                
                val path = mutableListOf<String>()
                var node: String? = end
                while (node != null) {
                    path.add(0, node)
                    node = parent[node]
                }
                return path
            }
            
            adjacencyList[current]?.forEach { neighbor ->
                if (neighbor !in visited) {
                    visited.add(neighbor)
                    parent[neighbor] = current
                    queue.offer(neighbor)
                }
            }
        }
        
        return null 
    }
    
    fun generateDirections(path: List<String>, roomNames: Map<String, String>): List<String> {
        if (path.isEmpty()) return emptyList()

        val steps = mutableListOf<String>()

        for (i in 0 until path.size) {
            val currentNode = path[i]
            val instruction = when {
                i == 0 -> "Start at ${getRoomName(currentNode, roomNames)}."
                i == path.lastIndex -> "You have arrived at ${getRoomName(currentNode, roomNames)}."
                else -> generateStepInstruction(path[i - 1], currentNode, path[i + 1], roomNames)
            }

            if (instruction.isNotEmpty()) {
                steps.add(instruction)
            }
        }

        return steps
    }
    
    private fun generateStepInstruction(
        previous: String,
        current: String,
        next: String,
        roomNames: Map<String, String>
    ): String {
        return when {
            current.contains("STAIR") -> {
                val currentFloor = getFloorFromNode(previous)
                val nextFloor = getFloorFromNode(next)
                when {
                    nextFloor > currentFloor -> "Take the stairs up to Floor $nextFloor."
                    nextFloor < currentFloor -> "Take the stairs down to Floor $nextFloor."
                    else -> "Take the stairs."
                }
            }
            current.contains("BBTK") -> "Go to ${getRoomName(current, roomNames)} (${getBuildingFromNode(current) ?: ""}, Floor ${getFloorFromNode(current)})."
            current.contains("ITTH") -> "Go to IT Helpdesk (${getBuildingFromNode(current) ?: ""}, Floor ${getFloorFromNode(current)})."
            current.endsWith("SU") -> "Proceed through the connecting passage."
            current.endsWith("BC") -> "Pass through the Building Connection."
            current.endsWith("AO") -> "Continue through the administrative office area."
            current.endsWith("EO") -> "Continue through the economics office area."
            isConnectingPassage(previous, current) -> "Proceed through the connecting passage."
            else -> "Go to ${getRoomName(current, roomNames)} (${getBuildingFromNode(current) ?: ""}, Floor ${getFloorFromNode(current)})."
        }
    }
    
    private fun isConnectingPassage(from: String, to: String): Boolean {
        val fromBuilding = getBuildingFromNode(from)
        val toBuilding = getBuildingFromNode(to)
        return fromBuilding != toBuilding
    }
    
    private fun getRoomName(node: String, roomNames: Map<String, String>): String {
        return roomNames[node] ?: when {
            node.contains("STAIR") -> "Stairs"
            node.contains("BBTK") -> "Bibliotek"
            node.contains("ITTH") -> "IT Helpdesk"
            node.endsWith("SU") -> "Student Union"
            node.endsWith("BC") -> "Building Connection"
            node.endsWith("AO") -> "Administrative Office"
            node.endsWith("EO") -> "Economics Office"
            else -> node
        }
    }
    
    private fun getBuildingFromNode(node: String): String {
        return if (node.isNotEmpty()) "Building ${node[0]}" else ""
    }
    
    private fun getFloorFromNode(node: String): Int {
        return if (node.length > 1 && node[1].isDigit()) {
            node[1].toString().toIntOrNull() ?: 1
        } else 1
    }
    
    fun calculateEstimatedTime(pathLength: Int): Int {
        return pathLength * 10
    }
}
