package service;

import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.RequestScope;

import entity.MedicationSchedule;
import entity.User;
import enums.RoleEnum;
import repository.MedicationRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequestScope
public class MedicationPlanService {

    private final MedicationRepository medicationRepository;
    private final jakarta.servlet.http.HttpServletRequest request;

    public MedicationPlanService(MedicationRepository medicationRepository, jakarta.servlet.http.HttpServletRequest request) {
        this.medicationRepository = medicationRepository;
        this.request = request;
    }

    private User selectedPatient;
    private List<MedicationSchedule> medicationList = new ArrayList<>();

    public void loadPatient(User patient) {
        if (patient != null) {
            this.selectedPatient = patient;
            this.medicationList = medicationRepository.getAllPatientMedications(patient.getId());
        }
    }

    public void init() {
        if (selectedPatient == null) {
            User k = (User) request.getSession().getAttribute("user");
            if (k != null && RoleEnum.PATIENT.equals(k.getRole())) {
                this.selectedPatient = k;
            }
        }

        if (selectedPatient != null) {
            this.medicationList = medicationRepository.getAllPatientMedications(selectedPatient.getId());
        }
    }

    public List<MedicationSchedule> getDailyMedications(String day) {
        if (medicationList == null) {
            return new ArrayList<>();
        }
        return medicationList.stream()
                .filter(i -> i.getDay() != null && day.equalsIgnoreCase(i.getDay()))
                .collect(Collectors.toList());
    }

    public List<MedicationSchedule> getMondayMedications() { return getDailyMedications("Pazartesi"); }
    public List<MedicationSchedule> getTuesdayMedications() { return getDailyMedications("Salı"); }
    public List<MedicationSchedule> getWednesdayMedications() { return getDailyMedications("Çarşamba"); }
    public List<MedicationSchedule> getThursdayMedications() { return getDailyMedications("Perşembe"); }
    public List<MedicationSchedule> getFridayMedications() { return getDailyMedications("Cuma"); }
    public List<MedicationSchedule> getSaturdayMedications() { return getDailyMedications("Cumartesi"); }
    public List<MedicationSchedule> getSundayMedications() { return getDailyMedications("Pazar"); }

    public User getSelectedPatient() { return selectedPatient; }
    public void setSelectedPatient(User selectedPatient) { this.selectedPatient = selectedPatient; }
    public List<MedicationSchedule> getMedicationList() { return medicationList; }
    public void setMedicationList(List<MedicationSchedule> medicationList) { this.medicationList = medicationList; }
}
