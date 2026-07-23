package com.example.tms.tmsCore.service.impl;

import com.example.tms.authService.facade.AuthServiceFacade;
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

    @Override
    @Transactional(value = "tmsTransactionManager", readOnly = true)
    public DriverProfileDto getDriverProfileById(Long id) {
        DriverProfile profile = driverProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver profile not found with id: " + id));
        String driverName = authServiceFacade.getDriverName(profile.getStaffUserId());
        return DriverProfileMapper.toDto(profile, driverName);
    }

    @Override
    @Transactional(value = "tmsTransactionManager", readOnly = true)
    public DriverProfileDto getDriverProfileByStaffUserId(Long staffUserId) {
        DriverProfile profile = driverProfileRepository.findByStaffUserId(staffUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver profile not found for staff user id: " + staffUserId));
        String driverName = authServiceFacade.getDriverName(profile.getStaffUserId());
        return DriverProfileMapper.toDto(profile, driverName);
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
        return DriverProfileMapper.toDto(updatedProfile, driverName);
    }

    @Override
    @Transactional(value = "tmsTransactionManager", readOnly = true)
    public List<DriverProfileDto> getAllDriverProfiles() {
        return driverProfileRepository.findAll().stream()
                .map(profile -> {
                    String driverName = authServiceFacade.getDriverName(profile.getStaffUserId());
                    return DriverProfileMapper.toDto(profile, driverName);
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
