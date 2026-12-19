package com.fabio.carcare.servicerule;

import com.fabio.carcare.maintenance.MaintenanceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ServiceRuleRequest(
        @NotNull MaintenanceType type,
        @Positive Long intervalKm,
        @Positive Long intervalMonths
) {}
