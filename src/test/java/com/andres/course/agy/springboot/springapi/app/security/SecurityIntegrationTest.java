package com.andres.course.agy.springboot.springapi.app.security;

import com.andres.course.agy.springboot.springapi.app.dto.CustomerDto;
import com.andres.course.agy.springboot.springapi.app.dto.LoginRequest;
import com.andres.course.agy.springboot.springapi.app.dto.RegisterRequest;
import com.andres.course.agy.springboot.springapi.app.dto.UserDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Set;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.isA;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());

    private Cookie loginAndGetCookie(String email, String password) throws Exception {
        LoginRequest login = new LoginRequest(email, password);
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andReturn();
        Cookie cookie = result.getResponse().getCookie("token");
        assertNotNull(cookie);
        return cookie;
    }

    @Test
    @Order(1)
    void testAccessProtectedResourceWithoutTokenShouldReturn401() throws Exception {
        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message", containsString("Acceso no autorizado")));
    }

    @Test
    @Order(2)
    void testLoginWithBadCredentialsShouldReturn401() throws Exception {
        LoginRequest badLogin = new LoginRequest("admin@example.com", "wrongpassword");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(badLogin)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message", containsString("Credenciales inválidas")));
    }

    @Test
    @Order(3)
    void testLoginWithValidCredentialsShouldSetHttpOnlyCookieAndReturnUserData() throws Exception {
        LoginRequest login = new LoginRequest("admin@example.com", "admin123");

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andExpect(header().exists("Set-Cookie"))
                .andExpect(header().string("Set-Cookie", containsString("token=")))
                .andExpect(header().string("Set-Cookie", containsString("HttpOnly")))
                .andExpect(header().string("Set-Cookie", containsString("SameSite=Lax")))
                .andExpect(jsonPath("$.message").value("Inicio de sesión exitoso"))
                .andExpect(jsonPath("$.user.email").value("admin@example.com"))
                .andExpect(jsonPath("$.user.password").doesNotExist())
                .andReturn();

        String setCookieHeader = result.getResponse().getHeader("Set-Cookie");
        assertNotNull(setCookieHeader);
        assertTrue(setCookieHeader.contains("HttpOnly"));
    }

    @Test
    @Order(4)
    void testGetAuthenticatedUserProfileMe() throws Exception {
        Cookie tokenCookie = loginAndGetCookie("user@example.com", "user123");

        mockMvc.perform(get("/api/auth/me")
                        .cookie(tokenCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("user@example.com"))
                .andExpect(jsonPath("$.name").value("Standard User"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    @Order(5)
    void testLogoutShouldClearCookie() throws Exception {
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isOk())
                .andExpect(header().exists("Set-Cookie"))
                .andExpect(header().string("Set-Cookie", containsString("Max-Age=0")))
                .andExpect(jsonPath("$.message").value("Sesión cerrada correctamente"));
    }

    // --- REGLAS DE ROL: USER (SOLO LECTURA DE CLIENTES, SIN ACCESO A USERS NI A ADMINISTRAR CLIENTES) ---

    @Test
    @Order(6)
    void testUserRoleCanReadCustomers() throws Exception {
        Cookie userCookie = loginAndGetCookie("user@example.com", "user123");

        mockMvc.perform(get("/api/customers").cookie(userCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(10)));

        mockMvc.perform(get("/api/customers/1").cookie(userCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        mockMvc.perform(get("/api/customers/page?page=0&size=5").cookie(userCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(5)))
                .andExpect(jsonPath("$.totalElements").value(10))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.size").value(5))
                .andExpect(jsonPath("$.number").value(0));

        mockMvc.perform(get("/api/customers/page?search=john&page=0&size=5").cookie(userCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("John"));
    }

    @Test
    @Order(7)
    void testUserRoleCannotCreateCustomerShouldReturn403() throws Exception {
        Cookie userCookie = loginAndGetCookie("user@example.com", "user123");
        CustomerDto customer = new CustomerDto(null, "Cliente", "Prueba", "prueba.user@example.com", "123456");

        mockMvc.perform(post("/api/customers")
                        .cookie(userCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(customer)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message", containsString("Acceso denegado")));
    }

    @Test
    @Order(8)
    void testUserRoleCannotUpdateCustomerShouldReturn403() throws Exception {
        Cookie userCookie = loginAndGetCookie("user@example.com", "user123");
        CustomerDto customer = new CustomerDto(null, "Andrés", "Modificado", "andres.modificado@example.com", "555-0101");

        mockMvc.perform(put("/api/customers/1")
                        .cookie(userCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(customer)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @Order(9)
    void testUserRoleCannotDeleteCustomerShouldReturn403() throws Exception {
        Cookie userCookie = loginAndGetCookie("user@example.com", "user123");

        mockMvc.perform(delete("/api/customers/1").cookie(userCookie))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @Order(10)
    void testUserRoleCannotAccessUsersEndpointShouldReturn403() throws Exception {
        Cookie userCookie = loginAndGetCookie("user@example.com", "user123");

        mockMvc.perform(get("/api/users").cookie(userCookie))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(get("/api/users/1").cookie(userCookie))
                .andExpect(status().isForbidden());

        String newUserJson = """
                {"name":"Hack","email":"hack@example.com","password":"hackpassword123","roles":["ROLE_ADMIN"]}
                """;
        mockMvc.perform(post("/api/users")
                        .cookie(userCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newUserJson))
                .andExpect(status().isForbidden());
    }

    // --- REGLAS DE ROL: ADMIN (ADMINISTRA CLIENTES Y USERS) ---

    @Test
    @Order(11)
    void testAdminRoleCanAdministerCustomers() throws Exception {
        Cookie adminCookie = loginAndGetCookie("admin@example.com", "admin123");

        // Create customer as ADMIN
        CustomerDto newCustomer = new CustomerDto(null, "AdminCreated", "Customer", "admin.created@example.com", "999-0001");
        MvcResult createResult = mockMvc.perform(post("/api/customers")
                        .cookie(adminCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newCustomer)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.email").value("admin.created@example.com"))
                .andReturn();

        CustomerDto created = objectMapper.readValue(createResult.getResponse().getContentAsString(), CustomerDto.class);
        Long customerId = created.id();

        // Update customer as ADMIN
        CustomerDto updateCustomer = new CustomerDto(null, "AdminUpdated", "Customer", "admin.updated@example.com", "999-0002");
        mockMvc.perform(put("/api/customers/{id}", customerId)
                        .cookie(adminCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateCustomer)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("AdminUpdated"))
                .andExpect(jsonPath("$.email").value("admin.updated@example.com"));

        // Delete customer as ADMIN
        mockMvc.perform(delete("/api/customers/{id}", customerId)
                        .cookie(adminCookie))
                .andExpect(status().isOk());
    }

    @Test
    @Order(12)
    void testAdminRoleCanAdministerUsers() throws Exception {
        Cookie adminCookie = loginAndGetCookie("admin@example.com", "admin123");

        // List users as ADMIN
        mockMvc.perform(get("/api/users").cookie(adminCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        // Get user by id as ADMIN
        mockMvc.perform(get("/api/users/1").cookie(adminCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("admin@example.com"));

        // Create user as ADMIN
        String newUserJson = """
                {
                    "name": "Operador",
                    "email": "operador@example.com",
                    "password": "operador123",
                    "roles": ["ROLE_USER"]
                }
                """;
        MvcResult createResult = mockMvc.perform(post("/api/users")
                        .cookie(adminCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newUserJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Operador"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andReturn();

        UserDto created = objectMapper.readValue(createResult.getResponse().getContentAsString(), UserDto.class);
        Long newUserId = created.id();

        // Update user as ADMIN
        UserDto updateDto = new UserDto(null, "Operador Renombrado", "operador@example.com", null, Set.of("ROLE_USER"));
        mockMvc.perform(put("/api/users/{id}", newUserId)
                        .cookie(adminCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Operador Renombrado"));

        // Delete user as ADMIN
        mockMvc.perform(delete("/api/users/{id}", newUserId).cookie(adminCookie))
                .andExpect(status().isNoContent());

        // Verify deleted
        mockMvc.perform(get("/api/users/{id}", newUserId).cookie(adminCookie))
                .andExpect(status().isNotFound());
    }

    @Test
    @Order(13)
    void testOlgerUserHasAdminAndUserRoles() throws Exception {
        Cookie olgerCookie = loginAndGetCookie("olgerec2012@gmail.com", "Olger2026@");

        mockMvc.perform(get("/api/auth/me").cookie(olgerCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("olgerec2012@gmail.com"))
                .andExpect(jsonPath("$.name").value("Olger"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.roles", hasSize(2)))
                .andExpect(jsonPath("$.roles", org.hamcrest.Matchers.hasItems("ROLE_ADMIN", "ROLE_USER")));

        mockMvc.perform(get("/api/customers").cookie(olgerCookie))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/users").cookie(olgerCookie))
                .andExpect(status().isOk());
    }

    @Test
    @Order(14)
    void testRegisterNewUserShouldCreateAccountSetHttpOnlyCookieAndAssignUserRole() throws Exception {
        RegisterRequest registerRequest = new RegisterRequest("Nuevo Usuario", "nuevo.usuario@example.com", "secret123");

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Set-Cookie"))
                .andExpect(header().string("Set-Cookie", containsString("token=")))
                .andExpect(header().string("Set-Cookie", containsString("HttpOnly")))
                .andExpect(header().string("Set-Cookie", containsString("SameSite=Lax")))
                .andExpect(jsonPath("$.message").value("Cuenta creada exitosamente"))
                .andExpect(jsonPath("$.user.name").value("Nuevo Usuario"))
                .andExpect(jsonPath("$.user.email").value("nuevo.usuario@example.com"))
                .andExpect(jsonPath("$.user.password").doesNotExist())
                .andExpect(jsonPath("$.user.roles", hasSize(1)))
                .andExpect(jsonPath("$.user.roles", org.hamcrest.Matchers.hasItem("ROLE_USER")))
                .andReturn();

        Cookie registeredCookie = result.getResponse().getCookie("token");
        assertNotNull(registeredCookie);

        mockMvc.perform(get("/api/auth/me").cookie(registeredCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("nuevo.usuario@example.com"));

        mockMvc.perform(get("/api/customers").cookie(registeredCookie))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/users").cookie(registeredCookie))
                .andExpect(status().isForbidden());

        // Duplicate email should return 400
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("ya está en uso")));

        // Invalid payload should return 400 with field errors
        RegisterRequest invalidRequest = new RegisterRequest("A", "correo-invalido", "123");
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    // --- REGLAS DE ROL: FACTURACIÓN (USER SOLO CONSULTA, ADMIN ADMINISTRA) ---

    @Test
    @Order(15)
    void testInvoicesRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/invoices"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        mockMvc.perform(get("/api/customers/1/invoices"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @Order(16)
    void testUserRoleCanViewCustomerInvoicesButCannotAdministerThem() throws Exception {
        Cookie userCookie = loginAndGetCookie("user@example.com", "user123");

        // USER puede listar todas las facturas y las facturas de un cliente
        mockMvc.perform(get("/api/invoices").cookie(userCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));

        mockMvc.perform(get("/api/customers/1/invoices").cookie(userCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].customerId").value(1));

        mockMvc.perform(get("/api/invoices/1").cookie(userCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.invoiceNumber").value("INV-TEST-0001"))
                .andExpect(jsonPath("$.total").value(1000.00))
                .andExpect(jsonPath("$.items", hasSize(2)));

        mockMvc.perform(get("/api/invoices/page?customerId=1&page=0&size=5").cookie(userCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements").value(2));

        // USER NO puede crear, modificar ni eliminar facturas (403 Forbidden)
        String invoicePayload = """
                {
                    "customerId": 1,
                    "invoiceNumber": "INV-USER-BLOCKED",
                    "description": "Intento de USER",
                    "status": "PENDING",
                    "items": [
                        {"description": "Servicio", "quantity": 1, "unitPrice": 100.00}
                    ]
                }
                """;

        mockMvc.perform(post("/api/invoices")
                        .cookie(userCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invoicePayload))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(post("/api/customers/1/invoices")
                        .cookie(userCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invoicePayload))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(put("/api/invoices/1")
                        .cookie(userCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invoicePayload))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(delete("/api/invoices/1").cookie(userCookie))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @Order(17)
    void testAdminRoleCanCreateUpdateAndDeleteInvoicesWithItems() throws Exception {
        Cookie adminCookie = loginAndGetCookie("admin@example.com", "admin123");

        // Crear factura para cliente 2 como ADMIN
        String createPayload = """
                {
                    "invoiceNumber": "INV-ADMIN-0001",
                    "description": "Factura creada por ADMIN",
                    "status": "PENDING",
                    "items": [
                        {"description": "Consultoría arquitectura", "quantity": 2, "unitPrice": 250.00},
                        {"description": "Soporte despliegue", "quantity": 1, "unitPrice": 125.50}
                    ]
                }
                """;

        MvcResult createResult = mockMvc.perform(post("/api/customers/2/invoices")
                        .cookie(adminCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.customerId").value(2))
                .andExpect(jsonPath("$.invoiceNumber").value("INV-ADMIN-0001"))
                .andExpect(jsonPath("$.total").value(625.50))
                .andExpect(jsonPath("$.items", hasSize(2)))
                .andReturn();

        Long invoiceId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

        // Actualizar factura y recalcular total como ADMIN
        String updatePayload = """
                {
                    "customerId": 2,
                    "invoiceNumber": "INV-ADMIN-0001",
                    "description": "Factura pagada y actualizada",
                    "status": "PAID",
                    "items": [
                        {"description": "Paquete completo", "quantity": 3, "unitPrice": 300.00}
                    ]
                }
                """;

        mockMvc.perform(put("/api/invoices/{id}", invoiceId)
                        .cookie(adminCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAID"))
                .andExpect(jsonPath("$.total").value(900.00))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].lineTotal").value(900.00));

        // Eliminar factura como ADMIN
        mockMvc.perform(delete("/api/invoices/{id}", invoiceId).cookie(adminCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(invoiceId));

        // Verificar que fue eliminada (404)
        mockMvc.perform(get("/api/invoices/{id}", invoiceId).cookie(adminCookie))
                .andExpect(status().isNotFound());
    }

    @Test
    @Order(18)
    void testUnauthenticatedMeAndErrorResponsesReturnUtf8IsoJson() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().encoding("UTF-8"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.timestamp", isA(String.class)))
                .andExpect(jsonPath("$.message").value("Acceso no autorizado: Debe iniciar sesión con credenciales válidas"))
                .andExpect(jsonPath("$.path").value("/api/auth/me"));
    }

    @Test
    @Order(19)
    void testCorsPreflightAllowedForFrontendOrigin() throws Exception {
        mockMvc.perform(options("/api/customers")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));

        // Patrón wildcard para despliegues preview en Vercel
        mockMvc.perform(options("/api/invoices")
                        .header("Origin", "https://react-agy-frontend-v1-git-main.vercel.app")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://react-agy-frontend-v1-git-main.vercel.app"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));

        // Actuator health con Origin de Vercel debe responder 200 con cabeceras CORS
        mockMvc.perform(get("/actuator/health")
                        .header("Origin", "https://react-agy-frontend-v1.vercel.app"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://react-agy-frontend-v1.vercel.app"))
                .andExpect(jsonPath("$.status").value("UP"));

        // Dominio de producción factura-nine-vert.vercel.app debe pasar preflight CORS con credenciales
        mockMvc.perform(options("/api/auth/login")
                        .header("Origin", "https://factura-nine-vert.vercel.app")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://factura-nine-vert.vercel.app"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }

    @Test
    @Order(20)
    void testLoginNormalizationBearerHeaderAndGlobalErrorHandlers() throws Exception {
        // Login con mayúsculas y espacios (normalización)
        LoginRequest login = new LoginRequest("  ADMIN@example.com  ", "admin123");
        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.email").value("admin@example.com"))
                .andReturn();

        Cookie cookie = loginResult.getResponse().getCookie("token");
        assertNotNull(cookie);

        // Autenticación vía Authorization: Bearer (soporte Postman/API clients)
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + cookie.getValue()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("admin@example.com"));

        // Crear usuario sin contraseña debe devolver 400 (no 500)
        String userWithoutPassword = """
                {
                    "name": "Sin Clave",
                    "email": "sin.clave@example.com",
                    "roles": ["ROLE_USER"]
                }
                """;
        mockMvc.perform(post("/api/users")
                        .cookie(cookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userWithoutPassword))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message", containsString("contraseña")));

        // JSON malformado debe devolver 400 con ErrorResponse limpio
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message", containsString("JSON inválido")));

        // Login sin cuerpo debe devolver 400 (no 500)
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message", containsString("JSON inválido")));

        // PathVariable de tipo inválido debe devolver 400 con ErrorResponse limpio
        mockMvc.perform(get("/api/customers/abc").cookie(cookie))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message", containsString("Parámetro inválido")));
    }

    @Test
    @Order(21)
    void testSessionEndpointReturns200Without401ForAnonymousAndAuthenticatedUsers() throws Exception {
        // Sin cookie: debe responder 200 OK con authenticated=false (sin generar error 401 en consola)
        mockMvc.perform(get("/api/auth/session"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticated").value(false))
                .andExpect(jsonPath("$.user").value(nullValue()));

        // Cookie inválida: debe responder 200 OK con authenticated=false
        mockMvc.perform(get("/api/auth/session")
                        .cookie(new Cookie("token", "invalid.jwt.token")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticated").value(false))
                .andExpect(jsonPath("$.user").value(nullValue()));

        // Con cookie válida tras login: debe responder 200 OK con authenticated=true y el perfil del usuario
        LoginRequest login = new LoginRequest("admin@example.com", "admin123");
        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andReturn();

        Cookie cookie = loginResult.getResponse().getCookie("token");
        assertNotNull(cookie);

        mockMvc.perform(get("/api/auth/session").cookie(cookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticated").value(true))
                .andExpect(jsonPath("$.user.email").value("admin@example.com"));
    }
}
