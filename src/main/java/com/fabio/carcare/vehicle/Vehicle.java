package com.fabio.carcare.vehicle;

import jakarta.persistence.*;

@Entity
@Table(name = "vehicles")
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String brand;
    private String model;
    private int year;
    private String plate;
    private String fuelType;
    private long currentKm;

    protected Vehicle() {}

    public Vehicle(String brand, String model, int year, String plate, String fuelType, long currentKm) {
        this.brand = brand;
        this.model = model;
        this.year = year;
        this.plate = plate;
        this.fuelType = fuelType;
        this.currentKm = currentKm;
    }

    public void update(String brand, String model, int year, String plate, String fuelType, long currentKm){
        this.brand = brand;
        this.model = model;
        this.year = year;
        this.plate = plate;
        this.fuelType = fuelType;
        this.currentKm = currentKm;
    }

    public void updateCurrentKm(long km){
        this.currentKm = km;
    }

    public Long getId() {
        return id;
    }

    public String getBrand() {
        return brand;
    }

    public String getModel() {
        return model;
    }

    public int getYear() {
        return year;
    }

    public String getPlate() {
        return plate;
    }

    public String getFuelType() {
        return fuelType;
    }

    public long getCurrentKm() {
        return currentKm;
    }
}
