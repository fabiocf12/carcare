package com.fabio.carcare.maintenance;


import com.fabio.carcare.vehicle.VehicleRepository;
import com.sun.tools.javac.Main;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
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
    public List<MaintenanceResponse> listByVehicle(@AuthenticationPrincipal Jwt jwt, @PathVariable Long vehicleId) {
        Long userId = Long.valueOf(jwt.getSubject());

        if (!vehicleRepository.existsByIdAndOwnerId(vehicleId,userId)) {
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
    public MaintenanceResponse getOne( @AuthenticationPrincipal Jwt jwt,@PathVariable Long id) {
        Long userId = Long.valueOf(jwt.getSubject());

        Maintenance maintenance = maintenanceRepository.findByIdAndVehicleOwnerId(id,userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Maintenance record not found"));

        return maintenanceToResponse(maintenance);
    }

    @PostMapping("/api/vehicles/{vehicleId}/maintenance-records")
    @ResponseStatus(HttpStatus.CREATED)
    public MaintenanceResponse create( @AuthenticationPrincipal Jwt jwt,
                                       @PathVariable Long vehicleId,
                                      @Valid @RequestBody MaintenanceRequest request) {

        Long userId = Long.valueOf(jwt.getSubject());
        Maintenance maintenance = this.maintenanceService.create(userId,vehicleId,request);

        return maintenanceToResponse(maintenance);
    }

    @DeleteMapping("/api/maintenance-records/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete( @AuthenticationPrincipal Jwt jwt,@PathVariable Long id) {

        Long userId = Long.valueOf(jwt.getSubject());
        if (maintenanceRepository.findByIdAndVehicleOwnerId(id,userId).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Maintenance record not found");
        }

        maintenanceRepository.deleteById(id);
    }

    @PutMapping("/api/maintenance-records/{id}")
    public MaintenanceResponse update( @AuthenticationPrincipal Jwt jwt,
                                       @PathVariable Long id,
                                      @Valid @RequestBody MaintenanceRequest request) {

        Long userId = Long.valueOf(jwt.getSubject());
        Maintenance maintenance = maintenanceRepository.findByIdAndVehicleOwnerId(id,userId).
                orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Maintenance record not found"));

        maintenance.update(request.type(),request.description(),request.date(),request.km(),
                request.cost(),request.workshop());

        maintenanceRepository.save(maintenance);

        return maintenanceToResponse(maintenance);
    }

}
