package com.fabio.carcare.servicerule;

import com.fabio.carcare.maintenance.MaintenanceType;
import com.fabio.carcare.vehicle.Vehicle;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "service_rules")
public class ServiceRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;

    @Enumerated(EnumType.STRING)
    private MaintenanceType type;
    private Long intervalKm;
    private Long intervalMonths;

    protected ServiceRule() {}

    public ServiceRule(Vehicle vehicle, MaintenanceType type, Long intervalKm, Long intervalMonths) {
        this.vehicle = vehicle;
        this.type = type;
        this.intervalKm = intervalKm;
        this.intervalMonths = intervalMonths;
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

    public Long getIntervalKm() {
        return intervalKm;
    }

    public Long getIntervalMonths() {
        return intervalMonths;
    }
}
