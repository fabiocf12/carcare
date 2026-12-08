package com.fabio.carcare.vehicle;

public record VehicleRequest(String brand,String model,int year,String plate,String fuelType,long currentKm)
{
}
