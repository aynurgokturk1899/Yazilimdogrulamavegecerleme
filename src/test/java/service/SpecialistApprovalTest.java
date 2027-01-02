package service;

import java.util.List;
import entity.User;
import enums.RoleEnum;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import repository.UserRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Doktor ve diyetisyen hasta onayları")
class SpecialistApprovalTest {
    private final UserRepository users = mock(UserRepository.class);
    private final MockHttpServletRequest request = new MockHttpServletRequest();
    private final DoctorService doctor = new DoctorService(users, request);
    private final DietitianService dietitian = new DietitianService(users, new LoginService(users, request), request);

    private User pendingPatient(RoleEnum role) {
        User expert = new User();
        expert.setId(2L);
        expert.setRole(role);
        request.getSession().setAttribute("user", expert);
        User patient = new User();
        patient.setId(8L);
        when(users.getPendingPatients(2L)).thenReturn(List.of(patient)).thenReturn(List.of());
        when(users.getDoctorPatients(2L)).thenReturn(List.of()).thenReturn(List.of(patient));
        return patient;
    }

    @DisplayName("Doktor onayından sonra hasta listesi ve bekleyen istek sayısı yenilenir")
    @Test
    void doctorApprovalRefreshesBothLists() {
        User patient = pendingPatient(RoleEnum.DOCTOR);
        doctor.init();
        assertEquals(1, doctor.getPendingApprovalCount());
        doctor.approve(8L);
        verify(users).approvePatient(2L, 8L);
        assertEquals(0, doctor.getPendingApprovalCount());
        assertEquals(List.of(patient), doctor.getMyPatients());
    }

    @DisplayName("Diyetisyen onayından sonra hasta listesi ve bekleyen istek sayısı yenilenir")
    @Test
    void dietitianApprovalRefreshesBothLists() {
        User patient = pendingPatient(RoleEnum.DIETITIAN);
        dietitian.init();
        assertEquals(1, dietitian.getPendingApprovalCount());
        dietitian.approve(8L);
        verify(users).approvePatient(2L, 8L);
        assertEquals(0, dietitian.getPendingApprovalCount());
        assertEquals(List.of(patient), dietitian.getMyPatients());
    }

    @DisplayName("Hasta uzman adına bağlantı isteği onaylayamaz")
    @Test
    void patientCannotApproveConnections() {
        User patient = new User();
        patient.setRole(RoleEnum.PATIENT);
        request.getSession().setAttribute("user", patient);
        doctor.init();
        dietitian.init();
        doctor.approve(8L);
        dietitian.approve(8L);
        assertTrue(doctor.getMyPatients().isEmpty());
        assertTrue(dietitian.getMyPatients().isEmpty());
        verifyNoInteractions(users);
    }
}
