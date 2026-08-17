package com.example.tms.tmsCore.service.impl;

import com.example.tms.authService.facade.AuthServiceFacade;
import com.example.tms.authService.service.AuditLogService;
import com.example.tms.tmsCore.driver.DriverProfile;
import com.example.tms.tmsCore.dto.DriverProfileDto;
import com.example.tms.tmsCore.dto.DriverProfileRequest;
import com.example.tms.tmsCore.exception.BusinessRuleException;
import com.example.tms.tmsCore.exception.ResourceNotFoundException;
import com.example.tms.tmsCore.mapper.DriverProfileMapper;
import com.example.tms.tmsCore.repository.DriverProfileRepository;
import com.example.tms.tmsCore.service.DriverProfileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DriverProfileServiceImpl implements DriverProfileService {

    private final DriverProfileRepository driverProfileRepository;
    private final AuthServiceFacade authServiceFacade;
    private final AuditLogService auditLogService;

    @Override
    @Transactional(value = "tmsTransactionManager", readOnly = true)
    public DriverProfileDto getDriverProfileById(Long id) {
        DriverProfile profile = driverProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver profile not found with id: " + id));
        String driverName = authServiceFacade.getDriverName(profile.getStaffUserId());
        String matricule = authServiceFacade.getDriverMatricule(profile.getStaffUserId());
        String email = authServiceFacade.getDriverEmail(profile.getStaffUserId());
        return DriverProfileMapper.toDto(profile, driverName, matricule, email);
    }

    @Override
    @Transactional(value = "tmsTransactionManager", readOnly = true)
    public DriverProfileDto getDriverProfileByStaffUserId(Long staffUserId) {
        DriverProfile profile = driverProfileRepository.findByStaffUserId(staffUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver profile not found for staff user id: " + staffUserId));
        String driverName = authServiceFacade.getDriverName(profile.getStaffUserId());
        String matricule = authServiceFacade.getDriverMatricule(profile.getStaffUserId());
        String email = authServiceFacade.getDriverEmail(profile.getStaffUserId());
        return DriverProfileMapper.toDto(profile, driverName, matricule, email);
    }

    @Override
    @Transactional("tmsTransactionManager")
    public DriverProfileDto updateDriverProfile(Long id, DriverProfileRequest request) {
        log.info("Updating driver profile id: {}", id);

        DriverProfile profile = driverProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver profile not found with id: " + id));

        if (driverProfileRepository.existsByLicenseNumberAndIdNot(request.getLicenseNumber(), id)) {
            throw new BusinessRuleException("Another driver profile with license number " + request.getLicenseNumber() + " already exists");
        }

        DriverProfileMapper.updateEntity(request, profile);
        DriverProfile updatedProfile = driverProfileRepository.save(profile);
        String driverName = authServiceFacade.getDriverName(updatedProfile.getStaffUserId());
        String matricule = authServiceFacade.getDriverMatricule(updatedProfile.getStaffUserId());
        String email = authServiceFacade.getDriverEmail(updatedProfile.getStaffUserId());

        auditLogService.logCurrentActor("UPDATE_DRIVER_PROFILE", "DRIVER", 
                "Updated driver profile #" + updatedProfile.getId() + " (" + driverName + " - License: " + updatedProfile.getLicenseNumber() + ")");

        return DriverProfileMapper.toDto(updatedProfile, driverName, matricule, email);
    }

    @Override
    @Transactional("tmsTransactionManager")
    public List<DriverProfileDto> getAllDriverProfiles() {
        // Self-healing: ensure any staff user with Role.DRIVER has a DriverProfile
        try {
            List<Long> driverStaffUserIds = authServiceFacade.getAllDriverStaffUserIds();
            for (Long staffUserId : driverStaffUserIds) {
                if (driverProfileRepository.findByStaffUserId(staffUserId).isEmpty()) {
                    String matricule = authServiceFacade.getDriverMatricule(staffUserId);
                    DriverProfile profile = DriverProfile.builder()
                            .staffUserId(staffUserId)
                            .licenseNumber("PENDING_" + (matricule != null ? matricule : staffUserId))
                            .licenseCategory("B")
                            .licenseExpirationDate(java.time.LocalDate.now().plusYears(5))
                            .hireDate(java.time.LocalDate.now())
                            .emergencyContact("N/A")
                            .availabilityStatus(com.example.tms.tmsCore.driver.AvailabilityStatus.AVAILABLE)
                            .notes("Auto-synced driver profile.")
                            .build();
                    driverProfileRepository.save(profile);
                    log.info("Auto-synced missing DriverProfile for staffUserId: {}", staffUserId);
                }
            }
        } catch (Exception e) {
            log.warn("Auto-syncing driver profiles encountered an issue: {}", e.getMessage());
        }

        return driverProfileRepository.findAll().stream()
                .map(profile -> {
                    String driverName = authServiceFacade.getDriverName(profile.getStaffUserId());
                    String matricule = authServiceFacade.getDriverMatricule(profile.getStaffUserId());
                    String email = authServiceFacade.getDriverEmail(profile.getStaffUserId());
                    return DriverProfileMapper.toDto(profile, driverName, matricule, email);
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(value = "tmsTransactionManager", readOnly = true)
    public DriverProfileDto getMyProfile(String username) {
        Long staffUserId = authServiceFacade.getStaffUserIdByUsername(username);
        if (staffUserId == null) {
            throw new ResourceNotFoundException("User not found: " + username);
        }
        return getDriverProfileByStaffUserId(staffUserId);
    }
}
