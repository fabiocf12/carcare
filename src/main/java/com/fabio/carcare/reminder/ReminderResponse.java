package com.fabio.carcare.reminder;

import com.fabio.carcare.maintenance.MaintenanceType;

import java.time.LocalDate;

public record ReminderResponse(
        MaintenanceType type,
        ReminderStatus status,
        LocalDate lastMaintenanceDate,
        Long lastMaintenanceKm,
        Long nextDueKm,
        LocalDate nextDueDate
) {}
