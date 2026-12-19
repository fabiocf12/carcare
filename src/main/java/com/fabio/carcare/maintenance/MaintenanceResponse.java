package com.fabio.carcare.maintenance;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MaintenanceResponse(Long id, Long vehicleId, MaintenanceType type, String description,
                                  LocalDate date, long km, BigDecimal cost, String workshop) {
}
