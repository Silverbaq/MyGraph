# MyGraph: A Graph Algorithm Visualizer in Kotlin with Compose

MyGraph is an interactive desktop application built with Kotlin and Compose that visualizes various graph algorithms step-by-step. It provides a clear and animated representation of how these algorithms work, along with explanations for each stage.

## Screenshot

Here's a screenshot of the MyGraph application in action:

![MyGraph Application Screenshot](docs/app_screenshot.png)

## Features

- **Core Graph Data Structures**: Implements fundamental graph components like Nodes and Edges.
- **Algorithm Visualizations**: Step-by-step animated visualizations for:
    - Breadth-First Search (BFS)
    - Depth-First Search (DFS)
    - Shortest Path (Dijkstra's Algorithm)
    - Minimum Spanning Tree (Prim's Algorithm)
    - Maximum Flow (Edmonds-Karp Algorithm)
- **Interactive Controls**: 
    - Start/Pause/Reset algorithm execution.
    - Navigate through steps (Previous/Next).
    - Adjust animation speed using a slider.
- **Visual Log**: A visible log of explanations for each step of the algorithm.
- **Modern GUI**: Built with Compose for a modern look and feel, featuring smooth animations for node and edge highlighting.
- **Dynamic Graph Generation**: Generates a sample graph with randomized node positions to demonstrate algorithm behavior on various layouts.

## Getting Started

To run the MyGraph application, you need to have Java Development Kit (JDK) 11 or higher installed on your system.

### Build and Run

1.  **Clone the repository** (if you haven't already):
    ```bash
    git clone https://github.com/your-username/MyGraph.git
    cd MyGraph
    ```
2.  **Run the application** using Gradle:
    ```bash
    ./gradlew run
    ```

This command will compile the application and launch the desktop GUI.

## Usage

Once the application is running, you will see a graph displayed on the left side of the window and a log panel on the right. Below the graph, there are control buttons and an animation speed slider.

-   **Algorithm Buttons (BFS, DFS, Shortest Path, Spanning Tree, Maximum Flow)**: Click any of these buttons to start the visualization of the respective algorithm. The graph will reset, and the algorithm will begin animating from the first step.
-   **Start/Pause Button**: Toggles the automatic step-by-step animation.
-   **Reset Button**: Resets the current algorithm visualization, clearing highlights and the log.
-   **Previous/Next Buttons**: Manually navigate through the algorithm steps.
-   **Animation Speed Slider**: Adjusts the delay between each animation step.
