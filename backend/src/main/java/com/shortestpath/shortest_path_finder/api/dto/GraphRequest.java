package com.shortestpath.shortest_path_finder.api.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Data Transfer Object (DTO) representing a request to create a graph.
 *
 * This class is used by the REST API to receive input from the client.
 *
 * Example JSON request:
 *
 * {
 *     "directed": true
 * }
 */
public class GraphRequest {

    /**
     * Indicates whether the graph should be directed.
     *
     * true  -> Directed Graph
     * false -> Undirected Graph
     *
     * @NotNull ensures that the client must explicitly provide
     * this value in the request body.
     */
    @NotNull(message = "The 'directed' field is required.")
    private Boolean directed;

    /**
     * No-argument constructor.
     *
     * Required by Spring/Jackson for deserializing JSON
     * into a GraphRequest object.
     */
    public GraphRequest() {
    }

    /**
     * Returns whether the graph is directed.
     *
     * @return true if directed, false otherwise
     */
    public Boolean getDirected() {
        return directed;
    }

    /**
     * Sets whether the graph is directed.
     *
     * @param directed true for directed, false for undirected
     */
    public void setDirected(Boolean directed) {
        this.directed = directed;
    }
}
