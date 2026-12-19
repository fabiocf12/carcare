package com.fabio.carcare.reminder;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ReminderController {

    private final  ReminderService reminderService;

    public ReminderController(ReminderService reminderService) {
        this.reminderService = reminderService;
    }

    @GetMapping("/api/vehicles/{vehicleId}/reminders")
    public List<ReminderResponse> getReminders(@AuthenticationPrincipal Jwt jwt,
                                               @PathVariable Long vehicleId) {

        Long userId = Long.valueOf(jwt.getSubject());
        return reminderService.getReminders(userId, vehicleId);
    }
}
