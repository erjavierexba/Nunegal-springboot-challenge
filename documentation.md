# Similar Products Microservice

Technical Documentation

## Overview

This project implements a reactive microservice using Spring Boot
(WebFlux) that exposes an endpoint to retrieve detailed information
about similar products.

The service integrates with an external mock API to: - Retrieve similar
product IDs - Retrieve detailed product information

The application was developed following reactive programming principles
using Project Reactor (Mono / Flux).

------------------------------------------------------------------------

## Architecture

The application follows a layered architecture:

Controller → Service → Client → External API

### Components

-   **Controller**
    -   Exposes REST endpoint:\
        `GET /product/{productId}/similar`
    -   Returns a list of detailed similar products.
-   **Service (Business Logic)**
    -   Validates if the base product exists.
    -   Retrieves similar product IDs.
    -   Fetches product details for each similar product.
    -   Preserves order using `concatMap`.
    -   Filters out non-existing similar products.
-   **Client (WebClient)**
    -   Uses Spring WebFlux `WebClient` to communicate with external
        APIs.
    -   Handles 404 responses safely.
    -   Applies request timeouts.
-   **Exception Handling**
    -   Custom `ProductNotFoundException`
    -   Global exception handler returning HTTP 404 for non-existing
        base products.

------------------------------------------------------------------------

## External APIs Used

### 1. Similar IDs API

`GET /product/{productId}/similarids`\
Returns: List of product IDs.

Example:

``` json
[2,3,4]
```

### 2. Product Detail API

`GET /product/{productId}`\
Returns detailed product information.

Example:

``` json
{
  "id": "2",
  "name": "Dress",
  "price": 19.99,
  "availability": true
}
```

------------------------------------------------------------------------

## Main Endpoint Implemented

### GET /product/{productId}/similar

Returns an ordered list of detailed similar products.

Behavior:

-   If base product does not exist → 404
-   If similar product does not exist → it is ignored
-   Order is preserved as returned by similarids API

Example response:

``` json
[
  {
    "id": "2",
    "name": "Dress",
    "price": 19.99,
    "availability": true
  },
  {
    "id": "3",
    "name": "Blazer",
    "price": 29.99,
    "availability": false
  }
]
```

------------------------------------------------------------------------

## Reactive Flow

1.  Validate base product exists:
    -   `getProductDetail(productId)`
    -   If empty → throw `ProductNotFoundException`
2.  Retrieve similar IDs:
    -   `getSimilarIds(productId)`
3.  Convert list to Flux:
    -   `Flux.fromIterable(ids)`
4.  Retrieve each product detail:
    -   `concatMap(client::getProductDetail)`
5.  Collect results:
    -   `collectList()`

------------------------------------------------------------------------

## Error Handling Strategy

-   404 from external product detail API is converted into
    `Mono.empty()`.
-   Base product missing → propagated as 404.
-   Similar products missing → filtered out.
-   Timeouts applied to external calls.

------------------------------------------------------------------------

## Networking & Load Testing

Load testing was performed using **k6** inside Docker.

### Challenge Faced

Docker containers could not initially access the Spring Boot service
running on the host machine.

## Technologies Used

-   Java 17
-   Spring Boot 4
-   Spring WebFlux
-   Project Reactor
-   Maven
-   Docker / Docker Compose
-   k6 (Load Testing)
-   InfluxDB
-   Grafana

------------------------------------------------------------------------

## Key Design Decisions

-   Reactive stack for non-blocking performance
-   Order preservation using `concatMap`
-   Explicit 404 handling for business correctness
-   Timeout protection on external API calls
-   Separation of concerns (Controller / Service / Client)

------------------------------------------------------------------------

## Conclusion

The Similar Products microservice successfully:

-   Aggregates data from external APIs
-   Maintains order and correctness
-   Handles errors robustly
-   Supports load testing via Dockerized k6
-   Follows clean architecture and reactive design principles

The service is production-ready for reactive environments and scalable
microservice ecosystems.