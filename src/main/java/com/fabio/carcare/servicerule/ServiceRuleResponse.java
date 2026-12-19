package com.fabio.carcare.servicerule;

import com.fabio.carcare.maintenance.MaintenanceType;

public record ServiceRuleResponse(
        Long id,
        Long vehicleId,
        MaintenanceType type,
        Long intervalKm,
        Long intervalMonths
) {}
