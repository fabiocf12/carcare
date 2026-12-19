package com.fabio.carcare.reminder;


import com.fabio.carcare.maintenance.Maintenance;
import com.fabio.carcare.maintenance.MaintenanceRepository;
import com.fabio.carcare.maintenance.MaintenanceType;
import com.fabio.carcare.servicerule.ServiceRule;
import com.fabio.carcare.servicerule.ServiceRuleRepository;
import com.fabio.carcare.user.AppUser;
import com.fabio.carcare.vehicle.Vehicle;
import com.fabio.carcare.vehicle.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReminderServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private MaintenanceRepository maintenanceRepository;

    @Mock
    private ServiceRuleRepository serviceRuleRepository;

    private ReminderService reminderService;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(
                Instant.parse("2026-12-18T12:00:00Z"),
                ZoneOffset.UTC
        );

        reminderService = new ReminderService(
                serviceRuleRepository,
                maintenanceRepository,
                vehicleRepository,
                clock
        );
    }

    @Test
    void shouldReturnNoHistoryWhenNoMaintenanceExists() {

        AppUser owner = new AppUser("abc@gmail.com", "abc");

        Vehicle vehicle = new Vehicle(owner,"Renault","Megane",
                2013,"27-QZ-49","Diesel",183000);

        ServiceRule serviceRule = new ServiceRule(vehicle, MaintenanceType.OIL_CHANGE,15000L,12L);

        when(vehicleRepository.findByIdAndOwnerId(1L,1L)).thenReturn(Optional.of(vehicle));
        when(serviceRuleRepository.findByVehicleId(1L)).thenReturn(List.of(serviceRule));
        when(maintenanceRepository.findByVehicleId(1L)).thenReturn(List.of());

        List<ReminderResponse> reminders = reminderService.getReminders(1L, 1L);
        ReminderResponse reminder = reminders.getFirst();

        assertThat(reminders).hasSize(1);
        assertThat(reminder.status()).isEqualTo(ReminderStatus.NO_HISTORY);
        assertThat(reminder.lastMaintenanceKm()).isNull();
        assertThat(reminder.lastMaintenanceDate()).isNull();
        assertThat(reminder.nextDueKm()).isNull();
        assertThat(reminder.nextDueDate()).isNull();

    }

    @Test
    void shouldReturnNoHistoryWhenNoMaintenanceOfMatchingTypeExists() {

        AppUser owner = new AppUser("abc@gmail.com", "abc");

        Vehicle vehicle = new Vehicle(owner,"Renault","Megane",
                2013,"27-QZ-49","Diesel",100000);

        Maintenance maintenance = new Maintenance(vehicle,MaintenanceType.TIRES,"changed tires", LocalDate.of(2026,6,1),90000,new BigDecimal("756.00"),"AutoRepair");
        ServiceRule serviceRule = new ServiceRule(vehicle,MaintenanceType.OIL_CHANGE,15000L,12L);

        when(vehicleRepository.findByIdAndOwnerId(1L,1L)).thenReturn(Optional.of(vehicle));
        when(serviceRuleRepository.findByVehicleId(1L)).thenReturn(List.of(serviceRule));
        when(maintenanceRepository.findByVehicleId(1L)).thenReturn(List.of(maintenance));

        List<ReminderResponse> reminders = reminderService.getReminders(1L, 1L);
        ReminderResponse reminder = reminders.getFirst();

        assertThat(reminder.status()).isEqualTo(ReminderStatus.NO_HISTORY);
        assertThat(reminder.lastMaintenanceKm()).isNull();
        assertThat(reminder.lastMaintenanceDate()).isNull();
        assertThat(reminder.nextDueKm()).isNull();
        assertThat(reminder.nextDueDate()).isNull();
    }

    @Test
    void shouldReturnOkWhenMaintenanceExists() {

        AppUser owner = new AppUser("abc@gmail.com", "abc");

        Vehicle vehicle = new Vehicle(owner,"Renault","Megane",
                2013,"27-QZ-49","Diesel",100000);

        Maintenance maintenance = new Maintenance(vehicle,MaintenanceType.OIL_CHANGE,"changed oil", LocalDate.of(2026,6,1),90000,new BigDecimal("756.00"),"AutoRepair");
        ServiceRule serviceRule = new ServiceRule(vehicle,MaintenanceType.OIL_CHANGE,15000L,12L);

        when(vehicleRepository.findByIdAndOwnerId(1L,1L)).thenReturn(Optional.of(vehicle));
        when(serviceRuleRepository.findByVehicleId(1L)).thenReturn(List.of(serviceRule));
        when(maintenanceRepository.findByVehicleId(1L)).thenReturn(List.of(maintenance));

        List<ReminderResponse> reminders = reminderService.getReminders(1L, 1L);
        ReminderResponse reminder = reminders.getFirst();

        assertThat(reminder.status()).isEqualTo(ReminderStatus.OK);
        assertThat(reminder.lastMaintenanceKm()).isEqualTo(90000L);
        assertThat(reminder.lastMaintenanceDate()).isEqualTo(LocalDate.of(2026,6,1));
        assertThat(reminder.nextDueKm()).isEqualTo(105000L);
        assertThat(reminder.nextDueDate()).isEqualTo(LocalDate.of(2027,6,1));
    }


    @Test
    void shouldReturnDueSoonWhenMaintenanceIsCloseByKm() {

        AppUser owner = new AppUser("abc@gmail.com", "abc");

        Vehicle vehicle = new Vehicle(owner,"Renault","Megane",
                2013,"27-QZ-49","Diesel",104500);

        Maintenance maintenance = new Maintenance(vehicle,MaintenanceType.OIL_CHANGE,"changed oil", LocalDate.of(2026,6,1),90000,new BigDecimal("756.00"),"AutoRepair");
        ServiceRule serviceRule = new ServiceRule(vehicle,MaintenanceType.OIL_CHANGE,15000L,12L);

        when(vehicleRepository.findByIdAndOwnerId(1L,1L)).thenReturn(Optional.of(vehicle));
        when(serviceRuleRepository.findByVehicleId(1L)).thenReturn(List.of(serviceRule));
        when(maintenanceRepository.findByVehicleId(1L)).thenReturn(List.of(maintenance));

        List<ReminderResponse> reminders = reminderService.getReminders(1L, 1L);
        ReminderResponse reminder = reminders.getFirst();

        assertThat(reminder.status()).isEqualTo(ReminderStatus.DUE_SOON);
        assertThat(reminder.lastMaintenanceKm()).isEqualTo(90000L);
        assertThat(reminder.lastMaintenanceDate()).isEqualTo(LocalDate.of(2026,6,1));
        assertThat(reminder.nextDueKm()).isEqualTo(105000L);
        assertThat(reminder.nextDueDate()).isEqualTo(LocalDate.of(2027,6,1));
    }

    @Test
    void shouldReturnDueSoonWhenMaintenanceDateIsClose() {

        AppUser owner = new AppUser("abc@gmail.com", "abc");

        Vehicle vehicle = new Vehicle(owner,"Renault","Megane",
                2013,"27-QZ-49","Diesel",90000);

        Maintenance maintenance = new Maintenance(vehicle,MaintenanceType.OIL_CHANGE,"changed oil", LocalDate.of(2026, 1,17),90000,new BigDecimal("756.00"),"AutoRepair");
        ServiceRule serviceRule = new ServiceRule(vehicle,MaintenanceType.OIL_CHANGE,null,12L);

        when(vehicleRepository.findByIdAndOwnerId(1L,1L)).thenReturn(Optional.of(vehicle));
        when(serviceRuleRepository.findByVehicleId(1L)).thenReturn(List.of(serviceRule));
        when(maintenanceRepository.findByVehicleId(1L)).thenReturn(List.of(maintenance));

        List<ReminderResponse> reminders = reminderService.getReminders(1L, 1L);
        ReminderResponse reminder = reminders.getFirst();

        assertThat(reminder.status()).isEqualTo(ReminderStatus.DUE_SOON);
        assertThat(reminder.lastMaintenanceKm()).isEqualTo(90000L);
        assertThat(reminder.lastMaintenanceDate()).isEqualTo(LocalDate.of(2026, 1,17));
        assertThat(reminder.nextDueKm()).isNull();
        assertThat(reminder.nextDueDate()).isEqualTo(LocalDate.of(2027, 1,17));
    }

    @Test
    void shouldReturnOverdueWhenMaintenanceKmIsReached() {

        AppUser owner = new AppUser("abc@gmail.com", "abc");

        Vehicle vehicle = new Vehicle(owner,"Renault","Megane",
                2013,"27-QZ-49","Diesel",105000);

        Maintenance maintenance = new Maintenance(vehicle,MaintenanceType.OIL_CHANGE,"changed oil", LocalDate.of(2026,6,1),90000,new BigDecimal("756.00"),"AutoRepair");
        ServiceRule serviceRule = new ServiceRule(vehicle,MaintenanceType.OIL_CHANGE,15000L,12L);

        when(vehicleRepository.findByIdAndOwnerId(1L,1L)).thenReturn(Optional.of(vehicle));
        when(serviceRuleRepository.findByVehicleId(1L)).thenReturn(List.of(serviceRule));
        when(maintenanceRepository.findByVehicleId(1L)).thenReturn(List.of(maintenance));

        List<ReminderResponse> reminders = reminderService.getReminders(1L, 1L);
        ReminderResponse reminder = reminders.getFirst();

        assertThat(reminder.status()).isEqualTo(ReminderStatus.OVERDUE);
        assertThat(reminder.lastMaintenanceKm()).isEqualTo(90000L);
        assertThat(reminder.lastMaintenanceDate()).isEqualTo(LocalDate.of(2026,6,1));
        assertThat(reminder.nextDueKm()).isEqualTo(105000L);
        assertThat(reminder.nextDueDate()).isEqualTo(LocalDate.of(2027,6,1));
    }

    @Test
    void shouldReturnOverdueWhenMaintenanceDateHasPassed() {

        AppUser owner = new AppUser("abc@gmail.com", "abc");

        Vehicle vehicle = new Vehicle(owner,"Renault","Megane",
                2013,"27-QZ-49","Diesel",90000);

        Maintenance maintenance = new Maintenance(vehicle,MaintenanceType.OIL_CHANGE,"changed oil", LocalDate.of(2025,12,1),90000,new BigDecimal("756.00"),"AutoRepair");
        ServiceRule serviceRule = new ServiceRule(vehicle,MaintenanceType.OIL_CHANGE,null,12L);

        when(vehicleRepository.findByIdAndOwnerId(1L,1L)).thenReturn(Optional.of(vehicle));
        when(serviceRuleRepository.findByVehicleId(1L)).thenReturn(List.of(serviceRule));
        when(maintenanceRepository.findByVehicleId(1L)).thenReturn(List.of(maintenance));

        List<ReminderResponse> reminders = reminderService.getReminders(1L, 1L);
        ReminderResponse reminder = reminders.getFirst();

        assertThat(reminder.status()).isEqualTo(ReminderStatus.OVERDUE);
        assertThat(reminder.lastMaintenanceKm()).isEqualTo(90000L);
        assertThat(reminder.lastMaintenanceDate()).isEqualTo(LocalDate.of(2025,12,1));
        assertThat(reminder.nextDueKm()).isNull();
        assertThat(reminder.nextDueDate()).isEqualTo(LocalDate.of(2026,12,1));
    }

    @Test
    void shouldUseMostRecentMaintenance(){

        AppUser owner = new AppUser("abc@gmail.com", "abc");

        Vehicle vehicle = new Vehicle(owner,"Renault","Megane",
                2013,"27-QZ-49","Diesel",100000);

        Maintenance maintenance = new Maintenance(vehicle,MaintenanceType.OIL_CHANGE,"changed oil", LocalDate.of(2025,6,1),70000,new BigDecimal("756.00"),"AutoRepair");
        Maintenance maintenance2 = new Maintenance(vehicle,MaintenanceType.OIL_CHANGE,"changed oil", LocalDate.of(2026,6,1),90000,new BigDecimal("756.00"),"AutoRepair");

        ServiceRule serviceRule = new ServiceRule(vehicle,MaintenanceType.OIL_CHANGE,15000L,12L);

        when(vehicleRepository.findByIdAndOwnerId(1L,1L)).thenReturn(Optional.of(vehicle));
        when(serviceRuleRepository.findByVehicleId(1L)).thenReturn(List.of(serviceRule));
        when(maintenanceRepository.findByVehicleId(1L)).thenReturn(List.of(maintenance,maintenance2));

        List<ReminderResponse> reminders = reminderService.getReminders(1L, 1L);
        ReminderResponse reminder = reminders.getFirst();

        assertThat(reminder.status()).isEqualTo(ReminderStatus.OK);
        assertThat(reminder.lastMaintenanceKm()).isEqualTo(90000L);
        assertThat(reminder.lastMaintenanceDate()).isEqualTo(LocalDate.of(2026,6,1));
        assertThat(reminder.nextDueKm()).isEqualTo(105000L);
        assertThat(reminder.nextDueDate()).isEqualTo(LocalDate.of(2027,6,1));
    }

    @Test
    void shouldThrow404WhenVehicleDoesNotBelongToUser(){

        when(vehicleRepository.findByIdAndOwnerId(1L,1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reminderService.getReminders(1L, 1L))
                .isInstanceOf(ResponseStatusException.class)
                .extracting("statusCode")
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

}
