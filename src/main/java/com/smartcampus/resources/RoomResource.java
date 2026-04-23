package com.smartcampus.resources;

import com.smartcampus.application.DataStore;
import com.smartcampus.exceptions.RoomNotEmptyException;
import com.smartcampus.models.Room;
import com.smartcampus.models.Sensor;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import java.util.Collection;
import java.util.Map;

/**
 * Part 2 — Room Resource Manages /api/v1/rooms
 */
@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RoomResource {

    private final DataStore store = DataStore.getInstance();

    // ── GET /api/v1/rooms ─────────────────────────────────────────────────────
    @GET
    public Response getAllRooms() {
        Collection<Room> rooms = store.getRooms().values();
        return Response.ok(rooms).build();
    }

    // ── POST /api/v1/rooms ────────────────────────────────────────────────────
    @POST
    public Response createRoom(Room room) {
        if (room == null || room.getId() == null || room.getId().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(errorBody("Room ID is required."))
                    .build();
        }
        if (store.getRoom(room.getId()) != null) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(errorBody("A room with ID '" + room.getId() + "' already exists."))
                    .build();
        }
        store.putRoom(room.getId(), room);
        return Response.status(Response.Status.CREATED).entity(room).build();
    }

    // ── GET /api/v1/rooms/{roomId} ────────────────────────────────────────────
    @GET
    @Path("/{roomId}")
    public Response getRoomById(@PathParam("roomId") String roomId) {
        Room room = store.getRoom(roomId);
        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(errorBody("Room '" + roomId + "' not found."))
                    .build();
        }
        return Response.ok(room).build();
    }

    // ── DELETE /api/v1/rooms/{roomId} ─────────────────────────────────────────
    /**
     * Business logic: A room cannot be deleted if it still has sensors
     * assigned. Throws RoomNotEmptyException → mapped to HTTP 409 Conflict.
     *
     * Idempotency: DELETE is idempotent in REST theory, but in this
     * implementation the first DELETE succeeds (204) and subsequent calls
     * return 404. This is a valid and common approach: the end state (room
     * absent) is the same, even if the status codes differ on repeated calls.
     */
    @DELETE
    @Path("/{roomId}")
    public Response deleteRoom(@PathParam("roomId") String roomId) {
        Room room = store.getRoom(roomId);
        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(errorBody("Room '" + roomId + "' not found."))
                    .build();
        }

        // Safety check: block deletion if any sensors are still linked
        boolean hasSensors = store.getSensors().values().stream()
                .anyMatch(s -> roomId.equals(s.getRoomId()));

        if (hasSensors) {
            throw new RoomNotEmptyException(roomId);
        }

        store.deleteRoom(roomId);
        return Response.noContent().build(); // 204 No Content
    }

    // ── Helper ────────────────────────────────────────────────────────────────
    private Map<String, String> errorBody(String message) {
        return Map.of("error", message);
    }
}
