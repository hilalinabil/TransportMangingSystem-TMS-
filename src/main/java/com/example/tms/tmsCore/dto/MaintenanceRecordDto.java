package com.example.tms.tmsCore.dto;

import com.example.tms.tmsCore.maintenance.MaintenanceStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceRecordDto {
    private Long id;
    private Long vehicleId;
    private String vehicleRegistration; // Resolved
    private String maintenanceType;
    private String description;
    private BigDecimal cost;
    private LocalDate maintenanceDate;
    private LocalDate nextMaintenanceDate;
    private MaintenanceStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
}
