package com.shortestpath.shortest_path_finder.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
//import com.fasterxml.jackson.databind.ObjectMapper;
import com.shortestpath.shortest_path_finder.api.controller.GraphController;
import com.shortestpath.shortest_path_finder.api.dto.GraphResponse;
import com.shortestpath.shortest_path_finder.api.service.GraphService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ==============================================================
 * GraphControllerTest
 * ==============================================================
 *
 * This class tests ONLY the web layer.
 *
 * Tested:
 *  - URL mapping
 *  - HTTP methods
 *  - JSON serialization/deserialization
 *  - Validation
 *  - HTTP status codes
 *
 * NOT tested:
 *  - Business logic
 *  - Database
 *  - Mapper
 *
 * Those are tested elsewhere.
 *
 * ==============================================================
 * Why @WebMvcTest?
 * ==============================================================
 *
 * Starts only the Spring MVC layer.
 *
 * Loads:
 *
 *  ✓ Controller
 *  ✓ Jackson
 *  ✓ Validation
 *  ✓ Exception handling
 *
 * Does NOT load:
 *
 *  ✗ Repository
 *  ✗ Database
 *  ✗ Services (unless mocked)
 *
 * This makes controller tests extremely fast.
 */
@WebMvcTest(GraphController.class)
class GraphControllerTest {

    /**
     * Mock HTTP client used to call controller endpoints.
     */
    @Autowired
    private MockMvc mockMvc;

    /**
     * Jackson JSON mapper.
     *
     * Useful when converting Java objects into JSON.
     */
    //@Autowired
   // private ObjectMapper objectMapper;

    /**
     * Replace the real GraphService with a Mockito mock.
     *
     * The controller is tested in isolation.
     */
    @MockitoBean
    private GraphService graphService;

    /**
     * Creates a reusable GraphResponse for tests.
     */
    private GraphResponse sampleResponse() {

        return new GraphResponse(
                1L,
                true,
                List.of(
                        new GraphResponse.NodeResponse("A"),
                        new GraphResponse.NodeResponse("B")
                ),
                List.of(
                        new GraphResponse.EdgeResponse(
                                "A",
                                "B",
                                5.0
                        )
                )
        );
    }

    /**
     * ==========================================================
     * Test:
     * POST /api/graphs
     * ==========================================================
     *
     * Verifies:
     *
     * ✓ HTTP 201
     * ✓ Controller calls service
     * ✓ Response JSON is correct
     */
    @Test
    @DisplayName("Should create a graph")
    void shouldCreateGraph() throws Exception {

        GraphResponse response = sampleResponse();

        /*
         * Mock service behaviour.
         */
        when(graphService.createGraph(any()))
                .thenReturn(response);

        mockMvc.perform(
                        post("/api/graphs")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "directed": true
                                        }
                                        """)
                )

                .andExpect(status().isCreated())

                .andExpect(jsonPath("$.id").value(1))

                .andExpect(jsonPath("$.directed").value(true))

                .andExpect(jsonPath("$.nodes[0].label")
                        .value("A"))

                .andExpect(jsonPath("$.edges[0].source")
                        .value("A"))

                .andExpect(jsonPath("$.edges[0].destination")
                        .value("B"))

                .andExpect(jsonPath("$.edges[0].weight")
                        .value(5.0));
    }

    /**
     * ==========================================================
     * Test:
     * GET /api/graphs/{id}
     * ==========================================================
     *
     * Verifies:
     *
     * ✓ HTTP 200
     * ✓ Node array
     * ✓ Edge array
     * ✓ Graph properties
     */
    @Test
    @DisplayName("Should retrieve a graph")
    void shouldGetGraph() throws Exception {

        GraphResponse response = sampleResponse();

        when(graphService.getGraph(1L))
                .thenReturn(response);

        mockMvc.perform(
                        get("/api/graphs/{id}", 1L)
                )

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.id")
                        .value(1))

                .andExpect(jsonPath("$.directed")
                        .value(true))

                .andExpect(jsonPath("$.nodes.length()")
                        .value(2))

                .andExpect(jsonPath("$.nodes[0].label")
                        .value("A"))

                .andExpect(jsonPath("$.nodes[1].label")
                        .value("B"))

                .andExpect(jsonPath("$.edges.length()")
                        .value(1))

                .andExpect(jsonPath("$.edges[0].source")
                        .value("A"))

                .andExpect(jsonPath("$.edges[0].destination")
                        .value("B"))

                .andExpect(jsonPath("$.edges[0].weight")
                        .value(5.0));
    }

        /**
     * ==========================================================
     * Test:
     * POST /api/graphs/{id}/nodes
     * ==========================================================
     *
     * Verifies:
     *
     * ✓ HTTP 200 OK
     * ✓ Controller delegates to GraphService
     * ✓ Updated graph is returned
     */
    @Test
    @DisplayName("Should add a node")
    void shouldAddNode() throws Exception {

        GraphResponse response = sampleResponse();

        when(graphService.addNode(
                org.mockito.ArgumentMatchers.eq(1L),
                any()))
                .thenReturn(response);

        mockMvc.perform(
                        post("/api/graphs/{id}/nodes", 1L)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "label": "C"
                                        }
                                        """)
                )

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.id").value(1))

                .andExpect(jsonPath("$.directed").value(true));
    }

    /**
     * ==========================================================
     * Test:
     * DELETE /api/graphs/{id}/nodes/{label}
     * ==========================================================
     *
     * Verifies:
     *
     * ✓ HTTP 200 OK
     * ✓ Correct path variables
     * ✓ Updated graph returned
     */
    @Test
    @DisplayName("Should remove a node")
    void shouldRemoveNode() throws Exception {

        GraphResponse response = sampleResponse();

        when(graphService.removeNode(1L, "A"))
                .thenReturn(response);

        mockMvc.perform(
                        delete("/api/graphs/{id}/nodes/{label}",
                                1L,
                                "A")
                )

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.id").value(1))

                .andExpect(jsonPath("$.directed").value(true));
    }

    /**
     * ==========================================================
     * Test:
     * POST /api/graphs/{id}/edges
     * ==========================================================
     *
     * Verifies:
     *
     * ✓ HTTP 200 OK
     * ✓ Edge request accepted
     * ✓ Updated graph returned
     */
    @Test
    @DisplayName("Should add an edge")
    void shouldAddEdge() throws Exception {

        GraphResponse response = sampleResponse();

        when(graphService.addEdge(
                org.mockito.ArgumentMatchers.eq(1L),
                any()))
                .thenReturn(response);

        mockMvc.perform(
                        post("/api/graphs/{id}/edges", 1L)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "source": "A",
                                            "destination": "B",
                                            "weight": 5.0
                                        }
                                        """)
                )

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.edges[0].source")
                        .value("A"))

                .andExpect(jsonPath("$.edges[0].destination")
                        .value("B"))

                .andExpect(jsonPath("$.edges[0].weight")
                        .value(5.0));
    }

    /**
     * ==========================================================
     * Test:
     * DELETE /api/graphs/{id}/edges
     * ==========================================================
     *
     * Verifies:
     *
     * ✓ HTTP 200 OK
     * ✓ Query parameters are received correctly
     * ✓ Updated graph returned
     */
    @Test
    @DisplayName("Should remove an edge")
    void shouldRemoveEdge() throws Exception {

        GraphResponse response = sampleResponse();

        when(graphService.removeEdge(
                1L,
                "A",
                "B"))
                .thenReturn(response);

        mockMvc.perform(
                        delete("/api/graphs/{id}/edges", 1L)
                                .param("source", "A")
                                .param("destination", "B")
                )

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.id").value(1))

                .andExpect(jsonPath("$.edges[0].source")
                        .value("A"))

                .andExpect(jsonPath("$.edges[0].destination")
                        .value("B"));
    }

        /**
     * ==========================================================
     * Test:
     * POST /api/graphs
     * ==========================================================
     *
     * Sends an invalid GraphRequest.
     *
     * GraphRequest:
     *
     * private Boolean directed;
     *
     * is annotated with:
     *
     * @NotNull
     *
     * Therefore an empty JSON object should fail validation
     * before GraphService.createGraph() is ever called.
     *
     * Expected:
     *
     * HTTP 400 Bad Request
     */
    @Test
    @DisplayName("Should reject invalid graph request")
    void shouldRejectInvalidGraphRequest() throws Exception {

        mockMvc.perform(
                        post("/api/graphs")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                        }
                                        """)
                )

                .andExpect(status().isBadRequest())

                .andExpect(jsonPath("$.fieldErrors.directed")
                        .exists());
    }

    /**
     * ==========================================================
     * Test:
     * POST /api/graphs/{id}/nodes
     * ==========================================================
     *
     * NodeRequest:
     *
     * @NotBlank
     * private String label;
     *
     * A blank label should fail validation.
     *
     * Expected:
     *
     * HTTP 400 Bad Request
     */
    @Test
    @DisplayName("Should reject invalid node request")
    void shouldRejectInvalidNodeRequest() throws Exception {

        mockMvc.perform(
                        post("/api/graphs/{id}/nodes", 1L)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "label": ""
                                        }
                                        """)
                )

                .andExpect(status().isBadRequest())

                .andExpect(jsonPath("$.fieldErrors.label")
                        .exists());
    }

    /**
     * ==========================================================
     * Test:
     * POST /api/graphs/{id}/edges
     * ==========================================================
     *
     * EdgeRequest:
     *
     * @NotNull
     * private Double weight;
     *
     * The weight field is deliberately omitted.
     *
     * Bean Validation should reject the request before
     * GraphService.addEdge() is invoked.
     *
     * Expected:
     *
     * HTTP 400 Bad Request
     */
    @Test
    @DisplayName("Should reject invalid edge request")
    void shouldRejectInvalidEdgeRequest() throws Exception {

        mockMvc.perform(
                        post("/api/graphs/{id}/edges", 1L)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "source": "A",
                                            "destination": "B"
                                        }
                                        """)
                )

                .andExpect(status().isBadRequest())

                .andExpect(jsonPath("$.fieldErrors.weight")
                        .exists());
    }


}