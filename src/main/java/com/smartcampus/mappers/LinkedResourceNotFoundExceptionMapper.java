package com.smartcampus.mappers;

import com.smartcampus.exceptions.LinkedResourceNotFoundException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

import java.util.Map;

/**
 * Part 5.2 — Maps LinkedResourceNotFoundException to HTTP 422 Unprocessable
 * Entity.
 *
 * 422 is preferred over 404 because: - The REQUEST ITSELF is syntactically
 * valid JSON. - The error is a semantic/business-logic failure: a referenced
 * entity doesn't exist. - 404 implies the URL path was not found; here the URL
 * is correct but the payload references a non-existent resource (roomId), which
 * is an unprocessable entity.
 */
@Provider
public class LinkedResourceNotFoundExceptionMapper implements ExceptionMapper<LinkedResourceNotFoundException> {

    @Override
    public Response toResponse(LinkedResourceNotFoundException ex) {
        return Response.status(422) // 422 Unprocessable Entity
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of(
                        "status", 422,
                        "error", "Unprocessable Entity",
                        "message", ex.getMessage()
                ))
                .build();
    }
}
