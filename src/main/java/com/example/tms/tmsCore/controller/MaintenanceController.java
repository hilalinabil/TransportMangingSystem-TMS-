package com.example.tms.tmsCore.controller;

import com.example.tms.tmsCore.dto.MaintenanceRecordDto;
import com.example.tms.tmsCore.dto.MaintenanceRecordRequest;
import com.example.tms.tmsCore.maintenance.MaintenanceStatus;
import com.example.tms.tmsCore.service.MaintenanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/maintenance")
@RequiredArgsConstructor
public class MaintenanceController {

    private final MaintenanceService maintenanceService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'FLEET_MANAGER')")
    public ResponseEntity<MaintenanceRecordDto> createMaintenanceRecord(@Valid @RequestBody MaintenanceRecordRequest request) {
        return new ResponseEntity<>(maintenanceService.createMaintenanceRecord(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'FLEET_MANAGER')")
    public ResponseEntity<MaintenanceRecordDto> updateMaintenanceRecord(
            @PathVariable Long id,
            @Valid @RequestBody MaintenanceRecordRequest request) {
        return ResponseEntity.ok(maintenanceService.updateMaintenanceRecord(id, request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'FLEET_MANAGER')")
    public ResponseEntity<MaintenanceRecordDto> getMaintenanceRecordById(@PathVariable Long id) {
        return ResponseEntity.ok(maintenanceService.getMaintenanceRecordById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'FLEET_MANAGER')")
    public ResponseEntity<List<MaintenanceRecordDto>> getAllMaintenanceRecords() {
        return ResponseEntity.ok(maintenanceService.getAllMaintenanceRecords());
    }

    @GetMapping("/vehicle/{vehicleId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'FLEET_MANAGER')")
    public ResponseEntity<List<MaintenanceRecordDto>> getMaintenanceRecordsForVehicle(@PathVariable Long vehicleId) {
        return ResponseEntity.ok(maintenanceService.getMaintenanceRecordsForVehicle(vehicleId));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'FLEET_MANAGER')")
    public ResponseEntity<MaintenanceRecordDto> updateStatus(
            @PathVariable Long id,
            @RequestParam MaintenanceStatus status) {
        return ResponseEntity.ok(maintenanceService.updateStatus(id, status));
    }
}
