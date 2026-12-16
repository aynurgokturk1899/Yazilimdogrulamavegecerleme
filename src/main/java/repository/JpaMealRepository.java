package repository;

import entity.MealSchedule;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
import java.util.List;

@Repository
@Transactional
public class JpaMealRepository extends AbstractRepository<MealSchedule> implements MealRepository {

    @Override
    protected EntityManager getEntityManager() {
        return super.getEntityManager();
    }

    public JpaMealRepository(EntityManager entityManager) {
        super(MealSchedule.class, entityManager);
    }

    @Override
    public void addMeal(MealSchedule meal) {
        create(meal);
    }

    @Override
    public void deleteMeal(Long mealId) {
        MealSchedule y = find(mealId);
        if (y != null) {
            remove(y);
        }
    }

    @Override
    public void updateMeal(MealSchedule meal) {
        edit(meal);
    }

    @Override
    public List<MealSchedule> getAllPatientMeals(Long patientId) {
        return getEntityManager().createQuery(
                        "SELECT y FROM MealSchedule y WHERE y.patient.id = :hId ORDER BY y.id DESC",
                        MealSchedule.class)
                .setParameter("hId", patientId)
                .getResultList();
    }

    @Override
    public List<MealSchedule> getDailyMeals(Long patientId, String day) {
        return getEntityManager().createQuery(
                        "SELECT y FROM MealSchedule y WHERE y.patient.id = :hId AND y.day = :day",
                        MealSchedule.class)
                .setParameter("hId", patientId)
                .setParameter("day", day)
                .getResultList();
    }
}
