package service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import entity.User;
import enums.RoleEnum;
import java.util.List;
import org.springframework.mock.web.MockHttpServletRequest;
import repository.UserRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Kayıt sırasında uzman seçimi ve rol kuralları")
class RegistrationSelectionsTest {
    private final UserRepository users = mock(UserRepository.class);
    private final RegistrationService service = new RegistrationService(users, new MockHttpServletRequest());

    private void registerWithSingleConnection(Long doctor, Long dietitian, long expected) {
        service.init();
        service.setSelectedDoctorId(doctor);
        service.setSelectedDietitianId(dietitian);
        User patient = service.getNewUser();
        doAnswer(call -> {
            patient.setId(8L);
            return null;
        }).when(users).create(patient);

        assertEquals("login", service.register());
        verify(users).createConnection(8L, expected);
        verify(users, times(1)).createConnection(any(), any());
    }

    @DisplayName("Yalnız doktor seçilirse tek doktor bağlantısı kurulur")
    @Test
    void doctorOnly() {
        registerWithSingleConnection(1L, null, 1L);
    }

    @DisplayName("Yalnız diyetisyen seçilirse tek diyetisyen bağlantısı kurulur")
    @Test
    void dietitianOnly() {
        registerWithSingleConnection(null, 1L, 1L);
    }

    @DisplayName("Negatif doktor kimliği geçerli diyetisyen seçimini engellemez")
    @Test
    void negativeDoctor() {
        registerWithSingleConnection(-2L, 3L, 3L);
    }

    @DisplayName("Sıfır diyetisyen kimliği geçerli doktor seçimini engellemez")
    @Test
    void zeroDietitian() {
        registerWithSingleConnection(2L, 0L, 2L);
    }

    @DisplayName("Diyetisyen hesabı uzman seçimleriyle ilişkilendirilmez")
    @Test
    void dietitianRole() {
        service.getNewUser().setRole(RoleEnum.DIETITIAN);
        service.setSelectedDoctorId(2L);
        service.setSelectedDietitianId(3L);
        assertEquals("login", service.register());
        verify(users).create(service.getNewUser());
        verify(users, never()).createConnection(any(), any());
    }

    @DisplayName("Başlangıç işlemi önceden seçilmiş doktor rolünü korur")
    @Test
    void preserveRole() {
        service.getNewUser().setRole(RoleEnum.DOCTOR);
        service.init();
        assertEquals(RoleEnum.DOCTOR, service.getNewUser().getRole());
    }

    @DisplayName("Kayıt formundaki uzman listeleri role göre ayrılır")
    @Test
    void loadLists() {
        User doctor = new User();
        User dietitian = new User();
        when(users.findByRole(RoleEnum.DOCTOR)).thenReturn(List.of(doctor));
        when(users.findByRole(RoleEnum.DIETITIAN)).thenReturn(List.of(dietitian));
        service.init();
        assertEquals(List.of(doctor), service.getDoctors());
        assertEquals(List.of(dietitian), service.getDietitians());
    }

    @DisplayName("Doktor bağlantısı hata verirse diyetisyen bağlantısına geçilmez")
    @Test
    void firstConnectionFails() {
        service.init();
        service.getNewUser().setId(8L);
        service.setSelectedDoctorId(2L);
        service.setSelectedDietitianId(3L);
        doThrow(IllegalStateException.class).when(users).createConnection(8L, 2L);
        assertThrows(IllegalStateException.class, service::register);
        verify(users, never()).createConnection(8L, 3L);
    }
}
