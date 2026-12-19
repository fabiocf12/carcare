package com.fabio.carcare;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.json.JsonMapper;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public abstract class AbstractIntegrationTest {

    @ServiceConnection
    static final PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:16");

    static {
        postgres.start();
    }

    @Autowired
    protected MockMvc mockMvc;

    protected String registerAndLogin() throws Exception {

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

        String response = loginResult.getResponse().getContentAsString();
        String token = new JsonMapper()
                .readTree(response)
                .get("token")
                .asString();

        return token;
    }

    protected Long createVehicleAndGetId(String token) throws Exception {

        String plate = "AA-" + UUID.randomUUID()
                .toString()
                .substring(0, 4)
                .toUpperCase() + "-AA";

        String requestBody = """
        {
            "brand": "BMW",
            "model": "320d",
            "year": 2020,
            "plate": "%s",
            "fuelType": "DIESEL",
            "currentKm": 80000
        }
        """.formatted(plate);

        MvcResult result = mockMvc.perform(post("/api/vehicles")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andReturn();

        String response = result.getResponse().getContentAsString();

        return new JsonMapper()
                .readTree(response)
                .get("id")
                .asLong();
    }

}