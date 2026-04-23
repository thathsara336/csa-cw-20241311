package com.smartcampus.application;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;

/**
 * JAX-RS Application configuration.
 *
 * Default Lifecycle Note: By default, JAX-RS resource classes are per-request
 * scoped — a new instance is created for every incoming HTTP request. This
 * means instance variables CANNOT be used to store shared state. To share data
 * across requests, we use static data stores (DataStore) which act as
 * singletons.
 */
@ApplicationPath("/api/v1")
public class SmartCampusApplication extends Application {
    // Jersey auto-discovers @Path and @Provider classes via classpath scanning.
    // No need to register them explicitly here.
}
