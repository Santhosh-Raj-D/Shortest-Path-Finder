package com.shortestpath.shortest_path_finder.persistence;

import com.shortestpath.shortest_path_finder.domain.Edge;
import com.shortestpath.shortest_path_finder.domain.Graph;
import com.shortestpath.shortest_path_finder.domain.Node;
import com.shortestpath.shortest_path_finder.persistence.entity.EdgeEntity;
import com.shortestpath.shortest_path_finder.persistence.entity.GraphEntity;
import com.shortestpath.shortest_path_finder.persistence.entity.NodeEntity;
import com.shortestpath.shortest_path_finder.persistence.mapper.GraphMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import static org.junit.jupiter.api.Assertions.*;

class GraphMapperTest {

    private GraphMapper graphMapper;

    @BeforeEach
    void setUp() {
        graphMapper = new GraphMapper();
    }

    @Test
    void testDirectedGraphRoundTrip() {

        Graph graph = new Graph(true);

        Node nodeA = new Node("A");
        Node nodeB = new Node("B");

        graph.addNode(nodeA);
        graph.addNode(nodeB);
        graph.addEdge(nodeA, nodeB, 5.0);

        GraphEntity entity = graphMapper.toEntity(graph);
        Graph restoredGraph = graphMapper.toDomain(entity);

        assertTrue(restoredGraph.isDirected());
        assertEquals(2, restoredGraph.getNodeCount());
        assertEquals(1, restoredGraph.getEdges().size());
      
        Edge restoredEdge = restoredGraph.getEdges().stream()
        .filter(edge ->
                edge.getSource().getId().equals("A")
                        && edge.getDestination().getId().equals("B")
        )
        .findFirst()
        .orElseThrow(() -> new AssertionError("Expected edge A -> B not found"));

        assertEquals(5.0, restoredEdge.getWeight());
    }

    @Test
    void testUndirectedGraphRoundTripWithoutDuplication() {

        Graph graph = new Graph(false);

        Node nodeA = new Node("A");
        Node nodeB = new Node("B");

        graph.addNode(nodeA);
        graph.addNode(nodeB);
        graph.addEdge(nodeA, nodeB, 10.0);

        GraphEntity entity = graphMapper.toEntity(graph);

        /*
         * Graph.getEdges() already returns logical edges,
         * so only one EdgeEntity should be created.
         */
        assertEquals(1, entity.getEdges().size());

        Graph restoredGraph = graphMapper.toDomain(entity);

        assertFalse(restoredGraph.isDirected());
        assertEquals(2, restoredGraph.getNodeCount());
        assertEquals(1, restoredGraph.getEdges().size());

        Edge restoredEdge = restoredGraph.getEdges().stream()
        .filter(edge ->
                edge.getSource().getId().equals("A")
                        && edge.getDestination().getId().equals("B")
        )
        .findFirst()
        .orElseThrow(() -> new AssertionError("Expected edge A -> B not found"));

        assertEquals(10.0, restoredEdge.getWeight());
    }

    @Test
    void testNodeLabelsPreserved() {

        Graph graph = new Graph(true);

        Node nodeA = new Node("A");
        Node nodeB = new Node("B");
        Node nodeC = new Node("C");

        graph.addNode(nodeA);
        graph.addNode(nodeB);
        graph.addNode(nodeC);

        GraphEntity entity = graphMapper.toEntity(graph);

        assertEquals(3, entity.getNodes().size());

        boolean foundA = false;
        boolean foundB = false;
        boolean foundC = false;

        for (NodeEntity nodeEntity : entity.getNodes()) {

            switch (nodeEntity.getLabel()) {

                case "A":
                    foundA = true;
                    break;

                case "B":
                    foundB = true;
                    break;

                case "C":
                    foundC = true;
                    break;
            }
        }

        assertTrue(foundA);
        assertTrue(foundB);
        assertTrue(foundC);
    }

    @Test
    void testEdgeWeightPreserved() {

        Graph graph = new Graph(true);

        Node nodeA = new Node("A");
        Node nodeB = new Node("B");

        graph.addEdge(nodeA, nodeB, 42.5);

        GraphEntity entity = graphMapper.toEntity(graph);

        assertEquals(1, entity.getEdges().size());

        EdgeEntity edgeEntity = entity.getEdges().get(0);

        assertEquals(42.5, edgeEntity.getWeight());
    }

    @Test
    void testDirectednessPreserved() {

        Graph directedGraph = new Graph(true);
        GraphEntity directedEntity = graphMapper.toEntity(directedGraph);

        assertTrue(directedEntity.isDirected());

        Graph undirectedGraph = new Graph(false);
        GraphEntity undirectedEntity = graphMapper.toEntity(undirectedGraph);

        assertFalse(undirectedEntity.isDirected());
    }
}