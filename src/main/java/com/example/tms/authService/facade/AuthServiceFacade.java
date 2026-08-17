package com.example.tms.authService.facade;

import java.util.List;

public interface AuthServiceFacade {
    boolean clientExists(Long clientId);
    boolean driverExists(Long staffUserId);
    String getClientName(Long clientId);
    String getDriverName(Long staffUserId);
    String getDriverMatricule(Long staffUserId);
    String getDriverEmail(Long staffUserId);
    List<Long> getAllDriverStaffUserIds();
    Long getStaffUserIdByUsername(String username);
    Long getClientIdByUsername(String username);
}
