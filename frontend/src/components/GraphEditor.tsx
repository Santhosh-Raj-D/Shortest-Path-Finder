import { useState } from "react";

import type { GraphResponse } from "../types/graph";

import {
    createGraph,
    addNode,
    removeNode,
    addEdge,
    removeEdge
} from "../api/graphApi";

/**
 * ===============================================================
 * GraphEditor
 * ===============================================================
 *
 * This is the main component of the frontend.
 *
 * Responsibilities:
 *
 * • Own the graph state.
 * • Call the backend through graphApi.
 * • Display loading and error states.
 * • Render different UI depending on whether
 *   a graph exists.
 *
 * Data Flow:
 *
 * User
 *   │
 *   ▼
 * GraphEditor
 *   │
 *   ▼
 * graphApi.ts
 *   │
 *   ▼
 * Spring Boot
 *   │
 *   ▼
 * MySQL
 */
export default function GraphEditor() {

    /**
     * ===========================================================
     * Component State
     * ===========================================================
     */

    /**
     * The currently loaded graph.
     *
     * Initially there is no graph.
     */
    const [graph, setGraph] =
        useState<GraphResponse | null>(null);

    /**
     * Indicates an API request is running.
     */
    const [loading, setLoading] =
        useState(false);

    /**
     * Stores any error returned by the backend.
     */
    const [error, setError] =
        useState<string | null>(null);

    /**
     * Checkbox state for creating a graph.
     *
     * true  → Directed
     * false → Undirected
     */
    const [directed, setDirected] =
        useState(false);

    /**
     * Text entered into the Add Node form.
     */
    const [nodeLabel, setNodeLabel] =
        useState("");

    /**
     * Source node label.
     */
    const [source, setSource] =
        useState("");

    /**
     * Destination node label.
     */
    const [destination, setDestination] =
        useState("");

    /**
     * Edge weight.
     */
    const [weight, setWeight] =
        useState(1);

    /**
     * ===========================================================
     * Helper
     * ===========================================================
     *
     * Executes an API call while automatically
     * managing loading/error state.
     */
    async function executeApiCall(
        action: () => Promise<GraphResponse>
    ): Promise<void> {

        setLoading(true);

        setError(null);

        try {

            const updatedGraph = await action();

            setGraph(updatedGraph);

        } catch (err) {

            if (err instanceof Error) {

                setError(err.message);

            } else {

                setError("An unexpected error occurred.");
            }

        } finally {

            setLoading(false);
        }
    }

    /**
     * ===========================================================
     * Creates a graph.
     * ===========================================================
     */
    async function handleCreateGraph(): Promise<void> {

        await executeApiCall(() =>
            createGraph(directed)
        );
    }

    /**
     * ===========================================================
     * Adds a node.
     * ===========================================================
     */
    async function handleAddNode(): Promise<void> {

        if (!graph) {
            return;
        }

        await executeApiCall(() =>
            addNode(graph.id, nodeLabel)
        );

        setNodeLabel("");
    }

    /**
     * ===========================================================
     * Removes a node.
     * ===========================================================
     */
    async function handleRemoveNode(
        label: string
    ): Promise<void> {

        if (!graph) {
            return;
        }

        await executeApiCall(() =>
            removeNode(graph.id, label)
        );
    }

    /**
     * ===========================================================
     * Adds an edge.
     * ===========================================================
     */
    async function handleAddEdge(): Promise<void> {

        if (!graph) {
            return;
        }

        await executeApiCall(() =>
            addEdge(
                graph.id,
                source,
                destination,
                weight
            )
        );

        setSource("");
        setDestination("");
        setWeight(1);
    }

    /**
     * ===========================================================
     * Removes an edge.
     * ===========================================================
     */
    async function handleRemoveEdge(
        source: string,
        destination: string
    ): Promise<void> {

        if (!graph) {
            return;
        }

        await executeApiCall(() =>
            removeEdge(
                graph.id,
                source,
                destination
            )
        );
    }

    /**
     * ===========================================================
     * Render
     * ===========================================================
     */

    return (

        <div>

            <h1>Shortest Path Finder</h1>

            {/* Loading indicator */}
            {loading && (
                <p>Loading...</p>
            )}

            {/* Error message */}
            {error && (
                <p style={{ color: "red" }}>
                    {error}
                </p>
            )}

            {/* ===================================================
                Create Graph Screen
               =================================================== */}

            {graph === null && (

                <div>

                    <h2>Create Graph</h2>

                    <label>

                        <input
                            type="checkbox"
                            checked={directed}
                            onChange={(event) =>
                                setDirected(event.target.checked)
                            }
                        />

                        Directed Graph

                    </label>

                    <br />

                    <button
                        onClick={handleCreateGraph}
                        disabled={loading}
                    >
                        Create Graph
                    </button>

                </div>
            )}

            {/* ===================================================
                Graph UI
               =================================================== */}

            {graph !== null && (

                <div>

                    <h2>Graph Created</h2>

                    <p>
                        Graph ID: {graph.id}
                    </p>

                    <p>
                        Type:{" "}
                        {graph.directed
                            ? "Directed"
                            : "Undirected"}
                    </p>

                    <hr />

                    <h3>Nodes</h3>

                    <ul>

                        {graph.nodes.map((node) => (

                            <li key={node.label}>

                                {node.label}

                                <button
                                    onClick={() =>
                                        handleRemoveNode(node.label)
                                    }
                                >
                                    Remove
                                </button>

                            </li>

                        ))}

                    </ul>

                    <h4>Add Node</h4>

                    <input
                        type="text"
                        placeholder="Node label"
                        value={nodeLabel}
                        onChange={(event) =>
                            setNodeLabel(event.target.value)
                        }
                    />

                    <button
                        onClick={handleAddNode}
                        disabled={loading}
                    >
                        Add Node
                    </button>

                    <hr />

                    <h3>Edges</h3>

                    <ul>

                        {graph.edges.map((edge, index) => (

                            <li
                                key={`${edge.source}-${edge.destination}-${index}`}
                            >

                                {edge.source}

                                {" → "}

                                {edge.destination}

                                {" (Weight: "}

                                {edge.weight}

                                {") "}

                                <button
                                    onClick={() =>
                                        handleRemoveEdge(
                                            edge.source,
                                            edge.destination
                                        )
                                    }
                                >
                                    Remove
                                </button>

                            </li>

                        ))}

                    </ul>

                    <h4>Add Edge</h4>

                    <input
                        type="text"
                        placeholder="Source"
                        value={source}
                        onChange={(event) =>
                            setSource(event.target.value)
                        }
                    />

                    <input
                        type="text"
                        placeholder="Destination"
                        value={destination}
                        onChange={(event) =>
                            setDestination(event.target.value)
                        }
                    />

                    <input
                        type="number"
                        value={weight}
                        onChange={(event) =>
                            setWeight(
                                Number(event.target.value)
                            )
                        }
                    />

                    <button
                        onClick={handleAddEdge}
                        disabled={loading}
                    >
                        Add Edge
                    </button>

                </div>
            )}

        </div>
    );
}