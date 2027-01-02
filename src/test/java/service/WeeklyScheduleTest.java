package service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import entity.MealSchedule;
import entity.MedicationSchedule;
import entity.User;
import enums.RoleEnum;
import java.util.List;
import java.util.function.Supplier;
import org.springframework.mock.web.MockHttpServletRequest;
import repository.MealRepository;
import repository.MedicationRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Haftalık öğün ve ilaç takvimleri")
class WeeklyScheduleTest {
    private final MockHttpServletRequest request = new MockHttpServletRequest();
    private final MealRepository food = mock(MealRepository.class);
    private final MedicationRepository drugs = mock(MedicationRepository.class);
    private final LoginService login = mock(LoginService.class);
    private final MealService meals = new MealService(food, request);
    private final MedicationService medications = new MedicationService(drugs, login, request);
    private final MedicationPlanService plan = new MedicationPlanService(drugs, request);
    private final User patient = new User();
    private final MealSchedule meal = new MealSchedule();
    private final MedicationSchedule pill = new MedicationSchedule();

    WeeklyScheduleTest() {
        patient.setId(42L);
        patient.setRole(RoleEnum.PATIENT);
        request.getSession().setAttribute("user", patient);
        when(login.getLoggedInUser()).thenReturn(patient);
    }

    private void assertDay(String day, Supplier<List<MedicationSchedule>> read) {
        var other = new MedicationSchedule();
        other.setDay("Pazartesi");
        var second = new MedicationSchedule();
        second.setDay(day);
        pill.setDay(day.toUpperCase(java.util.Locale.forLanguageTag("tr")));
        plan.setMedicationList(List.of(pill, other, second));
        assertEquals(List.of(pill, second), read.get());
    }

    @DisplayName("Pazartesi öğünleri seçili hastanın kimliğiyle sorgulanır")
    @Test
    void mealsOnMonday() {
        meals.setSelectedPatient(patient);
        when(food.getDailyMeals(42L, "Pazartesi")).thenReturn(List.of(meal));

        assertEquals(List.of(meal), meals.getMondayMeals());
    }

    @DisplayName("Pazartesi ilaçları oturumdaki hastanın takviminden alınır")
    @Test
    void medicationsOnMonday() {
        when(drugs.getDailyMedications(42L, "Pazartesi")).thenReturn(List.of(pill));

        assertEquals(List.of(pill), medications.getMondayMedications());
    }

    @DisplayName("Salı öğünleri seçili hastanın kimliğiyle sorgulanır")
    @Test
    void mealsOnTuesday() {
        meals.setSelectedPatient(patient);
        when(food.getDailyMeals(42L, "Salı")).thenReturn(List.of(meal));

        assertEquals(List.of(meal), meals.getTuesdayMeals());
    }

    @DisplayName("Salı ilaçları oturumdaki hastanın takviminden alınır")
    @Test
    void medicationsOnTuesday() {
        when(drugs.getDailyMedications(42L, "Salı")).thenReturn(List.of(pill));

        assertEquals(List.of(pill), medications.getTuesdayMedications());
    }

    @DisplayName("Salı planı diğer günleri ayıklar ve iki kaydın sırasını korur")
    @Test
    void planOnTuesday() {
        assertDay("Salı", plan::getTuesdayMedications);
    }

    @DisplayName("Çarşamba öğünleri seçili hastanın kimliğiyle sorgulanır")
    @Test
    void mealsOnWednesday() {
        meals.setSelectedPatient(patient);
        when(food.getDailyMeals(42L, "Çarşamba")).thenReturn(List.of(meal));

        assertEquals(List.of(meal), meals.getWednesdayMeals());
    }

    @DisplayName("Çarşamba ilaçları oturumdaki hastanın takviminden alınır")
    @Test
    void medicationsOnWednesday() {
        when(drugs.getDailyMedications(42L, "Çarşamba")).thenReturn(List.of(pill));

        assertEquals(List.of(pill), medications.getWednesdayMedications());
    }

    @DisplayName("Çarşamba planı diğer günleri ayıklar ve iki kaydın sırasını korur")
    @Test
    void planOnWednesday() {
        assertDay("Çarşamba", plan::getWednesdayMedications);
    }

    @DisplayName("Perşembe öğünleri seçili hastanın kimliğiyle sorgulanır")
    @Test
    void mealsOnThursday() {
        meals.setSelectedPatient(patient);
        when(food.getDailyMeals(42L, "Perşembe")).thenReturn(List.of(meal));

        assertEquals(List.of(meal), meals.getThursdayMeals());
    }

    @DisplayName("Perşembe ilaçları oturumdaki hastanın takviminden alınır")
    @Test
    void medicationsOnThursday() {
        when(drugs.getDailyMedications(42L, "Perşembe")).thenReturn(List.of(pill));

        assertEquals(List.of(pill), medications.getThursdayMedications());
    }

    @DisplayName("Perşembe planı diğer günleri ayıklar ve iki kaydın sırasını korur")
    @Test
    void planOnThursday() {
        assertDay("Perşembe", plan::getThursdayMedications);
    }

    @DisplayName("Cuma ilaçları oturumdaki hastanın takviminden alınır")
    @Test
    void medicationsOnFriday() {
        when(drugs.getDailyMedications(42L, "Cuma")).thenReturn(List.of(pill));

        assertEquals(List.of(pill), medications.getFridayMedications());
    }

    @DisplayName("Cuma planı diğer günleri ayıklar ve iki kaydın sırasını korur")
    @Test
    void planOnFriday() {
        assertDay("Cuma", plan::getFridayMedications);
    }

    @DisplayName("Cumartesi öğünleri seçili hastanın kimliğiyle sorgulanır")
    @Test
    void mealsOnSaturday() {
        meals.setSelectedPatient(patient);
        when(food.getDailyMeals(42L, "Cumartesi")).thenReturn(List.of(meal));

        assertEquals(List.of(meal), meals.getSaturdayMeals());
    }

    @DisplayName("Cumartesi ilaçları oturumdaki hastanın takviminden alınır")
    @Test
    void medicationsOnSaturday() {
        when(drugs.getDailyMedications(42L, "Cumartesi")).thenReturn(List.of(pill));

        assertEquals(List.of(pill), medications.getSaturdayMedications());
    }

    @DisplayName("Cumartesi planı diğer günleri ayıklar ve iki kaydın sırasını korur")
    @Test
    void planOnSaturday() {
        assertDay("Cumartesi", plan::getSaturdayMedications);
    }

    @DisplayName("Pazar öğünleri seçili hastanın kimliğiyle sorgulanır")
    @Test
    void mealsOnSunday() {
        meals.setSelectedPatient(patient);
        when(food.getDailyMeals(42L, "Pazar")).thenReturn(List.of(meal));

        assertEquals(List.of(meal), meals.getSundayMeals());
    }

    @DisplayName("Pazar ilaçları oturumdaki hastanın takviminden alınır")
    @Test
    void medicationsOnSunday() {
        when(drugs.getDailyMedications(42L, "Pazar")).thenReturn(List.of(pill));

        assertEquals(List.of(pill), medications.getSundayMedications());
    }

    @DisplayName("Pazar planı diğer günleri ayıklar ve iki kaydın sırasını korur")
    @Test
    void planOnSunday() {
        assertDay("Pazar", plan::getSundayMedications);
    }

    @DisplayName("Her gün alınan ilaçlar ayrı sorgulanır")
    @Test
    void recurring() {
        when(drugs.getDailyMedications(42L, "Her Gün")).thenReturn(List.of(pill));
        assertEquals(List.of(pill), medications.getDailyRecurringMedications());
    }

    @DisplayName("Plan başlatılırken önceden seçilen hasta oturumdaki hastadan önceliklidir")
    @Test
    void selectedPatientWins() {
        User other = new User();
        other.setId(9L);
        plan.setSelectedPatient(other);
        when(drugs.getAllPatientMedications(9L)).thenReturn(List.of(pill));

        plan.init();

        assertEquals(List.of(pill), plan.getMedicationList());
        verify(drugs, never()).getAllPatientMedications(42L);
    }

    @DisplayName("Hasta değişince önceki hastanın ilaçları listeden çıkar")
    @Test
    void switchPatients() {
        when(drugs.getAllPatientMedications(42L)).thenReturn(List.of(pill));
        plan.loadPatient(patient);
        assertEquals(List.of(pill), plan.getMedicationList());
        User other = new User();
        other.setId(9L);
        plan.loadPatient(other);
        assertTrue(plan.getMedicationList().isEmpty());
    }
}
