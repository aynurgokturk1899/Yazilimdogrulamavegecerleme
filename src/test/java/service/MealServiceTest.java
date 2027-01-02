package service;

import entity.User;
import enums.RoleEnum;
import entity.MealSchedule;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import repository.MealRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Öğün planı yönetimi")
class MealServiceTest {
    private final MealRepository repository = mock(MealRepository.class);
    private final MockHttpServletRequest request = new MockHttpServletRequest();
    private final MealService service = new MealService(repository, request);

    private final User user = new User();

    @org.junit.jupiter.api.BeforeEach
    void signIn() {
        user.setId(7L);
        request.getSession().setAttribute("user", user);
    }

    @DisplayName("Yemek kaydedildiğinde hasta ve diyetisyen ile ilişkilendirilir ve form sıfırlanır")
    @Test
    void saveLinksMealToPatientAndDietitianAndResetsForm() {
        user.setRole(RoleEnum.DIETITIAN);
        User patient = new User();
        patient.setId(9L);
        service.setSelectedPatient(patient);
        MealSchedule meal = service.getNewMeal();
        when(repository.getAllPatientMeals(9L)).thenReturn(List.of(meal));

        service.save();
        verify(repository).addMeal(same(meal));
        assertSame(patient, meal.getPatient());
        assertSame(user, meal.getDietitian());
        assertSame(meal, service.getMealList().get(0));
        assertNotSame(meal, service.getNewMeal());
    }

    @DisplayName("Hasta seçilmeden yemek kaydedilemez")
    @Test
    void noPatientMeansNoWrite() {
        service.save();
        verifyNoInteractions(repository);
    }

    @DisplayName("Cuma öğünleri sorgulanırken seçilen hastaya öncelik verilir")
    @Test
    void selectedPatientTakesPriorityOverSignedInUser() {
        User patient = new User();
        patient.setId(9L);
        service.setSelectedPatient(patient);
        MealSchedule meal = new MealSchedule();
        when(repository.getDailyMeals(9L, "Cuma")).thenReturn(List.of(meal));

        assertSame(meal, service.getFridayMeals().get(0));
    }

    @DisplayName("Hasta seçilmediğinde oturum açan hasta kendi öğünlerini görür")
    @Test
    void signedInPatientGetsOwnMealsWhenNoPatientIsSelected() {
        user.setRole(RoleEnum.PATIENT);
        MealSchedule meal = new MealSchedule();
        when(repository.getDailyMeals(7L, "Cuma")).thenReturn(List.of(meal));

        assertEquals(List.of(meal), service.getFridayMeals());
    }

    @DisplayName("Hasta seçilmiş olsa bile oturumda kullanıcı yoksa öğün kaydedilmez")
    @Test
    void missingUserPreventsSave() {
        request.getSession().removeAttribute("user");
        User patient = new User();
        patient.setId(9L);
        service.setSelectedPatient(patient);

        service.save();

        verifyNoInteractions(repository);
        assertNull(request.getAttribute("notice"));
    }

    @DisplayName("Öğün güncellendiğinde başarı mesajı gösterilir")
    @Test
    void successfulUpdateShowsNotice() {
        MealSchedule meal = new MealSchedule();

        service.update(meal);

        verify(repository).updateMeal(meal);
        assertEquals("Öğün güncellendi.", request.getAttribute("notice"));
    }

    @DisplayName("Öğün güncellenemezse hata nedeni gösterilir")
    @Test
    void failedUpdateShowsReason() {
        MealSchedule meal = new MealSchedule();
        doThrow(new IllegalStateException("Öğün bulunamadı")).when(repository).updateMeal(meal);

        service.update(meal);

        assertEquals("Güncelleme başarısız: Öğün bulunamadı", request.getAttribute("notice"));
    }

    @DisplayName("Öğün silindikten sonra seçilen hastanın listesi yenilenir")
    @Test
    void deleteRefreshesSelectedPatientMeals() {
        User patient = new User();
        patient.setId(9L);
        service.setSelectedPatient(patient);
        MealSchedule removed = new MealSchedule();
        removed.setId(12L);
        MealSchedule remaining = new MealSchedule();
        service.setMealList(List.of(removed, remaining));
        when(repository.getAllPatientMeals(9L)).thenReturn(List.of(remaining));

        service.delete(removed);

        var order = inOrder(repository);
        order.verify(repository).deleteMeal(12L);
        order.verify(repository).getAllPatientMeals(9L);
        assertEquals(List.of(remaining), service.getMealList());
    }

    @DisplayName("Diyetisyen için bugünün hasta öğünleri sorgulanmaz")
    @Test
    void dietitianHasNoPersonalPatientMealsToday() {
        user.setRole(RoleEnum.DIETITIAN);

        assertTrue(service.getTodayMeals().isEmpty());
        verifyNoInteractions(repository);
    }
}
