package com.example.tms.authService.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * ClientUser Entity
 * Represents external company clients who register on the platform.
 */
@Entity(name = "clients")
@Table(name = "clients")
@EntityListeners(AuditingEntityListener.class)
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class ClientUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Unique identifier for the client user

    @Column(name = "company_name", nullable = false)
    private String companyName; // Name of the client company

    @Column(name = "responsible_first_name", nullable = false)
    private String responsibleFirstName; // First name of the company representative

    @Column(name = "responsible_last_name", nullable = false)
    private String responsibleLastName; // Last name of the company representative

    @Column(name = "email", unique = true, nullable = false)
    private String email; // Email used as username for client login

    @Column(name = "password", nullable = false)
    private String password; // BCrypt encoded password hash

    @Column(name = "enabled", nullable = false)
    private Boolean enabled; // Account status indicator (active/inactive)

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt; // Record creation timestamp (Audited)

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt; // Last update timestamp (Audited)

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt; // Date and time when the client last authenticated successfully
}
