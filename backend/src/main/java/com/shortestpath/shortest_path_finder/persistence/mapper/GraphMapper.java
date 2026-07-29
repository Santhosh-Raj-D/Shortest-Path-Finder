package com.shortestpath.shortest_path_finder.persistence.mapper;

import com.shortestpath.shortest_path_finder.domain.Edge;
import com.shortestpath.shortest_path_finder.domain.Graph;
import com.shortestpath.shortest_path_finder.domain.Node;
import com.shortestpath.shortest_path_finder.persistence.entity.EdgeEntity;
import com.shortestpath.shortest_path_finder.persistence.entity.GraphEntity;
import com.shortestpath.shortest_path_finder.persistence.entity.NodeEntity;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Converts between the domain model and the persistence model.
 *
 * Domain Model:
 *     Graph
 *     Node
 *     Edge
 *
 * Persistence Model:
 *     GraphEntity
 *     NodeEntity
 *     EdgeEntity
 *
 * The domain model is used by the application's business logic.
 * The persistence model is used by JPA/Hibernate to store data
 * in the database.
 */
@Component
public class GraphMapper {

    /**
     * Converts a domain Graph into a GraphEntity.
     *
     * This method is used when saving a graph to the database.
     *
     * Graph
     *      │
     *      ▼
     * GraphEntity
     */
    public GraphEntity toEntity(Graph graph) {

        if (graph == null) {
            throw new IllegalArgumentException("Graph cannot be null");
        }

        // Create the persistence object.
        GraphEntity graphEntity = new GraphEntity();

        // Copy simple fields.
        graphEntity.setDirected(graph.isDirected());

        /*
         * Maps each domain Node to its corresponding NodeEntity.
         */
        Map<Node, NodeEntity> nodeMapping = new HashMap<>();

        // Convert all domain nodes into NodeEntity objects.
        for (Node node : graph.getNodes()) {

            NodeEntity nodeEntity = new NodeEntity(node.getId());

            graphEntity.addNode(nodeEntity);

            nodeMapping.put(node, nodeEntity);
        }

        // Convert all domain edges into EdgeEntity objects.
        for (Edge edge : graph.getEdges()) {

            NodeEntity sourceEntity =
                    nodeMapping.get(edge.getSource());

            NodeEntity destinationEntity =
                    nodeMapping.get(edge.getDestination());

            /*
             * Defensive check.
             *
             * Every edge should reference nodes that actually
             * exist in the graph.
             */
            if (sourceEntity == null || destinationEntity == null) {
                throw new IllegalStateException(
                        "Edge references a node that does not exist in the graph."
                );
            }

            EdgeEntity edgeEntity =
                    new EdgeEntity(
                            sourceEntity,
                            destinationEntity,
                            edge.getWeight()
                    );

            graphEntity.addEdge(edgeEntity);
        }

        return graphEntity;
    }

    /**
     * Converts a GraphEntity into a domain Graph.
     *
     * Used when reading a graph from the database.
     *
     * GraphEntity
     *       │
     *       ▼
     * Graph
     */
    public Graph toDomain(GraphEntity entity) {

        if (entity == null) {
            throw new IllegalArgumentException("GraphEntity cannot be null");
        }

        // Create the domain graph.
        Graph graph = new Graph(entity.isDirected());

        /*
         * Maps each NodeEntity object to its corresponding
         * domain Node.
         *
         * We deliberately use NodeEntity as the key instead
         * of nodeEntity.getId() because IDs are null until
         * persisted by the database.
         */
        Map<NodeEntity, Node> nodeMapping = new HashMap<>();

        // Convert NodeEntity objects into domain Nodes.
        for (NodeEntity nodeEntity : entity.getNodes()) {

            Node node = new Node(nodeEntity.getLabel());

            graph.addNode(node);

            nodeMapping.put(nodeEntity, node);
        }

        // Convert EdgeEntity objects into domain Edges.
        for (EdgeEntity edgeEntity : entity.getEdges()) {

            Node source =
                    nodeMapping.get(edgeEntity.getSource());

            Node destination =
                    nodeMapping.get(edgeEntity.getDestination());

            /*
             * Defensive check.
             *
             * Every EdgeEntity should reference NodeEntity
             * objects that belong to this graph.
             */
            if (source == null || destination == null) {
                throw new IllegalStateException(
                        "EdgeEntity references a NodeEntity that does not exist in the graph."
                );
            }

            /*
             * Graph.addEdge() automatically handles
             * reverse-edge creation for undirected graphs.
             */
            graph.addEdge(
                    source,
                    destination,
                    edgeEntity.getWeight()
            );
        }

        return graph;
    }
}