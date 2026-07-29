package com.shortestpath.shortest_path_finder.api.controller;

import com.shortestpath.shortest_path_finder.api.dto.EdgeRequest;
import com.shortestpath.shortest_path_finder.api.dto.GraphRequest;
import com.shortestpath.shortest_path_finder.api.dto.GraphResponse;
import com.shortestpath.shortest_path_finder.api.dto.NodeRequest;
import com.shortestpath.shortest_path_finder.api.service.GraphService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * ===============================================================
 * GraphController
 * ===============================================================
 *
 * This class exposes REST API endpoints for managing graphs.
 *
 * It is the entry point into our backend application.
 *
 * Client
 *    │
 *    ▼
 * HTTP Request
 *    │
 *    ▼
 * GraphController
 *    │
 *    ▼
 * GraphService
 *    │
 *    ▼
 * Repository
 *    │
 *    ▼
 * Database
 *
 * ===============================================================
 * Why @RestController?
 * ===============================================================
 *
 * @RestController combines:
 *
 *      @Controller
 *              +
 *      @ResponseBody
 *
 * Therefore every method automatically returns JSON.
 *
 * We do not need to manually write:
 *
 *      @ResponseBody
 *
 * on every method.
 *
 * ===============================================================
 * Why @RequestMapping("/api/graphs")?
 * ===============================================================
 *
 * Every endpoint in this controller starts with:
 *
 *      /api/graphs
 *
 * Therefore instead of repeating it on every method,
 * we define it once here.
 *
 * Example endpoints:
 *
 * POST   /api/graphs
 * GET    /api/graphs/{id}
 * POST   /api/graphs/{id}/nodes
 * DELETE /api/graphs/{id}/nodes/{label}
 * POST   /api/graphs/{id}/edges
 * DELETE /api/graphs/{id}/edges
 */
@RestController
@RequestMapping("/api/graphs")
public class GraphController {

    /**
     * Service layer containing all business logic.
     *
     * The controller should never directly interact with
     * repositories or entities.
     */
    private final GraphService graphService;

    /**
     * Constructor Injection.
     *
     * Spring automatically injects GraphService because
     * it is annotated with @Service.
     *
     * @param graphService Business service
     */
    public GraphController(GraphService graphService) {
        this.graphService = graphService;
    }

    /**
     * ==========================================================
     * Create a new graph.
     * ==========================================================
     *
     * Endpoint:
     *
     * POST /api/graphs
     *
     * Example Request Body:
     *
     * {
     *     "directed": true
     * }
     *
     * @Valid triggers Bean Validation before the method
     * executes.
     *
     * @RequestBody converts incoming JSON into a GraphRequest.
     *
     * Returns:
     *
     * HTTP 201 Created
     *
     * @param request Graph creation request
     * @return Newly created graph
     */
    @PostMapping
    public ResponseEntity<GraphResponse> createGraph(
            @Valid @RequestBody GraphRequest request) {

        GraphResponse response =
                graphService.createGraph(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    /**
     * ==========================================================
     * Retrieve a graph by its database ID.
     * ==========================================================
     *
     * Endpoint:
     *
     * GET /api/graphs/{id}
     *
     * Example:
     *
     * GET /api/graphs/1
     *
     * @PathVariable extracts the ID from the URL.
     *
     * @param id Graph database ID
     * @return Graph information
     */
    @GetMapping("/{id}")
    public ResponseEntity<GraphResponse> getGraph(
            @PathVariable Long id) {

        GraphResponse response =
                graphService.getGraph(id);

        return ResponseEntity.ok(response);
    }

    /**
     * ==========================================================
     * Add a node to an existing graph.
     * ==========================================================
     *
     * Endpoint:
     *
     * POST /api/graphs/{id}/nodes
     *
     * Example:
     *
     * POST /api/graphs/1/nodes
     *
     * {
     *     "label": "A"
     * }
     *
     * @param id Graph database ID
     * @param request Node creation request
     * @return Updated graph
     */
    @PostMapping("/{id}/nodes")
    public ResponseEntity<GraphResponse> addNode(
            @PathVariable Long id,
            @Valid @RequestBody NodeRequest request) {

        GraphResponse response =
                graphService.addNode(id, request);

        return ResponseEntity.ok(response);
    }

    /**
     * ==========================================================
     * Remove a node from a graph.
     * ==========================================================
     *
     * Endpoint:
     *
     * DELETE /api/graphs/{id}/nodes/{label}
     *
     * Example:
     *
     * DELETE /api/graphs/1/nodes/A
     *
     * @param id Graph database ID
     * @param label Node label
     * @return Updated graph
     */
    @DeleteMapping("/{id}/nodes/{label}")
    public ResponseEntity<GraphResponse> removeNode(
            @PathVariable Long id,
            @PathVariable String label) {

        GraphResponse response =
                graphService.removeNode(id, label);

        return ResponseEntity.ok(response);
    }

    /**
     * ==========================================================
     * Add an edge between two existing nodes.
     * ==========================================================
     *
     * Endpoint:
     *
     * POST /api/graphs/{id}/edges
     *
     * Example:
     *
     * {
     *     "source": "A",
     *     "destination": "B",
     *     "weight": 4.5
     * }
     *
     * @param id Graph database ID
     * @param request Edge creation request
     * @return Updated graph
     */
    @PostMapping("/{id}/edges")
    public ResponseEntity<GraphResponse> addEdge(
            @PathVariable Long id,
            @Valid @RequestBody EdgeRequest request) {

        GraphResponse response =
                graphService.addEdge(id, request);

        return ResponseEntity.ok(response);
    }

    /**
     * ==========================================================
     * Remove an edge from a graph.
     * ==========================================================
     *
     * Endpoint:
     *
     * DELETE /api/graphs/{id}/edges
     *
     * Example:
     *
     * DELETE
     * /api/graphs/1/edges?source=A&destination=B
     *
     * source and destination are sent as query parameters.
     *
     * @RequestParam extracts values from the query string.
     *
     * @param id Graph database ID
     * @param source Source node label
     * @param destination Destination node label
     * @return Updated graph
     */
    @DeleteMapping("/{id}/edges")
    public ResponseEntity<GraphResponse> removeEdge(
            @PathVariable Long id,
            @RequestParam String source,
            @RequestParam String destination) {

        GraphResponse response =
                graphService.removeEdge(
                        id,
                        source,
                        destination
                );

        return ResponseEntity.ok(response);
    }
}