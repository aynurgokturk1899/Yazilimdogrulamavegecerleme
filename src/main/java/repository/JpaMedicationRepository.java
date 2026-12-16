package repository;

import entity.MedicationSchedule;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
import java.util.List;

@Repository
@Transactional
public class JpaMedicationRepository extends AbstractRepository<MedicationSchedule> implements MedicationRepository {

    public JpaMedicationRepository(EntityManager entityManager) {
        super(MedicationSchedule.class, entityManager);
    }

    @Override
    protected EntityManager getEntityManager() {
        return super.getEntityManager();
    }

    @Override
    public void addMedication(MedicationSchedule medication) { create(medication); }

    @Override
    public void deleteMedication(Long medicationId) {
        MedicationSchedule i = find(medicationId);
        if (i != null) remove(i);
    }

    @Override
    public void updateMedication(MedicationSchedule medication) { edit(medication); }

    @Override
    public List<MedicationSchedule> findByPatientId(Integer patientId) {
        return getEntityManager().createQuery("SELECT i FROM MedicationSchedule i WHERE i.patient.id = :hId", MedicationSchedule.class)
                .setParameter("hId", patientId.longValue()).getResultList();
    }

    @Override
    public List<MedicationSchedule> getAllPatientMedications(Long patientId) {
        return getEntityManager().createQuery("SELECT i FROM MedicationSchedule i WHERE i.patient.id = :hId", MedicationSchedule.class)
                .setParameter("hId", patientId).getResultList();
    }

    @Override
    public List<MedicationSchedule> getDailyMedications(Long patientId, String day) {
        return getEntityManager().createQuery("SELECT i FROM MedicationSchedule i WHERE i.patient.id = :hId AND i.day = :day", MedicationSchedule.class)
                .setParameter("hId", patientId).setParameter("day", day).getResultList();
    }
}
