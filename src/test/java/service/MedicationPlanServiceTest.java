package service;

import entity.User;
import entity.MedicationSchedule;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import repository.MedicationRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MedicationPlanServiceTest {
    private final MedicationRepository repository = mock(MedicationRepository.class);
    private final MockHttpServletRequest request = new MockHttpServletRequest();
    private final MedicationPlanService service = new MedicationPlanService(repository, request);


    @Test
    void mondayIncludesOnlyMatchingDaysIgnoringCase() {
        MedicationSchedule monday = new MedicationSchedule();
        monday.setDay("pazartesi");
        MedicationSchedule friday = new MedicationSchedule();
        friday.setDay("Cuma");
        service.setMedicationList(List.of(friday, new MedicationSchedule(), monday));

        List<MedicationSchedule> result = service.getMondayMedications();
        assertEquals(1, result.size());
        assertSame(monday, result.get(0));
        assertTrue(service.getSundayMedications().isEmpty());
    }

    @Test
    void missingScheduleProducesEmptyList() {
        service.setMedicationList(null);
        assertTrue(service.getMondayMedications().isEmpty());
    }

    @Test
    void loadingPatientFetchesTheirSchedule() {
        User patient = new User();
        patient.setId(9L);
        MedicationSchedule entry = new MedicationSchedule();
        when(repository.getAllPatientMedications(9L)).thenReturn(List.of(entry));

        service.loadPatient(patient);
        assertSame(patient, service.getSelectedPatient());
        assertSame(entry, service.getMedicationList().get(0));
    }

    @Test
    void initLoadsSignedInPatientsOwnSchedule() {
        User patient = new User();
        patient.setId(12L);
        patient.setRole(enums.RoleEnum.PATIENT);
        request.getSession().setAttribute("user", patient);
        MedicationSchedule entry = new MedicationSchedule();
        when(repository.getAllPatientMedications(12L)).thenReturn(List.of(entry));

        service.init();

        assertSame(patient, service.getSelectedPatient());
        assertEquals(List.of(entry), service.getMedicationList());
    }
}
