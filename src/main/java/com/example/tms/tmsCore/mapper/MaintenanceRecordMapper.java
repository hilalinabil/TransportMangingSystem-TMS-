package com.example.tms.tmsCore.mapper;

import com.example.tms.tmsCore.dto.MaintenanceRecordDto;
import com.example.tms.tmsCore.dto.MaintenanceRecordRequest;
import com.example.tms.tmsCore.maintenance.MaintenanceRecord;

public class MaintenanceRecordMapper {

    public static MaintenanceRecord toEntity(MaintenanceRecordRequest request) {
        if (request == null) return null;
        return MaintenanceRecord.builder()
                .vehicleId(request.getVehicleId())
                .maintenanceType(request.getMaintenanceType())
                .description(request.getDescription())
                .cost(request.getCost())
                .maintenanceDate(request.getMaintenanceDate())
                .nextMaintenanceDate(request.getNextMaintenanceDate())
                .status(request.getStatus())
                .build();
    }

    public static MaintenanceRecordDto toDto(MaintenanceRecord record, String vehicleRegistration) {
        if (record == null) return null;
        return MaintenanceRecordDto.builder()
                .id(record.getId())
                .vehicleId(record.getVehicleId())
                .vehicleRegistration(vehicleRegistration)
                .maintenanceType(record.getMaintenanceType())
                .description(record.getDescription())
                .cost(record.getCost())
                .maintenanceDate(record.getMaintenanceDate())
                .nextMaintenanceDate(record.getNextMaintenanceDate())
                .status(record.getStatus())
                .createdAt(record.getCreatedAt())
                .updatedAt(record.getUpdatedAt())
                .createdBy(record.getCreatedBy())
                .updatedBy(record.getUpdatedBy())
                .build();
    }

    public static void updateEntity(MaintenanceRecordRequest request, MaintenanceRecord record) {
        if (request == null || record == null) return;
        record.setVehicleId(request.getVehicleId());
        record.setMaintenanceType(request.getMaintenanceType());
        record.setDescription(request.getDescription());
        record.setCost(request.getCost());
        record.setMaintenanceDate(request.getMaintenanceDate());
        record.setNextMaintenanceDate(request.getNextMaintenanceDate());
        record.setStatus(request.getStatus());
    }
}
