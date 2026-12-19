package com.fabio.carcare.maintenance;

import com.fabio.carcare.user.AppUser;
import com.fabio.carcare.vehicle.Vehicle;
import com.fabio.carcare.vehicle.VehicleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;


import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MaintenanceServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private MaintenanceRepository maintenanceRepository;

    @InjectMocks
    private MaintenanceService maintenanceService;

    @Test
    void create_updatesVehicleKm_whenMaintenanceKmIsHigher() {

        // prepare
        AppUser owner = new AppUser("a@b.com", "hash");

        Vehicle vehicle = new Vehicle(owner,"BMW","320d", 2018, "AA-11-BB", "Diesel", 100000);

        MaintenanceRequest request = new MaintenanceRequest(
                MaintenanceType.TIRES, "Pneus novos", LocalDate.of(2026, 12, 10),
                120000L, new BigDecimal("400.00"), "Pneus Express");

        when(vehicleRepository.findByIdAndOwnerId(1L, 10L)).thenReturn(Optional.of(vehicle));
        when(maintenanceRepository.save(any(Maintenance.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // execute
        Maintenance result = maintenanceService.create(10L,1L, request);

        // verify
        assertThat(vehicle.getCurrentKm()).isEqualTo(120000);
        assertThat(result.getVehicle()).isSameAs(vehicle);
    }

    @Test
    void create_doesNotUpdateVehicleKm_whenMaintenanceKmIsLower() {

        // prepare

        AppUser owner = new AppUser("a@b.com", "hash");

        Vehicle vehicle = new Vehicle(owner,"BMW", "320d", 2018, "AA-11-BB", "Diesel", 100000);

        MaintenanceRequest request = new MaintenanceRequest(
                MaintenanceType.TIRES, "Pneus novos", LocalDate.of(2026, 12, 10),
                50000L, new BigDecimal("400.00"), "Pneus Express");

        when(vehicleRepository.findByIdAndOwnerId(1L, 10L)).thenReturn(Optional.of(vehicle));
        when(maintenanceRepository.save(any(Maintenance.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // execute
        Maintenance result = maintenanceService.create(10L,1L, request);

        // verify
        assertThat(vehicle.getCurrentKm()).isEqualTo(100000);
        assertThat(result.getVehicle()).isSameAs(vehicle);
    }

    @Test
    void create_throwsNotFound_whenVehicleDoesNotExist() {

        MaintenanceRequest request = new MaintenanceRequest(
                MaintenanceType.TIRES, "Pneus novos", LocalDate.of(2026, 12, 10),
                50000L, new BigDecimal("400.00"), "Pneus Express");

        when(vehicleRepository.findByIdAndOwnerId(999L, 10L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> maintenanceService.create(10L,999L, request));
        assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

        verify(maintenanceRepository, never()).save(any());
    }

    @Test
    void create_returnsMaintenanceWithRequestData() {

        AppUser owner = new AppUser("a@b.com", "hash");

        Vehicle vehicle = new Vehicle(owner,"BMW", "320d", 2018, "AA-11-BB", "Diesel", 100000);

        MaintenanceRequest request = new MaintenanceRequest(
                MaintenanceType.TIRES, "Pneus novos", LocalDate.of(2026, 12, 10),
                50000L, new BigDecimal("400.00"), "Pneus Express");

        when(vehicleRepository.findByIdAndOwnerId(1L,10L)).thenReturn(Optional.of(vehicle));
        when(maintenanceRepository.save(any(Maintenance.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));


        Maintenance result = maintenanceService.create(10L,1L, request);

        assertThat(result.getType()).isEqualTo(request.type());
        assertThat(result.getDescription()).isEqualTo(request.description());
        assertThat(result.getDate()).isEqualTo(request.date());
        assertThat(result.getKm()).isEqualTo(request.km());
        assertThat(result.getCost()).isEqualTo(request.cost());
        assertThat(result.getWorkshop()).isEqualTo(request.workshop());
        assertThat(result.getVehicle()).isSameAs(vehicle);
    }
}