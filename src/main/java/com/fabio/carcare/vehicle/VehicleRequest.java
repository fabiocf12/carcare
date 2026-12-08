package com.fabio.carcare.vehicle;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

public record VehicleRequest(@NotBlank String brand, @NotBlank String model, @Min(1900) int year, @NotBlank String plate, @NotBlank String fuelType, @PositiveOrZero long currentKm)
{
}
