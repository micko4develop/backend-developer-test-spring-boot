# Land Route Service

A Spring Boot REST API that finds the shortest land border route between two countries using BFS algorithm.

## Quick Start

1. Clone or navigate to the project directory
2. Build and run:

```bash
mvn clean package
java -jar target/land-route-service-0.0.1-SNAPSHOT.jar
```

The service listens on `http://localhost:8080`.

## API

**GET** `/routing/{origin}/{destination}`

- `origin` and `destination`: ISO 3166-1 alpha-3 country codes
- Returns: `{"route": ["CZE","AUT","ITA"]}` (200 OK)
- If no route exists: 400 Bad Request

### Example

```bash
curl http://localhost:8080/routing/CZE/ITA
```

Response:
```json
{
  "route": ["CZE","AUT","ITA"]
}
```

## Architecture

- **Controller**: Handles HTTP requests at `/routing/{origin}/{destination}`
- **Service**: Implements BFS algorithm to find the shortest land route
- **Model**: Country data with borders information
- **Data Source**: GitHub countries JSON API (loaded at startup)

## Algorithm

Uses **Breadth-First Search (BFS)** to find the shortest path:
1. Loads country data from GitHub on startup (cached in memory)
2. Builds implicit graph from border relationships
3. BFS traverses the graph level by level
4. Returns the first path found (guaranteed shortest with equal-weight edges)
5. Time complexity: O(N + E) where N = countries, E = borders

## Testing

### Postman
1. Create GET request
2. URL: `http://localhost:8080/routing/CZE/ITA`
3. Send and verify 200 OK response

### Terminal
```bash
curl http://localhost:8080/routing/USA/MEX
```

## Requirements

- Java 17+
- Maven 3.8+
- Internet connection (for initial data fetch)

## Notes

- Country data fetched from: `https://raw.githubusercontent.com/mledoze/countries/master/countries.json`
- Data cached in memory after first load
- BFS ensures optimal (shortest) route with minimum border crossings
