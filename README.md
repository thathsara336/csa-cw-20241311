# Smart Campus Sensor & Room Management API

A RESTful API built with **JAX-RS (Jersey 2.32)** for managing campus rooms and IoT sensors as part of the University of Westminster 5COSC022W Client-Server Architectures coursework.

---

## Table of Contents

- [API Design Overview](#api-design-overview)
- [Project Structure](#project-structure)
- [Technology Stack](#technology-stack)
- [Build & Run Instructions](#build--run-instructions)
- [API Endpoints Reference](#api-endpoints-reference)
- [Sample curl Commands](#sample-curl-commands)
- [Conceptual Report — Question Answers](#conceptual-report--question-answers)

---

## API Design Overview

The Smart Campus API follows RESTful architectural principles to manage two primary resources — **Rooms** and **Sensors** — along with a sub-resource **SensorReadings**.

### Resource Hierarchy

```
GET  /api/v1                                  → Discovery / API metadata
GET  /api/v1/rooms                            → List all rooms
POST /api/v1/rooms                            → Create a room
GET  /api/v1/rooms/{roomId}                   → Get a specific room
DEL  /api/v1/rooms/{roomId}                   → Delete a room (blocked if sensors exist)

GET  /api/v1/sensors                          → List all sensors (optional ?type= filter)
POST /api/v1/sensors                          → Register a sensor
GET  /api/v1/sensors/{sensorId}               → Get a specific sensor
DEL  /api/v1/sensors/{sensorId}               → Delete a sensor

GET  /api/v1/sensors/{sensorId}/readings      → Get all readings for a sensor
POST /api/v1/sensors/{sensorId}/readings      → Add a new reading (updates sensor's currentValue)
GET  /api/v1/sensors/{sensorId}/readings/{id} → Get a specific reading
```

### Key Design Decisions

- **In-memory data store** using `ConcurrentHashMap` via a singleton `DataStore` class — no database used.
- **Referential integrity**: A sensor cannot be registered with a non-existent `roomId`; a room cannot be deleted while it has sensors.
- **Sub-Resource Locator pattern**: `SensorReadingResource` is a dedicated class invoked by a locator method in `SensorResource`, keeping classes focused.
- **Global exception handling**: All errors return structured JSON — no raw stack traces are ever exposed.
- **Request/Response logging** via a single `LoggingFilter` implementing both `ContainerRequestFilter` and `ContainerResponseFilter`.

---

## Project Structure

```
sc/
├── pom.xml
└── src/
    └── main/
        ├── java/com/smartcampus/
        │   ├── application/
        │   │   ├── SmartCampusApplication.java   # @ApplicationPath("/api/v1")
        │   │   └── DataStore.java                # Singleton in-memory store
        │   ├── models/
        │   │   ├── Room.java
        │   │   ├── Sensor.java
        │   │   └── SensorReading.java
        │   ├── resources/
        │   │   ├── DiscoveryResource.java         # GET /api/v1
        │   │   ├── RoomResource.java              # /api/v1/rooms
        │   │   ├── SensorResource.java            # /api/v1/sensors
        │   │   └── SensorReadingResource.java     # /api/v1/sensors/{id}/readings
        │   ├── exceptions/
        │   │   ├── RoomNotEmptyException.java
        │   │   ├── LinkedResourceNotFoundException.java
        │   │   └── SensorUnavailableException.java
        │   ├── mappers/
        │   │   ├── RoomNotEmptyExceptionMapper.java        # 409 Conflict
        │   │   ├── LinkedResourceNotFoundExceptionMapper.java # 422 Unprocessable Entity
        │   │   ├── SensorUnavailableExceptionMapper.java   # 403 Forbidden
        │   │   └── GlobalExceptionMapper.java              # 500 Internal Server Error
        │   └── filters/
        │       └── LoggingFilter.java             # Request & Response logging
        └── webapp/
            └── WEB-INF/
                └── web.xml
```

---

## Technology Stack

| Component | Technology |
|-----------|-----------|
| Language | Java 11 |
| Framework | JAX-RS via Jersey 2.32 |
| JSON | Jackson (jersey-media-json-jackson) |
| Build tool | Maven 3 |
| Server | Apache Tomcat (WAR deployment) |
| Data storage | ConcurrentHashMap (in-memory) |

---

## Build & Run Instructions

### Prerequisites

- Java 11 or higher installed
- Maven 3.6+ installed
- Apache Tomcat 9+ installed (or any servlet container)

### Step 1 — Clone the repository

```bash
git clone https://github.com/<your-username>/smart-campus-api.git
cd smart-campus-api/sc
```

### Step 2 — Build the project

```bash
mvn clean package
```

This produces `target/sc-1.war`.

### Step 3 — Deploy to Tomcat

Copy the WAR file to your Tomcat `webapps` directory:

```bash
cp target/sc-1.war /path/to/tomcat/webapps/sc.war
```

Then start Tomcat:

```bash
/path/to/tomcat/bin/startup.sh
```

### Step 4 — Verify the server is running

Open a browser or run:

```bash
curl http://localhost:8080/sc/api/v1
```

You should receive a JSON response with API metadata and resource links.

> **Note:** The context path is `/sc` based on the WAR filename. If you rename the WAR, adjust the base URL accordingly.

---

## API Endpoints Reference

### Discovery

| Method | Path | Description | Success |
|--------|------|-------------|---------|
| GET | `/api/v1` | Returns API metadata and HATEOAS links | 200 OK |

### Rooms

| Method | Path | Description | Success |
|--------|------|-------------|---------|
| GET | `/api/v1/rooms` | List all rooms | 200 OK |
| POST | `/api/v1/rooms` | Create a new room | 201 Created |
| GET | `/api/v1/rooms/{roomId}` | Get a specific room | 200 OK |
| DELETE | `/api/v1/rooms/{roomId}` | Delete a room (blocked if sensors exist) | 204 No Content |

### Sensors

| Method | Path | Description | Success |
|--------|------|-------------|---------|
| GET | `/api/v1/sensors` | List all sensors (optional `?type=` filter) | 200 OK |
| POST | `/api/v1/sensors` | Register a sensor (validates roomId exists) | 201 Created |
| GET | `/api/v1/sensors/{sensorId}` | Get a specific sensor | 200 OK |
| DELETE | `/api/v1/sensors/{sensorId}` | Delete a sensor | 204 No Content |

### Sensor Readings (Sub-Resource)

| Method | Path | Description | Success |
|--------|------|-------------|---------|
| GET | `/api/v1/sensors/{sensorId}/readings` | Get all readings for a sensor | 200 OK |
| POST | `/api/v1/sensors/{sensorId}/readings` | Add a reading (updates sensor's currentValue) | 201 Created |
| GET | `/api/v1/sensors/{sensorId}/readings/{readingId}` | Get a specific reading | 200 OK |

### Error Responses

| Status | Scenario |
|--------|----------|
| 400 Bad Request | Missing required fields |
| 403 Forbidden | POST reading to a MAINTENANCE sensor |
| 404 Not Found | Resource does not exist |
| 409 Conflict | Deleting a room that still has sensors |
| 415 Unsupported Media Type | Non-JSON request body |
| 422 Unprocessable Entity | Sensor registered with non-existent roomId |
| 500 Internal Server Error | Unexpected runtime errors (caught by global mapper) |

---

## Sample curl Commands

### 1. Discover the API

```bash
curl -X GET http://localhost:8080/sc/api/v1
```

**Expected response (200 OK):**
```json
{
  "api": "Smart Campus Sensor & Room Management API",
  "version": "1.0",
  "contact": "admin@smartcampus.ac.uk",
  "resources": {
    "rooms": "/api/v1/rooms",
    "sensors": "/api/v1/sensors"
  }
}
```

---

### 2. Create a Room

```bash
curl -X POST http://localhost:8080/sc/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{
    "id": "LIB-301",
    "name": "Library Quiet Study",
    "capacity": 50
  }'
```

**Expected response (201 Created):**
```json
{
  "id": "LIB-301",
  "name": "Library Quiet Study",
  "capacity": 50,
  "sensorIds": []
}
```

---

### 3. Register a Sensor (with referential integrity)

```bash
curl -X POST http://localhost:8080/sc/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{
    "id": "TEMP-001",
    "type": "Temperature",
    "status": "ACTIVE",
    "currentValue": 22.5,
    "roomId": "LIB-301"
  }'
```

**Expected response (201 Created):**
```json
{
  "id": "TEMP-001",
  "type": "Temperature",
  "status": "ACTIVE",
  "currentValue": 22.5,
  "roomId": "LIB-301"
}
```

---

### 4. Filter Sensors by Type

```bash
curl -X GET "http://localhost:8080/sc/api/v1/sensors?type=Temperature"
```

**Expected response (200 OK):**
```json
[
  {
    "id": "TEMP-001",
    "type": "Temperature",
    "status": "ACTIVE",
    "currentValue": 22.5,
    "roomId": "LIB-301"
  }
]
```

---

### 5. Post a Sensor Reading

```bash
curl -X POST http://localhost:8080/sc/api/v1/sensors/TEMP-001/readings \
  -H "Content-Type: application/json" \
  -d '{
    "value": 24.3
  }'
```

**Expected response (201 Created):**
```json
{
  "id": "a3f7b2c1-...",
  "timestamp": 1745401200000,
  "value": 24.3
}
```

The parent sensor's `currentValue` is also updated to `24.3`.

---

### 6. Attempt to Delete a Room with Active Sensors (demonstrates 409)

```bash
curl -X DELETE http://localhost:8080/sc/api/v1/rooms/LIB-301
```

**Expected response (409 Conflict):**
```json
{
  "error": "Room 'LIB-301' cannot be deleted. It still has active sensors assigned to it."
}
```

---

### 7. Attempt to Register a Sensor with a Non-Existent Room (demonstrates 422)

```bash
curl -X POST http://localhost:8080/sc/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{
    "id": "CO2-009",
    "type": "CO2",
    "status": "ACTIVE",
    "currentValue": 400,
    "roomId": "GHOST-999"
  }'
```

**Expected response (422 Unprocessable Entity):**
```json
{
  "error": "Room 'GHOST-999' does not exist. Cannot register sensor."
}
```

---

## Conceptual Report — Question Answers

### Part 1 — Service Architecture & Setup

#### Q1: JAX-RS Resource Lifecycle

By default, JAX-RS resource classes are **instantiated per request** — a fresh instance is created for every incoming HTTP request. This means instance variables inside resource classes are not shared between requests and any data stored there would be lost immediately after the response is sent.

This lifecycle directly impacts how shared in-memory data structures must be managed. If a `HashMap` were defined as an instance field of a resource class, every request would start with an empty map. To share state across requests, all data must be held in a **singleton** — in this project, the `DataStore` class uses the Singleton pattern and stores rooms and sensors in `ConcurrentHashMap` instances. `ConcurrentHashMap` is used rather than plain `HashMap` because multiple requests can arrive simultaneously on different threads. Without thread-safe collections, concurrent reads and writes could result in race conditions, corrupted data, or `ConcurrentModificationException`.

#### Q2: Hypermedia (HATEOAS)

Hypermedia As The Engine Of Application State (HATEOAS) is considered a hallmark of advanced RESTful design because it makes APIs **self-describing and navigable**. Rather than requiring clients to memorise or hard-code every endpoint URL, the server embeds links directly in its responses — guiding clients to available next actions.

This benefits client developers in several key ways:

- **Reduced dependency on static documentation** — the API itself communicates what can be done and where.
- **Resilience to change** — if the server restructures its URL paths, clients following embedded links adapt automatically without code changes.
- **Improved discoverability** — new developers can explore a live API by following links from the root endpoint, much like browsing a website.
- **Decoupled evolution** — server and client can evolve independently as long as the link semantics remain consistent.

In this project, `GET /api/v1` returns links to `/api/v1/rooms` and `/api/v1/sensors`, enabling clients to discover the primary resource collections from a single entry point.

---

### Part 2 — Room Management

#### Q1: Returning IDs vs Full Objects

Returning **only IDs** in a list response reduces payload size and network bandwidth — useful when clients only need references and will selectively fetch details for specific items. However, this forces clients to make *N* additional requests to retrieve full details for *N* rooms, increasing total latency.

Returning **full objects** increases the payload but allows clients to render complete information with a single request, improving user experience when all details are needed immediately. The ideal strategy depends on expected client behaviour: admin dashboards that display room cards favour full objects; autocomplete fields that just need IDs favour lean responses. Many production APIs offer both via field projection parameters.

#### Q2: DELETE Idempotency

The DELETE operation is **idempotent** in this implementation. REST's definition of idempotency requires that repeating the same request leaves the system in the same final state — not necessarily that every call returns the identical HTTP status code.

- The **first** `DELETE /api/v1/rooms/LIB-301` removes the room and returns **204 No Content**.
- Any **subsequent** identical request returns **404 Not Found** because the room no longer exists.

The end state of the system is the same in both cases: the room is absent. The 404 on repeat is not a side effect — it is the correct, expected behaviour. This is consistent with RFC 7231 guidance on DELETE semantics.

---

### Part 3 — Sensor Operations & Linking

#### Q1: `@Consumes(MediaType.APPLICATION_JSON)`

The `@Consumes(MediaType.APPLICATION_JSON)` annotation declares that the endpoint will only process requests whose `Content-Type` header is `application/json`. If a client sends a request body with `Content-Type: text/plain` or `Content-Type: application/xml`, JAX-RS rejects the request **before the method is even invoked** and returns **HTTP 415 Unsupported Media Type** automatically. This enforces input contract validation at the framework level, preventing malformed or incorrectly encoded data from reaching business logic entirely.

#### Q2: Query Parameter vs Path Parameter for Filtering

Using a query parameter (`/api/v1/sensors?type=CO2`) is the preferred approach for filtering collections because:

- **Optionality** — `?type=` is naturally optional; omitting it returns all sensors. A path segment like `/sensors/type/CO2` implies a mandatory structural distinction.
- **Multiple filters** — query parameters compose easily: `?type=CO2&status=ACTIVE`. Path-based filtering becomes unwieldy and ambiguous with multiple criteria.
- **REST resource identity** — a path segment implies a distinct resource. `/sensors/type/CO2` suggests "CO2" is a resource identifier, which is semantically incorrect — it is a filter criterion on a collection.
- **Caching** — path-based URLs are cached more aggressively; query parameters signal dynamic, filterable content to intermediaries.

Query parameters clearly communicate *"give me a filtered view of this collection"*, which aligns with REST principles for search and filtering.

---

### Part 4 — Deep Nesting with Sub-Resources

#### Q1: Sub-Resource Locator Benefits

The Sub-Resource Locator pattern delegates the handling of a nested path to a dedicated class. In `SensorResource`, the method annotated with `@Path("/{sensorId}/readings")` returns a `SensorReadingResource` instance instead of handling readings directly. JAX-RS then resolves the remaining path (`/`, `/{readingId}`) within that class.

This approach provides:

- **Separation of concerns** — each class manages one resource, making code easier to read and reason about.
- **Reduced class size** — a single monolithic controller handling `/sensors`, `/sensors/{id}`, and `/sensors/{id}/readings/{rid}` would quickly become unmanageable.
- **Independent testability** — `SensorReadingResource` can be unit-tested in isolation without needing the full sensor context.
- **Scalability** — adding new nested resources (e.g., `/readings/{id}/alerts`) only requires a new locator and class, not modifications to existing resource methods.

---

### Part 5 — Advanced Error Handling & Logging

#### Q1: HTTP 422 vs 404 for Missing Referenced Resources

HTTP **404 Not Found** indicates that the *requested endpoint URL* does not exist. When a client posts a valid JSON body to a valid URL but includes a `roomId` that refers to a non-existent room, the URL itself is perfectly valid — the issue lies within the **payload content**.

HTTP **422 Unprocessable Entity** is semantically more accurate because it signals: *"I understood your request and your JSON is syntactically correct, but I cannot fulfil it because the data relationships are invalid."* A 404 would mislead clients into thinking the `/sensors` endpoint is missing, whereas a 422 pinpoints the problem as a failed dependency inside the request body.

#### Q2: Stack Trace Security Risks

Exposing raw Java stack traces to external API consumers is a significant security risk because traces can reveal:

- **Internal package and class names**, which help attackers map the application's architecture.
- **Library names and versions**, enabling targeted attacks using known CVEs for those specific versions.
- **File paths on the server**, revealing directory structure and potentially OS information.
- **Database or connection details** if exceptions propagate from data-access layers.
- **Business logic flow**, showing attackers which code paths exist and how errors are triggered.

A `GlobalExceptionMapper<Throwable>` is implemented in this project to intercept all unhandled runtime errors and return a generic **500 Internal Server Error** JSON message, ensuring no internal detail is ever leaked to the client.

#### Q3: JAX-RS Filters for Cross-Cutting Concerns

Implementing logging in a single `LoggingFilter` class (rather than manually adding `Logger.info()` calls to every resource method) is advantageous for several reasons:

- **DRY principle** — logging logic is written once and applied automatically to all endpoints.
- **Consistency** — every request and response is logged in the same format, making log analysis reliable.
- **Maintainability** — changing the log format or level requires editing one file, not dozens of resource methods.
- **Separation of concerns** — resource methods remain focused purely on business logic, improving readability.
- **No risk of omission** — a new endpoint added by any developer is automatically logged without requiring them to remember to add a logging statement.

This is the same principle behind aspect-oriented programming — cross-cutting concerns are handled declaratively and centrally.
