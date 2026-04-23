package com.smartcampus.resources;

import com.smartcampus.application.DataStore;
import com.smartcampus.exceptions.SensorUnavailableException;
import com.smartcampus.models.Sensor;
import com.smartcampus.models.SensorReading;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import java.util.List;
import java.util.Map;

/**
 * Part 4 — SensorReading Sub-Resource Handles
 * /api/v1/sensors/{sensorId}/readings
 *
 * Instantiated by SensorResource's sub-resource locator. The sensorId context
 * is passed in via the constructor.
 */
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorReadingResource {

    private final String sensorId;
    private final DataStore store = DataStore.getInstance();

    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }

    // ── GET /api/v1/sensors/{sensorId}/readings ───────────────────────────────
    @GET
    public Response getReadings() {
        List<SensorReading> readings = store.getReadings(sensorId);
        return Response.ok(readings).build();
    }

    // ── POST /api/v1/sensors/{sensorId}/readings ──────────────────────────────
    /**
     * Appends a new reading for this sensor.
     *
     * State Constraint: If sensor status is "MAINTENANCE", the sensor is
     * physically disconnected and cannot accept new readings → throws
     * SensorUnavailableException → mapped to HTTP 403 Forbidden.
     *
     * Side Effect: Updates the parent sensor's currentValue to ensure data
     * consistency.
     */
    @POST
    public Response addReading(SensorReading reading) {
        Sensor sensor = store.getSensor(sensorId);

        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException(sensorId);
        }

        if (reading == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(errorBody("Reading body is required."))
                    .build();
        }

        // Auto-generate ID and timestamp if not provided
        SensorReading newReading = new SensorReading(reading.getValue());

        store.addReading(sensorId, newReading);

        // Side effect: keep parent sensor's currentValue in sync
        sensor.setCurrentValue(newReading.getValue());

        return Response.status(Response.Status.CREATED).entity(newReading).build();
    }

    // ── Helper ────────────────────────────────────────────────────────────────
    private Map<String, String> errorBody(String message) {
        return Map.of("error", message);
    }
}
