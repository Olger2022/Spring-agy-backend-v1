# Spring-agy-backend-v1 (`3-spring-api`)

> **Frontend asociado:** [React-agy-frontend-v1](https://github.com/Olger2022/React-agy-frontend-v1) (`4-react-app` — GestiónPro · Producción: `https://factura-nine-vert.vercel.app`)
> **Backend en producción (Render):** `https://spring-agy-backend-v1-r66k.onrender.com`

## Descripción y Resumen

API REST empresarial desarrollada con **Spring Boot 4.1.0**, **Java 25**, **Spring Security 7.1** y **PostgreSQL (Supabase)** para la gestión integral de **Clientes**, **Facturas** y **Usuarios**. Implementa arquitectura en capas, autenticación stateless con **JWT en cookies `HttpOnly`**, control de acceso basado en roles (`ROLE_ADMIN`, `ROLE_USER`), paginación y búsqueda, colección de Postman sincronizada y despliegue listo para **Docker** + **Vercel**.

---

## Características Principales

- **Autenticación segura con JWT en cookies `HttpOnly` (`SameSite=Lax`/`None` configurable)**: inicio de sesión, registro público de cuentas (`ROLE_USER`), cierre de sesión y consulta de sesión actual (`/api/auth/me`) con cifrado de contraseñas mediante **BCrypt** y refuerzo automático de `Secure=true` cuando `SameSite=None`.
- **Control de acceso basado en roles (RBAC)**:
  - `ROLE_USER`: lectura de clientes y facturas.
  - `ROLE_ADMIN`: administración completa (CRUD) de clientes, facturas y usuarios.
- **Gestión de Clientes (`/api/customers`)**: listado completo, paginación y ordenamiento (`/page`), búsqueda por ID o correo electrónico y validación de unicidad de email.
- **Sistema de Facturación (`/api/invoices` y `/api/customers/{customerId}/invoices`)**: creación y edición de facturas con múltiples líneas de detalle (`InvoiceItem`), cálculo automático de totales y `line_total`, estados (`DRAFT`, `PENDING`, `PAID`, `CANCELLED`), filtro por cliente, búsqueda y paginación.
- **Gestión de Usuarios (`/api/users`)**: CRUD exclusivo para administradores con asignación de roles y ocultamiento de contraseñas en respuestas JSON (`WRITE_ONLY`).
- **Manejo centralizado de excepciones**: respuestas estandarizadas (`ErrorResponse`) para errores `400`, `401`, `403`, `404` y validaciones `@Valid`.
- **Base de datos en la nube y pruebas aisladas**: persistencia en **PostgreSQL (Supabase)** mediante Session Pooler con `sslmode=require`, y base de datos **H2 en memoria** para el perfil `test`.

---

## Stack Tecnológico

- **Java**: 25
- **Framework**: Spring Boot 4.1.0 (`webmvc`, `security`, `data-jpa`, `validation`, `actuator`, `devtools`)
- **Seguridad**: Spring Security 7.1.0 + JJWT 0.12.6 (HMAC-SHA256) + BCrypt
- **Base de Datos**: PostgreSQL (Supabase) / H2 (pruebas)
- **Build Tool**: Maven Wrapper (`./mvnw` / `.\mvnw.cmd`)

---

## Arquitectura en Capas

Paquete base: `com.andres.course.agy.springboot.springapi.app`

```text
src/main/java/.../app/
├── controllers/   # AuthController, CustomerController, InvoiceController, UserController
├── dto/           # Java records con Jakarta Validation (CustomerDto, InvoiceDto, InvoiceItemDto, UserDto, LoginRequest, RegisterRequest, AuthResponse)
├── exceptions/    # Excepciones de negocio, ErrorResponse y GlobalExceptionHandler
├── mappers/       # CustomerMapper, InvoiceMapper, UserMapper
├── models/        # Entidades JPA: Customer, Invoice, InvoiceItem, InvoiceStatus, User
├── repositories/  # CustomerRepository, InvoiceRepository, UserRepository
├── security/      # SecurityConfig, JwtService, JwtCookieUtil, JwtAuthenticationFilter, UserDetailsServiceImpl, handlers 401/403
├── services/      # Interfaces e implementaciones de CustomerService, InvoiceService, UserService
└── DataCleaner.java # Carga inicial idempotente de usuarios y clientes de ejemplo (perfil !test)
```

---

## Configuración y Puesta en Marcha

### 1. Variables de entorno

Copia `.env.example` a `.env` en la raíz del proyecto y completa tus credenciales (el archivo `.env` está excluido de Git):

```env
PORT=8080

DB_URL=jdbc:postgresql://<host>:5432/postgres?sslmode=require
DB_USERNAME=postgres.<project-ref>
DB_PASSWORD=<tu-password-supabase>

# Supabase API (REST / Auth / Storage)
SUPABASE_URL=https://<project-ref>.supabase.co
SUPABASE_ANON_KEY=<tu-supabase-anon-key>
SUPABASE_PUBLISHABLE_KEY=<tu-supabase-publishable-key>

JWT_SECRET=<clave-secreta-hmac-sha256-de-al-menos-32-caracteres>
JWT_EXPIRATION=86400000
JWT_COOKIE_NAME=token
JWT_COOKIE_SECURE=false
JWT_COOKIE_SAME_SITE=Lax

CORS_ALLOWED_ORIGINS=http://localhost:5173,http://localhost:3000
```

### 2. Ejecutar la aplicación

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows (PowerShell / CMD)
.\mvnw.cmd spring-boot:run
```

La API quedará disponible en `http://localhost:8080` y el estado de salud en `http://localhost:8080/actuator/health`.

### 3. Ejecutar pruebas y empaquetar

```bash
# Ejecutar suite de pruebas unitarias e integración (perfil H2)
./mvnw test

# Generar paquete JAR
./mvnw -DskipTests package
```

### 4. Despliegue con Docker, Render (`render.yaml`) y Vercel

El proyecto incluye `Dockerfile` multi-etapa basado en Alpine (`eclipse-temurin:25-jdk-alpine` → `eclipse-temurin:25-jre-alpine`, `JAVA_OPTS="-XX:MaxRAMPercentage=65.0 -XX:+UseSerialGC -XX:TieredStopAtLevel=1"`, `HEALTHCHECK` y usuario no-root), `docker-compose.yml` y Blueprint oficial de Render (`render.yaml`):

```bash
# Construir y levantar el contenedor usando .env
docker compose up --build -d

# Verificar salud del contenedor
docker ps
curl http://localhost:8080/actuator/health
```

Cuando el frontend React se despliega en **Vercel** (`https://factura-nine-vert.vercel.app`) sobre HTTPS en un dominio distinto al backend en **Render** (`https://spring-agy-backend-v1-r66k.onrender.com`), configura estas variables de entorno (ya predefinidas en `render.yaml`):

```env
PORT=8080
JWT_COOKIE_SECURE=true
JWT_COOKIE_SAME_SITE=None
CORS_ALLOWED_ORIGINS=https://factura-nine-vert.vercel.app,https://factura-*.vercel.app,https://react-agy-frontend-v1.vercel.app,https://react-agy-frontend-v1-*.vercel.app,http://localhost:5173
JPA_SHOW_SQL=false
```

> `SecurityConfig` usa patrones de origen (`allowedOriginPatterns`) con `allowCredentials=true` y normalización de barras finales para admitir despliegues de producción y *preview* en Vercel, y `JwtCookieUtil` garantiza automáticamente `Secure=true` y `Partitioned` (CHIPS) cuando `JWT_COOKIE_SAME_SITE=None`.

---

## Resumen de Endpoints REST

### Autenticación (`/api/auth`)
| Método | Ruta | Descripción | Acceso |
|---|---|---|---|
| `POST` | `/api/auth/login` | Autentica credenciales y emite cookie `HttpOnly` con JWT | Público |
| `POST` | `/api/auth/register` | Registra un usuario (`ROLE_USER`) y emite cookie JWT | Público |
| `POST` | `/api/auth/logout` | Limpia la cookie `HttpOnly` | Público |
| `GET` | `/api/auth/me` | Devuelve el perfil del usuario autenticado | Autenticado |

### Clientes (`/api/customers`)
| Método | Ruta | Descripción | Roles |
|---|---|---|---|
| `GET` | `/api/customers` | Lista todos los clientes | `USER`, `ADMIN` |
| `GET` | `/api/customers/page` | Lista paginada (`page`, `size`, `sort`, `search`) | `USER`, `ADMIN` |
| `GET` | `/api/customers/{id}` | Obtiene cliente por ID | `USER`, `ADMIN` |
| `GET` | `/api/customers/email/{email}` | Obtiene cliente por email | `USER`, `ADMIN` |
| `POST` | `/api/customers` | Crea un cliente | `ADMIN` |
| `PUT` | `/api/customers/{id}` | Actualiza un cliente | `ADMIN` |
| `DELETE` | `/api/customers/{id}` | Elimina un cliente | `ADMIN` |

### Facturas (`/api/invoices` y `/api/customers/{customerId}/invoices`)
| Método | Ruta | Descripción | Roles |
|---|---|---|---|
| `GET` | `/api/invoices` | Lista todas las facturas con sus ítems | `USER`, `ADMIN` |
| `GET` | `/api/invoices/page` | Lista paginada con filtros (`customerId`, `search`) | `USER`, `ADMIN` |
| `GET` | `/api/invoices/{id}` | Obtiene factura por ID con sus ítems | `USER`, `ADMIN` |
| `GET` | `/api/invoices/number/{invoiceNumber}` | Obtiene factura por número | `USER`, `ADMIN` |
| `GET` | `/api/customers/{customerId}/invoices` | Lista facturas de un cliente | `USER`, `ADMIN` |
| `POST` | `/api/invoices` | Crea factura con ítems | `ADMIN` |
| `POST` | `/api/customers/{customerId}/invoices` | Crea factura asociada a un cliente | `ADMIN` |
| `PUT` | `/api/invoices/{id}` | Actualiza factura y reemplaza ítems | `ADMIN` |
| `DELETE` | `/api/invoices/{id}` | Elimina una factura y sus ítems | `ADMIN` |

### Usuarios (`/api/users`)
| Método | Ruta | Descripción | Roles |
|---|---|---|---|
| `GET` | `/api/users` | Lista todos los usuarios | `ADMIN` |
| `GET` | `/api/users/{id}` | Obtiene usuario por ID | `ADMIN` |
| `POST` | `/api/users` | Crea un usuario | `ADMIN` |
| `PUT` | `/api/users/{id}` | Actualiza un usuario y sus roles | `ADMIN` |
| `DELETE` | `/api/users/{id}` | Elimina un usuario | `ADMIN` |

---

## Credenciales Iniciales de Prueba

Al iniciar sobre una base de datos vacía (`DataCleaner`), se crean cuentas de demostración:

| Perfil | Email | Contraseña | Roles |
|---|---|---|---|
| **Administrador** | `admin@example.com` | `admin123` | `ROLE_ADMIN`, `ROLE_USER` |
| **Usuario Estándar** | `user@example.com` | `user123` | `ROLE_USER` |

---

## Colección de Postman

El repositorio incluye una colección y entorno local sincronizados con todos los endpoints de la API y los datos de Supabase:

- **Colección**: `postman/Spring-agy-backend-v1.postman_collection.json`
- **Entorno Render (Producción)**: `postman/Spring-agy-backend-v1.render.postman_environment.json` (`https://spring-agy-backend-v1-r66k.onrender.com`)
- **Entorno local**: `postman/Spring-agy-backend-v1.local.postman_environment.json` (`http://localhost:8080`)

Importa la colección y el entorno deseado en Postman y ejecuta `Auth > Login (Admin)` para guardar automáticamente la cookie `HttpOnly` (`token`) y la variable `{{jwtToken}}`.

---

## Pruebas e Integración MCP

- **Suite de pruebas (`src/test/`)**: `ApplicationTests`, `CustomerControllerTest`, `CustomerServiceImplTest`, `InvoiceControllerTest`, `InvoiceServiceImplTest`, `JwtCookieUtilTest` y `SecurityIntegrationTest` (aisladas en H2 con perfil `test`).
- **Servidores MCP (`.mcp.json`)**: configuración declarativa para conectar herramientas MCP con:
  - **Supabase**: consulta de base de datos, migraciones, logs y documentación del proyecto.
  - **Chrome DevTools** (`chrome-devtools-mcp`): pruebas E2E e inspección de red/consola sobre `http://127.0.0.1:9222`.
  - **GitHub** (`@modelcontextprotocol/server-github`): gestión de repositorios, commits, ramas y pull requests (usando variable/token personal sin exponer secretos en Git).
