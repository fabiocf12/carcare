package com.fabio.carcare.vehicle;


import com.fabio.carcare.user.AppUser;
import com.fabio.carcare.user.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;

    public VehicleController(VehicleRepository repository,UserRepository userRepository) {
        this.vehicleRepository = repository;
        this.userRepository = userRepository;
    }

    private VehicleResponse vehicleToResponse(Vehicle vehicle) {
        return new VehicleResponse(vehicle.getId(),vehicle.getBrand(),vehicle.getModel(),vehicle.getYear(),
                vehicle.getPlate(),vehicle.getFuelType(),vehicle.getCurrentKm());
    }

    @GetMapping
    public List<VehicleResponse> list( @AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());

        List<Vehicle> cars = vehicleRepository.findByOwnerId(userId);
        List<VehicleResponse> responses = new ArrayList<>();

        for (Vehicle vehicle : cars) {
            responses.add(vehicleToResponse(vehicle));
        }

        return responses;
    }

    @GetMapping("/{id}")
    public VehicleResponse getOne( @AuthenticationPrincipal Jwt jwt,@PathVariable Long id){
        Long userId = Long.valueOf(jwt.getSubject());

        return vehicleToResponse(vehicleRepository.findByIdAndOwnerId(id,userId).
                orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Vehicle Not found")));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehicleResponse create( @AuthenticationPrincipal Jwt jwt,@Valid @RequestBody VehicleRequest request) {
        Long userId = Long.valueOf(jwt.getSubject());

        AppUser owner = userRepository.findById(userId).
                orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"User Not Found"));

        if (vehicleRepository.existsByPlate(request.plate())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Vehicle already exists");
        }

        Vehicle vehicle = new Vehicle(owner,request.brand(),request.model(),request.year(),request.plate(),
                request.fuelType(),request.currentKm());

        return vehicleToResponse(vehicleRepository.save(vehicle));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete( @AuthenticationPrincipal Jwt jwt,@PathVariable Long id) {
        Long userId = Long.valueOf(jwt.getSubject());

        if (!vehicleRepository.existsByIdAndOwnerId(id,userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Vehicle Not found");
        }
        vehicleRepository.deleteById(id);
    }

    @PutMapping("/{id}")
    public VehicleResponse update( @AuthenticationPrincipal Jwt jwt,@PathVariable Long id, @Valid @RequestBody VehicleRequest request) {
        Long userId = Long.valueOf(jwt.getSubject());

        Vehicle vehicle = vehicleRepository.findByIdAndOwnerId(id,userId).
                orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Vehicle Not found"));

        if (vehicleRepository.existsByPlateAndIdNot(request.plate(),id)){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Vehicle already exists");
        }

        vehicle.update(request.brand(),request.model(),request.year(),
                request.plate(),request.fuelType(),request.currentKm());

        return vehicleToResponse(vehicleRepository.save(vehicle));
    }
}
