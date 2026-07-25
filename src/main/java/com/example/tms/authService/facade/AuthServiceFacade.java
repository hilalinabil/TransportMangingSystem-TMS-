package com.example.tms.authService.facade;

public interface AuthServiceFacade {
    boolean clientExists(Long clientId);
    boolean driverExists(Long staffUserId);
    String getClientName(Long clientId);
    String getDriverName(Long staffUserId);
    Long getStaffUserIdByUsername(String username);
    Long getClientIdByUsername(String username);
}
