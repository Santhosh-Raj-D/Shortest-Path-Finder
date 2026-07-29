/*
Edge
│
├── Reject null source
├── Reject null target
├── Reject NaN
├── Reject Infinity
└── Allow negative weights
        │
        ▼
Algorithm decides whether negative weights are supported

Node
 │
 │ source
 ▼
Edge ──────────→ target Node
 │
 └── weight
*/



package com.shortestpath.shortest_path_finder.domain;

public final class Edge {
    
    private final Node source; // The source node of the edge
    private final Node destination; // The destination node of the edge
    private final double weight; // The weight of the edge

    public Edge(Node source, Node destination, double weight) { // Constructor to initialize the edge
        this.source = source; // Set the source node
        this.destination = destination; // Set the destination node
        this.weight = weight; // Set the weight of the edge

        // Check if the source or destination nodes are null
        if (source == null || destination == null) { 
            // Throw an exception if either is null
            throw new IllegalArgumentException("Source and destination nodes cannot be null"); 
        }

        // Check if the weight is NaN or infinite
        if (Double.isNaN(weight) || Double.isInfinite(weight)) {
            throw new IllegalArgumentException("Edge weight must be a valid finite number");
        }
    }

    public Edge(Node source, Node destination) { // Overloaded constructor with default weight of 1.0
        this(source, destination, 1.0); // Call the main constructor with default weight
    }

    public Node getSource() { // Getter method for the source node
        return source; // Return the source node
    }

    public Node getDestination() { // Getter method for the destination node
        return destination; // Return the destination node
    }

    public double getWeight() { // Getter method for the edge weight
        return weight; // Return the edge weight
    }

    @Override
    public String toString() { // Override the toString method
        return source + " -> " + destination + " (weight: " + weight + ")"; // Return a string representation of the edge
    }

}
