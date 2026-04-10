# AuraYard - Smart Container Logistics API

AuraYard is a backend system designed to manage container yard operations. It handles the allocation, movement, and tracking of containers using a 3D coordinate system (X, Y, Z) while enforcing physical and logistics constraints.

## Technical Features

* **Spatial Management:** Coordinate-based storage system for precise container placement.
* **Audit Trail:** Comprehensive event logging for allocations, movements, and checkouts, including cost tracking.
* **Logistics Engine:**
    * Gravity Validation: Ensures containers are stacked on existing bases.
    * LIFO Logic: Validates exit dates to ensure optimal stacking order.
    * Blocking Prevention: Restricts operations on containers that have others stacked above them.
* **Security Layer:** Stateless authentication implemented via Spring Security and JWT.
* **API Documentation:** Interactive documentation provided by OpenAPI 3 / Swagger.

## Tech Stack

* Language: Java 21
* Framework: Spring Boot 7 (v4)
* Database: PostgreSQL
* Security: Spring Security + JJWT
* Documentation: SpringDoc OpenAPI
* Infrastructure: Docker & Docker Compose

## Setup and Installation

### Prerequisites
* JDK 21
* Maven 3.x
* Docker Desktop

### Environment Variables
Sensitive information is managed through environment variables to prevent exposure in the source code:
* JWT_SECRET_KEY: Secret string for signing authentication tokens.
* DB_USERNAME: PostgreSQL database username.
* DB_PASSWORD: PostgreSQL database password.

### Running the Application
1. Clone the repository: `git clone https://github.com/your-username/AuraYard.git`
2. Start the database: `docker-compose up -d`
3. Execute the application: `mvn spring-boot:run`

## API Reference

| Method | Endpoint | Description | Auth |
| :--- | :--- | :--- | :--- |
| POST | /api/v1/auth/login | Authenticate and retrieve JWT | Public |
| POST | /api/v1/yard/allocate | Register a new container | JWT |
| PUT | /api/v1/yard/move/{id} | Relocate an existing container | JWT |
| GET | /api/v1/yard/{id}/history | Access full movement logs | JWT |
| POST | /api/v1/yard/checkout/{id} | Mark container as departed | JWT |

## Documentation
The interactive API documentation is available at:
http://localhost:8080/swagger-ui.html

---
Developed by [Samuel]
