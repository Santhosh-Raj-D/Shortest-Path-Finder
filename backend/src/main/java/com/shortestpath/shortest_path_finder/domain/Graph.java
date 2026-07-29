/*
Graph.java
│
│  Represents the entire graph
│
├── Stores Nodes
│     │
│     ├── Node A
│     ├── Node B
│     └── Node C
│
├── Stores Connections (Edges)
│     │
│     ├── A → B (weight: 5)
│     ├── A → C (weight: 2)
│     └── B → C (weight: 3)
│
├── Knows Graph Type
│     │
│     ├── Directed Graph
│     │      A → B
│     │      B does NOT automatically connect to A
│     │
│     └── Undirected Graph
│            A ↔ B
│            A connects to B
│            B connects to A
│
├── addNode()
│     └── Adds a Node to the Graph
│
├── removeNode()
│     ├── Removes the Node
│     └── Removes all Edges connected to that Node
│
├── addEdge()
│     ├── Connects Source → Destination
│     ├── Stores Weight
│     └── Automatically adds missing Nodes
│
├── removeEdge()
│     └── Removes the connection between two Nodes
│
├── getNeighbors()
│     └── Returns all Nodes/Edges connected from a Node
│
├── getNodes()
│     └── Returns all Nodes in the Graph
│
├── getEdges()
│     └── Returns all logical Edges in the Graph
│           └── Avoids duplicate A → B / B → A
│              in an Undirected Graph
│
├── containsNode()
│     └── Checks whether a Node exists
│
├── isDirected()
│     └── Checks whether Graph is Directed
│
└── getNodeCount()
      └── Returns total number of Nodes
*/


package com.shortestpath.shortest_path_finder.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class Graph {

    private final Map<Node, List<Edge>> adjacencyList;
    private final boolean directed;

    public Graph(boolean directed) {
        this.directed = directed;
        this.adjacencyList = new HashMap<>();
    }

    public void addNode(Node node) {
        if (node == null) {
            throw new IllegalArgumentException("Node cannot be null");
        }

        adjacencyList.putIfAbsent(node, new ArrayList<>());
    }

    public void removeNode(Node node) {
        if (node == null || !adjacencyList.containsKey(node)) {
            return;
        }

        // Remove the node itself from the graph
        adjacencyList.remove(node);

        // Remove all edges that reference the removed node
        // as either source or destination
        for (List<Edge> edges : adjacencyList.values()) {
            edges.removeIf(edge ->
                    edge.getSource().equals(node)
                            || edge.getDestination().equals(node)
            );
        }
    }

    public void addEdge(Node source, Node destination, double weight) {
        if (source == null) {
            throw new IllegalArgumentException("Source node cannot be null");
        }

        if (destination == null) {
            throw new IllegalArgumentException("Destination node cannot be null");
        }

        // Automatically add nodes if they don't already exist
        addNode(source);
        addNode(destination);

        // Add the forward edge
        Edge edge = new Edge(source, destination, weight);
        adjacencyList.get(source).add(edge);

        // For an undirected graph, add the reverse edge
        if (!directed) {
            Edge reverseEdge = new Edge(destination, source, weight);
            adjacencyList.get(destination).add(reverseEdge);
        }
    }

    public void addEdge(Node source, Node destination) {
        addEdge(source, destination, 1.0);
    }

    public void removeEdge(Node source, Node destination) {
        if (source == null
                || destination == null
                || !adjacencyList.containsKey(source)
                || !adjacencyList.containsKey(destination)) {
            return;
        }

        // Remove source -> destination
        adjacencyList.get(source).removeIf(edge ->
                edge.getDestination().equals(destination)
        );

        // For an undirected graph, also remove destination -> source
        if (!directed) {
            adjacencyList.get(destination).removeIf(edge ->
                    edge.getDestination().equals(source)
            );
        }
    }

    public List<Edge> getNeighbors(Node node) {
        if (node == null || !adjacencyList.containsKey(node)) {
            return Collections.emptyList();
        }

        return Collections.unmodifiableList(adjacencyList.get(node));
    }

    public Set<Node> getNodes() {
        return Collections.unmodifiableSet(adjacencyList.keySet());
    }

    public List<Edge> getEdges() {
        List<Edge> edges = new ArrayList<>();
        Set<String> emittedKeys = new HashSet<>();

        for (List<Edge> nodeEdges : adjacencyList.values()) {
            for (Edge edge : nodeEdges) {

                if (directed) {
                    // Every edge is a distinct logical edge
                    edges.add(edge);
                } else {
                    // For undirected graphs:
                    // A -> B and B -> A represent the same connection.
                    String sourceId = edge.getSource().getId();
                    String destinationId = edge.getDestination().getId();

                    String firstId;
                    String secondId;

                    if (sourceId.compareTo(destinationId) < 0) {
                        firstId = sourceId;
                        secondId = destinationId;
                    } else {
                        firstId = destinationId;
                        secondId = sourceId;
                    }

                    String canonicalKey = firstId + "->" + secondId;

                    if (emittedKeys.add(canonicalKey)) {
                        edges.add(edge);
                    }
                }
            }
        }

        return Collections.unmodifiableList(edges);
    }

    public boolean containsNode(Node node) {
        return node != null && adjacencyList.containsKey(node);
    }

    public boolean isDirected() {
        return directed;
    }

    public int getNodeCount() {
        return adjacencyList.size();
    }
}