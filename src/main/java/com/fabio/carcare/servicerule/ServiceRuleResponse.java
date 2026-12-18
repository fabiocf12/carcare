package com.fabio.carcare.servicerule;

public record ServiceRuleResponse(
        Long id,
        Long vehicleId,
        String type,
        Long intervalKm,
        Long intervalMonths
) {}
