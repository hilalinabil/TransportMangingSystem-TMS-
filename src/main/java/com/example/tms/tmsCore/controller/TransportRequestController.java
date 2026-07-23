package com.example.tms.tmsCore.controller;

import com.example.tms.tmsCore.dto.TransportRequestCreateRequest;
import com.example.tms.tmsCore.dto.TransportRequestDto;
import com.example.tms.tmsCore.service.TransportRequestService;
import com.example.tms.tmsCore.transportRequest.TransportRequestStatus;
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
@RequestMapping("/api/transport-requests")
@RequiredArgsConstructor
public class TransportRequestController {

    private final TransportRequestService transportRequestService;

    @PostMapping
    @PreAuthorize("hasAnyRole('CLIENT', 'SUPER_ADMIN', 'ADMIN', 'OPERATIONS_MANAGER')")
    public ResponseEntity<TransportRequestDto> createTransportRequest(
            @Valid @RequestBody TransportRequestCreateRequest request,
            Principal principal,
            Authentication authentication) {
        boolean isClient = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_CLIENT"));
        return new ResponseEntity<>(
                transportRequestService.createTransportRequest(request, principal.getName(), isClient),
                HttpStatus.CREATED
        );
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'OPERATIONS_MANAGER')")
    public ResponseEntity<List<TransportRequestDto>> getAllTransportRequests() {
        return ResponseEntity.ok(transportRequestService.getAllTransportRequests());
    }

    @GetMapping("/my-requests")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<List<TransportRequestDto>> getMyTransportRequests(Principal principal) {
        return ResponseEntity.ok(transportRequestService.getMyTransportRequests(principal.getName()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CLIENT', 'SUPER_ADMIN', 'ADMIN', 'OPERATIONS_MANAGER')")
    public ResponseEntity<TransportRequestDto> getTransportRequestById(
            @PathVariable Long id,
            Principal principal,
            Authentication authentication) {
        boolean isClient = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_CLIENT"));
        String role = authentication.getAuthorities().iterator().next().getAuthority();
        return ResponseEntity.ok(transportRequestService.getTransportRequestById(id, principal.getName(), isClient, role));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'OPERATIONS_MANAGER')")
    public ResponseEntity<TransportRequestDto> updateStatus(
            @PathVariable Long id,
            @RequestParam TransportRequestStatus status) {
        return ResponseEntity.ok(transportRequestService.updateStatus(id, status));
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<TransportRequestDto> cancelTransportRequest(
            @PathVariable Long id,
            Principal principal) {
        return ResponseEntity.ok(transportRequestService.cancelTransportRequest(id, principal.getName()));
    }
}
