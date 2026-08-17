package com.example.tms.tmsCore.service.impl;

import com.example.tms.authService.facade.AuthServiceFacade;
import com.example.tms.authService.service.AuditLogService;
import com.example.tms.tmsCore.driver.AvailabilityStatus;
import com.example.tms.tmsCore.driver.DriverProfile;
import com.example.tms.tmsCore.dto.MissionCreateRequest;
import com.example.tms.tmsCore.dto.MissionDto;
import com.example.tms.tmsCore.exception.BusinessRuleException;
import com.example.tms.tmsCore.exception.ResourceNotFoundException;
import com.example.tms.tmsCore.mapper.MissionMapper;
import com.example.tms.tmsCore.mission.Mission;
import com.example.tms.tmsCore.mission.MissionStatus;
import com.example.tms.tmsCore.repository.DriverProfileRepository;
import com.example.tms.tmsCore.repository.MissionRepository;
import com.example.tms.tmsCore.repository.TransportRequestRepository;
import com.example.tms.tmsCore.repository.VehicleRepository;
import com.example.tms.tmsCore.service.MissionService;
import com.example.tms.tmsCore.transportRequest.TransportRequest;
import com.example.tms.tmsCore.transportRequest.TransportRequestStatus;
import com.example.tms.tmsCore.vehicle.Vehicle;
import com.example.tms.tmsCore.vehicle.VehicleStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MissionServiceImpl implements MissionService {

    private final MissionRepository missionRepository;
    private final TransportRequestRepository transportRequestRepository;
    private final VehicleRepository vehicleRepository;
    private final DriverProfileRepository driverProfileRepository;
    private final AuthServiceFacade authServiceFacade;
    private final AuditLogService auditLogService;

    @Override
    @Transactional("tmsTransactionManager")
    public MissionDto createMission(MissionCreateRequest request) {
        log.info("Planning mission for transport request id: {}", request.getTransportRequestId());

        // 1. Date Validations
        LocalDateTime nowTolerance = LocalDateTime.now().minusMinutes(5);
        if (request.getPlannedStartDate() == null || request.getPlannedEndDate() == null) {
            throw new BusinessRuleException("Planned start date and end date are required.");
        }
        if (request.getPlannedStartDate().isBefore(nowTolerance)) {
            throw new BusinessRuleException("Planned start date cannot be in the past.");
        }
        if (!request.getPlannedEndDate().isAfter(request.getPlannedStartDate())) {
            throw new BusinessRuleException("Planned end date must be strictly after planned start date.");
        }

        // 2. Validate TransportRequest
        TransportRequest tr = transportRequestRepository.findById(request.getTransportRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("Transport request not found with id: " + request.getTransportRequestId()));

        if (tr.getStatus() != TransportRequestStatus.APPROVED) {
            throw new BusinessRuleException("Cannot create mission for a transport request that is not APPROVED. Current status: " + tr.getStatus());
        }

        boolean alreadyDispatched = missionRepository.findAll().stream()
                .anyMatch(m -> m.getTransportRequestId().equals(tr.getId()) && m.getStatus() != MissionStatus.CANCELLED);
        if (alreadyDispatched) {
            throw new BusinessRuleException("Transport request #" + tr.getId() + " is already dispatched to an active mission.");
        }

        // 3. Validate Vehicle
        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + request.getVehicleId()));

        if (vehicle.getStatus() != VehicleStatus.AVAILABLE) {
            throw new BusinessRuleException("Selected vehicle is not AVAILABLE. Current status: " + vehicle.getStatus());
        }

        boolean vehicleConflict = missionRepository.findAll().stream()
                .filter(m -> m.getVehicleId().equals(vehicle.getId()) && m.getStatus() != MissionStatus.CANCELLED)
                .anyMatch(m -> {
                    LocalDateTime s = m.getPlannedStartDate();
                    LocalDateTime e = m.getPlannedEndDate();
                    if (s == null || e == null) return false;
                    return request.getPlannedStartDate().isBefore(e) && request.getPlannedEndDate().isAfter(s);
                });
        if (vehicleConflict) {
            throw new BusinessRuleException("Vehicle [" + vehicle.getRegistrationNumber() + "] is already scheduled for another active mission during the selected time period.");
        }

        // 4. Validate Driver
        DriverProfile driver = driverProfileRepository.findById(request.getDriverProfileId())
                .orElseThrow(() -> new ResourceNotFoundException("Driver profile not found with id: " + request.getDriverProfileId()));

        if (driver.getAvailabilityStatus() != AvailabilityStatus.AVAILABLE) {
            throw new BusinessRuleException("Selected driver is not AVAILABLE. Current status: " + driver.getAvailabilityStatus());
        }

        boolean driverConflict = missionRepository.findAll().stream()
                .filter(m -> m.getDriverProfileId().equals(driver.getId()) && m.getStatus() != MissionStatus.CANCELLED)
                .anyMatch(m -> {
                    LocalDateTime s = m.getPlannedStartDate();
                    LocalDateTime e = m.getPlannedEndDate();
                    if (s == null || e == null) return false;
                    return request.getPlannedStartDate().isBefore(e) && request.getPlannedEndDate().isAfter(s);
                });
        if (driverConflict) {
            String driverName = authServiceFacade.getDriverName(driver.getStaffUserId());
            throw new BusinessRuleException("Driver [" + driverName + "] is already scheduled for another active mission during the selected time period.");
        }

        // 5. Create Mission
        Mission mission = Mission.builder()
                .transportRequestId(tr.getId())
                .vehicleId(vehicle.getId())
                .driverProfileId(driver.getId())
                .clientId(tr.getClientId())
                .departureLocation(tr.getPickupLocation())
                .destinationLocation(tr.getDeliveryLocation())
                .plannedStartDate(request.getPlannedStartDate())
                .plannedEndDate(request.getPlannedEndDate())
                .status(MissionStatus.ASSIGNED)
                .build();

        // 5. Update Statuses
        vehicle.setStatus(VehicleStatus.IN_MISSION);
        driver.setAvailabilityStatus(AvailabilityStatus.ASSIGNED);

        vehicleRepository.save(vehicle);
        driverProfileRepository.save(driver);
        Mission savedMission = missionRepository.save(mission);

        auditLogService.logCurrentActor("CREATE_MISSION", "MISSION", 
                "Dispatched mission #" + savedMission.getId() + " for request #" + tr.getId() + " (Vehicle: " + vehicle.getRegistrationNumber() + ", Driver ID: " + driver.getId() + ")");

        return mapToDtoWithDetails(savedMission);
    }

    @Override
    @Transactional(value = "tmsTransactionManager", readOnly = true)
    public MissionDto getMissionById(Long id, String username, boolean isClient, boolean isDriver) {
        Mission mission = missionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mission not found with id: " + id));

        if (isClient) {
            Long clientId = authServiceFacade.getClientIdByUsername(username);
            if (clientId == null || !mission.getClientId().equals(clientId)) {
                throw new BusinessRuleException("You are not authorized to view this mission");
            }
        } else if (isDriver) {
            Long staffUserId = authServiceFacade.getStaffUserIdByUsername(username);
            DriverProfile driver = driverProfileRepository.findByStaffUserId(staffUserId)
                    .orElseThrow(() -> new ResourceNotFoundException("Driver profile not found"));
            if (!mission.getDriverProfileId().equals(driver.getId())) {
                throw new BusinessRuleException("You are not authorized to view this mission");
            }
        }

        return mapToDtoWithDetails(mission);
    }

    @Override
    @Transactional(value = "tmsTransactionManager", readOnly = true)
    public List<MissionDto> getAllMissions() {
        return missionRepository.findAll().stream()
                .map(this::mapToDtoWithDetails)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(value = "tmsTransactionManager", readOnly = true)
    public List<MissionDto> getMyMissions(String username, boolean isClient) {
        if (isClient) {
            Long clientId = authServiceFacade.getClientIdByUsername(username);
            if (clientId == null) {
                throw new ResourceNotFoundException("Client account not found");
            }
            return missionRepository.findByClientId(clientId).stream()
                    .map(this::mapToDtoWithDetails)
                    .collect(Collectors.toList());
        } else {
            Long staffUserId = authServiceFacade.getStaffUserIdByUsername(username);
            if (staffUserId == null) {
                throw new ResourceNotFoundException("Staff account not found");
            }
            DriverProfile driver = driverProfileRepository.findByStaffUserId(staffUserId)
                    .orElseThrow(() -> new ResourceNotFoundException("Driver profile not found for staff user"));
            return missionRepository.findByDriverProfileId(driver.getId()).stream()
                    .map(this::mapToDtoWithDetails)
                    .collect(Collectors.toList());
        }
    }

    @Override
    @Transactional("tmsTransactionManager")
    public MissionDto updateMissionStatus(Long id, MissionStatus status, String username, boolean isDriver) {
        log.info("Updating mission id: {} status to: {}", id, status);

        Mission mission = missionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mission not found with id: " + id));

        // Validation for drivers
        if (isDriver) {
            Long staffUserId = authServiceFacade.getStaffUserIdByUsername(username);
            DriverProfile driver = driverProfileRepository.findByStaffUserId(staffUserId)
                    .orElseThrow(() -> new ResourceNotFoundException("Driver profile not found"));
            if (!mission.getDriverProfileId().equals(driver.getId())) {
                throw new BusinessRuleException("You are not authorized to modify this mission");
            }
            if (status != MissionStatus.IN_PROGRESS && status != MissionStatus.COMPLETED) {
                throw new BusinessRuleException("Drivers can only update mission status to IN_PROGRESS or COMPLETED");
            }
        }

        // Check state machine transitions
        MissionStatus currentStatus = mission.getStatus();
        if (currentStatus == MissionStatus.COMPLETED || currentStatus == MissionStatus.CANCELLED) {
            throw new BusinessRuleException("Cannot update status of a COMPLETED or CANCELLED mission");
        }

        if (status == MissionStatus.IN_PROGRESS) {
            if (currentStatus != MissionStatus.ASSIGNED && currentStatus != MissionStatus.PLANNED) {
                throw new BusinessRuleException("Mission can only start from ASSIGNED or PLANNED status");
            }
            mission.setActualStartDate(LocalDateTime.now());
        } else if (status == MissionStatus.COMPLETED) {
            if (currentStatus != MissionStatus.IN_PROGRESS) {
                throw new BusinessRuleException("Mission can only be completed from IN_PROGRESS status");
            }
            mission.setActualEndDate(LocalDateTime.now());

            // Release driver and vehicle
            releaseResources(mission);
        } else if (status == MissionStatus.CANCELLED) {
            if (isDriver) {
                throw new BusinessRuleException("Drivers cannot cancel missions");
            }
            // Release resources if they were reserved
            releaseResources(mission);
        }

        mission.setStatus(status);
        Mission saved = missionRepository.save(mission);

        auditLogService.logCurrentActor("UPDATE_MISSION_STATUS", "MISSION", 
                "Updated mission #" + saved.getId() + " status to: " + status);

        return mapToDtoWithDetails(saved);
    }

    @Override
    @Transactional("tmsTransactionManager")
    public MissionDto cancelMission(Long id) {
        // Wrapper for internal cancel requests
        return updateMissionStatus(id, MissionStatus.CANCELLED, "SYSTEM", false);
    }

    private void releaseResources(Mission mission) {
        vehicleRepository.findById(mission.getVehicleId()).ifPresent(vehicle -> {
            vehicle.setStatus(VehicleStatus.AVAILABLE);
            vehicleRepository.save(vehicle);
        });

        driverProfileRepository.findById(mission.getDriverProfileId()).ifPresent(driver -> {
            if (driver.getAvailabilityStatus() == AvailabilityStatus.ASSIGNED) {
                driver.setAvailabilityStatus(AvailabilityStatus.AVAILABLE);
                driverProfileRepository.save(driver);
            }
        });
    }

    private MissionDto mapToDtoWithDetails(Mission mission) {
        String clientName = authServiceFacade.getClientName(mission.getClientId());
        
        DriverProfile driver = driverProfileRepository.findById(mission.getDriverProfileId()).orElse(null);
        String driverName = driver != null ? authServiceFacade.getDriverName(driver.getStaffUserId()) : "Unknown Driver";

        Vehicle vehicle = vehicleRepository.findById(mission.getVehicleId()).orElse(null);
        String vehicleReg = vehicle != null ? vehicle.getRegistrationNumber() : "Unknown Vehicle";

        return MissionMapper.toDto(mission, clientName, driverName, vehicleReg);
    }
}
