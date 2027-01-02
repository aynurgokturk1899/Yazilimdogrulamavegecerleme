package service;

import entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import repository.UserRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Kullanıcı profili güncelleme")
class ProfileServiceTest {
    private final UserRepository users = mock(UserRepository.class);
    private final MockHttpServletRequest request = new MockHttpServletRequest();
    private final ProfileService profile = new ProfileService(users, request);

    @DisplayName("Oturum açılmadan profil güncellenemez")
    @Test
    void anonymousUpdateDoesNotWrite() {
        profile.init();
        assertNull(profile.update());
        verifyNoInteractions(users);
    }

    @DisplayName("İletişim bilgileri güncellenirken yalnızca boşluk girilen şifre değişmez")
    @Test
    void refreshesContactDetailsWithoutReplacingPasswordWithSpaces() {
        User user = new User();
        user.setId(7L);
        user.setPassword("old");
        request.getSession().setAttribute("user", user);
        User current = new User();
        current.setEmail("fresh@example.org");
        when(users.find(7L)).thenReturn(current, user);
        profile.init();
        assertEquals("fresh@example.org", profile.getEmail());
        profile.setPhone("05000000001");
        profile.setNewPassword("   ");

        profile.update();

        verify(users).edit(user);
        assertEquals("05000000001", user.getPhone());
        assertEquals("old", user.getPassword());
        assertEquals("Profiliniz güncellendi.", request.getAttribute("notice"));
        assertSame(user, request.getSession().getAttribute("user"));
    }

    @DisplayName("Yeni şifrenin başındaki ve sonundaki boşluklar silinir ve form alanı temizlenir")
    @Test
    void newPasswordIsTrimmedAndClearedFromForm() {
        User user = new User();
        user.setId(8L);
        request.getSession().setAttribute("user", user);
        when(users.find(8L)).thenReturn(user);
        profile.setNewPassword("  updated  ");
        profile.update();
        verify(users).edit(user);
        assertEquals("updated", user.getPassword());
        assertEquals("", profile.getNewPassword());
    }
}
