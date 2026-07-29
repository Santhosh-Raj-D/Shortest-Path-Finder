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
 * GraphMapper is responsible for converting between the
 * Domain Model and the Persistence Model.
 *
 * ===========================================================
 * DOMAIN MODEL (Business Logic)
 * ===========================================================
 *
 * Graph
 * Node
 * Edge
 *
 * These classes are completely independent of Spring,
 * Hibernate, or any database technology.
 *
 *
 * ===========================================================
 * PERSISTENCE MODEL (Database)
 * ===========================================================
 *
 * GraphEntity
 * NodeEntity
 * EdgeEntity
 *
 * These classes are managed by Hibernate/JPA and are stored
 * inside the MySQL database.
 *
 *
 * ===========================================================
 * Why do we need this mapper?
 * ===========================================================
 *
 * The service layer should never directly expose JPA entities.
 *
 * Instead:
 *
 * Domain Graph
 *        │
 *        ▼
 * GraphMapper
 *        │
 *        ▼
 * GraphEntity
 *
 * and vice versa.
 *
 * This keeps the business layer completely independent from
 * database concerns.
 */
@Component
public class GraphMapper {

    /**
     * Converts a Domain Graph into a brand-new GraphEntity.
     *
     * This method is used when creating a graph for the
     * very first time.
     *
     * Instead of duplicating all the conversion logic here,
     * we simply create an empty GraphEntity and delegate the
     * work to updateEntity().
     *
     * This follows the DRY (Don't Repeat Yourself) principle.
     *
     * Flow:
     *
     * Domain Graph
     *        │
     *        ▼
     * new GraphEntity()
     *        │
     *        ▼
     * updateEntity(...)
     *        │
     *        ▼
     * Fully populated GraphEntity
     *
     * @param graph Domain graph
     * @return GraphEntity ready to be persisted
     */
    public GraphEntity toEntity(Graph graph) {

        if (graph == null) {
            throw new IllegalArgumentException("Graph cannot be null.");
        }

        return updateEntity(new GraphEntity(), graph);
    }

    /**
     * Updates an existing GraphEntity so that it exactly
     * represents the supplied Domain Graph.
     *
     * This method is primarily used when editing an existing
     * graph (adding/removing nodes or edges).
     *
     * Why not simply create a new GraphEntity?
     *
     * Because the existing GraphEntity already has a database ID.
     *
     * Creating a brand-new GraphEntity would cause Hibernate
     * to INSERT a completely new graph instead of updating the
     * existing one.
     *
     * Therefore we modify the SAME managed entity instance.
     *
     *
     * ==========================================================
     * Why clear() instead of setNodes(newList)?
     * ==========================================================
     *
     * GraphEntity uses:
     *
     * orphanRemoval = true
     *
     * Hibernate tracks changes to the ORIGINAL managed
     * collection.
     *
     * Therefore:
     *
     * graphEntity.getNodes().clear();
     *
     * is GOOD.
     *
     * graphEntity.setNodes(new ArrayList<>());
     *
     * is BAD because Hibernate loses track of which objects
     * were removed.
     *
     * The same reasoning applies to the edges collection.
     *
     *
     * ==========================================================
     * Overall algorithm
     * ==========================================================
     *
     * 1. Copy primitive/simple fields.
     *
     * 2. Clear existing nodes/edges.
     *
     * 3. Create NodeEntity objects.
     *
     * 4. Build a mapping:
     *
     *      Domain Node
     *             │
     *             ▼
     *      Corresponding NodeEntity
     *
     * 5. Use that mapping to build EdgeEntity objects.
     *
     * 6. Return the updated GraphEntity.
     *
     * @param graphEntity Existing managed entity
     * @param graph Domain graph
     * @return Updated GraphEntity
     */
    public GraphEntity updateEntity(GraphEntity graphEntity, Graph graph) {

        if (graphEntity == null) {
            throw new IllegalArgumentException("GraphEntity cannot be null.");
        }

        if (graph == null) {
            throw new IllegalArgumentException("Graph cannot be null.");
        }

        /*
         * Copy simple properties.
         */
        graphEntity.setDirected(graph.isDirected());

        /*
         * Remove all existing child entities.
         *
         * Hibernate will detect these removals because
         * orphanRemoval = true.
         */
        graphEntity.getNodes().clear();
        graphEntity.getEdges().clear();

        /*
         * Maps each Domain Node to its corresponding
         * NodeEntity.
         *
         * Later, when creating EdgeEntity objects,
         * we can quickly determine which NodeEntity
         * belongs to a given Domain Node.
         *
         * Example:
         *
         * Domain Node("A")
         *          │
         *          ▼
         * NodeEntity(label="A")
         */
        Map<Node, NodeEntity> nodeMapping = new HashMap<>();

        /*
         * ======================================================
         * STEP 1
         * Convert all domain nodes into NodeEntity objects.
         * ======================================================
         */
        for (Node node : graph.getNodes()) {

            NodeEntity nodeEntity = new NodeEntity(node.getId());

            /*
             * IMPORTANT:
             *
             * We use GraphEntity.addNode(...)
             * instead of graphEntity.getNodes().add(...)
             *
             * Why?
             *
             * addNode() performs TWO operations:
             *
             * 1. Adds the node to the collection.
             *
             * 2. Sets:
             *
             * nodeEntity.setGraph(graphEntity)
             *
             * keeping both sides of the JPA relationship
             * synchronized.
             */
            graphEntity.addNode(nodeEntity);

            nodeMapping.put(node, nodeEntity);
        }

        /*
         * ======================================================
         * STEP 2
         * Convert all domain edges into EdgeEntity objects.
         * ======================================================
         */
        for (Edge edge : graph.getEdges()) {

            NodeEntity sourceEntity =
                    nodeMapping.get(edge.getSource());

            NodeEntity destinationEntity =
                    nodeMapping.get(edge.getDestination());

            /*
             * Defensive programming.
             *
             * Every edge should reference nodes that
             * actually exist in the graph.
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

            /*
             * IMPORTANT:
             *
             * Just like addNode(),
             * addEdge() also maintains both sides
             * of the JPA relationship.
             *
             * It:
             *
             * 1. Adds the edge to the collection.
             * 2. Calls edgeEntity.setGraph(graphEntity).
             */
            graphEntity.addEdge(edgeEntity);
        }

        return graphEntity;
    }

    // ===== toDomain(...) continues in Part 2 =====

    /**
     * Converts a GraphEntity into a Domain Graph.
     *
     * This method is used whenever a graph is read from the
     * database and needs to be converted back into the
     * application's business model.
     *
     * Flow:
     *
     * Database
     *      │
     *      ▼
     * GraphEntity
     *      │
     *      ▼
     * GraphMapper
     *      │
     *      ▼
     * Domain Graph
     *
     * ==========================================================
     * Why use Map<NodeEntity, Node> instead of Map<Long, Node>?
     * ==========================================================
     *
     * NodeEntity IDs are generated by the database.
     *
     * Before a graph is saved, every NodeEntity has:
     *
     *      id == null
     *
     * If we keyed the map by ID:
     *
     *      null -> Node A
     *      null -> Node B
     *      null -> Node C
     *
     * every entry would overwrite the previous one.
     *
     * Instead we use the NodeEntity object itself as the key.
     *
     * Java's default Object.equals() and hashCode()
     * compare object identity, making this safe regardless
     * of whether the entities have been persisted.
     *
     * @param entity GraphEntity loaded from the database
     * @return Equivalent domain Graph
     */
    public Graph toDomain(GraphEntity entity) {

        if (entity == null) {
            throw new IllegalArgumentException("GraphEntity cannot be null.");
        }

        /*
         * Create the domain graph.
         */
        Graph graph = new Graph(entity.isDirected());

        /*
         * Maps:
         *
         * NodeEntity
         *        │
         *        ▼
         * Domain Node
         *
         * This allows us to reconnect edges after all nodes
         * have been created.
         */
        Map<NodeEntity, Node> nodeMapping = new HashMap<>();

        /*
         * ======================================================
         * STEP 1
         * Convert every NodeEntity into a Domain Node.
         * ======================================================
         */
        for (NodeEntity nodeEntity : entity.getNodes()) {

            Node node = new Node(nodeEntity.getLabel());

            graph.addNode(node);

            nodeMapping.put(nodeEntity, node);
        }

        /*
         * ======================================================
         * STEP 2
         * Convert every EdgeEntity into a Domain Edge.
         * ======================================================
         */
        for (EdgeEntity edgeEntity : entity.getEdges()) {

            Node source =
                    nodeMapping.get(edgeEntity.getSource());

            Node destination =
                    nodeMapping.get(edgeEntity.getDestination());

            /*
             * Defensive programming.
             *
             * Every EdgeEntity should reference nodes that
             * belong to this graph.
             *
             * If not, something is inconsistent in the database.
             */
            if (source == null || destination == null) {
                throw new IllegalStateException(
                        "EdgeEntity references a NodeEntity that does not exist in the graph."
                );
            }

            /*
             * IMPORTANT:
             *
             * We only call graph.addEdge(...) ONCE.
             *
             * Why?
             *
             * Graph.addEdge() already knows whether the graph
             * is directed or undirected.
             *
             * For directed graphs:
             *
             *      A ─────► B
             *
             * one edge is stored.
             *
             * For undirected graphs:
             *
             *      A ◄────► B
             *
             * Graph.addEdge() automatically creates the
             * reverse edge internally.
             *
             * Therefore we should NOT manually add a reverse
             * edge here, otherwise we'd end up duplicating
             * every connection.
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