package com.fabio.carcare;


import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.json.JsonMapper;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class VehicleIntegrationTest extends AbstractIntegrationTest{

    @Test
    void shouldReturn401WhenGettingVehiclesWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/api/vehicles"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturn200WhenGettingVehiclesWithAuthentication() throws Exception {

        String email = "test-" + UUID.randomUUID() + "@example.com";
        String password = "Test-password-123!";

        String requestBody = """
               {
                    "email": "%s",
                    "password": "%s"
               }
               """.formatted(email, password);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isCreated());

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isOk())
                .andReturn();

        String reponse = loginResult.getResponse().getContentAsString();
        String token = new JsonMapper()
                .readTree(reponse)
                .get("token")
                .asString();

        mockMvc.perform(get("/api/vehicles")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturn409WhenRegistingWitSameEmail() throws Exception {

        String email = "test-" + UUID.randomUUID() + "@example.com";
        String password = "Test-password-123!";

        String requestBody = """
               {
                    "email": "%s",
                    "password": "%s"
               }
               """.formatted(email, password);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isConflict());
    }
}
