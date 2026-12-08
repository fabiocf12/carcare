package com.fabio.carcare.vehicle;


import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleRepository repository;

    public VehicleController(VehicleRepository repository) {
        this.repository = repository;
    }


    @GetMapping
    public List<Vehicle> list(){
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Vehicle getOne(@PathVariable Long id){
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Vehicle Not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Vehicle create(@Valid @RequestBody VehicleRequest request) {

        if (repository.existsByPlate(request.plate())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Vehicle already exists");
        }

        Vehicle vehicle = new Vehicle(request.brand(),request.model(),request.year(),request.plate(),
                request.fuelType(),request.currentKm());

        return this.repository.save(vehicle);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {

        if (!repository.existsById(id)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Vehicle Not found");
        }
        repository.deleteById(id);
    }

    @PutMapping("/{id}")
    public Vehicle update(@PathVariable Long id, @Valid @RequestBody VehicleRequest request) {

        Vehicle vehicle = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Vehicle Not found"));

        if (repository.existsByPlateAndIdNot(request.plate(),id)){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Vehicle already exists");
        }

        vehicle.update(request.brand(),request.model(),request.year(),
                request.plate(),request.fuelType(),request.currentKm());

        return repository.save(vehicle);
    }
}
