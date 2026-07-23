package com.example.tms.tmsCore.vehicle;

import com.example.tms.tmsCore.shared.entity.AbstractAuditableEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
    name = "vehicles",
    indexes = {
        @Index(name = "idx_veh_registration", columnList = "registration_number", unique = true),
        @Index(name = "idx_veh_status", columnList = "status")
    }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Vehicle extends AbstractAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "registration_number", nullable = false, unique = true)
    private String registrationNumber;

    @Column(name = "brand", nullable = false)
    private String brand;

    @Column(name = "model", nullable = false)
    private String model;

    @Column(name = "manufacture_year", nullable = false)
    private Integer manufactureYear;

    @Column(name = "vehicle_type", nullable = false)
    private String vehicleType;

    @Column(name = "fuel_type", nullable = false)
    private String fuelType;

    @Column(name = "payload_capacity", nullable = false)
    private Double payloadCapacity;

    @Column(name = "current_mileage", nullable = false)
    private Double currentMileage;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private VehicleStatus status;
}
