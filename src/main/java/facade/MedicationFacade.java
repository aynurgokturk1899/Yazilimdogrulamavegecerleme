package facade;

import entity.MedicationSchedule;
import facadeLocal.MedicationFacadeLocal;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import java.util.List;

@Stateless
public class MedicationFacade extends AbstractFacade<MedicationSchedule> implements MedicationFacadeLocal {

    public MedicationFacade() {
        super(MedicationSchedule.class);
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


