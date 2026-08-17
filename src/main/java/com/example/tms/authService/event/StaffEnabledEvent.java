package com.example.tms.authService.event;

import com.example.tms.authService.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class StaffEnabledEvent {
    private Long id;
    private String matricule;
    private Role role;
}
