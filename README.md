# Country Route Service

A Spring Boot REST service that finds the shortest possible land route between two countries. Countries are identified by their three-letter `cca3` codes.

## Technology stack

- Java 21
- Spring Boot 3 and Spring MVC
- Jackson
- Maven Wrapper
- JUnit 5 and MockMvc

## Design

Countries are represented as vertices of an undirected, unweighted graph. A shared land border is an edge. The graph is built once during application startup from the bundled [`countries.json`](https://raw.githubusercontent.com/mledoze/countries/master/countries.json) dataset. 
Invalid records are ignored, edges are made bidirectional, duplicate neighbors are removed, and adjacency lists are sorted to keep route selection deterministic. The resulting graph is immutable.

Routing uses breadth-first search (BFS), with a queue, a visited set, and a predecessor map. 
BFS returns a route with the minimum number of border crossings and stops as soon as it discovers the destination. 
Its time complexity is `O(V + E)` and its space complexity is `O(V)`.

## Build and run

Requirements: Java 21. Maven does not need to be installed because the Maven Wrapper is included.

```bash
./mvnw clean verify
./mvnw spring-boot:run
```

Alternatively, run the verified executable JAR:

```bash
java -jar target/country-route-service-0.0.1-SNAPSHOT.jar
```

The application loads its country data from `src/main/resources/data/countries.json`; it does not make network calls at startup or while serving requests.

## API

```http
GET /routing/{origin}/{destination}
```

Codes are case-insensitive. Both countries must exist in the bundled dataset. A successful request returns HTTP 200:

```bash
curl http://localhost:8080/routing/CZE/ITA
```

```json
{"route":["CZE","AUT","ITA"]}
```

When both countries exist but no land route is possible, or when a code is malformed or unknown, the service returns HTTP 400:

```bash
curl -i http://localhost:8080/routing/CZE/AUS
```

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "No land route found from CZE to AUS",
  "path": "/routing/CZE/AUS"
}
```

If origin and destination are the same valid country, the route contains that country only.

## Assumptions

- Only land borders declared by valid countries in the dataset are considered.
- Border data is normalized into an undirected graph even if the source lists an edge in one direction only.
- When several shortest routes exist, alphabetically sorted neighbors determine the returned route.
