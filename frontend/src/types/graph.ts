/**
 * ===============================================================
 * graph.ts
 * ===============================================================
 *
 * This file defines the TypeScript interfaces used throughout
 * the frontend application.
 *
 * These interfaces mirror the backend DTOs exactly.
 *
 * Backend DTOs                  Frontend Interfaces
 * ---------------------------------------------------------
 * GraphResponse      ───────►    GraphResponse
 * NodeResponse       ───────►    NodeResponse
 * EdgeResponse       ───────►    EdgeResponse
 *
 * Since the frontend and backend use the same field names,
 * no transformation or mapping is required.
 *
 * IMPORTANT:
 * Keep these interfaces synchronized with the backend DTOs.
 * If a field is added, removed, or renamed in the backend,
 * the corresponding interface should be updated here.
 */

/**
 * ===============================================================
 * Represents a single node in a graph.
 * ===============================================================
 *
 * Mirrors:
 *
 * GraphResponse.NodeResponse
 *
 * Example JSON:
 *
 * {
 *   "label": "A"
 * }
 */
export interface NodeResponse {

    /**
     * Unique label of the node.
     */
    label: string;
}

/**
 * ===============================================================
 * Represents a single edge in a graph.
 * ===============================================================
 *
 * Mirrors:
 *
 * GraphResponse.EdgeResponse
 *
 * Example JSON:
 *
 * {
 *   "source": "A",
 *   "destination": "B",
 *   "weight": 5
 * }
 */
export interface EdgeResponse {

    /**
     * Label of the source node.
     */
    source: string;

    /**
     * Label of the destination node.
     *
     * We consistently use "destination"
     * across the entire project.
     */
    destination: string;

    /**
     * Weight (cost) of travelling
     * from source to destination.
     */
    weight: number;
}

/**
 * ===============================================================
 * Represents an entire graph.
 * ===============================================================
 *
 * Mirrors:
 *
 * GraphResponse
 *
 * Example JSON:
 *
 * {
 *   "id": 1,
 *   "directed": true,
 *   "nodes": [
 *     {
 *       "label": "A"
 *     },
 *     {
 *       "label": "B"
 *     }
 *   ],
 *   "edges": [
 *     {
 *       "source": "A",
 *       "destination": "B",
 *       "weight": 5
 *     }
 *   ]
 * }
 */
export interface GraphResponse {

    /**
     * Database-generated graph ID.
     */
    id: number;

    /**
     * Indicates whether the graph
     * is directed or undirected.
     */
    directed: boolean;

    /**
     * Collection of all nodes
     * belonging to this graph.
     */
    nodes: NodeResponse[];

    /**
     * Collection of all logical edges
     * belonging to this graph.
     */
    edges: EdgeResponse[];
}