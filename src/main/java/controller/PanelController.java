package controller;

import entity.User;
import enums.RoleEnum;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import service.*;

@Controller
@RequestMapping("/panel")
public class PanelController {

    private final DoctorService doctorService;
    private final DietitianService dietitianService;
    private final MealService mealService;
    private final MedicationService medicationService;
    private final MedicationPlanService medicationPlanService;

    public PanelController(DoctorService doctorService, DietitianService dietitianService, MealService mealService, MedicationService medicationService, MedicationPlanService medicationPlanService) {
        this.doctorService = doctorService;
        this.dietitianService = dietitianService;
        this.mealService = mealService;
        this.medicationService = medicationService;
        this.medicationPlanService = medicationPlanService;
    }

    private User patient(User clinician, Long id) {
        var patients = clinician.getRole() == RoleEnum.DOCTOR
                ? doctorService.getMyPatients() : dietitianService.getMyPatients();
        return patients.stream().filter(p -> p.getId().equals(id)).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
    }

    private void requireRole(User user, RoleEnum role) {
        if (user.getRole() != role) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    @GetMapping({"/doctor_dashboard", "/dietitian_dashboard", "/diyetisyen_dashboard",
            "/approval_list", "/medication_schedule", "/meal_schedule",
            "/patient_meal_plan", "/patient_medication_plan"})
    public String page(@SessionAttribute User user, @RequestParam(required = false) Long patientId,
                       jakarta.servlet.http.HttpServletRequest request) {
        String page = request.getServletPath().substring("/panel/".length());
        switch (page) {
            case "doctor_dashboard", "medication_schedule", "patient_meal_plan" -> requireRole(user, RoleEnum.DOCTOR);
            case "dietitian_dashboard", "diyetisyen_dashboard", "meal_schedule", "patient_medication_plan" ->
                    requireRole(user, RoleEnum.DIETITIAN);
        }
        if (patientId != null) {
            User selected = patient(user, patientId);
            switch (page) {
                case "meal_schedule", "patient_meal_plan" -> mealService.prepare(selected);
                case "patient_medication_plan" -> medicationPlanService.loadPatient(selected);
                default -> medicationService.prepare(selected);
            }
        }
        return "panel/" + page;
    }

    @PostMapping("/approval_list")
    public String approve(@SessionAttribute User user, @RequestParam Long approve) {
        if (user.getRole() == RoleEnum.DOCTOR) doctorService.approve(approve);
        else dietitianService.approve(approve);
        return "redirect:/panel/approval_list";
    }

    public record Meal(String mealName, String day, String portion) {}

    @PostMapping("/meal_schedule")
    public String meal(@SessionAttribute User user, @RequestParam Long patientId,
                       @RequestParam(required = false) Long remove, @ModelAttribute Meal form) {
        requireRole(user, RoleEnum.DIETITIAN);
        mealService.prepare(patient(user, patientId));
        if (remove != null) {
            mealService.delete(mealService.getMealList().stream().filter(m -> m.getId().equals(remove))
                    .findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
        } else {
            var meal = mealService.getNewMeal();
            meal.setMealName(form.mealName());
            meal.setDay(form.day());
            meal.setPortion(form.portion());
            mealService.save();
        }
        return "redirect:/panel/meal_schedule?patientId=" + patientId;
    }

    public record Medication(String medicationName, String day, String dosage, String period) {}

    @PostMapping({"/medication_schedule", "/doctor_dashboard"})
    public String medication(@SessionAttribute User user, @RequestParam Long patientId,
                             @RequestParam(required = false) Long remove, @ModelAttribute Medication form) {
        requireRole(user, RoleEnum.DOCTOR);
        medicationService.prepare(patient(user, patientId));
        if (remove != null) {
            medicationService.delete(medicationService.getMedicationList().stream()
                    .filter(m -> m.getId().equals(remove)).findFirst()
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
        } else {
            var medication = medicationService.getNewMedication();
            medication.setMedicationName(form.medicationName());
            medication.setDay(form.day());
            medication.setDosage(form.dosage());
            medication.setPeriod(form.period());
            medicationService.save();
        }
        return "redirect:/panel/medication_schedule?patientId=" + patientId;
    }

}
