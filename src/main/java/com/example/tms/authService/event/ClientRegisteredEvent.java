package com.example.tms.authService.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ClientRegisteredEvent {
    private Long id;
    private String companyName;
    private String email;
    private Boolean enabled;
}
