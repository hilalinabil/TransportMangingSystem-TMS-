package com.example.tms.tmsCore.service.impl;

import com.example.tms.authService.service.AuditLogService;
import com.example.tms.tmsCore.dto.MaintenanceRecordDto;
import com.example.tms.tmsCore.dto.MaintenanceRecordRequest;
import com.example.tms.tmsCore.exception.BusinessRuleException;
import com.example.tms.tmsCore.exception.ResourceNotFoundException;
import com.example.tms.tmsCore.maintenance.MaintenanceRecord;
import com.example.tms.tmsCore.maintenance.MaintenanceStatus;
import com.example.tms.tmsCore.mapper.MaintenanceRecordMapper;
import com.example.tms.tmsCore.repository.MaintenanceRecordRepository;
import com.example.tms.tmsCore.repository.VehicleRepository;
import com.example.tms.tmsCore.service.MaintenanceService;
import com.example.tms.tmsCore.vehicle.Vehicle;
import com.example.tms.tmsCore.vehicle.VehicleStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MaintenanceServiceImpl implements MaintenanceService {

    private final MaintenanceRecordRepository maintenanceRecordRepository;
    private final VehicleRepository vehicleRepository;
    private final AuditLogService auditLogService;

    @Override
    @Transactional("tmsTransactionManager")
    public MaintenanceRecordDto createMaintenanceRecord(MaintenanceRecordRequest request) {
        log.info("Creating maintenance record for vehicle: {}", request.getVehicleId());

        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + request.getVehicleId()));

        if (request.getStatus() == MaintenanceStatus.IN_PROGRESS) {
            if (vehicle.getStatus() == VehicleStatus.IN_MISSION) {
                throw new BusinessRuleException("Cannot put a vehicle in maintenance while it is actively IN_MISSION");
            }
            vehicle.setStatus(VehicleStatus.MAINTENANCE);
            vehicleRepository.save(vehicle);
        }

        MaintenanceRecord record = MaintenanceRecordMapper.toEntity(request);
        MaintenanceRecord saved = maintenanceRecordRepository.save(record);

        auditLogService.logCurrentActor("CREATE_MAINTENANCE", "MAINTENANCE", 
                "Scheduled maintenance #" + saved.getId() + " for vehicle " + vehicle.getRegistrationNumber() + " (Type: " + saved.getMaintenanceType() + ")");

        return MaintenanceRecordMapper.toDto(saved, vehicle.getRegistrationNumber());
    }

    @Override
    @Transactional("tmsTransactionManager")
    public MaintenanceRecordDto updateMaintenanceRecord(Long id, MaintenanceRecordRequest request) {
        log.info("Updating maintenance record id: {}", id);

        MaintenanceRecord record = maintenanceRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance record not found with id: " + id));

        Vehicle oldVehicle = vehicleRepository.findById(record.getVehicleId()).orElse(null);
        Vehicle newVehicle = vehicleRepository.findById(request.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("New vehicle not found with id: " + request.getVehicleId()));

        // If vehicle changed or status changed
        if (request.getStatus() == MaintenanceStatus.IN_PROGRESS && record.getStatus() != MaintenanceStatus.IN_PROGRESS) {
            if (newVehicle.getStatus() == VehicleStatus.IN_MISSION) {
                throw new BusinessRuleException("Cannot start maintenance. Vehicle is currently IN_MISSION");
            }
            newVehicle.setStatus(VehicleStatus.MAINTENANCE);
            vehicleRepository.save(newVehicle);
        } else if ((request.getStatus() == MaintenanceStatus.COMPLETED || request.getStatus() == MaintenanceStatus.CANCELLED)
                && record.getStatus() == MaintenanceStatus.IN_PROGRESS) {
            newVehicle.setStatus(VehicleStatus.AVAILABLE);
            vehicleRepository.save(newVehicle);
        }

        MaintenanceRecordMapper.updateEntity(request, record);
        MaintenanceRecord updated = maintenanceRecordRepository.save(record);

        auditLogService.logCurrentActor("UPDATE_MAINTENANCE", "MAINTENANCE", 
                "Updated maintenance record #" + updated.getId() + " for vehicle " + newVehicle.getRegistrationNumber());

        return MaintenanceRecordMapper.toDto(updated, newVehicle.getRegistrationNumber());
    }

    @Override
    @Transactional(value = "tmsTransactionManager", readOnly = true)
    public MaintenanceRecordDto getMaintenanceRecordById(Long id) {
        MaintenanceRecord record = maintenanceRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance record not found with id: " + id));
        String vehicleReg = vehicleRepository.findById(record.getVehicleId())
                .map(Vehicle::getRegistrationNumber)
                .orElse("Unknown Vehicle");
        return MaintenanceRecordMapper.toDto(record, vehicleReg);
    }

    @Override
    @Transactional(value = "tmsTransactionManager", readOnly = true)
    public List<MaintenanceRecordDto> getAllMaintenanceRecords() {
        return maintenanceRecordRepository.findAll().stream()
                .map(record -> {
                    String vehicleReg = vehicleRepository.findById(record.getVehicleId())
                            .map(Vehicle::getRegistrationNumber)
                            .orElse("Unknown Vehicle");
                    return MaintenanceRecordMapper.toDto(record, vehicleReg);
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(value = "tmsTransactionManager", readOnly = true)
    public List<MaintenanceRecordDto> getMaintenanceRecordsForVehicle(Long vehicleId) {
        if (!vehicleRepository.existsById(vehicleId)) {
            throw new ResourceNotFoundException("Vehicle not found with id: " + vehicleId);
        }

        return maintenanceRecordRepository.findByVehicleId(vehicleId).stream()
                .map(record -> {
                    String vehicleReg = vehicleRepository.findById(record.getVehicleId())
                            .map(Vehicle::getRegistrationNumber)
                            .orElse("Unknown Vehicle");
                    return MaintenanceRecordMapper.toDto(record, vehicleReg);
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional("tmsTransactionManager")
    public MaintenanceRecordDto updateStatus(Long id, MaintenanceStatus status) {
        log.info("Updating maintenance record id: {} status to: {}", id, status);

        MaintenanceRecord record = maintenanceRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance record not found with id: " + id));

        Vehicle vehicle = vehicleRepository.findById(record.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + record.getVehicleId()));

        MaintenanceStatus oldStatus = record.getStatus();

        if (status == MaintenanceStatus.IN_PROGRESS && oldStatus != MaintenanceStatus.IN_PROGRESS) {
            if (vehicle.getStatus() == VehicleStatus.IN_MISSION) {
                throw new BusinessRuleException("Cannot start maintenance. Vehicle is currently IN_MISSION");
            }
            vehicle.setStatus(VehicleStatus.MAINTENANCE);
            vehicleRepository.save(vehicle);
        } else if ((status == MaintenanceStatus.COMPLETED || status == MaintenanceStatus.CANCELLED)
                && oldStatus == MaintenanceStatus.IN_PROGRESS) {
            vehicle.setStatus(VehicleStatus.AVAILABLE);
            vehicleRepository.save(vehicle);
        }

        record.setStatus(status);
        MaintenanceRecord saved = maintenanceRecordRepository.save(record);

        auditLogService.logCurrentActor("UPDATE_MAINTENANCE_STATUS", "MAINTENANCE", 
                "Updated status for maintenance #" + saved.getId() + " to: " + status);

        return MaintenanceRecordMapper.toDto(saved, vehicle.getRegistrationNumber());
    }
}
