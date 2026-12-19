package com.fabio.carcare.servicerule;

import com.fabio.carcare.maintenance.MaintenanceType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ServiceRuleRepository extends JpaRepository<ServiceRule, Long> {

    List<ServiceRule> findByVehicleId(Long vehicleId);
    Optional<ServiceRule> findByIdAndVehicleOwnerId(Long id, Long ownerId);
    boolean existsByVehicleIdAndType(Long vehicleId, MaintenanceType type);
}
