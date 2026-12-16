package repository;

import entity.MedicationSchedule;
import java.util.List;

public interface MedicationRepository {
    void addMedication(MedicationSchedule medication);
    void deleteMedication(Long medicationId);
    void updateMedication(MedicationSchedule medication);

    List<MedicationSchedule> findByPatientId(Integer patientId);
    List<MedicationSchedule> getAllPatientMedications(Long patientId);
    List<MedicationSchedule> getDailyMedications(Long patientId, String day);
}
