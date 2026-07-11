package com.example.tms.authService.entity;

import com.example.tms.authService.entity.enums.Role;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * StaffUser Entity
 * Represents internal system users such as Super Admin, Admin, Fleet Managers, Operations Managers, and Drivers.
 */
@Entity(name = "staff")
@Table(name = "staff")
@EntityListeners(AuditingEntityListener.class)
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class StaffUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Unique identifier for the staff user

    @Column(name = "matricule", unique = true, nullable = false)
    private String matricule; // Unique, role-prefix-based, human-readable identifier (e.g., ADM-00001)

    @Column(name = "first_name", nullable = false)
    private String firstName; // Staff member first name

    @Column(name = "last_name", nullable = false)
    private String lastName; // Staff member last name

    @Column(name = "email", unique = true, nullable = false)
    private String email; // Staff member contact/login email

    @Column(name = "password", nullable = false)
    private String password; // BCrypt encoded password hash

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Role role; // Role-based access level (SUPER_ADMIN, ADMIN, etc.)

    @Column(name = "created_by_id")
    private Long createdById; // Identifier of the staff user who created this account (null for SUPER_ADMIN)

    @Column(name = "enabled", nullable = false)
    private Boolean enabled; // Account status indicator (active/inactive)

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt; // Record creation timestamp (Audited)

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt; // Last update timestamp (Audited)

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt; // Date and time when the staff last authenticated successfully
}
