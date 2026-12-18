package com.fabio.carcare.servicerule;

import com.fabio.carcare.vehicle.Vehicle;
import com.fabio.carcare.vehicle.VehicleRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;


import java.util.List;
import java.util.Locale;

@Service
public class ServiceRuleService {

    private final ServiceRuleRepository  serviceRuleRepository;
    private final VehicleRepository vehicleRepository;

    public ServiceRuleService(ServiceRuleRepository serviceRuleRepository, VehicleRepository vehicleRepository) {
        this.serviceRuleRepository = serviceRuleRepository;
        this.vehicleRepository = vehicleRepository;
    }

    public ServiceRuleResponse create(Long userId, Long vehicleId,ServiceRuleRequest request) {

        Vehicle vehicle = vehicleRepository.findByIdAndOwnerId(vehicleId,userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Vehicle not found"));


        if (request.intervalKm() == null && request.intervalMonths() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "At least one interval must be provided");
        }

        String type = request.type().trim().toUpperCase(Locale.ROOT);

        if (serviceRuleRepository.existsByVehicleIdAndType(vehicleId, type)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Service Rule already exists");
        }

        ServiceRule serviceRule = new ServiceRule(
                vehicle,type,request.intervalKm(),request.intervalMonths());

        ServiceRule saved = serviceRuleRepository.save(serviceRule);

        return new ServiceRuleResponse(
                saved.getId(),
                vehicleId,
                saved.getType(),
                saved.getIntervalKm(),
                saved.getIntervalMonths()
        );
    }


    public List<ServiceRuleResponse> getAll(Long userId, Long vehicleId) {

        vehicleRepository.findByIdAndOwnerId(vehicleId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Vehicle not found"));

        return serviceRuleRepository.findByVehicleId(vehicleId)
                .stream()
                .map(rule -> new ServiceRuleResponse(
                        rule.getId(),
                        vehicleId,
                        rule.getType(),
                        rule.getIntervalKm(),
                        rule.getIntervalMonths()
                ))
                .toList();
    }

    public void delete(Long userId, Long id) {

        ServiceRule rule = serviceRuleRepository.findByIdAndVehicleOwnerId(id, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Service Rule not found!"
                ));

        serviceRuleRepository.delete(rule);
    }


}
