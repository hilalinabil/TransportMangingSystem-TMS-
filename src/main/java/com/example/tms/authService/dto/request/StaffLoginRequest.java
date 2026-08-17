package com.example.tms.authService.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StaffLoginRequest {

    @NotBlank(message = "Matricule is required")
    private String matricule;

    @NotBlank(message = "Password is required")
    private String password;
}
