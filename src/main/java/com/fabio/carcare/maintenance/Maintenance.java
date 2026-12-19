package com.fabio.carcare.maintenance;

import com.fabio.carcare.vehicle.Vehicle;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "maintenance")
public class Maintenance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;

    @Enumerated(EnumType.STRING)
    private MaintenanceType type;

    private String description;
    private LocalDate date;
    private long km;
    private BigDecimal cost;
    private String workshop;


    protected Maintenance() {
    }

    public Maintenance(Vehicle vehicle, MaintenanceType type, String description, LocalDate date, long km, BigDecimal cost, String workshop) {
        this.vehicle = vehicle;
        this.type = type;
        this.description = description;
        this.date = date;
        this.km = km;
        this.cost = cost;
        this.workshop = workshop;
    }

    public void update(MaintenanceType type, String description, LocalDate date, long km, BigDecimal cost, String workshop) {
        this.type = type;
        this.description = description;
        this.date = date;
        this.km = km;
        this.cost = cost;
        this.workshop = workshop;
    }

    public Long getId() {
        return id;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public MaintenanceType getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getDate() {
        return date;
    }

    public long getKm() {
        return km;
    }

    public BigDecimal getCost() {
        return cost;
    }

    public String getWorkshop() {
        return workshop;
    }
}
