
package com.mygraph.algorithms

import com.mygraph.core.Edge
import com.mygraph.core.Graph
import com.mygraph.core.Node

class SpanningTree(private val graph: Graph) {

    fun run(startNode: Node): List<Pair<Set<Edge>, String>> {
        val visited = mutableSetOf<Node>()
        val spanningTree = mutableSetOf<Edge>()
        val edges = mutableListOf<Edge>()
        val steps = mutableListOf<Pair<Set<Edge>, String>>()

        visited.add(startNode)
        steps.add(Pair(spanningTree.toSet(), "Start node ${startNode.label} is added to the visited set."))
        edges.addAll(graph.edges.filter { it.source == startNode })

        while (edges.isNotEmpty()) {
            val minEdge = edges.minByOrNull { it.weight }!!
            edges.remove(minEdge)

            if (minEdge.destination !in visited) {
                spanningTree.add(minEdge)
                steps.add(Pair(spanningTree.toSet(), "Edge ${minEdge.source.label} -> ${minEdge.destination.label} with weight ${minEdge.weight} is added to the spanning tree."))
                visited.add(minEdge.destination)
                edges.addAll(graph.edges.filter { it.source == minEdge.destination })
            }
        }

        return steps
    }
}
