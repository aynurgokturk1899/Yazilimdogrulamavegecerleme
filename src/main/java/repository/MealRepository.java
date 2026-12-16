package repository;

import entity.MealSchedule;

import java.util.List;
public interface MealRepository {
    void addMeal(MealSchedule meal);
    void deleteMeal(Long mealId);
    void updateMeal(MealSchedule meal);
    List<MealSchedule> getAllPatientMeals(Long patientId);
    List<MealSchedule> getDailyMeals(Long patientId, String day);
}
