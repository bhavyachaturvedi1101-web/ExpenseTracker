# Expense Tracker API

Spring Boot REST API for tracking users, categories, expenses, expense search, and monthly budget summaries.

## Tech stack

- Java 17
- Spring Boot 3
- Spring Data JPA
- MySQL
- Maven
- JUnit 5 + Mockito

## Run locally

1. Create the database schema and seed data:
   - Execute `schema.sql` in MySQL.
2. Configure DB credentials in `src/main/resources/application.yml`.
3. Start the app:
   - `mvn spring-boot:run`

Default base URL: `http://localhost:8080`

## API endpoints

### Home
- `GET /`

### Users
- `POST /api/users`
- `GET /api/users/{id}`

### Categories
- `POST /api/users/{userId}/categories`
- `GET /api/users/{userId}/categories`
- `PUT /api/users/{userId}/categories/{id}`
- `DELETE /api/users/{userId}/categories/{id}`

### Expenses
- `POST /api/users/{userId}/expenses`
- `GET /api/users/{userId}/expenses`
- `GET /api/users/{userId}/expenses/{id}`
- `PUT /api/users/{userId}/expenses/{id}`
- `DELETE /api/users/{userId}/expenses/{id}`
- `GET /api/users/{userId}/expenses/search`

### Summary
- `GET /api/users/{userId}/summary`

## Postman

Use `Expense_Tracker_API.postman_collection.json` for request examples for all available endpoints.

## Tests

Run unit tests:

```bash
mvn test
```

Includes `ExpenseServiceTest` covering:
- successful expense creation
- category ownership failure path
# ExpenseTrackerAPI
