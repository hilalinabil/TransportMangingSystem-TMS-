package com.example.tms.tmsCore.driver;

import com.example.tms.tmsCore.shared.entity.AbstractAuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(
    name = "driver_profiles",
    indexes = {
        @Index(name = "idx_drv_staff_user", columnList = "staff_user_id", unique = true),
        @Index(name = "idx_drv_license", columnList = "license_number", unique = true),
        @Index(name = "idx_drv_status", columnList = "availability_status")
    }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverProfile extends AbstractAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "staff_user_id", nullable = false, unique = true)
    private Long staffUserId;

    @Column(name = "license_number", nullable = false, unique = true)
    private String licenseNumber;

    @Column(name = "license_category", nullable = false)
    private String licenseCategory;

    @Column(name = "license_expiration_date", nullable = false)
    private LocalDate licenseExpirationDate;

    @Column(name = "hire_date", nullable = false)
    private LocalDate hireDate;

    @Column(name = "emergency_contact")
    private String emergencyContact;

    @Enumerated(EnumType.STRING)
    @Column(name = "availability_status", nullable = false)
    private AvailabilityStatus availabilityStatus;

    @Column(name = "notes", length = 500)
    private String notes;
}
