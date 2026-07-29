package com.shortestpath.shortest_path_finder.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Data Transfer Object (DTO) representing a request
 * to create an edge between two nodes.
 *
 * This class is used by the REST API to receive
 * edge information from the client.
 *
 * Example JSON request:
 *
 * {
 *     "source": "A",
 *     "destination": "B",
 *     "weight": 5.5
 * }
 */
public class EdgeRequest {

    /**
     * Label of the source node.
     *
     * Example:
     * "A"
     *
     * @NotBlank ensures the value:
     * - is not null
     * - is not empty
     * - is not only whitespace
     */
    @NotBlank(message = "Source node label must not be blank.")
    private String source;

    /**
     * Label of the destination node.
     *
     * Example:
     * "B"
     *
     * @NotBlank ensures the value:
     * - is not null
     * - is not empty
     * - is not only whitespace
     */
    @NotBlank(message = "Destination node label must not be blank.")
    private String destination;

    /**
     * Weight (cost) of the edge.
     *
     * Examples:
     * 1.0
     * 3.5
     * 10.75
     *
     * @NotNull ensures the client explicitly provides
     * a weight for the edge.
     */
    @NotNull(message = "Edge weight is required.")
    private Double weight;

    /**
     * No-argument constructor.
     *
     * Required by Spring/Jackson to deserialize
     * incoming JSON into an EdgeRequest object.
     */
    public EdgeRequest() {
    }

    /**
     * Returns the source node label.
     *
     * @return the source node label
     */
    public String getSource() {
        return source;
    }

    /**
     * Sets the source node label.
     *
     * @param source the source node label
     */
    public void setSource(String source) {
        this.source = source;
    }

    /**
     * Returns the destination node label.
     *
     * @return the destination node label
     */
    public String getDestination() {
        return destination;
    }

    /**
     * Sets the destination node label.
     *
     * @param destination the destination node label
     */
    public void setDestination(String destination) {
        this.destination = destination;
    }

    /**
     * Returns the edge weight.
     *
     * @return the edge weight
     */
    public Double getWeight() {
        return weight;
    }

    /**
     * Sets the edge weight.
     *
     * @param weight the edge weight
     */
    public void setWeight(Double weight) {
        this.weight = weight;
    }
}