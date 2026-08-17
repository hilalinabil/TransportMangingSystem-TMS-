package com.example.tms.authService.dto.response;

import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponse {
    private String token;
    private String tokenType; // Will be "Bearer"
    private Long expiresIn;     // Token lifetime in seconds
    private String username;   // Matricule for staff, Email for client
    private String role;       // Role identifier (e.g. SUPER_ADMIN, CLIENT)
}
