package com.fabio.carcare.maintenance;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MaintenanceRepository extends JpaRepository<Maintenance, Long> {

    List<Maintenance> findByVehicleId(Long vehicleId);
    Optional<Maintenance> findByIdAndVehicleOwnerId(Long id, Long ownerId);
}
