package com.example.tms.tmsCore;

import com.example.tms.authService.enums.Role;
import com.example.tms.authService.event.StaffCreatedEvent;
import com.example.tms.authService.repository.ClientUserRepository;
import com.example.tms.authService.repository.StaffUserRepository;
import com.example.tms.authService.entity.ClientUser;
import com.example.tms.authService.entity.StaffUser;
import com.example.tms.tmsCore.driver.AvailabilityStatus;
import com.example.tms.tmsCore.driver.DriverProfile;
import com.example.tms.tmsCore.dto.*;
import com.example.tms.tmsCore.exception.BusinessRuleException;
import com.example.tms.tmsCore.mission.MissionStatus;
import com.example.tms.tmsCore.repository.DriverProfileRepository;
import com.example.tms.tmsCore.repository.MissionRepository;
import com.example.tms.tmsCore.repository.TransportRequestRepository;
import com.example.tms.tmsCore.repository.VehicleRepository;
import com.example.tms.tmsCore.service.*;
import com.example.tms.tmsCore.transportRequest.TransportRequestStatus;
import com.example.tms.tmsCore.vehicle.VehicleStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class TmsCoreTest {

    @Autowired
    private VehicleService vehicleService;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private DriverProfileRepository driverProfileRepository;

    @Autowired
    private DriverProfileService driverProfileService;

    @Autowired
    private TransportRequestService transportRequestService;

    @Autowired
    private TransportRequestRepository transportRequestRepository;

    @Autowired
    private MissionService missionService;

    @Autowired
    private MissionRepository missionRepository;

    @Autowired
    private MaintenanceService maintenanceService;

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Autowired
    private StaffUserRepository staffUserRepository;

    @Autowired
    private ClientUserRepository clientUserRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    @Transactional("tmsTransactionManager")
    void testVehicleLifecycle() {
        // Create Vehicle
        VehicleRequest req = VehicleRequest.builder()
                .registrationNumber("123-A-45")
                .brand("Volvo")
                .model("FH16")
                .manufactureYear(2022)
                .vehicleType("TRUCK")
                .fuelType("DIESEL")
                .payloadCapacity(20000.0)
                .currentMileage(150000.0)
                .status(VehicleStatus.AVAILABLE)
                .build();

        VehicleDto created = vehicleService.createVehicle(req);
        assertNotNull(created.getId());
        assertEquals("123-A-45", created.getRegistrationNumber());

        // Update Vehicle
        req.setCurrentMileage(152000.0);
        VehicleDto updated = vehicleService.updateVehicle(created.getId(), req);
        assertEquals(152000.0, updated.getCurrentMileage());

        // Delete Vehicle
        vehicleService.deleteVehicle(created.getId());
        assertThrows(RuntimeException.class, () -> vehicleService.getVehicleById(created.getId()));
    }

    @Test
    @Transactional("tmsTransactionManager")
    void testDriverProfileEventSynchronization() {
        // Simulate StaffCreatedEvent publishing
        StaffCreatedEvent event = new StaffCreatedEvent(
                99L,
                "DRV-00099",
                "driver99@tms.com",
                Role.DRIVER,
                "John",
                "Driver",
                true
        );

        eventPublisher.publishEvent(event);

        // Verify driver profile was created automatically
        DriverProfile profile = driverProfileRepository.findByStaffUserId(99L)
                .orElseThrow(() -> new AssertionError("Driver profile was not initialized by listener"));

        assertEquals("PENDING_DRV-00099", profile.getLicenseNumber());
        assertEquals(AvailabilityStatus.AVAILABLE, profile.getAvailabilityStatus());

        // Update driver profile details
        DriverProfileRequest updateRequest = DriverProfileRequest.builder()
                .licenseNumber("DL-998877")
                .licenseCategory("C")
                .licenseExpirationDate(LocalDate.now().plusYears(4))
                .hireDate(LocalDate.now().minusMonths(6))
                .emergencyContact("+123456789")
                .availabilityStatus(AvailabilityStatus.AVAILABLE)
                .notes("Updated notes")
                .build();

        DriverProfileDto updated = driverProfileService.updateDriverProfile(profile.getId(), updateRequest);
        assertEquals("DL-998877", updated.getLicenseNumber());
        assertEquals("C", updated.getLicenseCategory());
        assertEquals("Updated notes", updated.getNotes());
    }

    @Test
    @Transactional("tmsTransactionManager")
    void testTransportRequestAndMissionWorkflow() {
        // 1. Setup client and staff user in auth db
        ClientUser client = ClientUser.builder()
                .companyName("QuickCargo")
                .responsibleFirstName("Alice")
                .responsibleLastName("Client")
                .email("alice@quickcargo.com")
                .password(passwordEncoder.encode("password"))
                .enabled(true)
                .build();
        client = clientUserRepository.save(client);

        StaffUser driverStaff = StaffUser.builder()
                .matricule("DRV-55555")
                .firstName("Bob")
                .lastName("Driver")
                .email("bob@driver.com")
                .password(passwordEncoder.encode("password"))
                .role(Role.DRIVER)
                .enabled(true)
                .build();
        driverStaff = staffUserRepository.save(driverStaff);

        // Initialize DriverProfile
        eventPublisher.publishEvent(new StaffCreatedEvent(
                driverStaff.getId(),
                driverStaff.getMatricule(),
                driverStaff.getEmail(),
                driverStaff.getRole(),
                driverStaff.getFirstName(),
                driverStaff.getLastName(),
                driverStaff.getEnabled()
        ));

        DriverProfile driverProfile = driverProfileRepository.findByStaffUserId(driverStaff.getId())
                .orElseThrow();

        // 2. Setup Vehicle
        VehicleRequest vReq = VehicleRequest.builder()
                .registrationNumber("Msn-Veh-1")
                .brand("Scania")
                .model("R450")
                .manufactureYear(2021)
                .vehicleType("TRUCK")
                .fuelType("DIESEL")
                .payloadCapacity(24000.0)
                .currentMileage(80000.0)
                .status(VehicleStatus.AVAILABLE)
                .build();
        VehicleDto vehicle = vehicleService.createVehicle(vReq);

        // 3. Create Transport Request
        TransportRequestCreateRequest trReq = TransportRequestCreateRequest.builder()
                .clientId(client.getId())
                .requestType("STANDARD")
                .cargoDescription("Dry food pallets")
                .cargoWeight(15000.0)
                .pickupLocation("Warehouse A")
                .deliveryLocation("Supermarket B")
                .requestedDate(LocalDate.now().plusDays(2))
                .estimatedDistance(120.0)
                .build();
        
        // Operations Manager creates transport request
        TransportRequestDto trDto = transportRequestService.createTransportRequest(trReq, "opsmanager@tms.com", false);
        assertNotNull(trDto.getId());
        assertEquals(TransportRequestStatus.PENDING, trDto.getStatus());

        // Approve Transport Request
        trDto = transportRequestService.updateStatus(trDto.getId(), TransportRequestStatus.APPROVED);
        assertEquals(TransportRequestStatus.APPROVED, trDto.getStatus());

        // 4. Create Mission
        MissionCreateRequest missionReq = MissionCreateRequest.builder()
                .transportRequestId(trDto.getId())
                .vehicleId(vehicle.getId())
                .driverProfileId(driverProfile.getId())
                .plannedStartDate(LocalDateTime.now().plusDays(2))
                .plannedEndDate(LocalDateTime.now().plusDays(2).plusHours(4))
                .build();

        MissionDto missionDto = missionService.createMission(missionReq);
        assertNotNull(missionDto.getId());
        assertEquals(MissionStatus.ASSIGNED, missionDto.getStatus());

        // Check vehicle and driver statuses are updated to IN_MISSION / ASSIGNED
        assertEquals(VehicleStatus.IN_MISSION, vehicleRepository.findById(vehicle.getId()).orElseThrow().getStatus());
        assertEquals(AvailabilityStatus.ASSIGNED, driverProfileRepository.findById(driverProfile.getId()).orElseThrow().getAvailabilityStatus());

        // Cannot assign vehicle or driver to another mission
        assertThrows(BusinessRuleException.class, () -> missionService.createMission(missionReq));

        // Update Mission Status -> IN_PROGRESS
        missionDto = missionService.updateMissionStatus(missionDto.getId(), MissionStatus.IN_PROGRESS, "SYSTEM", false);
        assertEquals(MissionStatus.IN_PROGRESS, missionDto.getStatus());
        assertNotNull(missionDto.getActualStartDate());

        // Update Mission Status -> COMPLETED
        missionDto = missionService.updateMissionStatus(missionDto.getId(), MissionStatus.COMPLETED, "SYSTEM", false);
        assertEquals(MissionStatus.COMPLETED, missionDto.getStatus());
        assertNotNull(missionDto.getActualEndDate());

        // Check vehicle and driver are released back to AVAILABLE
        assertEquals(VehicleStatus.AVAILABLE, vehicleRepository.findById(vehicle.getId()).orElseThrow().getStatus());
        assertEquals(AvailabilityStatus.AVAILABLE, driverProfileRepository.findById(driverProfile.getId()).orElseThrow().getAvailabilityStatus());
    }

    @Test
    @Transactional("tmsTransactionManager")
    void testDashboardMetrics() {
        // Create 2 vehicles
        vehicleService.createVehicle(VehicleRequest.builder()
                .registrationNumber("DB-V1")
                .brand("Volvo")
                .model("FH")
                .manufactureYear(2020)
                .vehicleType("TRUCK")
                .fuelType("DIESEL")
                .payloadCapacity(10000.0)
                .currentMileage(100.0)
                .status(VehicleStatus.AVAILABLE)
                .build());

        vehicleService.createVehicle(VehicleRequest.builder()
                .registrationNumber("DB-V2")
                .brand("Volvo")
                .model("FL")
                .manufactureYear(2021)
                .vehicleType("TRUCK")
                .fuelType("ELECTRIC")
                .payloadCapacity(5000.0)
                .currentMileage(200.0)
                .status(VehicleStatus.OUT_OF_SERVICE)
                .build());

        DashboardMetricsDto metrics = dashboardService.getMetrics();
        assertTrue(metrics.getTotalVehicles() >= 2);
    }
}
