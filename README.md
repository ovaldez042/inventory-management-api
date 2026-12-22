# Inventory Management API

A RESTful inventory management API built with Java 21 and Spring Boot. The application manages products and categories using PostgreSQL, with database migrations, containerized deployment, API documentation, and automated integration tests.

## Features

- Create, retrieve, update, and delete categories.
- Create, retrieve, update, and delete products.
- Filter products by category.
- Persist inventory data in PostgreSQL.
- Manage database schema migrations with Flyway.
- Run the application and database using Docker Compose.
- Execute automated integration tests with Testcontainers.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 4.2.1 | Application framework |
| Spring Web | REST API |
| Spring Data JPA | Data persistence |
| PostgreSQL 17 | Relational database |
| Flyway | Database migrations |
| Maven | Build and dependency management |
| Docker and Docker Compose | Containerization |
| OpenAPI and Swagger | API documentation |
| JUnit and Testcontainers | Automated testing |

## Getting Started

### Prerequisites

- Docker with Docker Compose
- Git
- Java 21 (for local builds and testing)

### Run with Docker Compose

1. Clone the repository and navigate to the project directory.

2. Copy the environment template:

```bash
cp .env.example .env
```

On Windows PowerShell:

```powershell
Copy-Item .env.example .env
```

3. Edit `.env` and replace the example password with your own PostgreSQL password.

4. Build and start the services:

```bash
docker compose up --build -d
```

5. Check the running services:

```bash
docker compose ps
```

The API is available at:

```text
http://localhost:8080
```

### Stop the Services

```bash
docker compose down
```

This command stops the services without deleting the named PostgreSQL data volume.

## API Endpoints

### Categories

| Method | Endpoint | Description |
|---|---|---|
| POST | /api/categories | Create a category |
| GET | /api/categories | List categories |
| GET | /api/categories/{id} | Retrieve a category |
| PUT | /api/categories/{id} | Update a category |
| DELETE | /api/categories/{id} | Delete a category |

### Products

| Method | Endpoint | Description |
|---|---|---|
| POST | /api/products | Create a product |
| GET | /api/products | List products |
| GET | /api/products/{id} | Retrieve a product |
| PUT | /api/products/{id} | Update a product |
| DELETE | /api/products/{id} | Delete a product |

### Filter Products by Category

Use the optional `categoryId` query parameter:

```http
GET /api/products?categoryId=1
```

## Database

The application uses PostgreSQL for persistent storage.

Flyway manages the database schema through versioned SQL migrations located in:

```text
src/main/resources/db/migration/
```

The Docker Compose configuration exposes PostgreSQL on the local interface at port 5432.

## Project Structure

```text
inventory-management-api/
|-- .mvn/
|-- src/
|   |-- main/
|   |   |-- java/
|   |   `-- resources/
|   |       `-- db/migration/
|   `-- test/
|-- .env.example
|-- .dockerignore
|-- .gitignore
|-- Dockerfile
|-- Dockerfile.local
|-- docker-compose.yml
|-- docker-compose.local.yml
|-- mvnw
|-- mvnw.cmd
|-- pom.xml
`-- README.md
```

## Build and Test

The project includes Maven Wrapper, so a separate Maven installation is not required.

Run the automated tests on Windows:

```powershell
.\mvnw.cmd clean test
```

On Linux or macOS:

```bash
./mvnw clean test
```

Docker must be running for integration tests that use Testcontainers.

### Package the Application

On Windows:

```powershell
.\mvnw.cmd clean package
```

On Linux or macOS:

```bash
./mvnw clean package
```

The executable JAR is generated in the `target/` directory.

## Test Coverage

The current test suite includes:

- Inventory controller integration tests.
- Application context initialization.
- Inventory deletion integration tests.
- Inventory service integration tests.

The latest verified local build completed successfully with 33 tests, zero failures, zero errors, and zero skipped tests.

## Environment Configuration

The `.env.example` file provides a template for the PostgreSQL password:

```dotenv
POSTGRES_PASSWORD=replace_with_your_password
```

The actual `.env` file is excluded from version control.

## Project Status

The core inventory management functionality is implemented and covered by automated integration tests.

Future improvements may include:

- Additional automated checks and deployment workflows.
- Additional API documentation and request examples.
- Expanded automated test coverage.

## License

A license has not yet been selected.

