package com.example.tms.authService.dto.response;

import com.example.tms.authService.entity.enums.Role;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StaffResponse {
    private Long id;
    private String matricule;
    private String firstName;
    private String lastName;
    private String email;
    private Role role;
    private Long createdById;
    private Boolean enabled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime lastLoginAt;
}
