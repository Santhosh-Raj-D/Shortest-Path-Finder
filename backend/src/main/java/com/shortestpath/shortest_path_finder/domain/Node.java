/* 
Node.java
│
├── Store node identity
│       └── private final String id
│
├── Validate node identity
│       └── constructor
│
├── Allow reading identity
│       └── getId()
│
├── Prevent identity changes
│       └── no setter
│
├── Define logical equality
│       └── equals() based on id
│
├── Support HashMap/HashSet correctly
│       └── hashCode() based on id
│
└── Make debugging readable
        └── toString() returns id

Node("A")
   │
   ├── id = "A"
   ├── Immutable
   ├── Cannot be null or blank
   ├── Node("A") equals Node("A")
   ├── Works correctly as a HashMap key
   └── Prints as "A"
*/

package com.shortestpath.shortest_path_finder.domain;

import java.util.Objects; // Import the Objects class for utility methods

public final class Node {
    
    private final String id; // Unique identifier for the node

    public Node(String id) { // Constructor to initialize 
        this.id = id;       // the node with an ID

        // Check if the ID is null or blankBruceStarkoo7
        
        if (id == null || id.isBlank()) { 
            // Throw an exception if it is
            throw new IllegalArgumentException("Node ID cannot be null or empty"); 
        }
    }

    public String getId() { // Getter method for the node ID
        return id;          // Return the node ID
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) { // Check if the current object is the same as the passed object
            return true;   // If yes, return true
        }

        if(!(obj instanceof Node)) { // Check if the passed object is an instance of Node
            return false; // If not, return false
        }

        Node node = (Node) obj; // Cast the object to Node
        return this.id.equals(node.id); // Compare the IDs of both nodes
    }

    @Override
    public int hashCode() { // Override the hashCode method
        return Objects.hashCode(id); // Return the hash code of the node ID
    }

    @Override
    public String toString() { // Override the toString method
        return id; // Return the node ID as its string representation
    }

}
