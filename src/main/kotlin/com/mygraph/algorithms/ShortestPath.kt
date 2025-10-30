
package com.mygraph.algorithms

import com.mygraph.core.Graph
import com.mygraph.core.Node

class ShortestPath(private val graph: Graph) {

    fun run(startNode: Node): List<Triple<Map<Node, Double>, Node, String>> {
        val distances = mutableMapOf<Node, Double>()
        val unvisited = mutableSetOf<Node>()
        val steps = mutableListOf<Triple<Map<Node, Double>, Node, String>>()

        graph.nodes.forEach {
            distances[it] = Double.MAX_VALUE
            unvisited.add(it)
        }

        distances[startNode] = 0.0
        steps.add(Triple(distances.toMap(), startNode, "Initialize distances. Start node is 0, others are infinity."))

        while (unvisited.isNotEmpty()) {
            val currentNode = unvisited.minByOrNull { distances[it]!! }!!
            unvisited.remove(currentNode)

            steps.add(Triple(distances.toMap(), currentNode, "Visiting node ${currentNode.label}."))

            graph.edges.filter { it.source == currentNode }.forEach { 
                val newDist = distances[currentNode]!! + it.weight
                if (newDist < distances[it.destination]!!) {
                    distances[it.destination] = newDist
                    steps.add(Triple(distances.toMap(), currentNode, "Updating distance to ${it.destination.label} to ${newDist}."))
                }
            }
        }

        return steps
    }
}
