package controller;

import entity.User;
import enums.RoleEnum;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import service.*;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final LoginService loginService;
    private final RegistrationService registrationService;

    public AuthController(LoginService loginService, RegistrationService registrationService) {
        this.loginService = loginService;
        this.registrationService = registrationService;
    }

    @GetMapping("/login")
    public String loginPage() { return "auth/login"; }

    @GetMapping("/register")
    public String registerPage() { return "auth/register"; }

    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password,
                        @RequestParam String selectedRole) {
        loginService.setUsername(username);
        loginService.setPassword(password);
        loginService.setSelectedRole(selectedRole);
        String path = loginService.login();
        return path == null ? loginPage() : "redirect:" + path;
    }

    @PostMapping("/logout")
    public String logout() { return "redirect:" + loginService.logout(); }

    public record Registration(String username, String password, String email, String phone,
            String tcNo, String birthDate, String height, String weight, String hospital,
            RoleEnum role, Long selectedDoctorId, Long selectedDietitianId) {}

    @PostMapping("/register")
    public String register(@ModelAttribute Registration form) {
        User user = registrationService.getNewUser();
        user.setUsername(form.username());
        user.setPassword(form.password());
        user.setEmail(form.email());
        user.setPhone(form.phone());
        user.setTcNo(form.tcNo() == null || form.tcNo().isBlank() ? null : form.tcNo());
        user.setBirthDate(form.birthDate());
        user.setHeight(form.height());
        user.setWeight(form.weight());
        user.setHospital(form.hospital());
        user.setRole(form.role());
        registrationService.setSelectedDoctorId(form.selectedDoctorId());
        registrationService.setSelectedDietitianId(form.selectedDietitianId());
        return registrationService.register() == null ? registerPage() : "redirect:/auth/login";
    }

}
