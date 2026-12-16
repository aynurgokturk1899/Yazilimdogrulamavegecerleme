package service;

import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.RequestScope;

import entity.MedicationSchedule;
import entity.User;
import enums.RoleEnum;
import repository.MedicationRepository;
import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;

@Service
@RequestScope
public class MedicationService {

    private final MedicationRepository medicationRepository;
    private final LoginService loginService;
    private final jakarta.servlet.http.HttpServletRequest request;

    public MedicationService(MedicationRepository medicationRepository, LoginService loginService, jakarta.servlet.http.HttpServletRequest request) {
        this.medicationRepository = medicationRepository;
        this.loginService = loginService;
        this.request = request;
    }

    private MedicationSchedule newMedication = new MedicationSchedule();
    private User selectedPatient;
    private List<MedicationSchedule> medicationList = new ArrayList<>();

    @PostConstruct
    public void init() {
        User k = (User) request.getSession().getAttribute("user");
        if (k != null && RoleEnum.PATIENT.equals(k.getRole())) {
            medicationList = medicationRepository.getAllPatientMedications(k.getId());
        }
    }

    // save ve delete metotlarında da artık 'doctor' bilgisi için session'ı kullan
    public void save() {
        User doctor = (User) request.getSession().getAttribute("user");
        if (selectedPatient != null && doctor != null) {
            newMedication.setPatient(selectedPatient);
            newMedication.setDoctor(doctor);
            medicationRepository.addMedication(newMedication);
            medicationList = medicationRepository.getAllPatientMedications(selectedPatient.getId());
            newMedication = new MedicationSchedule();
            request.setAttribute("notice", "İlaç eklendi.");
        }
    }

    public void prepare(User patient) {
        this.selectedPatient = patient;
        this.medicationList = medicationRepository.getAllPatientMedications(patient.getId());
    }



    public void delete(MedicationSchedule medication) {
        medicationRepository.deleteMedication(medication.getId());
        if (selectedPatient != null) {
            medicationList = medicationRepository.getAllPatientMedications(selectedPatient.getId());
        }
    }
    public List<MedicationSchedule> getTodayMedications() {
        User k = loginService.getLoggedInUser();
        if (k != null && RoleEnum.PATIENT.equals(k.getRole())) {
            String today = getTodayName();
            return medicationRepository.getDailyMedications(k.getId(), today);
        }
        return new java.util.ArrayList<>();
    }

    private String getTodayName() {
        String[] days = {"Pazar", "Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi"};
        java.util.Calendar cal = java.util.Calendar.getInstance();
        return days[cal.get(java.util.Calendar.DAY_OF_WEEK) - 1];
    }
    private List<MedicationSchedule> getMedicationsByDay(String day) {
        User k = loginService.getLoggedInUser();
        if (k != null) return medicationRepository.getDailyMedications(k.getId(), day);
        return new java.util.ArrayList<>();
    }

    public List<MedicationSchedule> getMondayMedications()    { return getMedicationsByDay("Pazartesi"); }
    public List<MedicationSchedule> getTuesdayMedications()   { return getMedicationsByDay("Salı"); }
    public List<MedicationSchedule> getWednesdayMedications() { return getMedicationsByDay("Çarşamba"); }
    public List<MedicationSchedule> getThursdayMedications()  { return getMedicationsByDay("Perşembe"); }
    public List<MedicationSchedule> getFridayMedications()    { return getMedicationsByDay("Cuma"); }
    public List<MedicationSchedule> getSaturdayMedications()  { return getMedicationsByDay("Cumartesi"); }
    public List<MedicationSchedule> getSundayMedications()    { return getMedicationsByDay("Pazar"); }
    public List<MedicationSchedule> getDailyRecurringMedications() { return getMedicationsByDay("Her Gün"); }
    public MedicationSchedule getNewMedication() { return newMedication; }
    public void setNewMedication(MedicationSchedule newMedication) { this.newMedication = newMedication; }
    public User getSelectedPatient() { return selectedPatient; }
    public void setSelectedPatient(User selectedPatient) { this.selectedPatient = selectedPatient; }
    public List<MedicationSchedule> getMedicationList() { return medicationList; }
    public void setMedicationList(List<MedicationSchedule> medicationList) { this.medicationList = medicationList; }
}
