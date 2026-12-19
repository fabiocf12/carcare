package com.fabio.carcare.reminder;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fabio.carcare.servicerule.ServiceRule;
import com.fabio.carcare.servicerule.ServiceRuleRepository;
import com.fabio.carcare.vehicle.Vehicle;
import com.fabio.carcare.vehicle.VehicleRepository;
import com.fabio.carcare.maintenance.Maintenance;
import com.fabio.carcare.maintenance.MaintenanceRepository;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReminderService {

    private static final long DUE_SOON_KM = 1000;
    private static final long DUE_SOON_DAYS = 30;

    private final ServiceRuleRepository serviceRuleRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final VehicleRepository vehicleRepository;
    private final Clock clock;


    public ReminderService(ServiceRuleRepository serviceRuleRepository, MaintenanceRepository maintenanceRepository,
                           VehicleRepository vehicleRepository, Clock clock) {

        this.serviceRuleRepository = serviceRuleRepository;
        this.maintenanceRepository = maintenanceRepository;
        this.vehicleRepository = vehicleRepository;
        this.clock = clock;
    }

    public List<ReminderResponse> getReminders(Long userId, Long vehicleId) {

        Vehicle vehicle = vehicleRepository.findByIdAndOwnerId(vehicleId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Vehicle not found"
                ));

        List<ServiceRule> rules = serviceRuleRepository.findByVehicleId(vehicleId);
        List<Maintenance> maintenances = maintenanceRepository.findByVehicleId(vehicleId);

        Map<String, List<Maintenance>> maintenanceByType = groupByType(maintenances);

        LocalDate today = LocalDate.now(clock);

        return rules.stream()
                .map(rule -> createReminder(rule, maintenanceByType, vehicle, today))
                .sorted(Comparator.comparingInt(r -> getStatusPriority(r.status())))
                .toList();
    }


    private Map<String, List<Maintenance>> groupByType(List<Maintenance> maintenances) {
        return maintenances.stream()
                .collect(Collectors.groupingBy(
                        m -> m.getType().trim().toLowerCase(Locale.ROOT)
                ));
    }

    private Maintenance getLastMaintenance(List<Maintenance> maintenances) {
        return maintenances.stream()
                .max(Comparator.comparing(Maintenance::getDate))
                .orElse(null);
    }

    private ReminderResponse createReminder(ServiceRule rule, Map<String, List<Maintenance>> maintenanceByType,
                                            Vehicle vehicle, LocalDate today) {
        String type = rule.getType().trim().toLowerCase(Locale.ROOT);

        List<Maintenance> matching = maintenanceByType.getOrDefault(type, List.of());

        Maintenance lastMaintenance = getLastMaintenance(matching);

        if (lastMaintenance == null) {
            return new ReminderResponse(
                    rule.getType(),
                    ReminderStatus.NO_HISTORY,
                    null, null, null, null
            );
        }

        Long nextDueKm = rule.getIntervalKm() != null
                ? lastMaintenance.getKm() + rule.getIntervalKm()
                : null;

        LocalDate nextDueDate = rule.getIntervalMonths() != null
                ? lastMaintenance.getDate().plusMonths(rule.getIntervalMonths())
                : null;

        ReminderStatus status = calculateStatus(
                nextDueKm, nextDueDate, vehicle.getCurrentKm(), today
        );

        return new ReminderResponse(
                rule.getType(),
                status,
                lastMaintenance.getDate(),
                lastMaintenance.getKm(),
                nextDueKm,
                nextDueDate
        );
    }

    private ReminderStatus calculateStatus(Long nextDueKm,
                                           LocalDate nextDueDate,
                                           long currentKm,
                                           LocalDate today) {

        if ((nextDueKm != null && currentKm >= nextDueKm)
                || (nextDueDate != null) && !today.isBefore(nextDueDate)) {

            return ReminderStatus.OVERDUE;
        }

        if ((nextDueKm != null && nextDueKm - currentKm <= DUE_SOON_KM)
                || (nextDueDate != null) && ChronoUnit.DAYS.between(today, nextDueDate) <= DUE_SOON_DAYS) {
            return ReminderStatus.DUE_SOON;
        }

        return ReminderStatus.OK;

    }

    private int getStatusPriority(ReminderStatus status) {
        return switch (status) {
            case OVERDUE -> 0;
            case DUE_SOON -> 1;
            case OK -> 2;
            case NO_HISTORY -> 3;
        };

    }
}
