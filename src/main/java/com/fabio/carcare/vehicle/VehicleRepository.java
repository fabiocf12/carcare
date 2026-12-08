package com.fabio.carcare.vehicle;

import org.springframework.data.jpa.repository.JpaRepository;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    boolean existsByPlate(String plate);
    boolean existsByPlateAndIdNot(String plate, Long id);
}
