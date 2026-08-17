package com.example.tms.tmsCore.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardMetricsDto {
    // Vehicle Metrics
    private long availableVehicles;
    private long vehiclesInMission;
    private long vehiclesUnderMaintenance;
    private long totalVehicles;

    // Driver Metrics
    private long availableDrivers;
    private long assignedDrivers;
    private long totalActiveDrivers;

    // Mission Metrics
    private long activeMissions;
    private long completedMissions;
    private long totalMissions;

    // Transport Request Metrics
    private long pendingRequests;
    private long approvedRequests;
    private long rejectedRequests;
    private long totalRequests;
}
