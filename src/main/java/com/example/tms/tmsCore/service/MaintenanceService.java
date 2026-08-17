package com.example.tms.tmsCore.service;

import com.example.tms.tmsCore.dto.MaintenanceRecordDto;
import com.example.tms.tmsCore.dto.MaintenanceRecordRequest;
import com.example.tms.tmsCore.maintenance.MaintenanceStatus;

import java.util.List;

public interface MaintenanceService {
    MaintenanceRecordDto createMaintenanceRecord(MaintenanceRecordRequest request);
    MaintenanceRecordDto updateMaintenanceRecord(Long id, MaintenanceRecordRequest request);
    MaintenanceRecordDto getMaintenanceRecordById(Long id);
    List<MaintenanceRecordDto> getAllMaintenanceRecords();
    List<MaintenanceRecordDto> getMaintenanceRecordsForVehicle(Long vehicleId);
    MaintenanceRecordDto updateStatus(Long id, MaintenanceStatus status);
}
