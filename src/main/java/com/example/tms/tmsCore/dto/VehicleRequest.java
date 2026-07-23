package com.example.tms.tmsCore.dto;

import com.example.tms.tmsCore.vehicle.VehicleStatus;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleRequest {

    @NotBlank(message = "Registration number is required")
    @Pattern(regexp = "^[A-Z0-9- ]+$", message = "Invalid registration number format")
    private String registrationNumber;

    @NotBlank(message = "Brand is required")
    private String brand;

    @NotBlank(message = "Model is required")
    private String model;

    @NotNull(message = "Manufacture year is required")
    @Min(value = 1900, message = "Manufacture year must be after 1900")
    private Integer manufactureYear;

    @NotBlank(message = "Vehicle type is required")
    private String vehicleType;

    @NotBlank(message = "Fuel type is required")
    private String fuelType;

    @NotNull(message = "Payload capacity is required")
    @Positive(message = "Payload capacity must be positive")
    private Double payloadCapacity;

    @NotNull(message = "Current mileage is required")
    @PositiveOrZero(message = "Current mileage cannot be negative")
    private Double currentMileage;

    @NotNull(message = "Status is required")
    private VehicleStatus status;
}
