package com.fabio.carcare.maintenance;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MaintenanceRequest(@NotNull MaintenanceType type, String description, @NotNull LocalDate date, @PositiveOrZero Long km, @Positive BigDecimal cost, String workshop) {
}
