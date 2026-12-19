package com.fabio.carcare.maintenance;

import com.fabio.carcare.vehicle.Vehicle;
import com.fabio.carcare.vehicle.VehicleRepository;
import com.fabio.carcare.vehicle.VehicleStatsResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StatsService {

    private final VehicleRepository vehicleRepository;
    private final MaintenanceRepository maintenanceRepository;

    public StatsService(VehicleRepository vehicleRepository, MaintenanceRepository maintenanceRepository) {
        this.vehicleRepository = vehicleRepository;
        this.maintenanceRepository = maintenanceRepository;
    }


    public VehicleStatsResponse getStats(Long userId, Long vehicleId){

        Vehicle vehicle = vehicleRepository.findByIdAndOwnerId(vehicleId, userId).
                orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Vehicle Not found"));

        List<Maintenance> maintenances = maintenanceRepository.findByVehicleId(vehicleId);

        int maintenanceCount = maintenances.size();

        BigDecimal totalCost = maintenances.stream()
                .map(Maintenance::getCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long  minKm = maintenances.stream()
                .mapToLong(Maintenance::getKm)
                .min()
                .orElse(-1L);

        long kmDriven = vehicle.getCurrentKm() - minKm;

        BigDecimal costPerKm = null;
        if (minKm != -1L && kmDriven > 0) costPerKm = totalCost.divide(BigDecimal.valueOf(kmDriven), 4, RoundingMode.HALF_UP);

        Map<Integer, BigDecimal> costByYear = maintenances.stream()
                .collect(Collectors.groupingBy(
                        m -> m.getDate().getYear(),
                        Collectors.reducing(BigDecimal.ZERO, Maintenance::getCost, BigDecimal::add)));

        Map<MaintenanceType, BigDecimal> costByType = maintenances.stream()
                .collect(Collectors.groupingBy(
                        Maintenance::getType,
                        Collectors.reducing(BigDecimal.ZERO, Maintenance::getCost, BigDecimal::add)));

        return new VehicleStatsResponse(totalCost, maintenanceCount, costPerKm, costByYear, costByType);
    }
}
