package com.example.tms.tmsCore.controller;

import com.example.tms.tmsCore.dto.MissionCreateRequest;
import com.example.tms.tmsCore.dto.MissionDto;
import com.example.tms.tmsCore.mission.MissionStatus;
import com.example.tms.tmsCore.service.MissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/missions")
@RequiredArgsConstructor
public class MissionController {

    private final MissionService missionService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'OPERATIONS_MANAGER')")
    public ResponseEntity<MissionDto> createMission(@Valid @RequestBody MissionCreateRequest request) {
        return new ResponseEntity<>(missionService.createMission(request), HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'OPERATIONS_MANAGER', 'FLEET_MANAGER')")
    public ResponseEntity<List<MissionDto>> getAllMissions() {
        return ResponseEntity.ok(missionService.getAllMissions());
    }

    @GetMapping("/my-missions")
    @PreAuthorize("hasAnyRole('CLIENT', 'DRIVER')")
    public ResponseEntity<List<MissionDto>> getMyMissions(Principal principal, Authentication authentication) {
        boolean isClient = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_CLIENT"));
        return ResponseEntity.ok(missionService.getMyMissions(principal.getName(), isClient));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CLIENT', 'DRIVER', 'SUPER_ADMIN', 'ADMIN', 'OPERATIONS_MANAGER', 'FLEET_MANAGER')")
    public ResponseEntity<MissionDto> getMissionById(
            @PathVariable Long id,
            Principal principal,
            Authentication authentication) {
        boolean isClient = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_CLIENT"));
        boolean isDriver = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_DRIVER"));
        return ResponseEntity.ok(missionService.getMissionById(id, principal.getName(), isClient, isDriver));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('DRIVER', 'SUPER_ADMIN', 'ADMIN', 'OPERATIONS_MANAGER')")
    public ResponseEntity<MissionDto> updateMissionStatus(
            @PathVariable Long id,
            @RequestParam MissionStatus status,
            Principal principal,
            Authentication authentication) {
        boolean isDriver = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_DRIVER"));
        return ResponseEntity.ok(missionService.updateMissionStatus(id, status, principal.getName(), isDriver));
    }
}
