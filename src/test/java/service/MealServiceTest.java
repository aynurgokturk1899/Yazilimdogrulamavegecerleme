package service;

import entity.User;
import enums.RoleEnum;
import entity.MealSchedule;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import repository.MealRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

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

    @Test
    void noPatientMeansNoWrite() {
        service.save();
        verifyNoInteractions(repository);
    }

    @Test
    void selectedPatientTakesPriorityOverSignedInUser() {
        User patient = new User();
        patient.setId(9L);
        service.setSelectedPatient(patient);
        MealSchedule meal = new MealSchedule();
        when(repository.getDailyMeals(9L, "Cuma")).thenReturn(List.of(meal));

        assertSame(meal, service.getFridayMeals().get(0));
    }

    @Test
    void signedInPatientGetsOwnMealsWhenNoPatientIsSelected() {
        user.setRole(RoleEnum.PATIENT);
        MealSchedule meal = new MealSchedule();
        when(repository.getDailyMeals(7L, "Cuma")).thenReturn(List.of(meal));

        assertEquals(List.of(meal), service.getFridayMeals());
    }
}
