package com.fabio.carcare.maintenance;

import com.fabio.carcare.vehicle.Vehicle;
import com.fabio.carcare.vehicle.VehicleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

import static org.springframework.data.jpa.domain.AbstractPersistable_.id;

@RestController
public class MaintenanceController {

    private final MaintenanceRepository maintenanceRepository;
    private final VehicleRepository vehicleRepository;

    public MaintenanceController(MaintenanceRepository maintenanceRepository, VehicleRepository vehicleRepository) {
        this.maintenanceRepository = maintenanceRepository;
        this.vehicleRepository = vehicleRepository;
    }

    @GetMapping("/api/vehicles/{vehicleId}/maintenance-records")
    public List<MaintenanceResponse> listByVehicle(@PathVariable Long vehicleId) {

        if (!vehicleRepository.existsById(vehicleId)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Vehicle Not found");
        }

        List <Maintenance> maintenancesList = maintenanceRepository.findByVehicleId(vehicleId);

        List<MaintenanceResponse> responses = new ArrayList<>();

        for (Maintenance maintenance : maintenancesList) {
            responses.add(new MaintenanceResponse( maintenance.getId(),maintenance.getVehicle().getId(),
                    maintenance.getType(),maintenance.getDescription(),maintenance.getDate(),maintenance.getKm(),
                    maintenance.getCost(),maintenance.getWorkshop())
            );
        }
        return responses;
    }

}
