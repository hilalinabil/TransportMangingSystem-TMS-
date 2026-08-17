package com.example.tms.tmsCore.dto;

import com.example.tms.tmsCore.driver.AvailabilityStatus;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverProfileDto {
    private Long id;
    private Long staffUserId;
    private String matricule;
    private String driverName; // Resolved via AuthServiceFacade
    private String fullName;
    private String email;
    private String licenseNumber;
    private String licenseCategory;
    private LocalDate licenseExpirationDate;
    private LocalDate hireDate;
    private String emergencyContact;
    private AvailabilityStatus availabilityStatus;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
}
