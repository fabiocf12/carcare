package com.fabio.carcare;


import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class VehicleIntegrationTest extends AbstractIntegrationTest{


    private String registerAndLogin() throws Exception {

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

    private Long createVehicleAndGetId(String token) throws Exception {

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

    private Long createMaintenanceAndGetId(String token, Long vehicleId, String type, LocalDate date,long km,BigDecimal cost) throws Exception{

        String requestBody = """
        {
          "type": "%s",
          "description": "Maintenance test",
          "date": "%s",
          "km": %d,
          "cost": %s,
          "workshop": ""
        }
        """.formatted(type, date, km, cost.toPlainString());

        MvcResult mvcResult = mockMvc.perform(post("/api/vehicles/{vehicleId}/maintenance-records", vehicleId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                        .andExpect(status().isCreated())
                .andReturn();

        String response = mvcResult.getResponse().getContentAsString();
        Long id = new JsonMapper()
                .readTree(response)
                .get("id")
                .asLong();

        return id;
    }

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

        String response = loginResult.getResponse().getContentAsString();
        String token = new JsonMapper()
                .readTree(response)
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

    @Test
    void shouldPreventUsersFromAccessingOtherUsersVehiclesAndMaintenanceRecords() throws Exception {

        String tokenA = registerAndLogin();
        String tokenB = registerAndLogin();

        Long vehicleIdA = createVehicleAndGetId(tokenA);
        Long maintenanceIdA = createMaintenanceAndGetId(
                tokenA, vehicleIdA, "OIL",
                LocalDate.of(2026, 12, 10), 85000, new BigDecimal("765.00")
        );

        // User B gets his vehicles
        mockMvc.perform(get("/api/vehicles")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        String requestBody = """
        {
            "brand": "BMW",
            "model": "320d",
            "year": 2020,
            "plate": "AA-00-AA",
            "fuelType": "DIESEL",
            "currentKm": 80000
        }
        """;

        // User B tries to get,update and delete User A vehicles
        mockMvc.perform(get("/api/vehicles/{id}",vehicleIdA)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenB))
                .andExpect(status().isNotFound());

        mockMvc.perform(put("/api/vehicles/{id}",vehicleIdA)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                        .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/vehicles/{id}",vehicleIdA)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenB))
                .andExpect(status().isNotFound());


        String maintenanceBody = """
                {
                  "type": "TIRES",
                  "description": "",
                  "date": "2026-12-10",
                  "km": 81000,
                  "cost": 765.00,
                  "workshop": ""
                }
                """;

        // User B tries to get and create User A vehicles maintenances
        mockMvc.perform(get("/api/vehicles/{id}/maintenance-records",vehicleIdA)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenB))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/vehicles/{id}/maintenance-records",vehicleIdA)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(maintenanceBody))
                .andExpect(status().isNotFound());


        // User B tries to get, update and delete the maintenance From User A
        mockMvc.perform(get("/api/maintenance-records/{id}",maintenanceIdA)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenB))
                .andExpect(status().isNotFound());

        mockMvc.perform(put("/api/maintenance-records/{id}",maintenanceIdA)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenB)
                .contentType(MediaType.APPLICATION_JSON)
                .content(maintenanceBody))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/maintenance-records/{id}",maintenanceIdA)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenB))
                .andExpect(status().isNotFound());

        // User A can still access his vehicle and maintenance
        mockMvc.perform(get("/api/vehicles/{id}", vehicleIdA)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenA))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/maintenance-records/{id}", maintenanceIdA)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenA))
                .andExpect(status().isOk());
    }

    @Test
    void shouldUpdateVehicleMileageWhenMaintenanceMileageIsHigher() throws Exception{

        String tokenA = registerAndLogin();
        Long vehicleIdA = createVehicleAndGetId(tokenA);

        Long maintenanceIdA = createMaintenanceAndGetId(
                tokenA, vehicleIdA, "TIRES",
                LocalDate.of(2026, 12, 16), 85000, new BigDecimal("765.00")
        );


        mockMvc.perform(get("/api/vehicles/{id}",vehicleIdA)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentKm").value(85000));
    }

    @Test
    void shouldUpdateVehicleMileageWhenMaintenanceMileageIsLower() throws Exception{
        String tokenA = registerAndLogin();
        Long vehicleIdA = createVehicleAndGetId(tokenA);

        Long maintenanceIdA = createMaintenanceAndGetId(
                tokenA, vehicleIdA, "Window",
                LocalDate.of(2026, 12, 15), 60000, new BigDecimal("765.00")
        );


        mockMvc.perform(get("/api/vehicles/{id}",vehicleIdA)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentKm").value(80000));
    }

    @Test
    void shouldReturnCorrectVehicleStatistics() throws Exception{

        String token = registerAndLogin();
        Long vehicleId = createVehicleAndGetId(token);

        createMaintenanceAndGetId(
                token, vehicleId, "TIRES",
                LocalDate.of(2025, 6, 10), 85000, new BigDecimal("100.00")
        );
        createMaintenanceAndGetId(
                token, vehicleId, "OIL",
                LocalDate.of(2026, 3, 15), 86000, new BigDecimal("50.00")
        );
        createMaintenanceAndGetId(
                token, vehicleId, "TIRES",
                LocalDate.of(2025, 9, 20), 87000, new BigDecimal("200.00")
        );
        createMaintenanceAndGetId(
                token, vehicleId, "OIL",
                LocalDate.of(2025, 11, 5), 88000, new BigDecimal("75.00")
        );
        createMaintenanceAndGetId(
                token, vehicleId, "BRAKES",
                LocalDate.of(2026, 8, 12), 90000, new BigDecimal("300.00")
        );

        mockMvc.perform(get("/api/vehicles/{id}/stats",vehicleId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.totalCost").value(725))
                        .andExpect(jsonPath("$.maintenanceCount").value(5))
                        .andExpect(jsonPath("$.costByYear.2025").value(375))
                        .andExpect(jsonPath("$.costByYear.2026").value(350))
                        .andExpect(jsonPath("$.costByType.TIRES").value(300))
                        .andExpect(jsonPath("$.costByType.OIL").value(125))
                        .andExpect(jsonPath("$.costByType.BRAKES").value(300));
    }

    @Test
    void shouldReturn400WhenCreatingVehicleWithBlankPlate() throws Exception {

        String token = registerAndLogin();

        String requestBody = """
    {
        "brand": "BMW",
        "model": "320d",
        "year": 2020,
        "plate": "",
        "fuelType": "DIESEL",
        "currentKm": 80000
    }
    """;

        mockMvc.perform(post("/api/vehicles")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400WhenCreatingVehicleWithInvalidYear() throws Exception {

        String token = registerAndLogin();

        String requestBody = """
    {
        "brand": "BMW",
        "model": "320d",
        "year": 1800,
        "plate": "AA-11-BB",
        "fuelType": "DIESEL",
        "currentKm": 80000
    }
    """;

        mockMvc.perform(post("/api/vehicles")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400WhenCreatingMaintenanceWithNegativeCost() throws Exception {

        String token = registerAndLogin();
        Long vehicleId = createVehicleAndGetId(token);

        String requestBody = """
    {
        "type": "OIL",
        "description": "Oil change",
        "date": "2026-12-16",
        "km": 85000,
        "cost": -50.00,
        "workshop": ""
    }
    """;

        mockMvc.perform(post("/api/vehicles/{vehicleId}/maintenance-records", vehicleId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400WhenCreatingMaintenanceWithNegativeKm() throws Exception {

        String token = registerAndLogin();
        Long vehicleId = createVehicleAndGetId(token);

        String requestBody = """
    {
        "type": "OIL",
        "description": "Oil change",
        "date": "2026-12-16",
        "km": -475,
        "cost": 699.0,
        "workshop": ""
    }
    """;

        mockMvc.perform(post("/api/vehicles/{vehicleId}/maintenance-records", vehicleId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                        .andExpect(status().isBadRequest());
    }

}