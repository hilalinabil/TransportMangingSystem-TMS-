package com.example.tms.authService.controller;

import com.example.tms.authService.dto.request.*;
import com.example.tms.authService.dto.response.*;
import com.example.tms.authService.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/client/register")
    public ResponseEntity<ClientResponse> registerClient(@Valid @RequestBody RegisterClientRequest request) {
        ClientResponse response = authService.registerClient(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/client/login")
    public ResponseEntity<AuthResponse> loginClient(@Valid @RequestBody ClientLoginRequest request) {
        AuthResponse response = authService.loginClient(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/staff/login")
    public ResponseEntity<AuthResponse> loginStaff(@Valid @RequestBody StaffLoginRequest request) {
        AuthResponse response = authService.loginStaff(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/admin/create")
    public ResponseEntity<StaffResponse> createAdmin(
            @Valid @RequestBody CreateAdminRequest request,
            Principal principal
    ) {
        StaffResponse response = authService.createAdmin(request, principal.getName());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/staff/create")
    public ResponseEntity<StaffResponse> createStaff(
            @Valid @RequestBody CreateStaffRequest request,
            Principal principal
    ) {
        StaffResponse response = authService.createStaff(request, principal.getName());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/staff/all")
    public ResponseEntity<List<StaffResponse>> getAllStaff() {
        return ResponseEntity.ok(authService.getAllStaff());
    }

    @GetMapping("/clients/all")
    public ResponseEntity<List<ClientResponse>> getAllClients() {
        return ResponseEntity.ok(authService.getAllClients());
    }

    @PostMapping("/account/disable")
    public ResponseEntity<Map<String, String>> disableAccount(
            @RequestParam Long targetId,
            @RequestParam boolean isClient,
            Principal principal
    ) {
        authService.disableAccount(targetId, isClient, principal.getName());
        return ResponseEntity.ok(Map.of("message", "Account disabled successfully"));
    }

    @PostMapping("/account/enable")
    public ResponseEntity<Map<String, String>> enableAccount(
            @RequestParam Long targetId,
            @RequestParam boolean isClient,
            Principal principal
    ) {
        authService.enableAccount(targetId, isClient, principal.getName());
        return ResponseEntity.ok(Map.of("message", "Account enabled successfully"));
    }

    @PostMapping("/password/change")
    public ResponseEntity<Map<String, String>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            Principal principal
    ) {
        boolean isClient = SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_CLIENT"));

        authService.changePassword(principal.getName(), isClient, request.getOldPassword(), request.getNewPassword());
        return ResponseEntity.ok(Map.of("message", "Password changed successfully"));
    }
}
