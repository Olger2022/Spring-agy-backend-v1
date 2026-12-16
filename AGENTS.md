# 3-Spring-API (`Spring-agy-backend-v1`) - Project Context

## Overview
Spring Boot REST API for **Customer**, **Invoice**, and **User** management with Spring Security and JWT in `HttpOnly` cookies, following layered architecture and clean code best practices.

- **Backend Repository**: `https://github.com/Olger2022/Spring-agy-backend-v1` (Render: `https://spring-agy-backend-v1-r66k.onrender.com`)
- **Frontend Repository**: `https://github.com/Olger2022/React-agy-frontend-v1` (`../4-react-app` · Vercel: `https://factura-nine-vert.vercel.app`)

## Tech Stack & Versions
- **Java**: 25
- **Spring Boot**: 4.1.0 (WebMvc, Security, Data JPA, Validation, Actuator, DevTools)
- **Security & JWT**: Spring Security 7.1.0 + JJWT 0.12.6 with `HttpOnly` Cookies (configurable `JWT_COOKIE_SAME_SITE` `Lax`/`None`, auto-enforcing `Secure=true` and `Partitioned` CHIPS when `SameSite=None`) & BCrypt
- **Deployment**: Multi-stage `Dockerfile` (`eclipse-temurin:25-jdk-alpine` → `eclipse-temurin:25-jre-alpine`, `JAVA_OPTS="-XX:MaxRAMPercentage=65.0 -XX:+UseSerialGC -XX:TieredStopAtLevel=1"`, non-root user, `HEALTHCHECK`), `render.yaml` Blueprint, `docker-compose.yml`, dynamic `PORT`, `server.forward-headers-strategy=framework`, and CORS wildcard patterns (`CORS_ALLOWED_ORIGINS`, defaulting to localhost + `factura-nine-vert.vercel.app` & `react-agy-frontend-v1.vercel.app` with trailing-slash normalization)
- **Database & Supabase**: PostgreSQL en Supabase (Session Pooler IPv4 con `sslmode=require`, schema `public`; H2 in-memory isolated for `test` profile), plus Supabase API properties (`supabase.url`, `supabase.anon-key`, `supabase.publishable-key`)
- **MCP Integrations (`.mcp.json`)**: Declarative MCP server configuration for **Supabase** (DB/migrations/logs), **Chrome DevTools** (`chrome-devtools-mcp` via `http://127.0.0.1:9222` for E2E frontend verification), and **GitHub** (`@modelcontextprotocol/server-github` with placeholder token, never committing real PATs)
- **Environment Config**: `application.properties` loads secrets via `spring.config.import=optional:file:.env[.properties]` (template in `.env.example` including `DB_*`, `SUPABASE_*`, `JWT_*`, `CORS_ALLOWED_ORIGINS`, `PORT`; `.env` is gitignored)
- **Initial Data**: `DataCleaner` (idempotent startup seeding for `!test` profile) and `src/main/resources/import.sql` (for H2 `test` profile) with sample customers and initial demo users (`admin@example.com` / `admin123`, `user@example.com` / `user123`)
- **Build Tool**: Maven Wrapper (`./mvnw` / `.\mvnw.cmd`)

## Base Package
`com.andres.course.agy.springboot.springapi.app`

## Layered Architecture
- `models`:
  - `Customer`: (`@Table(name = "customers")`, unique email, audit timestamps).
  - `User`: (`@Table(name = "users")`, unique email, BCrypt password, `@ElementCollection` roles `ROLE_USER`, `ROLE_ADMIN`, audit timestamps).
  - `Invoice`, `InvoiceItem`, `InvoiceStatus`: (`@Table(name = "invoices")` and `@Table(name = "invoice_items")`, relation to `Customer`, auto-calculated totals and generated `line_total` compatible with Supabase PostgreSQL and H2).
- `repositories`:
  - `CustomerRepository`: (`JpaRepository<Customer, Long>`, `findByEmail`).
  - `UserRepository`: (`JpaRepository<User, Long>`, `findByEmail`, `existsByEmail`).
  - `InvoiceRepository`: (`JpaRepository<Invoice, Long>`, customer/number lookups, search & pagination with `@EntityGraph`).
- `dto`:
  - `CustomerDto`: (Java `record` with Jakarta validation annotations).
  - `InvoiceDto` & `InvoiceItemDto`: (Java `record`s with nested `@Valid` item validation, excluding audit timestamps).
  - `UserDto`: (Java `record`, `password` marked as `@JsonProperty(access = Access.WRITE_ONLY)` to prevent exposure).
  - `LoginRequest`: (Java `record` with `email`, `password`).
  - `RegisterRequest`: (Java `record` with `name`, `email`, `password`).
  - `AuthResponse`: (Java `record` with `message`, `user`).
- `mappers`:
  - `CustomerMapper`: (`@Component`, explicit entity <-> DTO bidirectional mapping).
  - `InvoiceMapper`: (`@Component`, explicit Invoice/InvoiceItem <-> DTO bidirectional mapping).
  - `UserMapper`: (`@Component`, explicit User <-> UserDto bidirectional mapping).
- `services`:
  - `CustomerService` interface & `CustomerServiceImpl` (business logic and email uniqueness validation).
  - `InvoiceService` interface & `InvoiceServiceImpl` (invoice CRUD per customer, item replacement, total recalculation, invoice number uniqueness).
  - `UserService` interface & `UserServiceImpl` (user CRUD, BCrypt password encoding, email uniqueness).
- `security`:
  - `JwtService`: token generation, signature validation (HMAC-SHA256), claims and username extraction.
  - `JwtCookieUtil`: creation of `HttpOnly` cookies with configurable `SameSite` (`Lax`/`None`, auto-enforcing `Secure=true` for `None` cross-site Vercel deployments), token extraction from cookies/headers, cleanup on logout.
  - `UserDetailsServiceImpl`: loads user by email into Spring Security `UserDetails`.
  - `JwtAuthenticationFilter`: `OncePerRequestFilter` extracting JWT from `HttpOnly` cookie and populating `SecurityContextHolder`.
  - `CustomAuthenticationEntryPoint` & `CustomAccessDeniedHandler`: standard JSON error responses (`ErrorResponse`) for 401 and 403.
  - `SecurityConfig`: stateless security filter chain, configurable CORS origin patterns (`CORS_ALLOWED_ORIGINS`), routes permissions, BCrypt password encoder, authentication manager.
- `controllers`:
  - `CustomerController`: (`@RestController` exposing `/api/customers`, protected).
  - `InvoiceController`: (`@RestController` exposing `/api/invoices` and `/api/customers/{customerId}/invoices`, read for `USER`/`ADMIN`, write for `ADMIN`).
  - `UserController`: (`@RestController` exposing `/api/users`).
  - `AuthController`: (`@RestController` exposing `/api/auth` login, register, logout, me).
- `exceptions`: Custom exceptions and centralized error handling:
  - `CustomerNotFoundException`, `UserNotFoundException` & `InvoiceNotFoundException` (HTTP 404)
  - `EmailAlreadyExistsException`, `EmailNotFoundException` & `InvoiceNumberAlreadyExistsException` (HTTP 400)
  - `BadCredentialsException` (HTTP 401)
  - `ErrorResponse` (Record: timestamp, status, error, message, path)
  - `GlobalExceptionHandler` (`@RestControllerAdvice` for exceptions, validation `@Valid`, and integrity errors).

## REST API Endpoints
### Authentication (`/api/auth`)
| Method | Endpoint | Description | Status Codes | Auth |
|---|---|---|---|---|
| `POST` | `/api/auth/login` | Authenticate credentials and emit `HttpOnly` cookie with JWT | 200, 401 | Public |
| `POST` | `/api/auth/register` | Register a new `ROLE_USER` account and emit `HttpOnly` cookie with JWT | 201, 400 | Public |
| `POST` | `/api/auth/logout` | Clear `HttpOnly` cookie | 200 | Public |
| `GET` | `/api/auth/me` | Get current authenticated user profile | 200, 401 | Authenticated |

### Users (`/api/users`)
| Method | Endpoint | Description | Status Codes | Auth / Roles |
|---|---|---|---|---|
| `GET` | `/api/users` | List all users | 200, 401, 403 | `ROLE_ADMIN` |
| `GET` | `/api/users/{id}` | Get user by ID | 200, 401, 403, 404 | `ROLE_ADMIN` |
| `POST` | `/api/users` | Create new user (`@Valid`) | 201, 400, 401, 403 | `ROLE_ADMIN` |
| `PUT` | `/api/users/{id}` | Update user (`@Valid`) | 200, 400, 401, 403, 404 | `ROLE_ADMIN` |
| `DELETE` | `/api/users/{id}` | Delete user by ID | 204, 401, 403, 404 | `ROLE_ADMIN` |

### Customers (`/api/customers`)
| Method | Endpoint | Description | Status Codes | Auth / Roles |
|---|---|---|---|---|
| `GET` | `/api/customers` | List all customers (unpaged) | 200, 401, 403 | `ROLE_USER`, `ROLE_ADMIN` |
| `GET` | `/api/customers/page` | List customers with pagination and search (`page`, `size`, `sort`, `search`) | 200, 401, 403 | `ROLE_USER`, `ROLE_ADMIN` |
| `GET` | `/api/customers/{id}` | Get customer by ID | 200, 401, 403, 404 | `ROLE_USER`, `ROLE_ADMIN` |
| `GET` | `/api/customers/email/{email}` | Get customer by Email | 200, 400, 401, 403 | `ROLE_USER`, `ROLE_ADMIN` |
| `POST` | `/api/customers` | Create customer (`@Valid`) | 201, 400, 401, 403 | `ROLE_ADMIN` |
| `PUT` | `/api/customers/{id}` | Update customer (`@Valid`) | 200, 400, 401, 403, 404 | `ROLE_ADMIN` |
| `DELETE` | `/api/customers/{id}` | Delete customer by ID | 200, 401, 403, 404 | `ROLE_ADMIN` |

### Invoices (`/api/invoices` & `/api/customers/{customerId}/invoices`)
| Method | Endpoint | Description | Status Codes | Auth / Roles |
|---|---|---|---|---|
| `GET` | `/api/invoices` | List all invoices with items | 200, 401, 403 | `ROLE_USER`, `ROLE_ADMIN` |
| `GET` | `/api/invoices/page` | Paginated invoices (`page`, `size`, `sort`, `customerId`, `search`) | 200, 401, 403, 404 | `ROLE_USER`, `ROLE_ADMIN` |
| `GET` | `/api/invoices/{id}` | Get invoice by ID with items | 200, 401, 403, 404 | `ROLE_USER`, `ROLE_ADMIN` |
| `GET` | `/api/invoices/number/{invoiceNumber}` | Get invoice by invoice number | 200, 401, 403, 404 | `ROLE_USER`, `ROLE_ADMIN` |
| `GET` | `/api/customers/{customerId}/invoices` | List all invoices for a customer | 200, 401, 403, 404 | `ROLE_USER`, `ROLE_ADMIN` |
| `POST` | `/api/invoices` | Create invoice with items (`@Valid`) | 201, 400, 401, 403, 404 | `ROLE_ADMIN` |
| `POST` | `/api/customers/{customerId}/invoices` | Create invoice for a specific customer (`@Valid`) | 201, 400, 401, 403, 404 | `ROLE_ADMIN` |
| `PUT` | `/api/invoices/{id}` | Update invoice and replace items (`@Valid`) | 200, 400, 401, 403, 404 | `ROLE_ADMIN` |
| `DELETE` | `/api/invoices/{id}` | Delete invoice and its items | 200, 401, 403, 404 | `ROLE_ADMIN` |

## Test Suite (`src/test/`)
- `ApplicationTests`: context startup verification.
- `CustomerControllerTest` & `CustomerServiceImplTest`: customer controller & service coverage.
- `InvoiceControllerTest` & `InvoiceServiceImplTest`: invoice controller & service coverage.
- `JwtCookieUtilTest`: `HttpOnly` cookie flags, `SameSite` handling (`Lax`/`None`), and automatic `Secure=true` enforcement.
- `SecurityIntegrationTest`: JWT cookie auth, `/api/auth/register`, login, logout, and RBAC rules.

## Postman Collection (`postman/`)
- `postman/Spring-agy-backend-v1.postman_collection.json`: all 25+ REST endpoints with automated test scripts and cookie/Bearer JWT capture (compatible with `token` and `jwt_token`).
- `postman/Spring-agy-backend-v1.render.postman_environment.json`: Render production environment (`https://spring-agy-backend-v1-r66k.onrender.com`).
- `postman/Spring-agy-backend-v1.local.postman_environment.json`: local environment variables (`http://localhost:8080`) synced with Supabase seed data.

## Local Skills (`.agents/skills/`)
- `spring-boot-best-practices`: layered Spring Boot conventions (`controllers`, `services`, `repositories`, `models`, `mappers`).
- `supabase`: Supabase database, auth, migrations, and MCP operations.
- `supabase-postgres-best-practices`: PostgreSQL schema design, indexing, RLS, and query optimization.
- `skill-creator`: authoring and evaluating custom agent skills.

## Key Commands
- **Run app**: `./mvnw spring-boot:run`
- **Run tests**: `./mvnw test`
- **Package**: `./mvnw -DskipTests package`
- **Run with Docker Compose**: `docker compose up --build -d`
