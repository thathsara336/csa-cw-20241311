package com.smartcampus.mappers;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Part 5.4 — Global safety net: catches ALL unhandled Throwables.
 *
 * Security rationale for hiding stack traces: - Stack traces reveal internal
 * package names, class names, and library versions, which an attacker can use
 * to identify known CVEs or craft targeted exploits. - They expose the
 * application's internal logic/flow, aiding reverse-engineering. - They may
 * disclose server paths, database names, or other configuration secrets.
 */
@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOGGER = Logger.getLogger(GlobalExceptionMapper.class.getName());

    @Override
    public Response toResponse(Throwable ex) {
        // Log the real exception internally for developers — never expose to clients
        LOGGER.log(Level.SEVERE, "Unhandled exception caught by global mapper", ex);

        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of(
                        "status", 500,
                        "error", "Internal Server Error",
                        "message", "An unexpected error occurred. Please contact support."
                ))
                .build();
    }
}
