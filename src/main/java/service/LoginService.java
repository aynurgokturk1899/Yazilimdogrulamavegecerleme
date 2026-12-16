package service;

import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.RequestScope;

import entity.User;
import enums.RoleEnum;
import repository.UserRepository;

@Service
@RequestScope
public class LoginService {

    private final UserRepository userRepository;
    private final jakarta.servlet.http.HttpServletRequest request;

    public LoginService(UserRepository userRepository, jakarta.servlet.http.HttpServletRequest request) {
        this.userRepository = userRepository;
        this.request = request;
    }


    private String username;
    private String password;
    private String selectedRole;
    private User loggedInUser;

    public String login() {
        User k = userRepository.login(username, password, selectedRole);

        if (k != null) {
            request.getSession();
            request.changeSessionId();
            this.loggedInUser = k;
            // Oturuma kullanıcıyı kaydediyoruz
            request.getSession().setAttribute("user", k);

            RoleEnum userRole = k.getRole();

            if (RoleEnum.PATIENT.equals(userRole)) {
                return "/app/dashboard";
            }
            if (RoleEnum.DOCTOR.equals(userRole)) {
                return "/panel/doctor_dashboard";
            }
            if (RoleEnum.DIETITIAN.equals(userRole)) {
                return "/panel/dietitian_dashboard";
            }
        }

        request.setAttribute("notice", "Giriş başarısız!");
        return null;
    }

    public String logout() {
        request.getSession().invalidate();
        this.loggedInUser = null;
        return "/auth/login";
    }

    // Eğer onay listesini güncellemen gerekiyorsa, bunu ilgili sayfalardaki


    public User getLoggedInUser() {
        if (this.loggedInUser == null) {
            this.loggedInUser = (User) request.getSession().getAttribute("user");
        }
        return loggedInUser;
    }

    public void setLoggedInUser(User loggedInUser) {
        this.loggedInUser = loggedInUser;
    }

    // Getter & Setter metodları...
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getSelectedRole() { return selectedRole; }
    public void setSelectedRole(String selectedRole) { this.selectedRole = selectedRole; }
}
