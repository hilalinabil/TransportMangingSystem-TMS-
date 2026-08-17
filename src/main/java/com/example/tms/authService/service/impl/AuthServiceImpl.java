package com.example.tms.authService.service.impl;

import com.example.tms.authService.dto.request.*;
import com.example.tms.authService.dto.response.*;
import com.example.tms.authService.entity.ClientUser;
import com.example.tms.authService.entity.StaffUser;
import com.example.tms.authService.enums.Role;
import com.example.tms.authService.exception.*;
import com.example.tms.authService.repository.ClientUserRepository;
import com.example.tms.authService.repository.StaffUserRepository;
import com.example.tms.authService.security.JwtService;
import com.example.tms.authService.service.AuthService;
import com.example.tms.authService.service.AuditLogService;
import com.example.tms.authService.event.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final ClientUserRepository clientUserRepository;
    private final StaffUserRepository staffUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final ApplicationEventPublisher eventPublisher;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public ClientResponse registerClient(RegisterClientRequest request) {
        log.info("Registering client with email: {}", request.getEmail());

        if (clientUserRepository.existsByEmail(request.getEmail())
                || staffUserRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException("Email is already registered in the system");
        }

        ClientUser client = ClientUser.builder()
                .companyName(request.getCompanyName())
                .responsibleFirstName(request.getResponsibleFirstName())
                .responsibleLastName(request.getResponsibleLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .enabled(true)
                .build();

        ClientUser savedClient = clientUserRepository.save(client);
        eventPublisher.publishEvent(new ClientRegisteredEvent(
                savedClient.getId(),
                savedClient.getCompanyName(),
                savedClient.getEmail(),
                savedClient.getEnabled()
        ));

        auditLogService.log(savedClient.getEmail(), "CLIENT", "REGISTER", "AUTH", 
                "Client company registered: " + savedClient.getCompanyName());

        return mapToClientResponse(savedClient);
    }

    @Override
    @Transactional
    public AuthResponse loginClient(ClientLoginRequest request) {
        log.info("Client login attempt for email: {}", request.getEmail());

        ClientUser client = clientUserRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!client.getEnabled()) {
            throw new AccountDisabledException("Your account is disabled. Please contact support.");
        }

        if (!passwordEncoder.matches(request.getPassword(), client.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        client.setLastLoginAt(LocalDateTime.now());
        clientUserRepository.save(client);

        String token = jwtService.generateToken(client.getEmail(), client.getId(), "CLIENT");

        auditLogService.log(client.getEmail(), "CLIENT", "LOGIN", "AUTH", "Successful client login");

        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(jwtService.getExpirationTimeSeconds())
                .username(client.getEmail())
                .role("CLIENT")
                .build();
    }

    @Override
    @Transactional
    public AuthResponse loginStaff(StaffLoginRequest request) {
        log.info("Staff login attempt for matricule/email: {}", request.getMatricule());

        StaffUser staff = staffUserRepository.findByMatricule(request.getMatricule())
                .or(() -> staffUserRepository.findByEmail(request.getMatricule()))
                .orElseThrow(() -> new InvalidCredentialsException("Invalid matricule/email or password"));

        if (!staff.getEnabled()) {
            throw new AccountDisabledException("Your account is disabled. Please contact your administrator.");
        }

        if (!passwordEncoder.matches(request.getPassword(), staff.getPassword())) {
            throw new InvalidCredentialsException("Invalid matricule/email or password");
        }

        staff.setLastLoginAt(LocalDateTime.now());
        staffUserRepository.save(staff);

        String token = jwtService.generateToken(staff.getMatricule(), staff.getId(), staff.getRole().name());

        auditLogService.log(staff.getMatricule(), staff.getRole().name(), "LOGIN", "AUTH", "Successful staff authentication");

        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(jwtService.getExpirationTimeSeconds())
                .username(staff.getMatricule())
                .role(staff.getRole().name())
                .build();
    }

    @Override
    @Transactional
    public StaffResponse createAdmin(CreateAdminRequest request, String superAdminUsername) {
        log.info("Super Admin {} creating Admin: {}", superAdminUsername, request.getEmail());

        StaffUser superAdmin = staffUserRepository.findByMatricule(superAdminUsername)
                .or(() -> staffUserRepository.findByEmail(superAdminUsername))
                .orElseThrow(() -> new UserNotFoundException("Super Admin actor not found"));

        if (superAdmin.getRole() != Role.SUPER_ADMIN) {
            throw new UnauthorizedActionException("Only SUPER_ADMIN is authorized to create ADMIN accounts");
        }

        if (staffUserRepository.existsByEmail(request.getEmail())
                || clientUserRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException("Email is already in use");
        }

        String matricule = generateMatricule(Role.ADMIN);

        StaffUser admin = StaffUser.builder()
                .matricule(matricule)
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.ADMIN)
                .createdById(superAdmin.getId())
                .enabled(true)
                .build();

        StaffUser savedAdmin = staffUserRepository.save(admin);
        eventPublisher.publishEvent(new StaffCreatedEvent(
                savedAdmin.getId(),
                savedAdmin.getMatricule(),
                savedAdmin.getEmail(),
                savedAdmin.getRole(),
                savedAdmin.getFirstName(),
                savedAdmin.getLastName(),
                savedAdmin.getEnabled()
        ));

        auditLogService.log(superAdminUsername, superAdmin.getRole().name(), "CREATE_ADMIN", "STAFF",
                "Created admin account: " + savedAdmin.getMatricule() + " (" + savedAdmin.getEmail() + ")");

        return mapToStaffResponse(savedAdmin);
    }

    @Override
    @Transactional
    public StaffResponse createStaff(CreateStaffRequest request, String adminUsername) {
        log.info("Admin {} creating staff member with role: {}", adminUsername, request.getRole());

        StaffUser admin = staffUserRepository.findByMatricule(adminUsername)
                .or(() -> staffUserRepository.findByEmail(adminUsername))
                .orElseThrow(() -> new UserNotFoundException("Admin actor not found"));

        if (admin.getRole() != Role.ADMIN && admin.getRole() != Role.SUPER_ADMIN) {
            throw new UnauthorizedActionException("Only ADMIN or SUPER_ADMIN is authorized to create staff members");
        }

        Role targetRole = request.getRole();
        if (targetRole == Role.SUPER_ADMIN || targetRole == Role.ADMIN) {
            throw new UnauthorizedActionException("Cannot create SUPER_ADMIN or ADMIN accounts via this endpoint");
        }

        if (staffUserRepository.existsByEmail(request.getEmail())
                || clientUserRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException("Email is already in use");
        }

        String matricule = generateMatricule(targetRole);

        StaffUser staff = StaffUser.builder()
                .matricule(matricule)
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(targetRole)
                .createdById(admin.getId())
                .enabled(true)
                .build();

        StaffUser savedStaff = staffUserRepository.save(staff);
        eventPublisher.publishEvent(new StaffCreatedEvent(
                savedStaff.getId(),
                savedStaff.getMatricule(),
                savedStaff.getEmail(),
                savedStaff.getRole(),
                savedStaff.getFirstName(),
                savedStaff.getLastName(),
                savedStaff.getEnabled()
        ));

        auditLogService.log(adminUsername, admin.getRole().name(), "CREATE_STAFF", "STAFF",
                "Provisioned staff account: " + savedStaff.getMatricule() + " [" + savedStaff.getRole() + "]");

        return mapToStaffResponse(savedStaff);
    }

    @Override
    @Transactional
    public void disableAccount(Long targetId, boolean isClient, String actorUsername) {
        log.info("Actor {} requesting deactivation of {} user id: {}", actorUsername, isClient ? "Client" : "Staff", targetId);

        StaffUser actor = staffUserRepository.findByMatricule(actorUsername)
                .or(() -> staffUserRepository.findByEmail(actorUsername))
                .orElseThrow(() -> new UserNotFoundException("Actor not found"));

        if (isClient) {
            if (actor.getRole() != Role.SUPER_ADMIN && actor.getRole() != Role.ADMIN) {
                throw new UnauthorizedActionException("You are not authorized to disable client accounts");
            }
            ClientUser client = clientUserRepository.findById(targetId)
                    .orElseThrow(() -> new UserNotFoundException("Client user not found"));
            client.setEnabled(false);
            clientUserRepository.save(client);

            auditLogService.log(actorUsername, actor.getRole().name(), "DISABLE_CLIENT", "USERS",
                    "Disabled client account: " + client.getEmail());
        } else {
            StaffUser target = staffUserRepository.findById(targetId)
                    .orElseThrow(() -> new UserNotFoundException("Staff user not found"));

            if (actor.getRole() == Role.SUPER_ADMIN) {
                if (target.getId().equals(actor.getId())) {
                    throw new UnauthorizedActionException("Super Admin cannot disable their own account");
                }
            } else if (actor.getRole() == Role.ADMIN) {
                if (target.getRole() == Role.SUPER_ADMIN || target.getRole() == Role.ADMIN) {
                    throw new UnauthorizedActionException("ADMIN cannot disable SUPER_ADMIN or ADMIN accounts");
                }
            } else {
                throw new UnauthorizedActionException("You are not authorized to disable staff accounts");
            }

            target.setEnabled(false);
            staffUserRepository.save(target);
            eventPublisher.publishEvent(new StaffDisabledEvent(
                    target.getId(),
                    target.getMatricule(),
                    target.getRole()
            ));

            auditLogService.log(actorUsername, actor.getRole().name(), "DISABLE_STAFF", "USERS",
                    "Disabled staff account: " + target.getMatricule());
        }
    }

    @Override
    @Transactional
    public void enableAccount(Long targetId, boolean isClient, String actorUsername) {
        log.info("Actor {} requesting activation of {} user id: {}", actorUsername, isClient ? "Client" : "Staff", targetId);

        StaffUser actor = staffUserRepository.findByMatricule(actorUsername)
                .or(() -> staffUserRepository.findByEmail(actorUsername))
                .orElseThrow(() -> new UserNotFoundException("Actor not found"));

        if (isClient) {
            if (actor.getRole() != Role.SUPER_ADMIN && actor.getRole() != Role.ADMIN) {
                throw new UnauthorizedActionException("You are not authorized to enable client accounts");
            }
            ClientUser client = clientUserRepository.findById(targetId)
                    .orElseThrow(() -> new UserNotFoundException("Client user not found"));
            client.setEnabled(true);
            clientUserRepository.save(client);

            auditLogService.log(actorUsername, actor.getRole().name(), "ENABLE_CLIENT", "USERS",
                    "Enabled client account: " + client.getEmail());
        } else {
            StaffUser target = staffUserRepository.findById(targetId)
                    .orElseThrow(() -> new UserNotFoundException("Staff user not found"));

            if (actor.getRole() == Role.SUPER_ADMIN) {
                // Allowed
            } else if (actor.getRole() == Role.ADMIN) {
                if (target.getRole() == Role.SUPER_ADMIN || target.getRole() == Role.ADMIN) {
                    throw new UnauthorizedActionException("ADMIN cannot enable SUPER_ADMIN or ADMIN accounts");
                }
            } else {
                throw new UnauthorizedActionException("You are not authorized to enable staff accounts");
            }

            target.setEnabled(true);
            staffUserRepository.save(target);
            eventPublisher.publishEvent(new StaffEnabledEvent(
                    target.getId(),
                    target.getMatricule(),
                    target.getRole()
            ));

            auditLogService.log(actorUsername, actor.getRole().name(), "ENABLE_STAFF", "USERS",
                    "Enabled staff account: " + target.getMatricule());
        }
    }

    @Override
    @Transactional
    public void changePassword(String username, boolean isClient, String oldPassword, String newPassword) {
        log.info("Password change request for user: {}", username);

        if (isClient) {
            ClientUser client = clientUserRepository.findByEmail(username)
                    .orElseThrow(() -> new UserNotFoundException("Client user not found"));

            if (!passwordEncoder.matches(oldPassword, client.getPassword())) {
                throw new InvalidCredentialsException("Current password does not match");
            }

            client.setPassword(passwordEncoder.encode(newPassword));
            clientUserRepository.save(client);
            auditLogService.log(username, "CLIENT", "CHANGE_PASSWORD", "AUTH", "Client changed password");
        } else {
            StaffUser staff = staffUserRepository.findByMatricule(username)
                    .or(() -> staffUserRepository.findByEmail(username))
                    .orElseThrow(() -> new UserNotFoundException("Staff user not found"));

            if (!passwordEncoder.matches(oldPassword, staff.getPassword())) {
                throw new InvalidCredentialsException("Current password does not match");
            }

            staff.setPassword(passwordEncoder.encode(newPassword));
            staffUserRepository.save(staff);
            auditLogService.log(username, staff.getRole().name(), "CHANGE_PASSWORD", "AUTH", "Staff changed password");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<StaffResponse> getAllStaff() {
        return staffUserRepository.findAll().stream()
                .map(this::mapToStaffResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientResponse> getAllClients() {
        return clientUserRepository.findAll().stream()
                .map(this::mapToClientResponse)
                .collect(Collectors.toList());
    }

    private synchronized String generateMatricule(Role role) {
        String prefix = switch (role) {
            case SUPER_ADMIN -> "SUP";
            case ADMIN -> "ADM";
            case FLEET_MANAGER -> "FLM";
            case OPERATIONS_MANAGER -> "OPM";
            case DRIVER -> "DRV";
        };

        String maxMatricule = staffUserRepository.findMaxMatriculeByPrefix(prefix).orElse(null);

        int maxId = 0;
        if (maxMatricule != null) {
            try {
                String numPart = maxMatricule.substring(prefix.length() + 1);
                maxId = Integer.parseInt(numPart);
            } catch (Exception e) {
            }
        }

        return String.format("%s-%05d", prefix, maxId + 1);
    }

    private ClientResponse mapToClientResponse(ClientUser client) {
        return ClientResponse.builder()
                .id(client.getId())
                .companyName(client.getCompanyName())
                .responsibleFirstName(client.getResponsibleFirstName())
                .responsibleLastName(client.getResponsibleLastName())
                .email(client.getEmail())
                .enabled(client.getEnabled())
                .createdAt(client.getCreatedAt())
                .updatedAt(client.getUpdatedAt())
                .lastLoginAt(client.getLastLoginAt())
                .build();
    }

    private StaffResponse mapToStaffResponse(StaffUser staff) {
        return StaffResponse.builder()
                .id(staff.getId())
                .matricule(staff.getMatricule())
                .firstName(staff.getFirstName())
                .lastName(staff.getLastName())
                .email(staff.getEmail())
                .role(staff.getRole())
                .createdById(staff.getCreatedById())
                .enabled(staff.getEnabled())
                .createdAt(staff.getCreatedAt())
                .updatedAt(staff.getUpdatedAt())
                .lastLoginAt(staff.getLastLoginAt())
                .build();
    }
}
