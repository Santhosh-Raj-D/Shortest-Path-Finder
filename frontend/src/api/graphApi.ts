/**
 * ===============================================================
 * graphApi.ts
 * ===============================================================
 *
 * This file contains all communication between the React
 * frontend and the Spring Boot backend.
 *
 * Instead of React components directly calling fetch(),
 * they call these reusable functions.
 *
 * Example:
 *
 * ❌ Bad
 *
 * Dashboard.tsx
 *     ↓
 * fetch(...)
 *
 *
 * ✅ Good
 *
 * Dashboard.tsx
 *     ↓
 * createGraph()
 *     ↓
 * graphApi.ts
 *     ↓
 * Spring Boot
 *
 * This keeps networking logic separate from UI logic,
 * following the Separation of Concerns principle.
 */

import type { GraphResponse } from "../types/graph";

/**
 * Base URL of the Spring Boot backend.
 *
 * If the backend URL ever changes,
 * only this constant needs updating.
 */
const BASE_URL = "http://localhost:8080/api/graphs";

/**
 * ===============================================================
 * Reads an error response from the backend.
 * ===============================================================
 *
 * Our backend always returns errors in this format:
 *
 * {
 *   timestamp: "...",
 *   status: 404,
 *   error: "Not Found",
 *   message: "Graph not found"
 * }
 *
 * This helper extracts the "message" field and throws it
 * as a JavaScript Error.
 */
async function handleError(response: Response): Promise<never> {

    let message = "An unexpected error occurred.";

    try {

        const errorBody = await response.json();

        if (errorBody.message) {
            message = errorBody.message;
        }

    } catch {

        /*
         * Ignore JSON parsing errors.
         *
         * If the backend didn't return JSON,
         * we'll use the default message.
         */
    }

    throw new Error(message);
}

/**
 * ===============================================================
 * Creates a new graph.
 * ===============================================================
 *
 * POST /api/graphs
 *
 * Request:
 *
 * {
 *   directed: true
 * }
 *
 * Returns:
 *
 * GraphResponse
 */
export async function createGraph(
    directed: boolean
): Promise<GraphResponse> {

    const response = await fetch(BASE_URL, {

        method: "POST",

        headers: {
            "Content-Type": "application/json"
        },

        body: JSON.stringify({
            directed
        })
    });

    if (!response.ok) {
        await handleError(response);
    }

    return response.json();
}

/**
 * ===============================================================
 * Retrieves an existing graph.
 * ===============================================================
 *
 * GET /api/graphs/{id}
 */
export async function getGraph(
    id: number
): Promise<GraphResponse> {

    const response = await fetch(
        `${BASE_URL}/${id}`
    );

    if (!response.ok) {
        await handleError(response);
    }

    return response.json();
}

/**
 * ===============================================================
 * Adds a node to an existing graph.
 * ===============================================================
 *
 * POST /api/graphs/{id}/nodes
 *
 * Request:
 *
 * {
 *   label: "A"
 * }
 */
export async function addNode(
    graphId: number,
    label: string
): Promise<GraphResponse> {

    const response = await fetch(
        `${BASE_URL}/${graphId}/nodes`,
        {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify({
                label
            })
        }
    );

    if (!response.ok) {
        await handleError(response);
    }

    return response.json();
}

/**
 * ===============================================================
 * Removes a node from a graph.
 * ===============================================================
 *
 * DELETE /api/graphs/{id}/nodes/{label}
 */
export async function removeNode(
    graphId: number,
    label: string
): Promise<GraphResponse> {

    const response = await fetch(
        `${BASE_URL}/${graphId}/nodes/${encodeURIComponent(label)}`,
        {
            method: "DELETE"
        }
    );

    if (!response.ok) {
        await handleError(response);
    }

    return response.json();
}

/**
 * ===============================================================
 * Adds an edge between two existing nodes.
 * ===============================================================
 *
 * POST /api/graphs/{id}/edges
 *
 * Request:
 *
 * {
 *   source: "A",
 *   destination: "B",
 *   weight: 5
 * }
 */
export async function addEdge(
    graphId: number,
    source: string,
    destination: string,
    weight: number
): Promise<GraphResponse> {

    const response = await fetch(
        `${BASE_URL}/${graphId}/edges`,
        {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify({
                source,
                destination,
                weight
            })
        }
    );

    if (!response.ok) {
        await handleError(response);
    }

    return response.json();
}

/**
 * ===============================================================
 * Removes an edge from a graph.
 * ===============================================================
 *
 * DELETE
 * /api/graphs/{id}/edges?source=A&destination=B
 */
export async function removeEdge(
    graphId: number,
    source: string,
    destination: string
): Promise<GraphResponse> {

    const query = new URLSearchParams({
        source,
        destination
    });

    const response = await fetch(
        `${BASE_URL}/${graphId}/edges?${query.toString()}`,
        {
            method: "DELETE"
        }
    );

    if (!response.ok) {
        await handleError(response);
    }

    return response.json();
}