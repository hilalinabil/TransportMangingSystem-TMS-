package com.example.tms.tmsCore.mapper;

import com.example.tms.tmsCore.dto.MissionDto;
import com.example.tms.tmsCore.mission.Mission;

public class MissionMapper {

    public static MissionDto toDto(Mission mission, String clientName, String driverName, String vehicleRegistration) {
        if (mission == null) return null;
        return MissionDto.builder()
                .id(mission.getId())
                .transportRequestId(mission.getTransportRequestId())
                .vehicleId(mission.getVehicleId())
                .vehicleRegistration(vehicleRegistration)
                .driverProfileId(mission.getDriverProfileId())
                .driverName(driverName)
                .clientId(mission.getClientId())
                .clientName(clientName)
                .departureLocation(mission.getDepartureLocation())
                .destinationLocation(mission.getDestinationLocation())
                .plannedStartDate(mission.getPlannedStartDate())
                .plannedEndDate(mission.getPlannedEndDate())
                .actualStartDate(mission.getActualStartDate())
                .actualEndDate(mission.getActualEndDate())
                .status(mission.getStatus())
                .createdAt(mission.getCreatedAt())
                .updatedAt(mission.getUpdatedAt())
                .createdBy(mission.getCreatedBy())
                .updatedBy(mission.getUpdatedBy())
                .build();
    }
}
