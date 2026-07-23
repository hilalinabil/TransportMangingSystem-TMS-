package com.example.tms.tmsCore.repository;

import com.example.tms.tmsCore.driver.AvailabilityStatus;
import com.example.tms.tmsCore.driver.DriverProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DriverProfileRepository extends JpaRepository<DriverProfile, Long> {
    Optional<DriverProfile> findByStaffUserId(Long staffUserId);
    boolean existsByLicenseNumber(String licenseNumber);
    boolean existsByLicenseNumberAndIdNot(String licenseNumber, Long id);
    long countByAvailabilityStatus(AvailabilityStatus status);
}
