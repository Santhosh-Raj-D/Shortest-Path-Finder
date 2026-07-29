package com.shortestpath.shortest_path_finder.api.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Data Transfer Object (DTO) representing a request
 * to create a new node.
 *
 * This class is used by the REST API to receive
 * node information from the client.
 *
 * Example JSON request:
 *
 * {
 *     "label": "A"
 * }
 */
public class NodeRequest {

    /**
     * The label (identifier) of the node.
     *
     * Examples:
     * "A"
     * "Node1"
     * "Start"
     * "Destination"
     *
     * @NotBlank ensures that:
     * - the field is present
     * - it is not null
     * - it is not an empty string ("")
     * - it is not only whitespace ("   ")
     */
    @NotBlank(message = "Node label must not be blank.")
    private String label;

    /**
     * No-argument constructor.
     *
     * Required by Spring/Jackson to deserialize
     * incoming JSON into a NodeRequest object.
     */
    public NodeRequest() {
    }

    /**
     * Returns the node label.
     *
     * @return the label of the node
     */
    public String getLabel() {
        return label;
    }

    /**
     * Sets the node label.
     *
     * @param label the node label
     */
    public void setLabel(String label) {
        this.label = label;
    }
}