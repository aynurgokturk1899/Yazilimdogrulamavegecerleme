package service;

import entity.User;
import enums.RoleEnum;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import repository.UserRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Kullanıcı girişi, çıkışı ve oturum yönetimi")
class LoginServiceTest {
    private final UserRepository repository = mock(UserRepository.class);
    private final MockHttpServletRequest request = new MockHttpServletRequest();
    private final LoginService service = new LoginService(repository, request);


    private void credentials(String name, String password, RoleEnum role) {
        service.setUsername(name);
        service.setPassword(password);
        service.setSelectedRole(role.name());
    }

    private void assertLogin(RoleEnum role, String page) {
        User user = new User();
        user.setRole(role);
        credentials("demo", "test-pass", role);
        when(repository.login("demo", "test-pass", role.name())).thenReturn(user);

        assertEquals(page, service.login());
        assertSame(user, request.getSession().getAttribute("user"));
        assertSame(user, service.getLoggedInUser());
    }

    private void assertRejected(String name, String password) {
        credentials(name, password, RoleEnum.PATIENT);
        when(repository.login(name, password, "PATIENT")).thenReturn(null);

        assertNull(service.login());
        verify(repository).login(name, password, "PATIENT");
        assertNull(request.getSession().getAttribute("user"));
        assertNull(service.getLoggedInUser());
        assertEquals("Giriş başarısız!", request.getAttribute("notice"));
    }

    @DisplayName("Başarılı girişte hasta kendi paneline yönlendirilir")
    @Test
    void patientOpensDashboard() {
        assertLogin(RoleEnum.PATIENT, "/app/dashboard");
    }


    @DisplayName("Başarılı girişte doktor kendi paneline yönlendirilir")
    @Test
    void doctorOpensDoctorPanel() {
        assertLogin(RoleEnum.DOCTOR, "/panel/doctor_dashboard");
    }

    @DisplayName("Başarılı girişte diyetisyen kendi paneline yönlendirilir")
    @Test
    void dietitianOpensDietitianPanel() {
        assertLogin(RoleEnum.DIETITIAN, "/panel/dietitian_dashboard");
    }

    @DisplayName("Hasta bilgileriyle doktor rolü seçilirse giriş reddedilir")
    @Test
    void patientCannotSignInAsDoctor() {
        User patient = new User();
        patient.setRole(RoleEnum.PATIENT);
        when(repository.login("demo", "test-pass", "PATIENT")).thenReturn(patient);
        credentials("demo", "test-pass", RoleEnum.DOCTOR);

        assertNull(service.login());
        verify(repository).login("demo", "test-pass", "DOCTOR");
        assertNull(request.getSession().getAttribute("user"));
        assertEquals("Giriş başarısız!", request.getAttribute("notice"));
    }


    @DisplayName("Yanlış şifreyle giriş reddedilir ve hata mesajı gösterilir")
    @Test
    void wrongPasswordShowsError() {
        assertRejected("demo", "wrong-pass");
    }

    @DisplayName("Bilinmeyen kullanıcıyla giriş reddedilir ve hata mesajı gösterilir")
    @Test
    void unknownUserShowsError() {
        assertRejected("unknown", "test-pass");
    }

    @DisplayName("Çıkışta oturum geçersiz kılınır ve servisteki kullanıcı bilgisi temizlenir")
    @Test
    void logoutInvalidatesSessionAndClearsCachedUser() {
        User user = new User();
        var session = (org.springframework.mock.web.MockHttpSession) request.getSession();
        session.setAttribute("user", user);
        assertSame(user, service.getLoggedInUser());

        assertEquals("/auth/login", service.logout());
        assertTrue(session.isInvalid());
        assertNull(service.getLoggedInUser());
    }

    @DisplayName("Başarılı girişte mevcut oturum kimliği değiştirilir")
    @Test
    void successfulLoginChangesExistingSessionId() {
        String originalId = request.getSession().getId();

        assertLogin(RoleEnum.PATIENT, "/app/dashboard");

        assertNotEquals(originalId, request.getSession().getId());
    }
}
