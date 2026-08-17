package com.example.tms.authService.event;

import com.example.tms.authService.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class StaffCreatedEvent {
    private Long id;
    private String matricule;
    private String email;
    private Role role;
    private String firstName;
    private String lastName;
    private Boolean enabled;
}
