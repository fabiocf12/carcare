package com.fabio.carcare.maintenance;


import com.fabio.carcare.vehicle.VehicleRepository;
import com.sun.tools.javac.Main;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;


@RestController
public class MaintenanceController {

    private final MaintenanceRepository maintenanceRepository;
    private final VehicleRepository vehicleRepository;
    private final MaintenanceService maintenanceService;

    public MaintenanceController(MaintenanceRepository maintenanceRepository, VehicleRepository vehicleRepository, MaintenanceService maintenanceService) {
        this.maintenanceRepository = maintenanceRepository;
        this.vehicleRepository = vehicleRepository;
        this.maintenanceService = maintenanceService;
    }

    private MaintenanceResponse maintenanceToResponse(Maintenance maintenance) {

        return new MaintenanceResponse( maintenance.getId(),maintenance.getVehicle().getId(),
                    maintenance.getType(),maintenance.getDescription(),maintenance.getDate(),maintenance.getKm(),
                    maintenance.getCost(),maintenance.getWorkshop());
    }

    @GetMapping("/api/vehicles/{vehicleId}/maintenance-records")
    public List<MaintenanceResponse> listByVehicle(@PathVariable Long vehicleId) {

        if (!vehicleRepository.existsById(vehicleId)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Vehicle Not found");
        }

        List <Maintenance> maintenancesList = maintenanceRepository.findByVehicleId(vehicleId);
        List <MaintenanceResponse> responses = new ArrayList<>();

        for (Maintenance maintenance : maintenancesList){
            responses.add(maintenanceToResponse(maintenance));
        }
        return responses;
    }

    @GetMapping("/api/maintenance-records/{id}")
    public MaintenanceResponse getOne(@PathVariable Long id) {
        Maintenance maintenance = maintenanceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Maintenance record not found"));

        return maintenanceToResponse(maintenance);
    }

    @PostMapping("/api/vehicles/{vehicleId}/maintenance-records")
    @ResponseStatus(HttpStatus.CREATED)
    public MaintenanceResponse create(@PathVariable Long vehicleId,
                                      @Valid @RequestBody MaintenanceRequest request) {

        Maintenance maintenance = this.maintenanceService.create(vehicleId,request);

        return maintenanceToResponse(maintenance);
    }

    @DeleteMapping("/api/maintenance-records/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {

        if (!maintenanceRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Maintenance record not found");
        }

        maintenanceRepository.deleteById(id);
    }

    @PutMapping("/api/maintenance-records/{id}")
    public MaintenanceResponse update(@PathVariable Long id,
                                      @Valid @RequestBody MaintenanceRequest request) {

        Maintenance maintenance = maintenanceRepository.findById(id).
                orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Maintenance record not found"));

        maintenance.update(request.type(),request.description(),request.date(),request.km(),
                request.cost(),request.workshop());

        maintenanceRepository.save(maintenance);

        return maintenanceToResponse(maintenance);
    }

}
