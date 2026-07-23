package com.example.tms.tmsCore.dto;

import jakarta.validation.constraints.Future;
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
    @Future(message = "Planned start date must be in the future")
    private LocalDateTime plannedStartDate;

    @NotNull(message = "Planned end date is required")
    @Future(message = "Planned end date must be in the future")
    private LocalDateTime plannedEndDate;
}
