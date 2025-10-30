
package com.mygraph.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import com.mygraph.core.Graph
import com.mygraph.core.Node
import com.mygraph.core.Edge

@Composable
fun GraphView(graph: Graph, highlightedNodes: Set<Node>, highlightedEdges: Set<Edge>, distances: Map<Node, Double>, nodePositions: Map<Node, Offset>, modifier: Modifier = Modifier, startNode: Node? = null, endNode: Node? = null) {
    val animatedEdgeColors = graph.edges.associateWith { edge ->
        animateColorAsState(
            targetValue = if (highlightedEdges.contains(edge)) Color.Red else Color.Black,
            animationSpec = tween(durationMillis = 500)
        )
    }

    val animatedNodeColors = graph.nodes.associateWith { node ->
        animateColorAsState(
            targetValue = when (node) {
                startNode -> Color.Green
                endNode -> Color.Magenta
                in highlightedNodes -> Color.Red
                else -> Color.Blue
            },
            animationSpec = tween(durationMillis = 500)
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) { 
        graph.edges.forEach { edge ->
            val startOffset = nodePositions[edge.source] ?: Offset.Zero
            val endOffset = nodePositions[edge.destination] ?: Offset.Zero
            drawLine(
                color = animatedEdgeColors[edge]?.value ?: Color.Black,
                start = startOffset,
                end = endOffset,
                strokeWidth = 2f
            )
        }

        graph.nodes.forEach { node ->
            val center = nodePositions[node] ?: Offset.Zero
            drawCircle(
                color = animatedNodeColors[node]?.value ?: Color.Blue,
                radius = 20f,
                center = center
            )
            drawIntoCanvas { canvas ->
                val paint = org.jetbrains.skia.Paint().apply {
                    this.color = org.jetbrains.skia.Color.makeARGB(255, 0, 0, 0)
                    isAntiAlias = true
                }
                canvas.nativeCanvas.drawString(
                    node.label,
                    center.x - 5f,
                    center.y + 5f,
                    org.jetbrains.skia.Font(null, 16f),
                    paint
                )
                val distance = distances[node]
                if (distance != null && distance != Double.MAX_VALUE) {
                    canvas.nativeCanvas.drawString(
                        String.format("%.1f", distance),
                        center.x - 15f,
                        center.y - 25f,
                        org.jetbrains.skia.Font(null, 14f),
                        paint
                    )
                }
            }
        }
    }
}
