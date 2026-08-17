package com.example.tms.tmsCore.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MissionCreateRequest {

    @NotNull(message = "Transport request ID is required")
    private Long transportRequestId;

    @NotNull(message = "Vehicle ID is required")
    private Long vehicleId;

    @NotNull(message = "Driver profile ID is required")
    private Long driverProfileId;

    @NotNull(message = "Planned start date is required")
    @FutureOrPresent(message = "Planned start date cannot be in the past")
    private LocalDateTime plannedStartDate;

    @NotNull(message = "Planned end date is required")
    private LocalDateTime plannedEndDate;
}
