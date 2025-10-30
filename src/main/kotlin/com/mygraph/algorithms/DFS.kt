
package com.mygraph.algorithms

import com.mygraph.core.Graph
import com.mygraph.core.Node

class DFS(private val graph: Graph) {

    fun run(startNode: Node): List<Pair<List<Node>, String>> {
        val visitedSteps = mutableListOf<Pair<List<Node>, String>>()
        val visited = mutableListOf<Node>()
        val stack = mutableListOf<Node>()

        stack.add(startNode)
        visitedSteps.add(Pair(visited.toList(), "Start node ${startNode.label} is added to the stack."))

        while (stack.isNotEmpty()) {
            val currentNode = stack.removeAt(stack.size - 1)

            if (!visited.contains(currentNode)) {
                visited.add(currentNode)
                visitedSteps.add(Pair(visited.toList(), "Node ${currentNode.label} is popped from the stack and marked as visited."))

                graph.edges.filter { it.source == currentNode }.forEach { 
                    stack.add(it.destination)
                    visitedSteps.add(Pair(visited.toList(), "Node ${it.destination.label} is pushed to the stack."))
                }
            }
        }

        return visitedSteps
    }
}
