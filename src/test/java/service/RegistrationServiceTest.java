package service;

import entity.User;
import enums.RoleEnum;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import repository.UserRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Kullanıcı kaydı ve uzman seçimi")
class RegistrationServiceTest {
    private final UserRepository repository = mock(UserRepository.class);
    private final MockHttpServletRequest request = new MockHttpServletRequest();
    private final RegistrationService service = new RegistrationService(repository, request);

    @DisplayName("Kayıtlı kullanıcı adı, TC No veya telefon varsa hata gösterir ve kayıt oluşturmaz")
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

    @DisplayName("Kullanıcı kontrolü hata verirse kayıt işlemine devam etmez")
    @Test
    void lookupFailurePreventsRegistration() {
        service.getNewUser().setUsername("demo");
        var error = new IllegalStateException("Kullanıcı sorgulanamadı");
        when(repository.userExists(eq("demo"), any(), any())).thenThrow(error);

        assertSame(error, assertThrows(IllegalStateException.class, service::register));
        verify(repository, never()).create(any());
        verify(repository, never()).createConnection(any(), any());
    }

    @DisplayName("Hasta kaydedilemezse seçilen uzmanlarla bağlantı kurmaz")
    @Test
    void failedPatientCreationPreventsConnections() {
        service.init();
        service.setSelectedDoctorId(2L);
        service.setSelectedDietitianId(3L);
        var error = new IllegalStateException("Hasta kaydedilemedi");
        doThrow(error).when(repository).create(service.getNewUser());

        assertSame(error, assertThrows(IllegalStateException.class, service::register));
        verify(repository, never()).createConnection(any(), any());
    }

    @DisplayName("Doktor ID sıfırsa ve diyetisyen ID negatifse hastayı bağlantısız kaydeder")
    @Test
    void invalidSpecialistIdsAreIgnored() {
        service.init();
        service.setSelectedDoctorId(0L);
        service.setSelectedDietitianId(-1L);

        assertEquals("login", service.register());
        verify(repository).create(service.getNewUser());
        verify(repository, never()).createConnection(any(), any());
    }

    @DisplayName("Yeni hastayı seçilen doktor ve diyetisyene bağlar")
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

    @DisplayName("Doktor kaydedilirken hasta için yapılan uzman seçimleri dikkate alınmaz")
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


    @DisplayName("Uzman seçmeyen hastayı bağlantı oluşturmadan kaydeder")
    @Test
    void patientCanRegisterWithoutSelectingSpecialists() {
        service.init();

        assertEquals("login", service.register());

        verify(repository).create(service.getNewUser());
        verify(repository, never()).createConnection(any(), any());
    }
}
