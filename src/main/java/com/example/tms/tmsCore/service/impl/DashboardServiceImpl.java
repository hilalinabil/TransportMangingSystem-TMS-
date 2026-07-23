package com.example.tms.tmsCore.service.impl;

import com.example.tms.tmsCore.driver.AvailabilityStatus;
import com.example.tms.tmsCore.dto.DashboardMetricsDto;
import com.example.tms.tmsCore.mission.MissionStatus;
import com.example.tms.tmsCore.repository.DriverProfileRepository;
import com.example.tms.tmsCore.repository.MissionRepository;
import com.example.tms.tmsCore.repository.TransportRequestRepository;
import com.example.tms.tmsCore.repository.VehicleRepository;
import com.example.tms.tmsCore.service.DashboardService;
import com.example.tms.tmsCore.transportRequest.TransportRequestStatus;
import com.example.tms.tmsCore.vehicle.VehicleStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final VehicleRepository vehicleRepository;
    private final DriverProfileRepository driverProfileRepository;
    private final MissionRepository missionRepository;
    private final TransportRequestRepository transportRequestRepository;

    @Override
    @Transactional(value = "tmsTransactionManager", readOnly = true)
    public DashboardMetricsDto getMetrics() {
        // Vehicle Counts
        long availVehicles = vehicleRepository.countByStatus(VehicleStatus.AVAILABLE);
        long missionVehicles = vehicleRepository.countByStatus(VehicleStatus.IN_MISSION);
        long maintVehicles = vehicleRepository.countByStatus(VehicleStatus.MAINTENANCE);
        long totalVehicles = vehicleRepository.count();

        // Driver Counts
        long availDrivers = driverProfileRepository.countByAvailabilityStatus(AvailabilityStatus.AVAILABLE);
        long assignedDrivers = driverProfileRepository.countByAvailabilityStatus(AvailabilityStatus.ASSIGNED);
        long totalActiveDrivers = availDrivers + assignedDrivers; // Active drivers are those currently working/ready

        // Mission Counts
        long assignedMissions = missionRepository.countByStatus(MissionStatus.ASSIGNED);
        long plannedMissions = missionRepository.countByStatus(MissionStatus.PLANNED);
        long inProgressMissions = missionRepository.countByStatus(MissionStatus.IN_PROGRESS);
        long activeMissions = assignedMissions + plannedMissions + inProgressMissions;
        long completedMissions = missionRepository.countByStatus(MissionStatus.COMPLETED);
        long totalMissions = missionRepository.count();

        // Request Counts
        long pendingReqs = transportRequestRepository.countByStatus(TransportRequestStatus.PENDING);
        long approvedReqs = transportRequestRepository.countByStatus(TransportRequestStatus.APPROVED);
        long rejectedReqs = transportRequestRepository.countByStatus(TransportRequestStatus.REJECTED);
        long totalRequests = transportRequestRepository.count();

        return DashboardMetricsDto.builder()
                .availableVehicles(availVehicles)
                .vehiclesInMission(missionVehicles)
                .vehiclesUnderMaintenance(maintVehicles)
                .totalVehicles(totalVehicles)
                .availableDrivers(availDrivers)
                .assignedDrivers(assignedDrivers)
                .totalActiveDrivers(totalActiveDrivers)
                .activeMissions(activeMissions)
                .completedMissions(completedMissions)
                .totalMissions(totalMissions)
                .pendingRequests(pendingReqs)
                .approvedRequests(approvedReqs)
                .rejectedRequests(rejectedReqs)
                .totalRequests(totalRequests)
                .build();
    }
}
