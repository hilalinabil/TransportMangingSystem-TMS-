package com.example.tms.tmsCore.listener;

import com.example.tms.authService.enums.Role;
import com.example.tms.authService.event.StaffCreatedEvent;
import com.example.tms.authService.event.StaffDisabledEvent;
import com.example.tms.authService.event.StaffEnabledEvent;
import com.example.tms.tmsCore.driver.AvailabilityStatus;
import com.example.tms.tmsCore.driver.DriverProfile;
import com.example.tms.tmsCore.repository.DriverProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
@Slf4j
public class DriverEventListener {

    private final DriverProfileRepository driverProfileRepository;

    @EventListener
    @Transactional("tmsTransactionManager")
    public void handleStaffCreatedEvent(StaffCreatedEvent event) {
        if (event.getRole() == Role.DRIVER) {
            log.info("Received StaffCreatedEvent for DRIVER: {}. Initializing DriverProfile.", event.getMatricule());

            // Avoid duplication if event is re-delivered
            if (driverProfileRepository.findByStaffUserId(event.getId()).isPresent()) {
                log.warn("DriverProfile already exists for staffUserId: {}", event.getId());
                return;
            }

            DriverProfile profile = DriverProfile.builder()
                    .staffUserId(event.getId())
                    .licenseNumber("PENDING_" + event.getMatricule())
                    .licenseCategory("B") // Default pending category
                    .licenseExpirationDate(LocalDate.now().plusYears(5)) // Default expiration
                    .hireDate(LocalDate.now())
                    .emergencyContact("N/A")
                    .availabilityStatus(AvailabilityStatus.AVAILABLE)
                    .notes("Initialized automatically from system event.")
                    .build();

            driverProfileRepository.save(profile);
            log.info("Successfully created DriverProfile for driver: {}", event.getMatricule());
        }
    }

    @EventListener
    @Transactional("tmsTransactionManager")
    public void handleStaffDisabledEvent(StaffDisabledEvent event) {
        if (event.getRole() == Role.DRIVER) {
            log.info("Received StaffDisabledEvent for DRIVER ID: {}. Suspending driver profile.", event.getId());
            driverProfileRepository.findByStaffUserId(event.getId()).ifPresentOrElse(
                    profile -> {
                        profile.setAvailabilityStatus(AvailabilityStatus.SUSPENDED);
                        driverProfileRepository.save(profile);
                        log.info("DriverProfile suspended for staffUserId: {}", event.getId());
                    },
                    () -> log.warn("No DriverProfile found to suspend for staffUserId: {}", event.getId())
            );
        }
    }

    @EventListener
    @Transactional("tmsTransactionManager")
    public void handleStaffEnabledEvent(StaffEnabledEvent event) {
        if (event.getRole() == Role.DRIVER) {
            log.info("Received StaffEnabledEvent for DRIVER ID: {}. Restoring driver profile availability.", event.getId());
            driverProfileRepository.findByStaffUserId(event.getId()).ifPresentOrElse(
                    profile -> {
                        if (profile.getAvailabilityStatus() == AvailabilityStatus.SUSPENDED) {
                            profile.setAvailabilityStatus(AvailabilityStatus.AVAILABLE);
                            driverProfileRepository.save(profile);
                            log.info("DriverProfile set to AVAILABLE for staffUserId: {}", event.getId());
                        }
                    },
                    () -> log.warn("No DriverProfile found to restore for staffUserId: {}", event.getId())
            );
        }
    }
}
