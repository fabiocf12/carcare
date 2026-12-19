package com.fabio.carcare.reminder;

import com.fabio.carcare.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.testcontainers.shaded.com.google.common.net.HttpHeaders;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

public class ReminderIntegrationTest extends AbstractIntegrationTest {

    @Test
    void shouldReturn401WhenGettingVehicleReminders() throws Exception{

        mockMvc.perform(get("/api/vehicles/{vehicleId}/reminders",1L))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturn200WhenGettingVehicleReminders() throws Exception{

        String token = registerAndLogin();
        Long vehicleId = createVehicleAndGetId(token);

        mockMvc.perform(get("/api/vehicles/{vehicleId}/reminders",vehicleId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

    }

    @Test
    void shouldReturn404WhenGettingAnotherUsersVehicleReminders() throws Exception{

        String token = registerAndLogin();
        Long vehicleId = createVehicleAndGetId(token);

        String token2 = registerAndLogin();

        mockMvc.perform(get("/api/vehicles/{vehicleId}/reminders",vehicleId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token2))
                .andExpect(status().isNotFound());
    }

}
