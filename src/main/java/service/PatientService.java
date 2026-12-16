package service;

import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.RequestScope;

import entity.*;
import enums.RoleEnum;
import repository.UserRepository;
import jakarta.annotation.PostConstruct;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

@Service
@RequestScope
public class PatientService {

    private final UserRepository userRepository;
    private final LoginService loginService;
    private final jakarta.servlet.http.HttpServletRequest request;

    public PatientService(UserRepository userRepository, LoginService loginService, jakarta.servlet.http.HttpServletRequest request) {
        this.userRepository = userRepository;
        this.loginService = loginService;
        this.request = request;
    }

    private List<MedicationSchedule> dailyMedications;
    private List<MealSchedule> dailyMeals;
    private User assignedDoctor;
    private User assignedDietitian;


    @PostConstruct
    public void init() {
        // Session'dan kullanıcıyı doğrudan al
        User mevcut = (User) request.getSession().getAttribute("user"); // "user" anahtarını loginService'de kullandığın anahtarla değiştir

        if (mevcut != null) {
            Long patientId = mevcut.getId();
            String today = LocalDate.now().getDayOfWeek().getDisplayName(TextStyle.FULL, new Locale("tr", "TR"));

            this.assignedDoctor = userRepository.getAssignedClinician(patientId, RoleEnum.DOCTOR);
            this.assignedDietitian = userRepository.getAssignedClinician(patientId, RoleEnum.DIETITIAN);
            this.dailyMedications = userRepository.getDailyMedications(patientId, today);
            this.dailyMeals = userRepository.getDailyMeals(patientId, today);
        } else {
            System.out.println("DEBUG: Kullanıcı oturumda bulunamadı!");
        }
    }

    public String getTodayName() {
        String[] days = {"Pazar", "Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi"};
        java.util.Calendar cal = java.util.Calendar.getInstance();
        return days[cal.get(java.util.Calendar.DAY_OF_WEEK) - 1];
    }

    public List<MedicationSchedule> getDailyMedications() { return dailyMedications; }
    public List<MealSchedule> getDailyMeals() { return dailyMeals; }
    public User getAssignedDoctor() { return assignedDoctor; }
    public User getAssignedDietitian() { return assignedDietitian; }
}
