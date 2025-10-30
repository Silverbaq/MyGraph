
package com.mygraph.algorithms

import com.mygraph.core.Graph
import com.mygraph.core.Node
import java.util.LinkedList
import java.util.Queue

class BFS(private val graph: Graph) {

    fun run(startNode: Node): List<Pair<List<Node>, String>> {
        val visitedSteps = mutableListOf<Pair<List<Node>, String>>()
        val visited = mutableListOf<Node>()
        val queue: Queue<Node> = LinkedList()

        visited.add(startNode)
        visitedSteps.add(Pair(visited.toList(), "Start node ${startNode.label} is added to the queue and marked as visited."))
        queue.add(startNode)

        while (queue.isNotEmpty()) {
            val currentNode = queue.poll()
            visitedSteps.add(Pair(visited.toList(), "Node ${currentNode.label} is dequeued."))

            graph.edges.filter { it.source == currentNode }.forEach { 
                if (!visited.contains(it.destination)) {
                    visited.add(it.destination)
                    visitedSteps.add(Pair(visited.toList(), "Node ${it.destination.label} is enqueued and marked as visited."))
                    queue.add(it.destination)
                }
            }
        }

        return visitedSteps
    }
}
