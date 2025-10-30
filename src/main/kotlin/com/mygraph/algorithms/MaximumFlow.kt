
package com.mygraph.algorithms

import com.mygraph.core.Edge
import com.mygraph.core.Graph
import com.mygraph.core.Node
import java.util.LinkedList
import java.util.Queue

class MaximumFlow(private val graph: Graph) {

    fun run(source: Node, sink: Node): List<Triple<Map<Edge, Double>, List<Edge>, String>> {
        val residualGraph = mutableMapOf<Edge, Double>()
        val steps = mutableListOf<Triple<Map<Edge, Double>, List<Edge>, String>>()

        graph.edges.forEach { 
            residualGraph[it] = it.weight
        }

        var maxFlow = 0.0
        steps.add(Triple(residualGraph.toMap(), emptyList(), "Initialize residual graph with capacities."))

        while (true) {
            val parent = mutableMapOf<Node, Edge>()
            val queue: Queue<Node> = LinkedList()
            val visited = mutableSetOf<Node>()

            queue.add(source)
            visited.add(source)

            while (queue.isNotEmpty()) {
                val u = queue.poll()

                for (edge in graph.edges.filter { it.source == u }) {
                    if (!visited.contains(edge.destination) && residualGraph[edge]!! > 0) {
                        queue.add(edge.destination)
                        visited.add(edge.destination)
                        parent[edge.destination] = edge
                    }
                }
            }

            if (!visited.contains(sink)) {
                steps.add(Triple(residualGraph.toMap(), emptyList(), "No augmenting path found. Algorithm terminates. Total flow: $maxFlow"))
                break
            }

            val path = mutableListOf<Edge>()
            var s = sink
            while (s != source) {
                val edge = parent[s]!!
                path.add(edge)
                s = edge.source
            }
            path.reverse()

            steps.add(Triple(residualGraph.toMap(), path, "Found augmenting path: ${path.joinToString(" -> ") { it.source.label + "(" + it.weight + ")" + it.destination.label }}."))

            var pathFlow = Double.MAX_VALUE
            s = sink
            while (s != source) {
                val edge = parent[s]!!
                pathFlow = minOf(pathFlow, residualGraph[edge]!!)
                s = edge.source
            }

            steps.add(Triple(residualGraph.toMap(), path, "Path flow is $pathFlow."))

            var v = sink
            while (v != source) {
                val u = parent[v]!!.source
                val edge = parent[v]!!
                residualGraph[edge] = residualGraph[edge]!! - pathFlow

                val reverseEdge = graph.edges.find { it.source == v && it.destination == u }
                if (reverseEdge != null) {
                    residualGraph[reverseEdge] = residualGraph[reverseEdge]!! + pathFlow
                } 

                v = u
            }

            maxFlow += pathFlow
            steps.add(Triple(residualGraph.toMap(), emptyList(), "Updated residual capacities. Current total flow: $maxFlow."))
        }

        return steps
    }
}
