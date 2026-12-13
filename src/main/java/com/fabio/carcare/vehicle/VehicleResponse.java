package com.fabio.carcare.vehicle;

public record VehicleResponse(Long id, String brand, String model, int year,
                              String plate, String fuelType, long currentKm) {
}
