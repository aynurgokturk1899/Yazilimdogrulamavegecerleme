package service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import entity.MedicationSchedule;
import entity.User;
import enums.RoleEnum;
import java.util.List;
import org.springframework.mock.web.MockHttpServletRequest;
import repository.MedicationRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Doktorun ilaç planı işlemleri")
class MedicationServiceTest {
    private final MedicationRepository repository = mock(MedicationRepository.class);
    private final MockHttpServletRequest request = new MockHttpServletRequest();
    private final LoginService login = mock(LoginService.class);
    private final MedicationService service = new MedicationService(repository, login, request);
    private final User patient = new User();
    private final User doctor = new User();

    MedicationServiceTest() {
        patient.setId(42L);
        patient.setRole(RoleEnum.PATIENT);
        doctor.setRole(RoleEnum.DOCTOR);
        request.getSession().setAttribute("user", doctor);
    }

    @DisplayName("İlaç doktor ve hastaya bağlanır, liste yenilenir ve form temizlenir")
    @Test
    void save() {
        service.setSelectedPatient(patient);
        var entry = service.getNewMedication();
        when(repository.getAllPatientMedications(42L)).thenReturn(List.of(entry));

        service.save();

        verify(repository).addMedication(entry);
        assertSame(patient, entry.getPatient());
        assertSame(doctor, entry.getDoctor());
        assertNotSame(entry, service.getNewMedication());
        assertEquals(List.of(entry), service.getMedicationList());
        assertEquals("İlaç eklendi.", request.getAttribute("notice"));
    }

    @DisplayName("Hasta seçilmeden ilaç kaydedilmez")
    @Test
    void noPatient() {
        service.save();
        verifyNoInteractions(repository);
        assertNull(request.getAttribute("notice"));
    }

    @DisplayName("Oturum kapandıysa seçilmiş hasta için ilaç kaydedilmez")
    @Test
    void loggedOut() {
        service.setSelectedPatient(patient);
        request.getSession().invalidate();
        service.save();
        verifyNoInteractions(repository);
    }

    @DisplayName("İlaç kaydı başarısızsa form korunur ve başarı mesajı çıkmaz")
    @Test
    void failedSave() {
        service.setSelectedPatient(patient);
        var entry = service.getNewMedication();
        doThrow(IllegalStateException.class).when(repository).addMedication(entry);
        assertThrows(IllegalStateException.class, service::save);
        assertSame(entry, service.getNewMedication());
        assertNull(request.getAttribute("notice"));
        verify(repository, never()).getAllPatientMedications(any());
    }

    @DisplayName("Silme sonrasında aynı hastanın kalan ilaçları yüklenir")
    @Test
    void delete() {
        var entry = new MedicationSchedule();
        entry.setId(6L);
        var remaining = new MedicationSchedule();
        when(repository.getAllPatientMedications(42L)).thenReturn(List.of(entry, remaining))
                .thenReturn(List.of(remaining));
        service.prepare(patient);
        assertEquals(2, service.getMedicationList().size());
        service.delete(entry);
        verify(repository).deleteMedication(6L);
        assertEquals(List.of(remaining), service.getMedicationList());
    }

    @DisplayName("Doktorun kendi hesabı için hasta listesi sorgulanmaz")
    @Test
    void doctorInit() {
        service.init();
        when(login.getLoggedInUser()).thenReturn(doctor);
        assertTrue(service.getTodayMedications().isEmpty());
        verifyNoInteractions(repository);
    }

    @DisplayName("Hasta oturumu açıldığında ilaç geçmişi yüklenir")
    @Test
    void patientInit() {
        request.getSession().setAttribute("user", patient);
        var entry = new MedicationSchedule();
        when(repository.getAllPatientMedications(42L)).thenReturn(List.of(entry));
        service.init();
        assertEquals(List.of(entry), service.getMedicationList());
    }

    @DisplayName("Oturumsuz kullanıcının haftalık ilaçları sorgulanmaz")
    @Test
    void anonymous() {
        request.getSession().invalidate();
        assertTrue(service.getTuesdayMedications().isEmpty());
        assertTrue(service.getDailyRecurringMedications().isEmpty());
        verifyNoInteractions(repository);
    }
}
