package service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import entity.User;
import enums.RoleEnum;
import filter.SessionFilter;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Oturum ve rol yönlendirmeleri")
class SessionFilterTest {
    private final MockHttpServletRequest request = new MockHttpServletRequest();

    private void check(RoleEnum role, String path, String redirect) throws Exception {
        request.setContextPath("/takip");
        request.setServletPath(path);
        if (role != null) {
            User user = new User();
            user.setRole(role);
            request.getSession().setAttribute("user", user);
        }
        var response = new MockHttpServletResponse();
        var chain = new MockFilterChain();
        new SessionFilter().doFilter(request, response, chain);
        if (redirect == null) {
            assertSame(request, chain.getRequest());
            assertNull(response.getRedirectedUrl());
        } else {
            assertNull(chain.getRequest());
            assertEquals("/takip" + redirect, response.getRedirectedUrl());
        }
    }

    @DisplayName("Oturumsuz hasta sayfası isteği girişe gider ve oturum açılmaz")
    @Test
    void guestApp() throws Exception {
        check(null, "/app/dashboard", "/auth/login");
        assertNull(request.getSession(false));
    }

    @DisplayName("Boş oturumla uzman paneline erişim engellenir")
    @Test
    void emptySession() throws Exception {
        request.getSession();
        check(null, "/panel/approval_list", "/auth/login");
    }

    @DisplayName("Hasta uzman sayfasından kendi paneline döner")
    @Test
    void patientPanel() throws Exception {
        check(RoleEnum.PATIENT, "/panel/meal_schedule", "/app/dashboard");
    }

    @DisplayName("Doktor hasta sayfasından doktor paneline döner")
    @Test
    void doctorApp() throws Exception {
        check(RoleEnum.DOCTOR, "/app/dashboard", "/panel/doctor_dashboard");
    }

    @DisplayName("Diyetisyen hasta sayfasından diyetisyen paneline döner")
    @Test
    void dietitianApp() throws Exception {
        check(RoleEnum.DIETITIAN, "/app/messages", "/panel/dietitian_dashboard");
    }

    @DisplayName("Hasta kendi uygulama sayfasında filtreyi geçer")
    @Test
    void patientAllowed() throws Exception {
        check(RoleEnum.PATIENT, "/app/patient_meals", null);
    }

    @DisplayName("Doktor ilaç planı sayfasında filtreyi geçer")
    @Test
    void doctorAllowed() throws Exception {
        check(RoleEnum.DOCTOR, "/panel/medication_schedule", null);
    }

    @DisplayName("Diyetisyen öğün planı sayfasında filtreyi geçer")
    @Test
    void dietitianAllowed() throws Exception {
        check(RoleEnum.DIETITIAN, "/panel/meal_schedule", null);
    }
}
