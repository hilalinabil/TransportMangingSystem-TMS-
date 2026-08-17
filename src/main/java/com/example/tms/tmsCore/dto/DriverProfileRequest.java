package com.example.tms.tmsCore.dto;

import com.example.tms.tmsCore.driver.AvailabilityStatus;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverProfileRequest {

    @NotBlank(message = "License number is required")
    private String licenseNumber;

    @NotBlank(message = "License category is required")
    private String licenseCategory;

    @NotNull(message = "License expiration date is required")
    @Future(message = "License expiration date must be in the future")
    private LocalDate licenseExpirationDate;

    @NotNull(message = "Hire date is required")
    @PastOrPresent(message = "Hire date cannot be in the future")
    private LocalDate hireDate;

    private String emergencyContact;

    @NotNull(message = "Availability status is required")
    private AvailabilityStatus availabilityStatus;

    private String notes;
}
