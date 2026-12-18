package com.fabio.carcare.servicerule;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record ServiceRuleRequest(
        @NotBlank String type,
        @Positive Long intervalKm,
        @Positive Long intervalMonths
) {}
