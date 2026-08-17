package com.example.tms.tmsCore.mapper;

import com.example.tms.tmsCore.driver.DriverProfile;
import com.example.tms.tmsCore.dto.DriverProfileDto;
import com.example.tms.tmsCore.dto.DriverProfileRequest;

public class DriverProfileMapper {

    public static DriverProfileDto toDto(DriverProfile profile, String driverName, String matricule, String email) {
        if (profile == null) return null;
        return DriverProfileDto.builder()
                .id(profile.getId())
                .staffUserId(profile.getStaffUserId())
                .matricule(matricule)
                .driverName(driverName)
                .fullName(driverName)
                .email(email)
                .licenseNumber(profile.getLicenseNumber())
                .licenseCategory(profile.getLicenseCategory())
                .licenseExpirationDate(profile.getLicenseExpirationDate())
                .hireDate(profile.getHireDate())
                .emergencyContact(profile.getEmergencyContact())
                .availabilityStatus(profile.getAvailabilityStatus())
                .notes(profile.getNotes())
                .createdAt(profile.getCreatedAt())
                .updatedAt(profile.getUpdatedAt())
                .createdBy(profile.getCreatedBy())
                .updatedBy(profile.getUpdatedBy())
                .build();
    }

    public static void updateEntity(DriverProfileRequest request, DriverProfile profile) {
        if (request == null || profile == null) return;
        profile.setLicenseNumber(request.getLicenseNumber());
        profile.setLicenseCategory(request.getLicenseCategory());
        profile.setLicenseExpirationDate(request.getLicenseExpirationDate());
        profile.setHireDate(request.getHireDate());
        profile.setEmergencyContact(request.getEmergencyContact());
        profile.setAvailabilityStatus(request.getAvailabilityStatus());
        profile.setNotes(request.getNotes());
    }
}
