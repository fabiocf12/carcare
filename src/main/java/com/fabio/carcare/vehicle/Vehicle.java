package com.fabio.carcare.vehicle;

import com.fabio.carcare.user.AppUser;
import jakarta.persistence.*;

@Entity
@Table(name = "vehicles")
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "owner_id")
    private AppUser owner;

    private String brand;
    private String model;
    private int year;
    private String plate;
    private String fuelType;
    private long currentKm;


    protected Vehicle() {}

    public Vehicle(AppUser owner ,String brand,String model, int year, String plate, String fuelType, long currentKm) {
        this.owner = owner;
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

    public AppUser getOwner() {return owner;}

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
