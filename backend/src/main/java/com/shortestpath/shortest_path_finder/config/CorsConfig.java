package com.shortestpath.shortest_path_finder.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * ===============================================================
 * CorsConfig
 * ===============================================================
 *
 * This class configures Cross-Origin Resource Sharing (CORS)
 * for the Spring Boot application.
 *
 * Why do we need CORS?
 *
 * During development:
 *
 * Frontend (React + Vite)
 *      http://localhost:5173
 *
 * Backend (Spring Boot)
 *      http://localhost:8080
 *
 * Although both are running on your local machine,
 * they are considered DIFFERENT ORIGINS because their
 * ports are different.
 *
 * Browser Security:
 *
 * By default, browsers block JavaScript running on one
 * origin from making requests to another origin.
 *
 * This protection is called the Same-Origin Policy.
 *
 * Without this configuration, every fetch() call from
 * React to Spring Boot would fail with a CORS error.
 *
 * This configuration tells Spring:
 *
 * "Requests coming from http://localhost:5173
 * are allowed to access our REST API."
 */
@Configuration
public class CorsConfig {

    /**
     * Creates a WebMvcConfigurer bean.
     *
     * Spring automatically detects this bean during
     * application startup and applies the CORS rules
     * defined below.
     */
    @Bean
    public WebMvcConfigurer corsConfigurer() {

        /*
         * Return an anonymous implementation of
         * WebMvcConfigurer.
         *
         * We only override the method we care about:
         * addCorsMappings().
         */
        return new WebMvcConfigurer() {

            /**
             * Configure CORS mappings.
             *
             * Spring calls this automatically during
             * application startup.
             */
            @Override
            public void addCorsMappings(CorsRegistry registry) {

                registry

                        /*
                         * Apply these CORS rules only to
                         * REST endpoints under /api/.
                         *
                         * Examples:
                         *
                         * /api/graphs
                         * /api/graphs/1
                         * /api/graphs/1/nodes
                         *
                         * Other endpoints remain unaffected.
                         */
                        .addMapping("/api/**")

                        /*
                         * Allow requests only from the
                         * Vite development server.
                         *
                         * This is much safer than allowing
                         * every origin using "*".
                         */
                        .allowedOrigins("http://localhost:5173")

                        /*
                         * Allow only the HTTP methods
                         * used by our REST API.
                         */
                        .allowedMethods(
                                "GET",
                                "POST",
                                "PUT",
                                "DELETE",
                                "OPTIONS"
                        )

                        /*
                         * Allow any request headers.
                         *
                         * Examples:
                         *
                         * Content-Type
                         * Authorization
                         * Accept
                         *
                         * Suitable for local development.
                         */
                        .allowedHeaders("*");
            }
        };
    }
}