package service;

import entity.*;
import enums.RoleEnum;
import repository.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Proxy;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Plan asistanı sorguları")
class PlanAssistantTest {

    final User user = new User();
    final LocalDate monday = LocalDate.of(2026,12,14);

    PlanAssistantTest() {
        user.setId(42L);
        user.setRole(RoleEnum.PATIENT);
    }

    @DisplayName("Doktor ve oturumsuz kullanıcı plan sorguladığında giriş uyarısı alır")
    @Test
    void access() {
        PlanAssistant bot = new PlanAssistant(null, null);
        user.setRole(RoleEnum.DOCTOR);
        assertTrue(bot.lookup(user,"planım", monday).contains("giriş"));
        assertTrue(bot.lookup(null,"planım", monday).contains("giriş"));
    }

    @DisplayName("Bugünün öğünleri farklı ifadelerle sorulduğunda aynı hasta ve gün sorgulanır")
    @Test
    void meals() {
        MealRepository meals = (MealRepository) Proxy.newProxyInstance(getClass().getClassLoader(),
            new Class[]{MealRepository.class}, (p,m,args) -> {
                assertArrayEquals(new Object[]{42L,"Pazartesi"},args);
                return List.of();
            });
        PlanAssistant bot = new PlanAssistant(meals, null);
        assertTrue(bot.lookup(user,"Bugün ne yiyeceğim?",monday).contains("Öğünler"));
        assertTrue(bot.lookup(user,"Bugünkü öğünlerim",monday).contains("Öğünler"));
    }

    @DisplayName("İlaçlar sorgulanan güne ve başlangıç ile bitiş tarihlerine göre gösterilir")
    @Test
    void medicationDates() {
        MedicationSchedule daily = new MedicationSchedule();
        daily.setDay("Her Gün");
        daily.setMedicationName("Daily");
        daily.setEndDate(Date.valueOf(monday));
        MedicationSchedule weekly = new MedicationSchedule();
        weekly.setDay("Salı");
        weekly.setMedicationName("Weekly");
        weekly.setStartDate(Date.valueOf(monday.plusDays(1)));
        MedicationRepository medications = (MedicationRepository) Proxy.newProxyInstance(getClass().getClassLoader(),
            new Class[]{MedicationRepository.class}, (p,m,args) -> {
                assertEquals(42L,args[0]);
                return List.of(daily,weekly);
            });
        PlanAssistant bot = new PlanAssistant(null, medications);
        String today = bot.lookup(user,"Bugünkü ilaçlarım",monday);
        String tomorrow = bot.lookup(user,"Yarın hangi ilaçlarım var?",monday);
        assertTrue(today.contains("Daily") && !today.contains("Weekly"));
        assertTrue(tomorrow.contains("Weekly") && !tomorrow.contains("Daily"));
        assertFalse(bot.lookup(user,"İlaçlarım",monday.minusDays(6)).contains("Weekly"));
    }

    @DisplayName("Asistan 200 karakterlik soruyu kabul eder ve 201 karakterlik soruyu reddeder")
    @Test
    void acceptsExactlyTwoHundredCharactersButRejectsOneMore() {
        PlanAssistant bot = new PlanAssistant(null, null);
        String question = "x".repeat(200);

        assertTrue(bot.lookup(user, question, monday).contains("Örneğin"));
        assertTrue(bot.lookup(user, question + "x", monday).contains("1–200"));
    }
}
