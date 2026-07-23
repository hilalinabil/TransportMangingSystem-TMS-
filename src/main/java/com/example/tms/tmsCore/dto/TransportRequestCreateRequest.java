package com.example.tms.tmsCore.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransportRequestCreateRequest {

    private Long clientId; // Mandatory if created by operations manager, otherwise ignored and resolved from principal

    @NotBlank(message = "Request type is required")
    private String requestType;

    @NotBlank(message = "Cargo description is required")
    private String cargoDescription;

    @NotNull(message = "Cargo weight is required")
    @Positive(message = "Cargo weight must be positive")
    private Double cargoWeight;

    @NotBlank(message = "Pickup location is required")
    private String pickupLocation;

    @NotBlank(message = "Delivery location is required")
    private String deliveryLocation;

    @NotNull(message = "Requested date is required")
    @FutureOrPresent(message = "Requested date must be today or in the future")
    private LocalDate requestedDate;

    @NotNull(message = "Estimated distance is required")
    @Positive(message = "Estimated distance must be positive")
    private Double estimatedDistance;
}
