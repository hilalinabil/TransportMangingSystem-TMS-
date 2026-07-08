package com.example.tms.authService.entity;


import com.example.tms.authService.entity.enums.Role;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity (name = "staff")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class StaffUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long user_id;

    private String matricule;

    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private String hashedPassword;
    private Role role;
    private Boolean enabled;
    private Long createdBY;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime lastLoginAt;

}
