package com.example.tms.tmsCore.controller;

import com.example.tms.tmsCore.dto.DriverProfileDto;
import com.example.tms.tmsCore.dto.DriverProfileRequest;
import com.example.tms.tmsCore.service.DriverProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/drivers")
@RequiredArgsConstructor
public class DriverProfileController {

    private final DriverProfileService driverProfileService;

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'FLEET_MANAGER', 'OPERATIONS_MANAGER')")
    public ResponseEntity<List<DriverProfileDto>> getAllDriverProfiles() {
        return ResponseEntity.ok(driverProfileService.getAllDriverProfiles());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'FLEET_MANAGER', 'OPERATIONS_MANAGER')")
    public ResponseEntity<DriverProfileDto> getDriverProfileById(@PathVariable Long id) {
        return ResponseEntity.ok(driverProfileService.getDriverProfileById(id));
    }

    @GetMapping("/my-profile")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<DriverProfileDto> getMyProfile(Principal principal) {
        return ResponseEntity.ok(driverProfileService.getMyProfile(principal.getName()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'FLEET_MANAGER')")
    public ResponseEntity<DriverProfileDto> updateDriverProfile(@PathVariable Long id, @Valid @RequestBody DriverProfileRequest request) {
        return ResponseEntity.ok(driverProfileService.updateDriverProfile(id, request));
    }
}
