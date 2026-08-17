package com.example.tms.authService.service;

import com.example.tms.authService.dto.request.*;
import com.example.tms.authService.dto.response.*;

import java.util.List;

public interface AuthService {

    ClientResponse registerClient(RegisterClientRequest request);

    AuthResponse loginClient(ClientLoginRequest request);

    AuthResponse loginStaff(StaffLoginRequest request);

    StaffResponse createAdmin(CreateAdminRequest request, String superAdminUsername);

    StaffResponse createStaff(CreateStaffRequest request, String adminUsername);

    void disableAccount(Long targetId, boolean isClient, String actorUsername);

    void enableAccount(Long targetId, boolean isClient, String actorUsername);

    void changePassword(String username, boolean isClient, String oldPassword, String newPassword);

    List<StaffResponse> getAllStaff();

    List<ClientResponse> getAllClients();
}
