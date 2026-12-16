package service;

import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.RequestScope;

import entity.User;
import entity.MealSchedule;
import enums.RoleEnum;
import repository.MealRepository;
import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

@Service
@RequestScope
public class MealService {

    private final MealRepository mealRepository;
    private final jakarta.servlet.http.HttpServletRequest request;

    public MealService(MealRepository mealRepository, jakarta.servlet.http.HttpServletRequest request) {
        this.mealRepository = mealRepository;
        this.request = request;
    }

    private MealSchedule newMeal = new MealSchedule();
    private User selectedPatient;
    private List<MealSchedule> mealList = new ArrayList<>();

    private User getCurrentUser() {
        return (User) request.getSession().getAttribute("user");
    }

    @PostConstruct
    public void init() {
        User k = getCurrentUser();
        if (k != null && RoleEnum.PATIENT.equals(k.getRole())) {
            this.mealList = mealRepository.getAllPatientMeals(k.getId());
        }
    }

    public void prepare(User patient) {
        this.selectedPatient = patient;
        this.mealList = mealRepository.getAllPatientMeals(patient.getId());
    }

    public void save() {
        User dietitian = getCurrentUser();
        if (selectedPatient != null && dietitian != null) {
            newMeal.setPatient(selectedPatient);
            newMeal.setDietitian(dietitian);
            mealRepository.addMeal(newMeal);

            this.mealList = mealRepository.getAllPatientMeals(selectedPatient.getId());
            this.newMeal = new MealSchedule();

            request.setAttribute("notice", "Yemek planı eklendi.");
        }
    }

    public void update(MealSchedule meal) {
        try {
            mealRepository.updateMeal(meal);
            request.setAttribute("notice", "Öğün güncellendi.");
        } catch (Exception e) {
            request.setAttribute("notice", "Güncelleme başarısız: " + e.getMessage());
        }
    }

    public void delete(MealSchedule meal) {
        mealRepository.deleteMeal(meal.getId());
        if (selectedPatient != null) {
            mealList = mealRepository.getAllPatientMeals(selectedPatient.getId());
        }
    }

    public List<MealSchedule> getTodayMeals() {
        User k = getCurrentUser();
        if (k != null && RoleEnum.PATIENT.equals(k.getRole())) {
            return mealRepository.getDailyMeals(k.getId(), getTodayName());
        }
        return new ArrayList<>();
    }

    private List<MealSchedule> getMealsByDay(String day) {
        User k = getCurrentUser();
        Long id = (selectedPatient != null) ? selectedPatient.getId() : (k != null ? k.getId() : null);
        if (id != null) return mealRepository.getDailyMeals(id, day);
        return new ArrayList<>();
    }

    public String getTodayName() {
        String[] days = {"Pazar", "Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi"};
        Calendar cal = Calendar.getInstance();
        return days[cal.get(Calendar.DAY_OF_WEEK) - 1];
    }

    public List<MealSchedule> getMondayMeals()    { return getMealsByDay("Pazartesi"); }
    public List<MealSchedule> getTuesdayMeals()   { return getMealsByDay("Salı"); }
    public List<MealSchedule> getWednesdayMeals() { return getMealsByDay("Çarşamba"); }
    public List<MealSchedule> getThursdayMeals()  { return getMealsByDay("Perşembe"); }
    public List<MealSchedule> getFridayMeals()    { return getMealsByDay("Cuma"); }
    public List<MealSchedule> getSaturdayMeals()  { return getMealsByDay("Cumartesi"); }
    public List<MealSchedule> getSundayMeals()    { return getMealsByDay("Pazar"); }

    public MealSchedule getNewMeal() { return newMeal; }
    public void setNewMeal(MealSchedule newMeal) { this.newMeal = newMeal; }
    public User getSelectedPatient() { return selectedPatient; }
    public void setSelectedPatient(User selectedPatient) { this.selectedPatient = selectedPatient; }
    public List<MealSchedule> getMealList() { return mealList; }
    public void setMealList(List<MealSchedule> mealList) { this.mealList = mealList; }
}
