# AuraYard - Smart Container Logistics API

AuraYard is a backend API for managing container yard operations. It supports container allocation, movement, checkout, and tracking using a 3D coordinate system (X, Y, Z), while enforcing physical and logistics constraints common in real-world container yards.

## Features

- 3D coordinate-based container placement
- Gravity validation for stacked containers
- LIFO validation based on exit dates
- Blocking prevention for move and checkout operations
- Full audit trail for allocations, moves, and departures
- Reshuffle cost calculation
- Stateless authentication with JWT
- Interactive API documentation with OpenAPI / Swagger

## Tech Stack

- Java 24
- Spring Boot 4.x
- PostgreSQL
- Spring Security + JWT
- SpringDoc OpenAPI
- Docker & Docker Compose

## Environment Variables

The application uses environment variables for configuration.

Main variables include:

- `APP_NAME`
- `DB_HOST`
- `DB_PORT`
- `DB_NAME`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JPA_DDL_AUTO`
- `JPA_SHOW_SQL`
- `JPA_FORMAT_SQL`
- `YARD_MAX_X`
- `YARD_MAX_Y`
- `YARD_MAX_Z`
- `YARD_MOVE_COST`
- `JWT_SECRET_KEY`
- `JWT_EXPIRATION`

## Running in Development

### Prerequisites

- Java
- Maven
- Docker / Docker Desktop

### Database

Start PostgreSQL with Docker Compose.

### Backend

Run the Spring Boot application with the appropriate development environment variables.

## API Documentation

Local Swagger UI:

`http://localhost:8080/swagger-ui/index.html`

## Live Demo / Deployment

- API Base URL: `https://aurayard-api.samuelparente.pt`
- Swagger UI: `https://aurayard-api.samuelparente.pt/swagger-ui/index.html`

## Main Endpoints

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | `/api/v1/auth/login` | Authenticate and retrieve JWT | Public |
| POST | `/api/v1/yard/allocate` | Allocate a new container | JWT |
| PUT | `/api/v1/yard/move/{id}` | Move an existing container | JWT |
| GET | `/api/v1/yard/{id}/history` | Get movement history | JWT |
| GET | `/api/v1/yard/cost/{id}` | Get reshuffle cost | JWT |
| GET | `/api/v1/yard/containers` | List all active containers | JWT |
| POST | `/api/v1/yard/checkout/{id}` | Mark a container as departed | JWT |

## Notes

This project is part of a broader logistics simulation and infrastructure setup, with production deployment using Docker, Traefik, and Cloudflare Tunnel.

## Author

Developed by Samuel
