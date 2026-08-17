package com.example.tms.tmsCore.dto;

import com.example.tms.tmsCore.vehicle.VehicleStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleDto {
    private Long id;
    private String registrationNumber;
    private String brand;
    private String model;
    private Integer manufactureYear;
    private String vehicleType;
    private String fuelType;
    private Double payloadCapacity;
    private Double currentMileage;
    private VehicleStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
}
