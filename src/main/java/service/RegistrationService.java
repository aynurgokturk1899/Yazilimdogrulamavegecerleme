package service;

import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.RequestScope;

import entity.User;
import enums.RoleEnum;
import repository.UserRepository;
import jakarta.annotation.PostConstruct;
import java.util.List;

@Service
@RequestScope
public class RegistrationService {

    private final UserRepository userRepository;
    private final jakarta.servlet.http.HttpServletRequest request;

    public RegistrationService(UserRepository userRepository, jakarta.servlet.http.HttpServletRequest request) {
        this.userRepository = userRepository;
        this.request = request;
    }

    private User newUser = new User();
    private List<User> doctors;
    private List<User> dietitians;
    private Long selectedDoctorId;
    private Long selectedDietitianId;

    @PostConstruct
    public void init() {
        // Bu kısımlar veritabanı sorgusu olduğu için kalmalı
        doctors = userRepository.findByRole(RoleEnum.DOCTOR);
        dietitians = userRepository.findByRole(RoleEnum.DIETITIAN);

        if (newUser.getRole() == null) {
            newUser.setRole(RoleEnum.PATIENT);
        }
    }

    @org.springframework.transaction.annotation.Transactional
    public String register() {
        boolean varMi = userRepository.userExists(
                newUser.getUsername(),
                newUser.getTcNo(),
                newUser.getPhone()
        );

        if (varMi) {
            request.setAttribute("notice", "Kullanıcı adı, TC No veya telefon zaten kayıtlı.");
            return null;
        }

        userRepository.create(newUser);

        if (RoleEnum.PATIENT.equals(newUser.getRole())) {
            if (selectedDoctorId != null && selectedDoctorId > 0) {
                userRepository.createConnection(newUser.getId(), selectedDoctorId);
            }
            if (selectedDietitianId != null && selectedDietitianId > 0) {
                userRepository.createConnection(newUser.getId(), selectedDietitianId);
            }
        }

        return "login";
    }

    public User getNewUser() { return newUser; }
    public void setNewUser(User newUser) { this.newUser = newUser; }
    public List<User> getDoctors() { return doctors; }
    public void setDoctors(List<User> doctors) { this.doctors = doctors; }
    public List<User> getDietitians() { return dietitians; }
    public void setDietitians(List<User> dietitians) { this.dietitians = dietitians; }
    public Long getSelectedDoctorId() { return selectedDoctorId; }
    public void setSelectedDoctorId(Long selectedDoctorId) { this.selectedDoctorId = selectedDoctorId; }
    public Long getSelectedDietitianId() { return selectedDietitianId; }
    public void setSelectedDietitianId(Long selectedDietitianId) { this.selectedDietitianId = selectedDietitianId; }
}
