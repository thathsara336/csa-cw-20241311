package com.smartcampus.filters;

import javax.ws.rs.container.*;
import javax.ws.rs.ext.Provider;

import java.io.IOException;
import java.util.logging.Logger;

/**
 * Part 5.5 — API Observability Filter
 *
 * Implements both ContainerRequestFilter and ContainerResponseFilter to log
 * every incoming request and outgoing response without polluting resource
 * methods.
 *
 * Advantage over inline Logger.info() calls: This is a cross-cutting concern —
 * logging applies to ALL endpoints uniformly. Doing it in a filter keeps
 * resource classes clean (single responsibility), eliminates duplication, and
 * allows logging behaviour to be changed in one place.
 */
@Provider
public class LoggingFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final Logger LOGGER = Logger.getLogger(LoggingFilter.class.getName());

    /**
     * Logs every incoming HTTP request: method + URI.
     */
    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        LOGGER.info(String.format("[REQUEST]  %s %s",
                requestContext.getMethod(),
                requestContext.getUriInfo().getRequestUri()));
    }

    /**
     * Logs every outgoing HTTP response: status code.
     */
    @Override
    public void filter(ContainerRequestContext requestContext,
            ContainerResponseContext responseContext) throws IOException {
        LOGGER.info(String.format("[RESPONSE] %s %s → HTTP %d",
                requestContext.getMethod(),
                requestContext.getUriInfo().getRequestUri(),
                responseContext.getStatus()));
    }
}
