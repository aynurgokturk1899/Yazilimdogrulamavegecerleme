package service;

import entity.User;
import enums.RoleEnum;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import repository.UserRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RegistrationServiceTest {
    private final UserRepository repository = mock(UserRepository.class);
    private final MockHttpServletRequest request = new MockHttpServletRequest();
    private final RegistrationService service = new RegistrationService(repository, request);


    @Test
    void duplicateRegistrationShowsErrorWithoutWriting() {
        User user = service.getNewUser();
        user.setUsername("demo");
        user.setTcNo("test-id");
        user.setPhone("test-phone");
        when(repository.userExists("demo", "test-id", "test-phone")).thenReturn(true);
        assertNull(service.register());
        assertEquals("Kullanıcı adı, TC No veya telefon zaten kayıtlı.", request.getAttribute("notice"));
        verify(repository).userExists("demo", "test-id", "test-phone");
        verifyNoMoreInteractions(repository);
    }

    @Test
    void newPatientConnectsToBothSelectedSpecialists() {
        service.init();
        User patient = service.getNewUser();
        assertEquals(RoleEnum.PATIENT, patient.getRole());
        service.setSelectedDoctorId(2L);
        service.setSelectedDietitianId(3L);
        doAnswer(call -> {
            patient.setId(8L);
            return null;
        }).when(repository).create(patient);

        assertEquals("login", service.register());
        verify(repository).createConnection(8L, 2L);
        verify(repository).createConnection(8L, 3L);
    }

    @Test
    void doctorRegistrationIgnoresPatientSelections() {
        User doctor = service.getNewUser();
        doctor.setRole(RoleEnum.DOCTOR);
        service.setSelectedDoctorId(2L);
        service.setSelectedDietitianId(3L);

        assertEquals("login", service.register());
        verify(repository).create(doctor);
        verify(repository, never()).createConnection(any(), any());
    }

    @Test
    void patientCanRegisterWithoutSelectingSpecialists() {
        service.init();

        assertEquals("login", service.register());

        verify(repository).create(service.getNewUser());
        verify(repository, never()).createConnection(any(), any());
    }
}
