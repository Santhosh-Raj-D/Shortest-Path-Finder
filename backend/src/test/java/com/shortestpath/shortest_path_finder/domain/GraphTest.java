/*
GraphTest.java
│
├── addNode_nodeAppearsInGetNodes()
│      └── addNode() actually adds the node
│
├── removeNode_nodeDisappearsFromGetNodes()
│      └── removeNode() removes the node
│
├── addEdgeAndRemoveEdge_edgeIsRemoved()
│      └── Adds and removes an edge
│      └── Compares source, destination, and weight
│
├── getEdges_undirectedGraph_deduplicatesEdges()
│      └── A → B and B → A are internally stored
│      └── getEdges() returns only 1 logical edge
│
├── removeNode_removesConnectedEdges()
│      └── Removes the node
│      └── Removes connected edges
│      └── Prevents dangling edge references
│
└── addEdge_autoCreatesMissingNodes()
       └── addEdge() automatically creates both nodes
*/



package com.shortestpath.shortest_path_finder.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GraphTest {

    @Test
    void addNode_nodeAppearsInGetNodes() {
        // Arrange
        Graph graph = new Graph(false);
        Node node = new Node("A");

        // Act
        graph.addNode(node);

        // Assert
        assertTrue(graph.getNodes().contains(node));
    }

    @Test
    void removeNode_nodeDisappearsFromGetNodes() {
        // Arrange
        Graph graph = new Graph(false);
        Node node = new Node("A");

        graph.addNode(node);

        // Act
        graph.removeNode(node);

        // Assert
        assertFalse(graph.getNodes().contains(node));
    }

    @Test
    void addEdgeAndRemoveEdge_edgeIsRemoved() {
        // Arrange
        Graph graph = new Graph(false);
        Node source = new Node("A");
        Node destination = new Node("B");

        // Act
        graph.addEdge(source, destination, 5.0);

        // Confirm edge was added
        List<Edge> sourceNeighbors = graph.getNeighbors(source);

        assertTrue(
                sourceNeighbors.stream()
                        .anyMatch(edge ->
                                edge.getSource().equals(source)
                                        && edge.getDestination().equals(destination)
                                        && edge.getWeight() == 5.0
                        )
        );

        // Remove edge
        graph.removeEdge(source, destination);

        // Assert
        sourceNeighbors = graph.getNeighbors(source);

        assertFalse(
                sourceNeighbors.stream()
                        .anyMatch(edge ->
                                edge.getSource().equals(source)
                                        && edge.getDestination().equals(destination)
                        )
        );
    }

    @Test
    void getEdges_undirectedGraph_deduplicatesEdges() {
        // Arrange
        Graph graph = new Graph(false);
        Node source = new Node("A");
        Node destination = new Node("B");

        // Act
        graph.addEdge(source, destination, 5.0);

        // Assert
        assertEquals(1, graph.getEdges().size());
    }

    @Test
    void removeNode_removesConnectedEdges() {
        // Arrange
        Graph graph = new Graph(false);
        Node nodeA = new Node("A");
        Node nodeB = new Node("B");

        graph.addEdge(nodeA, nodeB, 5.0);

        // Confirm connection exists
        assertFalse(graph.getNeighbors(nodeB).isEmpty());

        // Act
        graph.removeNode(nodeA);

        // Assert
        assertFalse(graph.containsNode(nodeA));
        assertTrue(graph.containsNode(nodeB));

        // The remaining node should have no dangling edge
        assertTrue(graph.getNeighbors(nodeB).isEmpty());
    }

    @Test
    void addEdge_autoCreatesMissingNodes() {
        // Arrange
        Graph graph = new Graph(false);
        Node source = new Node("A");
        Node destination = new Node("B");

        // Act
        graph.addEdge(source, destination);

        // Assert
        assertTrue(graph.getNodes().contains(source));
        assertTrue(graph.getNodes().contains(destination));
    }
}