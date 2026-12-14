package com.fabio.carcare.vehicle;

import java.math.BigDecimal;
import java.util.Map;

public record VehicleStatsResponse(BigDecimal totalCost, int maintenanceCount, BigDecimal costPerKm,
                                   Map<Integer,BigDecimal> costByYear , Map<String,BigDecimal> costByType) {
}
