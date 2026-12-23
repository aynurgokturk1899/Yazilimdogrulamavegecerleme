package service;

import entity.User;
import enums.RoleEnum;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import repository.UserRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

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

    @Test
    void patientOpensDashboard() {
        assertLogin(RoleEnum.PATIENT, "/app/dashboard");
    }

    @Test
    void doctorOpensDoctorPanel() {
        assertLogin(RoleEnum.DOCTOR, "/panel/doctor_dashboard");
    }

    @Test
    void dietitianOpensDietitianPanel() {
        assertLogin(RoleEnum.DIETITIAN, "/panel/dietitian_dashboard");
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

    @Test
    void wrongPasswordShowsError() {
        assertRejected("demo", "wrong-pass");
    }

    @Test
    void unknownUserShowsError() {
        assertRejected("unknown", "test-pass");
    }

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

    @Test
    void successfulLoginChangesExistingSessionId() {
        String originalId = request.getSession().getId();

        assertLogin(RoleEnum.PATIENT, "/app/dashboard");

        assertNotEquals(originalId, request.getSession().getId());
    }
}
