package service;

import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.RequestScope;

import entity.User;
import enums.RoleEnum;
import repository.UserRepository;
import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;

@Service
@RequestScope
public class DietitianService {

    private final UserRepository userRepository;
    private final LoginService loginService;
    private final jakarta.servlet.http.HttpServletRequest request;

    public DietitianService(UserRepository userRepository, LoginService loginService, jakarta.servlet.http.HttpServletRequest request) {
        this.userRepository = userRepository;
        this.loginService = loginService;
        this.request = request;
    }

    private List<User> myPatients;
    private List<User> pendingApprovals;
    private int pendingApprovalCount;

    @PostConstruct
    public void init() {
        load();
    }

    public void load() {
        User k = (User) request.getSession().getAttribute("user");

        if (k != null && RoleEnum.DIETITIAN.equals(k.getRole())) {
            myPatients = userRepository.getDoctorPatients(k.getId());
            pendingApprovals = userRepository.getPendingPatients(k.getId());
            pendingApprovalCount = pendingApprovals != null ? pendingApprovals.size() : 0;
        } else {
            myPatients = new ArrayList<>();
            pendingApprovals = new ArrayList<>();
            pendingApprovalCount = 0;
        }
    }

    public void approve(Long patientId) {
        User k = loginService.getLoggedInUser();
        if (k != null && RoleEnum.DIETITIAN.equals(k.getRole())) {
            userRepository.approvePatient(k.getId(), patientId);
            load();
        }
    }

    public List<User> getMyPatients() { return myPatients; }
    public List<User> getPendingApprovals() { return pendingApprovals; }
    public int getPendingApprovalCount() { return pendingApprovalCount; }
}
