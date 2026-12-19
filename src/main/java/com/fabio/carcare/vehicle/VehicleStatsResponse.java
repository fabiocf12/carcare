package com.fabio.carcare.vehicle;

import com.fabio.carcare.maintenance.MaintenanceType;

import java.math.BigDecimal;
import java.util.Map;

public record VehicleStatsResponse(BigDecimal totalCost, int maintenanceCount, BigDecimal costPerKm,
                                   Map<Integer,BigDecimal> costByYear , Map<MaintenanceType,BigDecimal> costByType) {
}
