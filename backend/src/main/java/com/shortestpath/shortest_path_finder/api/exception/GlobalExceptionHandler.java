package com.shortestpath.shortest_path_finder.api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * ===============================================================
 * GlobalExceptionHandler
 * ===============================================================
 *
 * This class provides centralized exception handling for the
 * entire REST API.
 *
 * Instead of every controller having to catch exceptions,
 * Spring automatically routes matching exceptions here.
 *
 *                 Client
 *                    │
 *                    ▼
 *             GraphController
 *                    │
 *                    ▼
 *             GraphService
 *                    │
 *              Exception Thrown
 *                    │
 *                    ▼
 *        GlobalExceptionHandler
 *                    │
 *                    ▼
 *            JSON Error Response
 *
 * ===============================================================
 * Why @RestControllerAdvice?
 * ===============================================================
 *
 * @RestControllerAdvice combines:
 *
 *      @ControllerAdvice
 *                 +
 *      @ResponseBody
 *
 * It applies globally to every @RestController in the
 * application and automatically serializes returned objects
 * into JSON.
 *
 * Benefits:
 *
 * • Centralized error handling
 * • Consistent API responses
 * • Cleaner controller code
 * • Easier maintenance
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * ==========================================================
     * Handles IllegalArgumentException.
     * ==========================================================
     *
     * Examples:
     *
     * • Graph not found
     * • Node not found
     * • Invalid graph ID
     * • Invalid request parameters
     *
     * These represent situations where the client requested
     * something that does not exist or supplied invalid input.
     *
     * Response:
     *
     * HTTP 404 Not Found
     *
     * Example JSON:
     *
     * {
     *     "timestamp": "...",
     *     "status": 404,
     *     "error": "Not Found",
     *     "message": "Graph with ID 5 not found."
     * }
     *
     * @param ex Exception that was thrown
     * @return JSON error response
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(
            IllegalArgumentException ex) {

        Map<String, Object> errorBody = new LinkedHashMap<>();

        errorBody.put("timestamp", Instant.now().toString());
        errorBody.put("status", HttpStatus.NOT_FOUND.value());
        errorBody.put("error", HttpStatus.NOT_FOUND.getReasonPhrase());
        errorBody.put("message", ex.getMessage());

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(errorBody);
    }

    /**
     * ==========================================================
     * Handles Bean Validation failures.
     * ==========================================================
     *
     * This method is automatically called whenever a request
     * DTO annotated with @Valid fails validation.
     *
     * Example:
     *
     * {
     *     "label": ""
     * }
     *
     * where:
     *
     * @NotBlank
     * private String label;
     *
     * will trigger this handler.
     *
     * Response:
     *
     * HTTP 400 Bad Request
     *
     * Example JSON:
     *
     * {
     *     "timestamp": "...",
     *     "status": 400,
     *     "error": "Bad Request",
     *     "message": "Validation failed.",
     *     "fieldErrors": {
     *         "label": "Label must not be blank."
     *     }
     *
     * }
     *
     * @param ex Validation exception
     * @return JSON error response
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(
            MethodArgumentNotValidException ex) {

        /*
         * Holds:
         *
         * field name
         *        │
         *        ▼
         * validation message
         */
        Map<String, String> fieldErrors = new LinkedHashMap<>();

        /*
         * Extract every validation failure.
         */
        ex.getBindingResult()
                .getFieldErrors()
                .forEach(fieldError ->
                        fieldErrors.put(
                                fieldError.getField(),
                                fieldError.getDefaultMessage()
                        ));

        Map<String, Object> errorBody = new LinkedHashMap<>();

        errorBody.put("timestamp", Instant.now().toString());
        errorBody.put("status", HttpStatus.BAD_REQUEST.value());
        errorBody.put("error", HttpStatus.BAD_REQUEST.getReasonPhrase());
        errorBody.put("message", "Validation failed.");
        errorBody.put("fieldErrors", fieldErrors);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errorBody);
    }

    /**
     * ==========================================================
     * Catch-all exception handler.
     * ==========================================================
     *
     * This is the application's final safety net.
     *
     * Any exception not handled by a more specific
     * @ExceptionHandler method will arrive here.
     *
     * We intentionally DO NOT expose:
     *
     * ex.getMessage()
     *
     * because internal exception messages may reveal
     * implementation details that should not be exposed
     * to API clients.
     *
     * Response:
     *
     * HTTP 500 Internal Server Error
     *
     * Example JSON:
     *
     * {
     *     "timestamp": "...",
     *     "status": 500,
     *     "error": "Internal Server Error",
     *     "message": "An unexpected error occurred."
     * }
     *
     * @param ex Unexpected exception
     * @return Generic error response
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleUnexpected(
            Exception ex) {

        Map<String, Object> errorBody = new LinkedHashMap<>();

        errorBody.put("timestamp", Instant.now().toString());
        errorBody.put(
                "status",
                HttpStatus.INTERNAL_SERVER_ERROR.value()
        );
        errorBody.put(
                "error",
                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase()
        );
        errorBody.put(
                "message",
                "An unexpected error occurred."
        );

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(errorBody);
    }
}