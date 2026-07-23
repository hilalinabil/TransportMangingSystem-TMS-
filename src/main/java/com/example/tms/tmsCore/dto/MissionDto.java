package com.example.tms.tmsCore.dto;

import com.example.tms.tmsCore.mission.MissionStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MissionDto {
    private Long id;
    private Long transportRequestId;
    private Long vehicleId;
    private String vehicleRegistration; // Resolved
    private Long driverProfileId;
    private String driverName; // Resolved
    private Long clientId;
    private String clientName; // Resolved
    private String departureLocation;
    private String destinationLocation;
    private LocalDateTime plannedStartDate;
    private LocalDateTime plannedEndDate;
    private LocalDateTime actualStartDate;
    private LocalDateTime actualEndDate;
    private MissionStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
}
