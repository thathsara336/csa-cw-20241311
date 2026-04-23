package com.smartcampus.exceptions;

/**
 * Part 5.3 — Thrown when a reading POST is attempted on a MAINTENANCE sensor.
 * Mapped to HTTP 403 Forbidden by SensorUnavailableExceptionMapper.
 */
public class SensorUnavailableException extends RuntimeException {

    private final String sensorId;

    public SensorUnavailableException(String sensorId) {
        super("Sensor '" + sensorId + "' is currently under MAINTENANCE and cannot accept new readings.");
        this.sensorId = sensorId;
    }

    public String getSensorId() {
        return sensorId;
    }
}
