package com.example.tms.authService.facade.impl;

import com.example.tms.authService.enums.Role;
import com.example.tms.authService.facade.AuthServiceFacade;
import com.example.tms.authService.repository.ClientUserRepository;
import com.example.tms.authService.repository.StaffUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceFacadeImpl implements AuthServiceFacade {

    private final ClientUserRepository clientUserRepository;
    private final StaffUserRepository staffUserRepository;

    @Override
    public boolean clientExists(Long clientId) {
        return clientUserRepository.existsById(clientId);
    }

    @Override
    public boolean driverExists(Long staffUserId) {
        return staffUserRepository.findById(staffUserId)
                .map(user -> user.getRole() == Role.DRIVER)
                .orElse(false);
    }

    @Override
    public String getClientName(Long clientId) {
        return clientUserRepository.findById(clientId)
                .map(user -> user.getCompanyName())
                .orElse("Unknown Client");
    }

    @Override
    public String getDriverName(Long staffUserId) {
        return staffUserRepository.findById(staffUserId)
                .map(user -> user.getFirstName() + " " + user.getLastName())
                .orElse("Unknown Driver");
    }

    @Override
    public String getDriverMatricule(Long staffUserId) {
        return staffUserRepository.findById(staffUserId)
                .map(user -> user.getMatricule())
                .orElse("N/A");
    }

    @Override
    public String getDriverEmail(Long staffUserId) {
        return staffUserRepository.findById(staffUserId)
                .map(user -> user.getEmail())
                .orElse("N/A");
    }

    @Override
    public java.util.List<Long> getAllDriverStaffUserIds() {
        return staffUserRepository.findAll().stream()
                .filter(user -> user.getRole() == Role.DRIVER)
                .map(user -> user.getId())
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public Long getStaffUserIdByUsername(String username) {
        return staffUserRepository.findByMatricule(username)
                .or(() -> staffUserRepository.findByEmail(username))
                .map(user -> user.getId())
                .orElse(null);
    }

    @Override
    public Long getClientIdByUsername(String username) {
        return clientUserRepository.findByEmail(username)
                .map(user -> user.getId())
                .orElse(null);
    }
}
