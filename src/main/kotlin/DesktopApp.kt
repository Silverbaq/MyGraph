import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.mygraph.core.Edge
import com.mygraph.core.Graph
import com.mygraph.core.Node
import com.mygraph.ui.GraphView
import com.mygraph.algorithms.BFS
import com.mygraph.algorithms.DFS
import com.mygraph.algorithms.ShortestPath
import com.mygraph.algorithms.SpanningTree
import com.mygraph.algorithms.MaximumFlow
import kotlinx.coroutines.delay
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.animation.AnimatedContent
import androidx.compose.material.Slider
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Color

import androidx.compose.ui.window.rememberWindowState
import androidx.compose.ui.unit.DpSize

fun main() = application {
    val windowState = rememberWindowState(size = DpSize(1200.dp, 800.dp))
    Window(onCloseRequest = ::exitApplication, state = windowState) {
        MaterialTheme {
            Surface(modifier = Modifier.fillMaxSize()) {
                var highlightedNodes by remember { mutableStateOf(emptySet<Node>()) }
                var highlightedEdges by remember { mutableStateOf(emptySet<Edge>()) }
                var explanation by remember { mutableStateOf("") }
                var logEntries by remember { mutableStateOf(listOf<String>()) }

                var currentAlgorithm by remember { mutableStateOf<String?>(null) }
                var currentStepIndex by remember { mutableStateOf(0) }
                var isPlaying by remember { mutableStateOf(false) }
                var animationSpeed by remember { mutableStateOf(500f) } // Milliseconds delay

                var startNode by remember { mutableStateOf<Node?>(null) }
                var endNode by remember { mutableStateOf<Node?>(null) }

                var bfsSteps by remember { mutableStateOf<List<Pair<List<Node>, String>>>(emptyList()) }
                var dfsSteps by remember { mutableStateOf<List<Pair<List<Node>, String>>>(emptyList()) }
                var shortestPathSteps by remember { mutableStateOf<List<Triple<Map<Node, Double>, Node, String>>>(emptyList()) }
                var spanningTreeSteps by remember { mutableStateOf<List<Pair<Set<Edge>, String>>>(emptyList()) }
                var maxFlowSteps by remember { mutableStateOf<List<Triple<Map<Edge, Double>, List<Edge>, String>>>(emptyList()) }

                var distances by remember { mutableStateOf(emptyMap<Node, Double>()) }
                var nodePositions by remember { mutableStateOf<Map<Node, Offset>>(emptyMap()) }

                val graph = remember {
                    val g = Graph()
                    val nodes = (0 until 10).map { Node(it, ('A' + it).toString()) }
                    nodes.forEach { g.addNode(it) }

                    val random = java.util.Random()
                    val positions = mutableMapOf<Node, Offset>()
                    nodes.forEach { node ->
                        positions[node] = Offset(random.nextFloat() * 700 + 50, random.nextFloat() * 500 + 50)
                    }
                    nodePositions = positions.toMap() // Update the state variable here

                    g.addEdge(Edge(nodes[0], nodes[1], 10.0))
                    g.addEdge(Edge(nodes[0], nodes[2], 15.0))
                    g.addEdge(Edge(nodes[1], nodes[3], 12.0))
                    g.addEdge(Edge(nodes[1], nodes[4], 8.0))
                    g.addEdge(Edge(nodes[2], nodes[5], 10.0))
                    g.addEdge(Edge(nodes[3], nodes[6], 2.0))
                    g.addEdge(Edge(nodes[4], nodes[7], 1.0))
                    g.addEdge(Edge(nodes[5], nodes[8], 5.0))
                    g.addEdge(Edge(nodes[6], nodes[9], 7.0))
                    g.addEdge(Edge(nodes[7], nodes[0], 3.0))
                    g.addEdge(Edge(nodes[8], nodes[1], 6.0))
                    g.addEdge(Edge(nodes[9], nodes[2], 9.0))
                    g.addEdge(Edge(nodes[0], nodes[4], 11.0))
                    g.addEdge(Edge(nodes[1], nodes[5], 13.0))
                    g.addEdge(Edge(nodes[2], nodes[6], 14.0))
                    g.addEdge(Edge(nodes[3], nodes[7], 16.0))
                    g.addEdge(Edge(nodes[4], nodes[8], 17.0))
                    g.addEdge(Edge(nodes[5], nodes[9], 18.0))
                    g
                }

                // Initialize all steps when graph is created
                LaunchedEffect(graph) {
                    val firstNode = graph.nodes.first()
                    val lastNode = graph.nodes.last()
                    bfsSteps = BFS(graph).run(firstNode)
                    dfsSteps = DFS(graph).run(firstNode)
                    shortestPathSteps = ShortestPath(graph).run(firstNode)
                    spanningTreeSteps = SpanningTree(graph).run(firstNode)
                    maxFlowSteps = MaximumFlow(graph).run(firstNode, lastNode)
                }

                // Animation loop
                LaunchedEffect(isPlaying, currentStepIndex, currentAlgorithm) {
                    if (isPlaying && currentAlgorithm != null) {
                        val currentSteps = when (currentAlgorithm) {
                            "BFS" -> bfsSteps
                            "DFS" -> dfsSteps
                            "Shortest Path" -> shortestPathSteps
                            "Spanning Tree" -> spanningTreeSteps
                            "Maximum Flow" -> maxFlowSteps
                            else -> emptyList()
                        }

                        if (currentStepIndex < currentSteps.size) {
                            when (currentAlgorithm) {
                                "BFS" -> {
                                    val (nodes, exp) = bfsSteps[currentStepIndex]
                                    highlightedNodes = nodes.toSet()
                                    explanation = exp
                                    startNode = graph.nodes.first()
                                    endNode = null
                                }
                                "DFS" -> {
                                    val (nodes, exp) = dfsSteps[currentStepIndex]
                                    highlightedNodes = nodes.toSet()
                                    explanation = exp
                                    startNode = graph.nodes.first()
                                    endNode = null
                                }
                                "Shortest Path" -> {
                                    val (dist, node, exp) = shortestPathSteps[currentStepIndex]
                                    distances = dist
                                    highlightedNodes = setOf(node)
                                    explanation = exp
                                    startNode = graph.nodes.first()
                                    endNode = graph.nodes.last()
                                }
                                "Spanning Tree" -> {
                                    val (edges, exp) = spanningTreeSteps[currentStepIndex]
                                    highlightedEdges = edges
                                    explanation = exp
                                    startNode = graph.nodes.first()
                                    endNode = null
                                }
                                "Maximum Flow" -> {
                                    val (resGraph, path, exp) = maxFlowSteps[currentStepIndex]
                                    highlightedEdges = path.toSet()
                                    explanation = exp
                                    startNode = graph.nodes.first()
                                    endNode = graph.nodes.last()
                                }
                            }
                            logEntries = logEntries + explanation // Add explanation to log
                            delay(animationSpeed.toLong())
                            currentStepIndex++
                        } else {
                            isPlaying = false // Stop when animation finishes
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxSize()) {
                    Column(modifier = Modifier.weight(0.7f).fillMaxSize().border(1.dp, Color.Gray).padding(8.dp)) {
                        GraphView(graph, highlightedNodes, highlightedEdges, distances, nodePositions, modifier = Modifier.weight(1f), startNode = startNode, endNode = endNode)
                        AnimatedContent(targetState = explanation) { targetExplanation ->
                            Text(targetExplanation, modifier = Modifier.padding(16.dp))
                        }
                        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceAround) {
                            Button(onClick = { 
                                currentAlgorithm = "BFS"
                                currentStepIndex = 0
                                isPlaying = true
                                logEntries = emptyList() // Clear log on new algorithm start
                            }) {
                                Text("BFS")
                            }
                            Button(onClick = { 
                                currentAlgorithm = "DFS"
                                currentStepIndex = 0
                                isPlaying = true
                                logEntries = emptyList() // Clear log on new algorithm start
                            }) {
                                Text("DFS")
                            }
                            Button(onClick = { 
                                currentAlgorithm = "Shortest Path"
                                currentStepIndex = 0
                                isPlaying = true
                                logEntries = emptyList() // Clear log on new algorithm start
                            }) {
                                Text("Shortest Path")
                            }
                            Button(onClick = { 
                                currentAlgorithm = "Spanning Tree"
                                currentStepIndex = 0
                                isPlaying = true
                                logEntries = emptyList() // Clear log on new algorithm start
                            }) {
                                Text("Spanning Tree")
                            }
                            Button(onClick = { 
                                currentAlgorithm = "Maximum Flow"
                                currentStepIndex = 0
                                isPlaying = true
                                logEntries = emptyList() // Clear log on new algorithm start
                            }) {
                                Text("Maximum Flow")
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.SpaceAround) {
                            Button(onClick = { isPlaying = !isPlaying }) {
                                Text(if (isPlaying) "Pause" else "Start")
                            }
                            Button(onClick = { 
                                currentStepIndex = 0
                                isPlaying = false
                                highlightedNodes = emptySet()
                                highlightedEdges = emptySet()
                                explanation = ""
                                distances = emptyMap()
                                logEntries = emptyList() // Clear log on reset
                                startNode = null
                                endNode = null
                            }) {
                                Text("Reset")
                            }
                            Button(onClick = { 
                                if (currentAlgorithm != null) {
                                    val currentSteps = when (currentAlgorithm) {
                                        "BFS" -> bfsSteps
                                        "DFS" -> dfsSteps
                                        "Shortest Path" -> shortestPathSteps
                                        "Spanning Tree" -> spanningTreeSteps
                                        "Maximum Flow" -> maxFlowSteps
                                        else -> emptyList()
                                    }
                                    if (currentStepIndex > 0) {
                                        currentStepIndex--
                                        // Update UI for previous step
                                        when (currentAlgorithm) {
                                            "BFS" -> {
                                                val (nodes, exp) = bfsSteps[currentStepIndex]
                                                highlightedNodes = nodes.toSet()
                                                explanation = exp
                                            }
                                            "DFS" -> {
                                                val (nodes, exp) = dfsSteps[currentStepIndex]
                                                highlightedNodes = nodes.toSet()
                                                explanation = exp
                                            }
                                            "Shortest Path" -> {
                                                val (dist, node, exp) = shortestPathSteps[currentStepIndex]
                                                distances = dist
                                                highlightedNodes = setOf(node)
                                                explanation = exp
                                            }
                                            "Spanning Tree" -> {
                                                val (edges, exp) = spanningTreeSteps[currentStepIndex]
                                                highlightedEdges = edges
                                                explanation = exp
                                            }
                                            "Maximum Flow" -> {
                                                val (resGraph, path, exp) = maxFlowSteps[currentStepIndex]
                                                highlightedEdges = path.toSet()
                                                explanation = exp
                                            }
                                        }
                                        logEntries = logEntries.dropLast(1) // Remove last log entry
                                    }
                                }
                            }) {
                                Text("Previous")
                            }
                            Button(onClick = { 
                                if (currentAlgorithm != null) {
                                    val currentSteps = when (currentAlgorithm) {
                                        "BFS" -> bfsSteps
                                        "DFS" -> dfsSteps
                                        "Shortest Path" -> shortestPathSteps
                                        "Spanning Tree" -> spanningTreeSteps
                                        "Maximum Flow" -> maxFlowSteps
                                        else -> emptyList()
                                    }
                                    if (currentStepIndex < currentSteps.size - 1) {
                                        currentStepIndex++
                                        // Update UI for next step
                                        when (currentAlgorithm) {
                                            "BFS" -> {
                                                val (nodes, exp) = bfsSteps[currentStepIndex]
                                                highlightedNodes = nodes.toSet()
                                                explanation = exp
                                            }
                                            "DFS" -> {
                                                val (nodes, exp) = dfsSteps[currentStepIndex]
                                                highlightedNodes = nodes.toSet()
                                                explanation = exp
                                            }
                                            "Shortest Path" -> {
                                                val (dist, node, exp) = shortestPathSteps[currentStepIndex]
                                                distances = dist
                                                highlightedNodes = setOf(node)
                                                explanation = exp
                                            }
                                            "Spanning Tree" -> {
                                                val (edges, exp) = spanningTreeSteps[currentStepIndex]
                                                highlightedEdges = edges
                                                explanation = exp
                                            }
                                            "Maximum Flow" -> {
                                                val (resGraph, path, exp) = maxFlowSteps[currentStepIndex]
                                                highlightedEdges = path.toSet()
                                                explanation = exp
                                            }
                                        }
                                        logEntries = logEntries + explanation // Add explanation to log
                                    }
                                }
                            }) {
                                Text("Next")
                            }
                        }
                        Slider(
                            value = animationSpeed,
                            onValueChange = { animationSpeed = it },
                            valueRange = 100f..2000f,
                            steps = 19,
                            modifier = Modifier.fillMaxWidth().padding(16.dp)
                        )
                        Text("Animation Speed: ${animationSpeed.toInt()}ms", modifier = Modifier.align(Alignment.CenterHorizontally))
                    }
                    LazyColumn(modifier = Modifier.weight(0.3f).fillMaxSize().border(1.dp, Color.Gray).padding(8.dp)) {
                        item {
                            Text("Log:", style = MaterialTheme.typography.h6)
                        }
                        items(logEntries) {
                            Text(it)
                        }
                    }
                }
            }
        }
    }
}