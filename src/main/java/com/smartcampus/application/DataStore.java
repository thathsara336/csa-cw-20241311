package com.smartcampus.application;

import com.smartcampus.models.Room;
import com.smartcampus.models.Sensor;
import com.smartcampus.models.SensorReading;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Singleton in-memory data store.
 *
 * ConcurrentHashMap is used instead of HashMap to prevent race conditions
 * when multiple requests access/modify the data simultaneously. Since JAX-RS
 * creates a new resource instance per request, shared mutable state must be
 * thread-safe.
 */
public class DataStore {

    // Singleton instance
    private static final DataStore INSTANCE = new DataStore();

    // Thread-safe maps for all entities
    private final Map<String, Room> rooms = new ConcurrentHashMap<>();
    private final Map<String, Sensor> sensors = new ConcurrentHashMap<>();
    private final Map<String, List<SensorReading>> sensorReadings = new ConcurrentHashMap<>();

    private DataStore() {
        seedData();
    }

    public static DataStore getInstance() {
        return INSTANCE;
    }

    // ── Room operations ─────────────────────────────────────────────────────

    public Map<String, Room> getRooms() {
        return rooms;
    }

    public Room getRoom(String id) {
        return rooms.get(id);
    }

    public void putRoom(String id, Room room) {
        rooms.put(id, room);
    }

    public boolean deleteRoom(String id) {
        return rooms.remove(id) != null;
    }

    // ── Sensor operations ────────────────────────────────────────────────────

    public Map<String, Sensor> getSensors() {
        return sensors;
    }

    public Sensor getSensor(String id) {
        return sensors.get(id);
    }

    public void putSensor(String id, Sensor sensor) {
        sensors.put(id, sensor);
    }

    public boolean deleteSensor(String id) {
        return sensors.remove(id) != null;
    }

    // ── SensorReading operations ──────────────────────────────────────────────

    public List<SensorReading> getReadings(String sensorId) {
        return sensorReadings.getOrDefault(sensorId, new ArrayList<>());
    }

    public void addReading(String sensorId, SensorReading reading) {
        sensorReadings.computeIfAbsent(sensorId, k -> new ArrayList<>()).add(reading);
    }

    // ── Seed data ─────────────────────────────────────────────────────────────

    private void seedData() {
        // Sample rooms
        Room r1 = new Room("LIB-301", "Library Quiet Study", 50);
        Room r2 = new Room("LAB-101", "Computer Science Lab", 30);
        rooms.put(r1.getId(), r1);
        rooms.put(r2.getId(), r2);

        // Sample sensors
        Sensor s1 = new Sensor("TEMP-001", "Temperature", "ACTIVE", 22.5, "LIB-301");
        Sensor s2 = new Sensor("CO2-001", "CO2", "ACTIVE", 400.0, "LAB-101");
        Sensor s3 = new Sensor("OCC-001", "Occupancy", "MAINTENANCE", 0.0, "LIB-301");
        sensors.put(s1.getId(), s1);
        sensors.put(s2.getId(), s2);
        sensors.put(s3.getId(), s3);

        // Link sensors to rooms
        r1.getSensorIds().add(s1.getId());
        r1.getSensorIds().add(s3.getId());
        r2.getSensorIds().add(s2.getId());
    }
}
