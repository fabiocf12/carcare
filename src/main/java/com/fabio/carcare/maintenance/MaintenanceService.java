package com.fabio.carcare.maintenance;

import com.fabio.carcare.vehicle.Vehicle;
import com.fabio.carcare.vehicle.VehicleRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;


@Service
public class MaintenanceService {

    private final MaintenanceRepository maintenanceRepository;
    private final VehicleRepository vehicleRepository;


    public MaintenanceService(MaintenanceRepository maintenanceRepository, VehicleRepository vehicleRepository) {
        this.maintenanceRepository = maintenanceRepository;
        this.vehicleRepository = vehicleRepository;
    }

    @Transactional
    public Maintenance create(Long userId,Long vehicleId, MaintenanceRequest request) {

        Vehicle vehicle = vehicleRepository.findByIdAndOwnerId(vehicleId, userId).
                orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Vehicle Not found"));

        Maintenance maintenance = new Maintenance(vehicle, request.type(), request.description(),
                request.date(), request.km(), request.cost(), request.workshop());

        if (request.km() > vehicle.getCurrentKm()) {
            vehicle.updateCurrentKm(request.km());
        }
        return maintenanceRepository.save(maintenance);
    }

}
