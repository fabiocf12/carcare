package com.fabio.carcare.reminder;

import java.time.LocalDate;

public record ReminderResponse(
        String type,
        ReminderStatus status,
        LocalDate lastMaintenanceDate,
        Long lastMaintenanceKm,
        Long nextDueKm,
        LocalDate nextDueDate
) {}
