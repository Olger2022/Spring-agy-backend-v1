# 3-Spring-API - Project Context

## Overview
Spring Boot REST API for Customer management following layered architecture and clean code best practices.

## Tech Stack & Versions
- **Java**: 25
- **Spring Boot**: 4.1.0 (WebMvc, Data JPA, Validation, Actuator, DevTools)
- **Database**: H2 In-Memory (`jdbc:h2:mem:testdb`, Console: `/h2-console`)
- **Build Tool**: Maven Wrapper (`./mvnw` / `.\mvnw.cmd`)

## Base Package
`com.andres.course.agy.springboot.springapi.app`

## Layered Architecture
- `models`: `Customer` entity (`@Table(name = "customers")`, unique email, audit timestamps).
- `repositories`: `CustomerRepository` (`JpaRepository<Customer, Long>`, `findByEmail`).
- `dto`: `CustomerDto` (Java `record` with Jakarta validation annotations).
- `mappers`: `CustomerMapper` (`@Component`, explicit entity <-> DTO bidirectional mapping).
- `services`: `CustomerService` interface & `CustomerServiceImpl` (business logic and email uniqueness validation).
- `controllers`: `CustomerController` (`@RestController` exposing `/api/customers`).
- `exceptions`: Custom exceptions and centralized error handling:
  - `CustomerNotFoundException` (HTTP 404)
  - `EmailAlreadyExistsException` & `EmailNotFoundException` (HTTP 400)
  - `ErrorResponse` (Record: timestamp, status, error, message, path)
  - `GlobalExceptionHandler` (`@RestControllerAdvice` for exceptions, validation `@Valid`, and integrity errors).

## REST API Endpoints (`/api/customers`)
| Method | Endpoint | Description | Status Codes |
|---|---|---|---|
| `GET` | `/api/customers` | List all customers | 200 |
| `GET` | `/api/customers/{id}` | Get customer by ID | 200, 404 |
| `GET` | `/api/customers/email/{email}` | Get customer by Email | 200, 400 |
| `POST` | `/api/customers` | Create customer (`@Valid`) | 201, 400 |
| `PUT` | `/api/customers/{id}` | Update customer (`@Valid`) | 200, 400, 404 |
| `DELETE` | `/api/customers/{id}` | Delete customer by ID | 200, 404 |

## Key Commands
- **Run app**: `./mvnw spring-boot:run`
- **Run tests**: `./mvnw test`
- **Package**: `./mvnw -DskipTests package`
