package com.shortestpath.shortest_path_finder.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * JPA Entity representing an Edge stored in the database.
 *
 * This class belongs to the persistence layer.
 * Its responsibility is to map an edge from the graph domain model
 * to the "edges" database table using JPA/Hibernate.
 *
 * An edge represents a connection between two nodes:
 *
 *     source ───────────→ destination
 *              weight
 *
 * An EdgeEntity also belongs to exactly one GraphEntity.
 */
@Entity
@Table(name = "edges")
public class EdgeEntity {

    /**
     * Database-generated primary key for this edge.
     *
     * This ID is generated automatically by the database.
     *
     * It is a persistence/database identity and is separate
     * from the source and destination nodes of the edge.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The graph to which this edge belongs.
     *
     * Many edges can belong to the same graph.
     *
     * Example:
     *
     * Graph A
     *     ├── Edge A → B
     *     ├── Edge B → C
     *     └── Edge C → D
     *
     * The "graph_id" column in the edges table stores
     * the foreign key referencing the GraphEntity.
     *
     * nullable = false means every edge must belong to a graph.
     */
    @ManyToOne
    @JoinColumn(name = "graph_id", nullable = false)
    private GraphEntity graph;

    /**
     * The node from which this edge starts.
     *
     * Many edges can have the same source node.
     *
     * The "source_node_id" column stores the foreign key
     * referencing the source NodeEntity.
     *
     * This is deliberately different from destination_node_id
     * because source and destination represent two different
     * relationships to the same nodes table.
     */
    @ManyToOne
    @JoinColumn(name = "source_node_id", nullable = false)
    private NodeEntity source;

    /**
     * The node at which this edge ends.
     *
     * Many edges can have the same destination node.
     *
     * The "destination_node_id" column stores the foreign key
     * referencing the destination NodeEntity.
     *
     * This is a separate relationship from source.
     */
    @ManyToOne
    @JoinColumn(name = "destination_node_id", nullable = false)
    private NodeEntity destination;

    /**
     * The weight or cost associated with this edge.
     *
     * This can represent:
     * - Distance
     * - Time
     * - Cost
     * - Any other numeric value used by a shortest-path algorithm
     *
     * Hibernate automatically maps this primitive field
     * to a database column named "weight".
     */
    private double weight;

    /**
     * Protected no-args constructor required by JPA.
     *
     * Hibernate uses this constructor when creating an
     * EdgeEntity from a database record.
     *
     * It is protected so normal application code is encouraged
     * to use the parameterized constructor instead.
     */
    protected EdgeEntity() {
    }

    /**
     * Creates an EdgeEntity with a source node,
     * destination node, and weight.
     *
     * The graph relationship is intentionally not set here.
     *
     * The graph is assigned separately using setGraph(),
     * matching the construction pattern used by NodeEntity.
     *
     * @param source the NodeEntity from which the edge starts
     * @param destination the NodeEntity at which the edge ends
     * @param weight the weight associated with the edge
     */
    public EdgeEntity(
            NodeEntity source,
            NodeEntity destination,
            double weight
    ) {
        this.source = source;
        this.destination = destination;
        this.weight = weight;
    }

    /**
     * Returns the database-generated primary key.
     *
     * @return the edge database ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the database-generated primary key.
     *
     * Normally, application code should not manually assign this ID.
     * The database generates it when the entity is persisted.
     *
     * @param id the database ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Returns the graph to which this edge belongs.
     *
     * @return the associated GraphEntity
     */
    public GraphEntity getGraph() {
        return graph;
    }

    /**
     * Assigns this edge to a graph.
     *
     * @param graph the GraphEntity this edge belongs to
     */
    public void setGraph(GraphEntity graph) {
        this.graph = graph;
    }

    /**
     * Returns the source node of this edge.
     *
     * @return the source NodeEntity
     */
    public NodeEntity getSource() {
        return source;
    }

    /**
     * Sets the source node of this edge.
     *
     * @param source the source NodeEntity
     */
    public void setSource(NodeEntity source) {
        this.source = source;
    }

    /**
     * Returns the destination node of this edge.
     *
     * @return the destination NodeEntity
     */
    public NodeEntity getDestination() {
        return destination;
    }

    /**
     * Sets the destination node of this edge.
     *
     * @param destination the destination NodeEntity
     */
    public void setDestination(NodeEntity destination) {
        this.destination = destination;
    }

    /**
     * Returns the weight of this edge.
     *
     * @return the edge weight
     */
    public double getWeight() {
        return weight;
    }

    /**
     * Updates the weight of this edge.
     *
     * @param weight the new edge weight
     */
    public void setWeight(double weight) {
        this.weight = weight;
    }
}