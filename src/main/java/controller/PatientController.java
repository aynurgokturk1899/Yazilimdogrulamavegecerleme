package controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import service.*;

@Controller
@RequestMapping("/app")
public class PatientController {

    private final ProfileService profileService;
    private final PlanAssistant planAssistant;

    public PatientController(ProfileService profileService, PlanAssistant planAssistant) {
        this.profileService = profileService;
        this.planAssistant = planAssistant;
    }

    @GetMapping({"/dashboard", "/patient_meals", "/patient_medications", "/game_room", "/ai_assistant"})
    public String page(jakarta.servlet.http.HttpServletRequest request) {
        return request.getServletPath().substring(1);
    }

    @PostMapping("/ai_assistant")
    public String ask(@SessionAttribute entity.User user, org.springframework.ui.Model model,
                      @RequestParam(defaultValue = "") String question,
                      @RequestParam(required = false) String preset) {
        String input = preset == null ? question : preset;
        model.addAttribute("question", input);
        model.addAttribute("answer", planAssistant.ask(user, input));
        return "app/ai_assistant";
    }

    public record Profile(String height, String weight, String phone, String email,
                          String gender, String newPassword, String healthInfo) {}

    @PostMapping("/dashboard")
    public String update(@ModelAttribute Profile form) {
        profileService.setHeight(form.height());
        profileService.setWeight(form.weight());
        profileService.setPhone(form.phone());
        profileService.setEmail(form.email());
        profileService.setGender(form.gender());
        profileService.setNewPassword(form.newPassword());
        profileService.setHealthInfo(form.healthInfo());
        profileService.update();
        return "redirect:/app/dashboard";
    }

}
