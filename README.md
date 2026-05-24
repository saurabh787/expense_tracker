# Expense Tracker Backend

Spring Boot backend for the Expense Tracker assignment.  
It provides category management, expense management, filtering, summary aggregation, validation, exception handling, and paginated expense listing.

## Features

- Category CRUD
- Expense CRUD
- Expense filtering by month and category
- Expense pagination
- Monthly summary endpoint
- DTO-based API responses
- Global exception handling
- Request validation
- Future-date restriction for expenses
- Integration tests with H2

## Tech Stack

- Java 17
- Spring Boot 3
- Spring Web
- Spring Data JPA
- PostgreSQL
- H2 for tests
- Lombok
- Jakarta Validation

## Architecture

```text
Controller -> Service -> Repository -> Database
```

Main packages:

```text
controller/
service/
service/impl/
repository/
entity/
dto/request/
dto/response/
exception/
config/
```

## Environment Variables

The application reads database and port configuration from environment variables.

Example values are documented in:

```text
.env.example
```

Supported variables:

```env
DB_URL=jdbc:postgresql://localhost:5432/expense_tracker
DB_USERNAME=postgres
DB_PASSWORD=
SERVER_PORT=8080
```

Current property mapping:

- `spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/expense_tracker}`
- `spring.datasource.username=${DB_USERNAME:postgres}`
- `spring.datasource.password=${DB_PASSWORD:}`
- `server.port=${SERVER_PORT:8080}`

Note: Spring Boot does not automatically load `.env` files by default in this project.  
Use system environment variables or set them in the terminal before running.

## Database Setup

Create the PostgreSQL database:

```sql
CREATE DATABASE expense_tracker;
```

If your PostgreSQL user needs a password, set it before startup.

PowerShell example:

```powershell
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="your_postgres_password"
$env:DB_URL="jdbc:postgresql://localhost:5432/expense_tracker"
.\mvnw.cmd spring-boot:run
```

## Run the Application

From the `jobassignment` folder:

```powershell
.\mvnw.cmd spring-boot:run
```

Default local server:

```text
http://localhost:8080
```

## Run Tests

```powershell
.\mvnw.cmd test
```

Tests use H2 in-memory configuration from:

```text
src/test/resources/application.properties
```

## API Endpoints

## Categories

- `GET /api/categories`
- `POST /api/categories`
- `PUT /api/categories/{id}`
- `DELETE /api/categories/{id}`

Example request:

```json
{
  "name": "Food"
}
```

## Expenses

- `GET /api/expenses?page=0&size=10`
- `GET /api/expenses?page=0&size=10&month=2026-05`
- `GET /api/expenses?page=0&size=10&categoryId=1`
- `GET /api/expenses?page=0&size=10&month=2026-05&categoryId=1`
- `GET /api/expenses/{id}`
- `POST /api/expenses`
- `PUT /api/expenses/{id}`
- `DELETE /api/expenses/{id}`

Example expense request:

```json
{
  "description": "Pizza",
  "amount": 200,
  "date": "2026-05-24",
  "categoryId": 1
}
```

## Summary

- `GET /api/expenses/summary?month=2026-05`

Example response:

```json
{
  "month": "2026-05",
  "total": 650.50,
  "byCategory": [
    {
      "categoryId": 1,
      "categoryName": "Food",
      "total": 350.50
    }
  ]
}
```

## Pagination Response Shape

The expenses list uses Spring `Page` JSON. Example:

```json
{
  "content": [],
  "totalPages": 2,
  "totalElements": 12,
  "size": 10,
  "number": 0,
  "last": false,
  "first": true,
  "empty": false
}
```

## Business Rules

- Category names must be unique
- Expense amount must be greater than 0
- Expense date cannot be in the future
- Month filter must use `yyyy-MM`
- Pagination `page` must be `0` or greater
- Pagination `size` must be at least `1`

## Error Handling

Global exception handling is implemented for:

- validation errors -> `400`
- bad request/business rule violations -> `400`
- resource not found -> `404`
- duplicate category -> `409`

Validation error example:

```json
{
  "message": "Validation failed",
  "errors": {
    "amount": "Amount must be greater than 0"
  }
}
```

## Frontend Integration

The backend allows the local Vite frontend origin:

```text
http://localhost:5173
```

Configured in:

```text
src/main/java/com/example/jobassignment/config/CorsConfig.java
```
