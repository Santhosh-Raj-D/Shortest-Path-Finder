package com.shortestpath.shortest_path_finder.api.service;

import com.shortestpath.shortest_path_finder.api.dto.EdgeRequest;
import com.shortestpath.shortest_path_finder.api.dto.GraphRequest;
import com.shortestpath.shortest_path_finder.api.dto.GraphResponse;
import com.shortestpath.shortest_path_finder.api.dto.NodeRequest;
import com.shortestpath.shortest_path_finder.domain.Graph;
import com.shortestpath.shortest_path_finder.domain.Node;
import com.shortestpath.shortest_path_finder.persistence.entity.GraphEntity;
import com.shortestpath.shortest_path_finder.persistence.mapper.GraphMapper;
import com.shortestpath.shortest_path_finder.persistence.repository.GraphRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.shortestpath.shortest_path_finder.api.dto.GraphResponse.EdgeResponse;
import com.shortestpath.shortest_path_finder.api.dto.GraphResponse.NodeResponse;

import java.util.List;
import java.util.stream.Collectors;

/**
 * ==============================================================
 * GraphService
 * ==============================================================
 *
 * This class contains the business logic for working with graphs.
 *
 * It acts as the bridge between:
 *
 *      Controller
 *          │
 *          ▼
 *      GraphService
 *          │
 *          ▼
 *  Repository + GraphMapper
 *
 * The controller should only deal with HTTP requests/responses.
 *
 * The repository should only deal with database operations.
 *
 * The mapper should only convert between:
 *
 *      Domain Objects
 *              ⇄
 *      JPA Entities
 *
 * Therefore all business operations belong inside this class.
 *
 * ==============================================================
 * Responsibilities
 * ==============================================================
 *
 * • Create graphs
 * • Retrieve graphs
 * • Add nodes
 * • Remove nodes
 * • Add edges
 * • Remove edges
 *
 * ==============================================================
 * Why @Service?
 * ==============================================================
 *
 * Marks this class as a Spring Service Bean.
 *
 * Spring automatically creates one instance and allows it to be
 * injected anywhere using constructor injection.
 *
 * ==============================================================
 * Why @Transactional?
 * ==============================================================
 *
 * Nearly every public method modifies database state.
 *
 * Spring automatically:
 *
 * Begin Transaction
 *        │
 *        ▼
 * Execute Method
 *        │
 *        ▼
 * Commit
 *
 * If any exception occurs:
 *
 * Begin Transaction
 *        │
 *        ▼
 * Execute Method
 *        │
 *        ▼
 * Exception
 *        │
 *        ▼
 * Rollback
 *
 * preventing partial database updates.
 */
@Service
@Transactional
public class GraphService {

    /**
     * Repository responsible for persistence.
     */
    private final GraphRepository graphRepository;

    /**
     * Converts between
     *
     * Domain Objects
     *          ⇄
     * JPA Entities
     */
    private final GraphMapper graphMapper;

    /**
     * Constructor Injection.
     *
     * Spring automatically injects these dependencies because:
     *
     * GraphRepository
     *      extends JpaRepository
     *
     * GraphMapper
     *      is annotated with @Component
     *
     * Constructor injection is preferred because:
     *
     * • dependencies become immutable (final)
     * • easier to test
     * • avoids field injection
     */
    public GraphService(GraphRepository graphRepository,
                        GraphMapper graphMapper) {

        this.graphRepository = graphRepository;
        this.graphMapper = graphMapper;
    }

    /**
     * ==========================================================
     * Creates a brand-new graph.
     * ==========================================================
     *
     * Flow:
     *
     * GraphRequest
     *        │
     *        ▼
     * Domain Graph
     *        │
     *        ▼
     * GraphEntity
     *        │
     *        ▼
     * Repository.save()
     *        │
     *        ▼
     * Database
     *        │
     *        ▼
     * GraphResponse
     *
     * @param request Graph creation request
     * @return GraphResponse representing the saved graph
     */
    public GraphResponse createGraph(GraphRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "GraphRequest cannot be null."
            );
        }

        /*
         * Build a new domain graph.
         */
        Graph graph = new Graph(request.getDirected());

        /*
         * Convert the domain graph into a persistence entity.
         */
        GraphEntity entity = graphMapper.toEntity(graph);

        /*
         * Persist the graph.
         */
        GraphEntity savedEntity =
                graphRepository.save(entity);

        /*
         * Convert the saved entity into a DTO
         * that can be returned to the client.
         */
        return toResponse(savedEntity);
    }

    /**
     * ==========================================================
     * Retrieves a graph by its database ID.
     * ==========================================================
     *
     * This method does NOT modify data.
     *
     * Therefore we override the class-level
     * @Transactional annotation with:
     *
     *      readOnly = true
     *
     * This tells Hibernate:
     *
     * "This transaction only reads data."
     *
     * Benefits:
     *
     * • Small performance improvement
     * • Prevents accidental modifications
     * • Documents developer intent
     *
     * @param graphId Database ID
     * @return GraphResponse
     */
    @Transactional(readOnly = true)
    public GraphResponse getGraph(Long graphId) {

        /*
         * Reuse the helper method instead of repeating
         * repository lookup logic.
         */
        GraphEntity graphEntity =
                findGraphEntity(graphId);

        /*
         * Convert the entity into a response DTO.
         */
        return toResponse(graphEntity);
    }

    // ==========================================================
    // addNode(...)
    // removeNode(...)
    // addEdge(...)
    // removeEdge(...)
    // findGraphEntity(...)
    // toResponse(...)
    // continue in Part 2
    // ==========================================================
        /**
     * ==========================================================
     * Adds a new node to an existing graph.
     * ==========================================================
     *
     * Flow:
     *
     * Graph ID
     *      │
     *      ▼
     * Load GraphEntity
     *      │
     *      ▼
     * Convert to Domain Graph
     *      │
     *      ▼
     * Add Node
     *      │
     *      ▼
     * Update Existing GraphEntity
     *      │
     *      ▼
     * Save
     *      │
     *      ▼
     * Return GraphResponse
     *
     * IMPORTANT:
     *
     * We DO NOT create a brand-new GraphEntity.
     *
     * Doing so would create a brand-new database row.
     *
     * Instead, we update the existing managed entity
     * using graphMapper.updateEntity(...).
     *
     * @param graphId Database ID of the graph
     * @param request Node creation request
     * @return Updated graph
     */
    public GraphResponse addNode(Long graphId,
                                 NodeRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "NodeRequest cannot be null."
            );
        }

        /*
         * Load the existing graph from the database.
         */
        GraphEntity graphEntity = findGraphEntity(graphId);

        /*
         * Convert the entity into the domain model.
         */
        Graph graph = graphMapper.toDomain(graphEntity);

        /*
         * Create the new node.
         */
        Node node = new Node(request.getLabel());

        /*
         * Add the node to the graph.
         *
         * Graph.addNode() safely ignores duplicates.
         */
        graph.addNode(node);

        /*
         * Synchronize the existing GraphEntity
         * with the updated domain graph.
         */
        graphMapper.updateEntity(graphEntity, graph);

        /*
         * Save the updated graph.
         */
        GraphEntity savedEntity =
                graphRepository.save(graphEntity);

        /*
         * Convert into a response DTO.
         */
        return toResponse(savedEntity);
    }

    /**
     * ==========================================================
     * Removes a node from an existing graph.
     * ==========================================================
     *
     * Before removing the node we verify that it exists.
     *
     * If it does not exist, an IllegalArgumentException
     * is thrown.
     *
     * Removing a node automatically removes every edge
     * connected to that node because Graph.removeNode()
     * already handles that logic.
     *
     * @param graphId Database ID
     * @param label Label of the node to remove
     * @return Updated graph
     */
    public GraphResponse removeNode(Long graphId,
                                    String label) {

        /*
         * Load the graph.
         */
        GraphEntity graphEntity = findGraphEntity(graphId);

        /*
         * Convert into the domain model.
         */
        Graph graph = graphMapper.toDomain(graphEntity);

        /*
         * Create a temporary Node object.
         *
         * Node equality is based solely on its ID (label),
         * so creating a new Node with the same label allows
         * us to search the graph correctly.
         */
        Node node = new Node(label);

        /*
         * Ensure the node actually exists.
         */
        if (!graph.containsNode(node)) {
            throw new IllegalArgumentException(
                    "Node '" + label + "' does not exist in graph " + graphId + "."
            );
        }

        /*
         * Remove the node.
         *
         * This also removes every connected edge.
         */
        graph.removeNode(node);

        /*
         * Update the managed entity.
         */
        graphMapper.updateEntity(graphEntity, graph);

        /*
         * Persist the changes.
         */
        GraphEntity savedEntity =
                graphRepository.save(graphEntity);

        /*
         * Return the updated graph.
         */
        return toResponse(savedEntity);
    }

        /**
     * ==========================================================
     * Adds an edge between two existing nodes.
     * ==========================================================
     *
     * Flow:
     *
     * Graph ID
     *      │
     *      ▼
     * Load GraphEntity
     *      │
     *      ▼
     * Convert to Domain Graph
     *      │
     *      ▼
     * Validate both nodes exist
     *      │
     *      ▼
     * Add Edge
     *      │
     *      ▼
     * Update GraphEntity
     *      │
     *      ▼
     * Save
     *      │
     *      ▼
     * Return GraphResponse
     *
     * IMPORTANT:
     *
     * Unlike Graph.addEdge(), this service DOES NOT
     * automatically create missing nodes.
     *
     * Why?
     *
     * The service layer defines the application's business
     * rules. For this REST API, an edge can only be created
     * between nodes that already exist in the graph.
     *
     * @param graphId Graph database ID
     * @param request Edge creation request
     * @return Updated graph
     */
    public GraphResponse addEdge(Long graphId,
                                 EdgeRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "EdgeRequest cannot be null."
            );
        }

        /*
         * Load the existing graph.
         */
        GraphEntity graphEntity = findGraphEntity(graphId);

        /*
         * Convert to the domain model.
         */
        Graph graph = graphMapper.toDomain(graphEntity);

        /*
         * Create temporary domain nodes.
         *
         * Node equality is based on the label (id),
         * allowing us to search for existing nodes.
         */
        Node source = new Node(request.getSource());
        Node destination = new Node(request.getDestination());

        /*
         * Ensure the source node exists.
         */
        if (!graph.containsNode(source)) {
            throw new IllegalArgumentException(
                    "Source node '" + request.getSource()
                            + "' does not exist in graph "
                            + graphId + "."
            );
        }

        /*
         * Ensure the destination node exists.
         */
        if (!graph.containsNode(destination)) {
            throw new IllegalArgumentException(
                    "Destination node '" + request.getDestination()
                            + "' does not exist in graph "
                            + graphId + "."
            );
        }

        /*
         * Add the edge.
         *
         * Graph.addEdge() automatically creates the
         * reverse edge when the graph is undirected.
         */
        graph.addEdge(
                source,
                destination,
                request.getWeight()
        );

        /*
         * Synchronize the managed entity with the
         * updated domain graph.
         */
        graphMapper.updateEntity(graphEntity, graph);

        /*
         * Persist the changes.
         */
        GraphEntity savedEntity =
                graphRepository.save(graphEntity);

        /*
         * Convert into a response DTO.
         */
        return toResponse(savedEntity);
    }

    /**
     * ==========================================================
     * Removes an edge from an existing graph.
     * ==========================================================
     *
     * Flow:
     *
     * Load GraphEntity
     *      │
     *      ▼
     * Convert to Domain Graph
     *      │
     *      ▼
     * Validate nodes exist
     *      │
     *      ▼
     * Remove Edge
     *      │
     *      ▼
     * Update GraphEntity
     *      │
     *      ▼
     * Save
     *      │
     *      ▼
     * Return GraphResponse
     *
     * If the graph is undirected,
     * Graph.removeEdge() automatically removes both
     * internally stored directions.
     *
     * @param graphId Graph database ID
     * @param source Source node label
     * @param destination Destination node label
     * @return Updated graph
     */
    public GraphResponse removeEdge(Long graphId,
                                    String source,
                                    String destination) {

        /*
         * Load the graph.
         */
        GraphEntity graphEntity = findGraphEntity(graphId);

        /*
         * Convert into the domain model.
         */
        Graph graph = graphMapper.toDomain(graphEntity);

        /*
         * Create temporary node objects.
         */
        Node sourceNode = new Node(source);
        Node destinationNode = new Node(destination);

        /*
         * Validate source node.
         */
        if (!graph.containsNode(sourceNode)) {
            throw new IllegalArgumentException(
                    "Source node '" + source
                            + "' does not exist in graph "
                            + graphId + "."
            );
        }

        /*
         * Validate destination node.
         */
        if (!graph.containsNode(destinationNode)) {
            throw new IllegalArgumentException(
                    "Destination node '" + destination
                            + "' does not exist in graph "
                            + graphId + "."
            );
        }

        /*
         * Remove the edge.
         *
         * If no such edge exists, Graph.removeEdge()
         * simply performs a safe no-op.
         */
        graph.removeEdge(sourceNode, destinationNode);

        /*
         * Synchronize the managed entity.
         */
        graphMapper.updateEntity(graphEntity, graph);

        /*
         * Persist the changes.
         */
        GraphEntity savedEntity =
                graphRepository.save(graphEntity);

        /*
         * Return the updated graph.
         */
        return toResponse(savedEntity);
    }

        /**
     * ==========================================================
     * Finds a GraphEntity by its database ID.
     * ==========================================================
     *
     * This helper method prevents repeating the same repository
     * lookup logic throughout the service.
     *
     * Instead of repeatedly writing:
     *
     * graphRepository.findById(...)
     *
     * every public method simply calls:
     *
     * findGraphEntity(graphId)
     *
     * If no graph exists with the supplied ID,
     * an IllegalArgumentException is thrown.
     *
     * Later in the project, our Global Exception Handler
     * will convert this exception into an appropriate
     * HTTP error response.
     *
     * @param graphId Database ID
     * @return Existing GraphEntity
     */
    private GraphEntity findGraphEntity(Long graphId) {

        return graphRepository
                .findById(graphId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Graph with ID "
                                        + graphId
                                        + " not found."
                        )
                );
    }

    /**
     * ==========================================================
     * Converts a GraphEntity into a GraphResponse DTO.
     * ==========================================================
     *
     * Controllers should never expose JPA entities directly.
     *
     * Instead we create a DTO that contains only the data
     * the client should receive.
     *
     * GraphEntity
     *        │
     *        ▼
     * GraphResponse
     *        │
     *        ▼
     * JSON
     *
     * Java Streams are used here because the conversion
     * from entity objects to DTO objects is a simple
     * one-to-one mapping.
     *
     * @param entity GraphEntity
     * @return GraphResponse
     */
    private GraphResponse toResponse(GraphEntity entity) {

        /*
         * Convert all NodeEntity objects into NodeResponse DTOs.
         */
        List<NodeResponse> nodeResponses =
                entity.getNodes()
                        .stream()
                        .map(node ->
                                new NodeResponse(
                                        node.getLabel()
                                )
                        )
                        .collect(Collectors.toList());

        /*
         * Convert all EdgeEntity objects into EdgeResponse DTOs.
         */
        List<EdgeResponse> edgeResponses =
                entity.getEdges()
                        .stream()
                        .map(edge ->
                                new EdgeResponse(
                                        edge.getSource().getLabel(),
                                        edge.getDestination().getLabel(),
                                        edge.getWeight()
                                )
                        )
                        .collect(Collectors.toList());

        /*
         * Create the final response DTO.
         */
        return new GraphResponse(
                entity.getId(),
                entity.isDirected(),
                nodeResponses,
                edgeResponses
        );
    }
}
