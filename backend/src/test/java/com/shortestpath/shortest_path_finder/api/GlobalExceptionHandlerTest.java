package com.shortestpath.shortest_path_finder.api;

import com.shortestpath.shortest_path_finder.api.controller.GraphController;
import com.shortestpath.shortest_path_finder.api.service.GraphService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.shortestpath.shortest_path_finder.api.exception.GlobalExceptionHandler;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ===============================================================
 * GlobalExceptionHandlerTest
 * ===============================================================
 *
 * Tests the application's centralized exception handling.
 *
 * We intentionally trigger exceptions from the mocked service
 * and verify that GlobalExceptionHandler converts them into
 * proper HTTP responses.
 */
@WebMvcTest(GraphController.class)
@Import(GlobalExceptionHandler.class)
class GlobalExceptionHandlerTest {

    /**
     * Mock MVC client.
     */
    @Autowired
    private MockMvc mockMvc;

    /**
     * Mock GraphService.
     *
     * The controller will call this mock instead of the
     * real service.
     */
    @MockitoBean
    private GraphService graphService;

    /**
     * ==========================================================
     * Graph does not exist.
     * ==========================================================
     *
     * Service throws:
     *
     * IllegalArgumentException
     *
     * GlobalExceptionHandler should convert it into:
     *
     * HTTP 404 Not Found
     */
    @Test
    @DisplayName("Should return 404 when graph is not found")
    void shouldReturn404WhenGraphNotFound() throws Exception {

        when(graphService.getGraph(9999L))
                .thenThrow(
                        new IllegalArgumentException(
                                "Graph with ID 9999 not found."
                        )
                );

        mockMvc.perform(
                        get("/api/graphs/{id}", 9999L)
                )

                .andExpect(status().isNotFound())

                .andExpect(jsonPath("$.status")
                        .value(404))

                .andExpect(jsonPath("$.error")
                        .value("Not Found"))

                .andExpect(jsonPath("$.message")
                        .value("Graph with ID 9999 not found."));
    }

    /**
     * ==========================================================
     * Bean Validation failure.
     * ==========================================================
     *
     * GraphRequest:
     *
     * @NotNull
     * private Boolean directed;
     *
     * We send an empty JSON object.
     *
     * Spring validation fails BEFORE the controller method
     * executes.
     *
     * GlobalExceptionHandler should return:
     *
     * HTTP 400 Bad Request
     */
    @Test
    @DisplayName("Should return 400 when GraphRequest validation fails")
    void shouldReturn400WhenGraphRequestFailsValidation()
            throws Exception {

        mockMvc.perform(
                        post("/api/graphs")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                        }
                                        """)
                )

                .andExpect(status().isBadRequest())

                .andExpect(jsonPath("$.status")
                        .value(400))

                .andExpect(jsonPath("$.error")
                        .value("Bad Request"))

                .andExpect(jsonPath("$.fieldErrors.directed")
                        .exists());
    }
}