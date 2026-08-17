package com.example.tms.authService;

import com.example.tms.authService.dto.request.*;
import com.example.tms.authService.dto.response.*;
import com.example.tms.authService.entity.ClientUser;
import com.example.tms.authService.entity.StaffUser;
import com.example.tms.authService.enums.Role;
import com.example.tms.authService.exception.*;
import com.example.tms.authService.repository.ClientUserRepository;
import com.example.tms.authService.repository.StaffUserRepository;
import com.example.tms.authService.security.JwtService;
import com.example.tms.authService.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private ClientUserRepository clientUserRepository;

    @Mock
    private StaffUserRepository staffUserRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @Mock
    private com.example.tms.authService.service.AuditLogService auditLogService;

    @InjectMocks
    private AuthServiceImpl authService;

    private ClientUser testClient;
    private StaffUser testSuperAdmin;
    private StaffUser testAdmin;
    private StaffUser testDriver;

    @BeforeEach
    void setUp() {
        testClient = ClientUser.builder()
                .id(1L)
                .companyName("Logistics Corp")
                .responsibleFirstName("John")
                .responsibleLastName("Doe")
                .email("client@test.com")
                .password("encoded_pass")
                .enabled(true)
                .build();

        testSuperAdmin = StaffUser.builder()
                .id(2L)
                .matricule("SUP-00001")
                .firstName("Super")
                .lastName("Admin")
                .email("super@test.com")
                .password("encoded_pass")
                .role(Role.SUPER_ADMIN)
                .enabled(true)
                .build();

        testAdmin = StaffUser.builder()
                .id(3L)
                .matricule("ADM-00001")
                .firstName("Admin")
                .lastName("User")
                .email("admin@test.com")
                .password("encoded_pass")
                .role(Role.ADMIN)
                .enabled(true)
                .build();

        testDriver = StaffUser.builder()
                .id(4L)
                .matricule("DRV-00001")
                .firstName("Driver")
                .lastName("Joe")
                .email("driver@test.com")
                .password("encoded_pass")
                .role(Role.DRIVER)
                .enabled(true)
                .build();
    }

    @Test
    void registerClient_Success() {
        RegisterClientRequest request = RegisterClientRequest.builder()
                .companyName("Logistics Corp")
                .responsibleFirstName("John")
                .responsibleLastName("Doe")
                .email("client@test.com")
                .password("password123")
                .build();

        when(clientUserRepository.existsByEmail(any())).thenReturn(false);
        when(staffUserRepository.existsByEmail(any())).thenReturn(false);
        when(passwordEncoder.encode(any())).thenReturn("encoded_pass");
        when(clientUserRepository.save(any())).thenReturn(testClient);

        ClientResponse response = authService.registerClient(request);

        assertNotNull(response);
        assertEquals("client@test.com", response.getEmail());
        verify(clientUserRepository, times(1)).save(any());
    }

    @Test
    void registerClient_DuplicateEmail_ThrowsException() {
        RegisterClientRequest request = RegisterClientRequest.builder()
                .email("client@test.com")
                .build();

        when(clientUserRepository.existsByEmail(any())).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> authService.registerClient(request));
    }

    @Test
    void loginClient_Success() {
        ClientLoginRequest request = ClientLoginRequest.builder()
                .email("client@test.com")
                .password("password123")
                .build();

        when(clientUserRepository.findByEmail(any())).thenReturn(Optional.of(testClient));
        when(passwordEncoder.matches(any(), any())).thenReturn(true);
        when(jwtService.generateToken(any(), any(), eq("CLIENT"))).thenReturn("jwt_token");

        AuthResponse response = authService.loginClient(request);

        assertNotNull(response);
        assertEquals("jwt_token", response.getToken());
        assertEquals("CLIENT", response.getRole());
    }

    @Test
    void loginClient_DisabledAccount_ThrowsException() {
        testClient.setEnabled(false);
        ClientLoginRequest request = ClientLoginRequest.builder()
                .email("client@test.com")
                .password("password123")
                .build();

        when(clientUserRepository.findByEmail(any())).thenReturn(Optional.of(testClient));

        assertThrows(AccountDisabledException.class, () -> authService.loginClient(request));
    }

    @Test
    void createAdmin_Success() {
        CreateAdminRequest request = CreateAdminRequest.builder()
                .firstName("Sub")
                .lastName("Admin")
                .email("subadmin@test.com")
                .password("pass1234")
                .build();

        when(staffUserRepository.findByMatricule("SUP-00001")).thenReturn(Optional.of(testSuperAdmin));
        when(staffUserRepository.existsByEmail(any())).thenReturn(false);
        when(clientUserRepository.existsByEmail(any())).thenReturn(false);
        when(passwordEncoder.encode(any())).thenReturn("encoded_pass");

        StaffUser newAdmin = StaffUser.builder()
                .id(5L)
                .matricule("ADM-00001")
                .firstName("Sub")
                .lastName("Admin")
                .email("subadmin@test.com")
                .role(Role.ADMIN)
                .enabled(true)
                .build();

        when(staffUserRepository.save(any())).thenReturn(newAdmin);

        StaffResponse response = authService.createAdmin(request, "SUP-00001");

        assertNotNull(response);
        assertEquals("ADM-00001", response.getMatricule());
        assertEquals(Role.ADMIN, response.getRole());
    }

    @Test
    void createAdmin_UnauthorizedActor_ThrowsException() {
        CreateAdminRequest request = CreateAdminRequest.builder().build();
        when(staffUserRepository.findByMatricule("DRV-00001")).thenReturn(Optional.of(testDriver));

        assertThrows(UnauthorizedActionException.class, () -> authService.createAdmin(request, "DRV-00001"));
    }

    @Test
    void createStaff_Success() {
        CreateStaffRequest request = CreateStaffRequest.builder()
                .firstName("Driver")
                .lastName("New")
                .email("driver2@test.com")
                .password("pass1234")
                .role(Role.DRIVER)
                .build();

        when(staffUserRepository.findByMatricule("ADM-00001")).thenReturn(Optional.of(testAdmin));
        when(staffUserRepository.existsByEmail(any())).thenReturn(false);
        when(passwordEncoder.encode(any())).thenReturn("encoded_pass");

        StaffUser newDriver = StaffUser.builder()
                .id(6L)
                .matricule("DRV-00001")
                .firstName("Driver")
                .lastName("New")
                .email("driver2@test.com")
                .role(Role.DRIVER)
                .enabled(true)
                .build();

        when(staffUserRepository.save(any())).thenReturn(newDriver);

        StaffResponse response = authService.createStaff(request, "ADM-00001");

        assertNotNull(response);
        assertEquals("DRV-00001", response.getMatricule());
    }

    @Test
    void createStaff_InvalidTargetRole_ThrowsException() {
        CreateStaffRequest request = CreateStaffRequest.builder()
                .role(Role.ADMIN) // Admin trying to create another Admin
                .build();

        when(staffUserRepository.findByMatricule("ADM-00001")).thenReturn(Optional.of(testAdmin));

        assertThrows(UnauthorizedActionException.class, () -> authService.createStaff(request, "ADM-00001"));
    }

    @Test
    void disableAccount_Success() {
        when(staffUserRepository.findByMatricule("SUP-00001")).thenReturn(Optional.of(testSuperAdmin));
        when(staffUserRepository.findById(3L)).thenReturn(Optional.of(testAdmin));

        authService.disableAccount(3L, false, "SUP-00001");

        assertFalse(testAdmin.getEnabled());
        verify(staffUserRepository, times(1)).save(testAdmin);
    }

    @Test
    void changePassword_Success() {
        when(staffUserRepository.findByMatricule("DRV-00001")).thenReturn(Optional.of(testDriver));
        when(passwordEncoder.matches("oldPass", "encoded_pass")).thenReturn(true);
        when(passwordEncoder.encode("newPass")).thenReturn("encoded_new_pass");

        authService.changePassword("DRV-00001", false, "oldPass", "newPass");

        assertEquals("encoded_new_pass", testDriver.getPassword());
        verify(staffUserRepository, times(1)).save(testDriver);
    }
}
