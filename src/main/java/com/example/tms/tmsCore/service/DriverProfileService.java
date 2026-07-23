package com.example.tms.tmsCore.service;

import com.example.tms.tmsCore.dto.DriverProfileDto;
import com.example.tms.tmsCore.dto.DriverProfileRequest;

import java.util.List;

public interface DriverProfileService {
    DriverProfileDto getDriverProfileById(Long id);
    DriverProfileDto getDriverProfileByStaffUserId(Long staffUserId);
    DriverProfileDto updateDriverProfile(Long id, DriverProfileRequest request);
    List<DriverProfileDto> getAllDriverProfiles();
    DriverProfileDto getMyProfile(String username);
}
