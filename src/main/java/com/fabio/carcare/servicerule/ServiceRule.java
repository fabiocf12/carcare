package com.fabio.carcare.servicerule;

import com.fabio.carcare.vehicle.Vehicle;
import jakarta.persistence.*;

@Entity
@Table(name = "service_rules")
public class ServiceRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;

    private String type;
    private Long intervalKm;
    private Long intervalMonths;

    protected ServiceRule() {}

    public ServiceRule(Vehicle vehicle, String type, Long intervalKm, Long intervalMonths) {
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

    public String getType() {
        return type;
    }

    public Long getIntervalKm() {
        return intervalKm;
    }

    public Long getIntervalMonths() {
        return intervalMonths;
    }
}
