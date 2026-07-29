package com.shortestpath.shortest_path_finder.persistence;

import com.shortestpath.shortest_path_finder.domain.Edge;
import com.shortestpath.shortest_path_finder.domain.Graph;
import com.shortestpath.shortest_path_finder.domain.Node;
import com.shortestpath.shortest_path_finder.persistence.entity.GraphEntity;
import com.shortestpath.shortest_path_finder.persistence.mapper.GraphMapper;
import com.shortestpath.shortest_path_finder.persistence.repository.GraphRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import jakarta.transaction.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class GraphRepositoryIntegrationTest {

    @Autowired
    private GraphRepository graphRepository;

    @Autowired
    private GraphMapper graphMapper;

    @Test
    void shouldSaveAndReloadGraphThroughRealDatabase() {

        /*
         * Arrange
         *
         * Build a small domain graph.
         */
        Graph graph = new Graph(true);

        Node nodeA = new Node("A");
        Node nodeB = new Node("B");

        graph.addNode(nodeA);
        graph.addNode(nodeB);
        graph.addEdge(nodeA, nodeB, 7.5);

        /*
         * Convert the domain graph into a JPA entity.
         */
        GraphEntity entity = graphMapper.toEntity(graph);

        /*
         * Persist the graph.
         */
        GraphEntity saved = graphRepository.save(entity);

        /*
         * Force Hibernate to execute the INSERT statements
         * immediately so generated IDs are assigned.
         */
        graphRepository.flush();

        /*
         * Reload the graph from the real database.
         */
        GraphEntity reloaded =
                graphRepository.findById(saved.getId())
                        .orElseThrow();

        /*
         * Convert back into the domain model.
         */
        Graph restoredGraph = graphMapper.toDomain(reloaded);

        /*
         * Assert
         */

        // Graph properties
        assertTrue(restoredGraph.isDirected());
        assertEquals(2, restoredGraph.getNodeCount());

        // Nodes
        assertTrue(restoredGraph.containsNode(new Node("A")));
        assertTrue(restoredGraph.containsNode(new Node("B")));

        // Edge
        Edge restoredEdge = restoredGraph.getEdges()
                .stream()
                .filter(edge ->
                        edge.getSource().equals(new Node("A"))
                                && edge.getDestination().equals(new Node("B")))
                .findFirst()
                .orElseThrow(() ->
                        new AssertionError("Expected edge A -> B was not found."));

        assertEquals(7.5, restoredEdge.getWeight());
    }
}