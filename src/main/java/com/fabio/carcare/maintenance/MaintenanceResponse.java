package com.fabio.carcare.maintenance;

import com.fabio.carcare.vehicle.Vehicle;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MaintenanceResponse(Long id, Long vehicleId, String type, String description,
                                  LocalDate date, long km, BigDecimal cost, String workshop) {
}
