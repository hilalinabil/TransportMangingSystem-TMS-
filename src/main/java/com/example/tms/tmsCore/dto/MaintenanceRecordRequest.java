package com.example.tms.tmsCore.dto;

import com.example.tms.tmsCore.maintenance.MaintenanceStatus;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceRecordRequest {

    @NotNull(message = "Vehicle ID is required")
    private Long vehicleId;

    @NotBlank(message = "Maintenance type is required")
    private String maintenanceType;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Cost is required")
    @PositiveOrZero(message = "Cost must be positive or zero")
    private BigDecimal cost;

    @NotNull(message = "Maintenance date is required")
    private LocalDate maintenanceDate;

    private LocalDate nextMaintenanceDate;

    @NotNull(message = "Status is required")
    private MaintenanceStatus status;
}
