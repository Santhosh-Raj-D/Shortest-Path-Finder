package com.shortestpath.shortest_path_finder.api.dto;

import java.util.List;

/**
 * Data Transfer Object (DTO) representing a graph returned
 * by the REST API.
 *
 * This class is sent from the backend to the frontend.
 *
 * Example JSON:
 *
 * {
 *     "id": 1,
 *     "directed": true,
 *     "nodes": [
 *         {
 *             "label": "A"
 *         },
 *         {
 *             "label": "B"
 *         }
 *     ],
 *     "edges": [
 *         {
 *             "source": "A",
 *             "destination": "B",
 *             "weight": 5.0
 *         }
 *     ]
 * }
 */
public class GraphResponse {

    /**
     * Database-generated ID of the graph.
     */
    private Long id;

    /**
     * Indicates whether the graph is directed.
     */
    private boolean directed;

    /**
     * List of all nodes in the graph.
     */
    private List<NodeResponse> nodes;

    /**
     * List of all edges in the graph.
     */
    private List<EdgeResponse> edges;

    /**
     * Required by Jackson.
     */
    public GraphResponse() {
    }

    /**
     * Creates a fully populated GraphResponse.
     *
     * @param id Graph ID
     * @param directed Whether the graph is directed
     * @param nodes List of nodes
     * @param edges List of edges
     */
    public GraphResponse(
            Long id,
            boolean directed,
            List<NodeResponse> nodes,
            List<EdgeResponse> edges) {

        this.id = id;
        this.directed = directed;
        this.nodes = nodes;
        this.edges = edges;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public boolean isDirected() {
        return directed;
    }

    public void setDirected(boolean directed) {
        this.directed = directed;
    }

    public List<NodeResponse> getNodes() {
        return nodes;
    }

    public void setNodes(List<NodeResponse> nodes) {
        this.nodes = nodes;
    }

    public List<EdgeResponse> getEdges() {
        return edges;
    }

    public void setEdges(List<EdgeResponse> edges) {
        this.edges = edges;
    }

    /**
     * Represents a node returned to the client.
     */
    public static class NodeResponse {

        /**
         * Node label.
         */
        private String label;

        /**
         * Required by Jackson.
         */
        public NodeResponse() {
        }

        /**
         * Creates a NodeResponse.
         *
         * @param label Node label
         */
        public NodeResponse(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
        }
    }

    /**
     * Represents an edge returned to the client.
     */
    public static class EdgeResponse {

        /**
         * Source node label.
         */
        private String source;

        /**
         * Destination node label.
         */
        private String destination;

        /**
         * Edge weight.
         */
        private double weight;

        /**
         * Required by Jackson.
         */
        public EdgeResponse() {
        }

        /**
         * Creates an EdgeResponse.
         *
         * @param source Source node label
         * @param destination Destination node label
         * @param weight Edge weight
         */
        public EdgeResponse(
                String source,
                String destination,
                double weight) {

            this.source = source;
            this.destination = destination;
            this.weight = weight;
        }

        public String getSource() {
            return source;
        }

        public void setSource(String source) {
            this.source = source;
        }

        public String getDestination() {
            return destination;
        }

        public void setDestination(String destination) {
            this.destination = destination;
        }

        public double getWeight() {
            return weight;
        }

        public void setWeight(double weight) {
            this.weight = weight;
        }
    }
}