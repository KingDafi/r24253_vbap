package com.r24253.vbap;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTests {

    @Autowired
    private MockMvc mvc;

    @Test
    void protectedEndpointWithoutTokenReturns401() throws Exception {
        mvc.perform(get("/api/v1/invoices")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/invoices").header(HttpHeaders.AUTHORIZATION, "Bearer nonsense"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void wrongPasswordReturns401() throws Exception {
        mvc.perform(json(post("/api/v1/auth/login"), """
                        {"email":"admin@example.com","password":"wrong-password"}"""))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void invalidInputReturns400() throws Exception {
        mvc.perform(json(post("/api/v1/auth/register"), """
                        {"name":"","email":"not-an-email","password":"short"}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.password").exists());
        mvc.perform(json(post("/api/v1/auth/register"), "{broken"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void wrongMethodReturns405() throws Exception {
        mvc.perform(delete("/api/v1/auth/login")).andExpect(status().isMethodNotAllowed());
    }

    @Test
    void swaggerDocumentationIsPublic() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
    }

    @Test
    void invoiceLifecycleWithPermissions() throws Exception {
        String admin = login("admin@example.com", "admin12345");
        String email = UUID.randomUUID() + "@example.com";
        String registered = mvc.perform(json(post("/api/v1/auth/register"), """
                        {"name":"Alice","email":"%s","password":"password123",
                         "address":{"street":"Main 1","city":"Prague","postalCode":"11000","country":"CZ"}}
                        """.formatted(email)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        int userId = JsonPath.read(registered, "$.id");
        String user = login(email, "password123");

        String invoiceBody = """
                {"invoiceNumber":"%s","issueDate":"2026-12-01","dueDate":"2026-12-31",
                 "totalAmount":1500.00,"status":"PENDING"}""".formatted(UUID.randomUUID());

        mvc.perform(json(post("/api/v1/invoices"), invoiceBody).header(HttpHeaders.AUTHORIZATION, user))
                .andExpect(status().isForbidden());
        String created = mvc.perform(json(post("/api/v1/invoices"), invoiceBody)
                        .header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        int invoiceId = JsonPath.read(created, "$.id");
        mvc.perform(json(post("/api/v1/invoices"), invoiceBody).header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isConflict());

        mvc.perform(get("/api/v1/invoices/{id}", invoiceId).header(HttpHeaders.AUTHORIZATION, user))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/v1/invoices/{id}/users/{userId}", invoiceId, userId)
                        .header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userIds[0]").value(userId));
        mvc.perform(get("/api/v1/invoices?page=0&size=5").header(HttpHeaders.AUTHORIZATION, user))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));
        mvc.perform(get("/api/v1/invoices?size=1000").header(HttpHeaders.AUTHORIZATION, user))
                .andExpect(status().isBadRequest());

        mvc.perform(json(put("/api/v1/users/{id}", userId), """
                        {"name":"Alice B","email":"%s"}""".formatted(email))
                        .header(HttpHeaders.AUTHORIZATION, user))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alice B"));
        mvc.perform(get("/api/v1/users").header(HttpHeaders.AUTHORIZATION, user))
                .andExpect(status().isForbidden());

        mvc.perform(delete("/api/v1/invoices/{id}", invoiceId).header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/invoices/{id}", invoiceId).header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/api/v1/users/{id}", userId).header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isNoContent());
    }

    private String login(String email, String password) throws Exception {
        String body = mvc.perform(json(post("/api/v1/auth/login"), """
                        {"email":"%s","password":"%s"}""".formatted(email, password)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.<String>read(body, "$.accessToken");
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body);
    }
}
