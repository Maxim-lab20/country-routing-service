# Country Routing Service

A Spring Boot REST service that calculates land routes between countries using graph traversal algorithms.

## Features

- REST endpoint for calculating land routes between any two countries
- Efficient BFS algorithm for shortest path finding
- Loads country border data from external JSON source
- Handles disconnected regions and island nations

## Requirements

- Java 17 or higher
- Maven 3.6 or higher

## Building

```bash
mvn clean install
```

This will compile the code, run all tests, and package the application into a JAR file.

## Running

### Using Maven

```bash
mvn spring-boot:run
```

### Using JAR

```bash
java -jar target/country-routing-service-1.0.0.jar
```

The application will start on port 8080 by default.

## API Usage

### Get Route Between Countries

**Endpoint:** `GET /routing/{origin}/{destination}`

**Path Parameters:**
- `origin`: 3-letter country code (e.g., "CZE")
- `destination`: 3-letter country code (e.g., "ITA")

**Success Response (200 OK):**
```json
{
  "route": ["CZE", "AUT", "ITA"]
}
```

**Error Response (400 Bad Request):**
```json
{
  "timestamp": "2026-05-20T13:30:00",
  "error": "No land route found from CZE to JPN",
  "code": "NO_ROUTE_FOUND"
}
```

### Example Requests

```bash
# Czech Republic to Italy
curl http://localhost:8080/routing/CZE/ITA

# USA to Canada (direct border)
curl http://localhost:8080/routing/USA/CAN

# Lowercase codes also work
curl http://localhost:8080/routing/cze/ita
```

## Testing

Run all tests:
```bash
mvn test
```

Run specific test class:
```bash
mvn test -Dtest=RoutingControllerTest
```

## Configuration

Application configuration is in `src/main/resources/application.yml`:

```yaml
country:
  data:
    url: https://raw.githubusercontent.com/mledoze/countries/master/countries.json
    cache-ttl: 3600000

server:
  port: 8080
```

## Project Structure

```
country-routing-service/
├── src/main/java/com/country/routing/
│   ├── controller/         # REST endpoints
│   ├── service/            # Business logic
│   ├── graph/              # BFS algorithm implementation
│   ├── dto/                # Data transfer objects
│   ├── exception/          # Custom exceptions
│   └── config/             # Spring configuration
└── src/test/java/          # Unit and integration tests
```

## Data Source

Country border data is loaded from: https://raw.githubusercontent.com/mledoze/countries/master/countries.json
