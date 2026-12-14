package com.fabio.carcare.maintenance;

import com.fabio.carcare.vehicle.VehicleStatsResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/api/vehicles/{vehicleId}/stats")
    public VehicleStatsResponse getStats(@PathVariable Long vehicleId, @AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());
        return statsService.getStats(userId,vehicleId);
    }

}
