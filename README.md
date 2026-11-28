# Pedidos API

REST API to manage customers and their orders. Built with Java and Spring Boot, with a layered architecture, a one-to-many relationship between customers and orders, an order lifecycle enforced by business rules, pagination, and unit tests with JUnit 5 and Mockito.

## Tech stack

- Java 21
- Spring Boot 4.1.1 (Spring Web, Spring Data JPA, Validation)
- MySQL 8
- Maven
- JUnit 5 and Mockito (unit tests)

## Features

- Full CRUD for customers
- Create orders for an existing customer; every order starts as `PENDIENTE`
- Order lifecycle with enforced transitions (see below)
- Paginated and sortable order listing
- Filter orders by status, by customer, or by minimum total
- Unique customer email, enforced in the service and in the database
- A customer cannot be deleted while it still has orders
- Input validation with Bean Validation
- Centralized error handling with `@RestControllerAdvice`
- DTOs for requests and responses, so entities are never exposed directly (this also avoids circular JSON between customer and order)
- Unit tests for the service layer, with the repositories mocked (no Spring context and no database needed)

## Order lifecycle

An order is always in one of four states: `PENDIENTE`, `PAGADO`, `ENVIADO` or `CANCELADO`. The service only allows these transitions:

| Action | Endpoint | Allowed from | Result |
|---|---|---|---|
| Pay | `PATCH /pedidos/{id}/pagar` | `PENDIENTE` | `PAGADO` |
| Ship | `PATCH /pedidos/{id}/enviar` | `PAGADO` | `ENVIADO` |
| Cancel | `PATCH /pedidos/{id}/cancelar` | `PENDIENTE` or `PAGADO` | `CANCELADO` |

Any other transition is rejected with an error and nothing is saved.

## Architecture

```
controller   HTTP endpoints, no business logic
service      business rules (unique email, order lifecycle, customer with orders)
repository   Spring Data JPA, talks to MySQL
model        JPA entities (Cliente, Pedido) and the EstadoPedido enum
dto          request and response objects
exception    custom exceptions and the global handler
```

## Getting started

### Prerequisites

- JDK 21
- MySQL 8 running locally

### Setup

1. Create the database:

   ```sql
   CREATE DATABASE pedidos_api;
   ```

2. Copy the example configuration and fill in your own MySQL credentials:

   ```
   copy src\main\resources\application.properties.example src\main\resources\application.properties
   ```

   `application.properties` is listed in `.gitignore`, so your credentials are never committed.

3. Run the application:

   ```
   .\mvnw spring-boot:run
   ```

   On macOS or Linux use `./mvnw spring-boot:run`. The API starts on `http://localhost:8080`. Tables are created automatically on startup.

### Run the tests

```
.\mvnw test
```

The unit tests mock the repositories with Mockito, so they run without MySQL. They cover the customer rules (duplicate email, customer not found, delete with and without orders) and the order rules (create for a missing customer, pay, ship and cancel, including the invalid transitions).

## Endpoints

### Customers

Base path: `/clientes`

| Method | Path | Description |
|---|---|---|
| POST | `/clientes` | Create a customer |
| GET | `/clientes` | List all customers |
| GET | `/clientes/{id}` | Get a customer by id |
| PUT | `/clientes/{id}` | Update a customer |
| DELETE | `/clientes/{id}` | Delete a customer (only if it has no orders) |

Request body:

```json
{
  "nombre": "Ana",
  "email": "ana@mail.com"
}
```

Validation rules: `nombre` cannot be blank and `email` must be a valid email address.

Response:

```json
{
  "id": 1,
  "nombre": "Ana",
  "email": "ana@mail.com"
}
```

### Orders

Base path: `/pedidos`

| Method | Path | Description |
|---|---|---|
| POST | `/pedidos` | Create an order for an existing customer |
| GET | `/pedidos` | List orders (paginated and sortable) |
| GET | `/pedidos/{id}` | Get an order by id |
| PATCH | `/pedidos/{id}/pagar` | Mark a pending order as paid |
| PATCH | `/pedidos/{id}/enviar` | Mark a paid order as shipped |
| PATCH | `/pedidos/{id}/cancelar` | Cancel a pending or paid order |
| GET | `/pedidos/estado/{estado}` | List orders by status |
| GET | `/pedidos/total-minimo?valor=` | List orders whose total is at least `valor` |
| GET | `/pedidos/cliente/{clienteId}` | List the orders of a customer |

Request body to create an order:

```json
{
  "clienteId": 1,
  "total": 250.0
}
```

Validation rules: `clienteId` is required and `total` must be greater than 0.

Response:

```json
{
  "id": 1,
  "fecha": "2026-11-27T18:30:00.123456",
  "estado": "PENDIENTE",
  "total": 250.0,
  "clienteId": 1,
  "clienteNombre": "Ana"
}
```

### Pagination and sorting

`GET /pedidos` accepts the standard Spring Data parameters:

| Parameter | Meaning | Default |
|---|---|---|
| `page` | Page number, starting at 0 | `0` |
| `size` | Orders per page | `20` |
| `sort` | Field and direction | none |

Example: `GET /pedidos?page=0&size=5&sort=total,desc`

The response is a page object with the orders in `content`, plus `totalElements`, `totalPages` and the other pagination fields.

## Error responses

| Status | When | Body |
|---|---|---|
| 400 | Invalid input | Map of field name to error message |
| 400 | Invalid order status transition | Plain message |
| 404 | The customer or order id does not exist (including a `clienteId` that does not exist) | Plain message |
| 409 | A customer with that email already exists | Plain message |
| 409 | Deleting a customer that still has orders | Plain message |

## Quick test with curl

```
curl -X POST http://localhost:8080/clientes -H "Content-Type: application/json" -d "{\"nombre\":\"Ana\",\"email\":\"ana@mail.com\"}"
curl -X POST http://localhost:8080/pedidos -H "Content-Type: application/json" -d "{\"clienteId\":1,\"total\":250.0}"
curl -X PATCH http://localhost:8080/pedidos/1/pagar
curl -X PATCH http://localhost:8080/pedidos/1/enviar
curl "http://localhost:8080/pedidos?page=0&size=5&sort=total,desc"
curl http://localhost:8080/pedidos/cliente/1
```

Use the ids returned when you create the customer and the order in place of `1` if they are different.

## Possible improvements

- Use `BigDecimal` instead of `double` for money
- Add Swagger UI (springdoc-openapi) for interactive documentation
- Add integration tests against a test database
