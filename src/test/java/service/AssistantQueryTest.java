package service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import entity.User;
import entity.MealSchedule;
import entity.MedicationSchedule;
import enums.RoleEnum;
import java.time.LocalDate;
import java.util.List;
import repository.MealRepository;
import repository.MedicationRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Plan asistanında dil, tarih ve erişim kuralları")
class AssistantQueryTest {
    private final MealRepository meals = mock(MealRepository.class);
    private final MedicationRepository drugs = mock(MedicationRepository.class);
    private final PlanAssistant bot = new PlanAssistant(meals, drugs);
    private final LocalDate monday = LocalDate.of(2026, 12, 14);
    private final User user = new User();

    AssistantQueryTest() {
        user.setId(42L);
        user.setRole(RoleEnum.PATIENT);
    }

    private void reject(String question, String prefix) {
        assertTrue(bot.lookup(user, question, monday).startsWith(prefix));
        verifyNoInteractions(meals, drugs);
    }

    @DisplayName("Kimliği eksik hastanın planı okunmaz")
    @Test
    void missingId() {
        user.setId(null);
        reject("planım", "Hasta hesabınızla");
    }

    @DisplayName("Diyetisyen hasta asistanını kullanamaz")
    @Test
    void dietitian() {
        user.setRole(RoleEnum.DIETITIAN);
        reject("menü", "Hasta hesabınızla");
    }

    @DisplayName("Rolü olmayan kullanıcıya plan gösterilmez")
    @Test
    void unknownRole() {
        user.setRole(null);
        reject("ilaç", "Hasta hesabınızla");
    }

    @DisplayName("Soru gönderilmezse uzunluk uyarısı verilir")
    @Test
    void absent() {
        reject(null, "Lütfen 1–200");
    }

    @DisplayName("Sadece boşluk ve sekme içeren soru reddedilir")
    @Test
    void blank() {
        reject(" \t ", "Lütfen 1–200");
    }

    @DisplayName("Tek karakter uzunluk sınırını geçer ve örnek sorulara yönlendirir")
    @Test
    void single() {
        reject("x", "Örneğin");
    }

    @DisplayName("Bugün ve yarın birlikte istenirse tek gün seçimi istenir")
    @Test
    void mixedDays() {
        reject("Yarın ve bugün planım", "Tek bir gün");
    }

    @DisplayName("Sayısal tarih ile sorgu reddedilir")
    @Test
    void numeric() {
        reject("12 Ocak menü", "Tek bir gün");
    }

    @DisplayName("Geçmiş gün sorgusunda kayıt okunmaz")
    @Test
    void past() {
        reject("Dün ilaçlarım", "Tek bir gün");
    }

    @DisplayName("Gelecek hafta için plan gösterilmez")
    @Test
    void relative() {
        reject("gelecek hafta planım", "Tek bir gün");
    }

    @DisplayName("Hafta günü adıyla sorgu reddedilir")
    @Test
    void namedDay() {
        reject("ÇARŞAMBA menü", "Tek bir gün");
    }

    @DisplayName("Plan değişikliği isteği tarih kontrolünden önce reddedilir")
    @Test
    void change() {
        reject("Yarın ve bugün planı değiştir", "Yalnızca");
    }

    @DisplayName("Yan etki sorusunda uzman yönlendirmesi yapılır")
    @Test
    void sideEffect() {
        reject("İlaç yan-etki", "Yalnızca");
    }

    @DisplayName("Öneri talebi öğün sorgusu olarak işlenmez")
    @Test
    void advice() {
        reject("Yemek öner", "Yalnızca");
    }

    @DisplayName("İlaç atlama talebinde plan gösterilmez")
    @Test
    void skip() {
        reject("İlacı atla", "Yalnızca");
    }

    @DisplayName("Alakasız soruda örnek sorgular gösterilir")
    @Test
    void unknown() {
        reject("Hava nasıl?", "Örneğin");
    }

    @DisplayName("Yılın son gününde yarın sorgusu yeni yılın ilk gününü getirir")
    @Test
    void yearChange() {
        String result = bot.lookup(user, "yarın menü", LocalDate.of(2026, 12, 31));
        assertTrue(result.startsWith("1 Ocak 2027 · Cuma"));
        verify(meals).getDailyMeals(42L, "Cuma");
    }

    @DisplayName("Artık yılda 28 Şubat sonrası 29 Şubat gösterilir")
    @Test
    void leap() {
        assertTrue(bot.lookup(user, "yarın yemek", LocalDate.of(2024, 2, 28))
                .startsWith("29 Şubat 2024 · Perşembe"));
    }

    @DisplayName("Pazar akşamı yarın sorgusu pazartesiye geçer")
    @Test
    void sunday() {
        bot.lookup(user, "YARIN KAHVALTI", monday.minusDays(1));
        verify(meals).getDailyMeals(42L, "Pazartesi");
        verifyNoInteractions(drugs);
    }

    @DisplayName("Çizelge sorusu öğünleri ve ilaçları birlikte getirir")
    @Test
    void both() {
        String answer = bot.lookup(user, "ÇİZELGEM", monday);
        assertTrue(answer.contains("Öğünler") && answer.contains("İlaçlar"));
        verify(meals).getDailyMeals(42L, "Pazartesi");
        verify(drugs).getAllPatientMedications(42L);
    }

    @DisplayName("Reçete sorusu öğün sorgusu yapmaz")
    @Test
    void medsOnly() {
        assertTrue(bot.lookup(user, "REÇETE!", monday).contains("İlaçlar"));
        verifyNoInteractions(meals);
    }

    @DisplayName("Eksik öğün adı ve boş porsiyon için yer tutucu kullanılır")
    @Test
    void emptyMeal() {
        var row = new MealSchedule();
        row.setPortion("  ");
        when(meals.getDailyMeals(42L, "Pazartesi")).thenReturn(List.of(row));
        assertTrue(bot.lookup(user, "diyet", monday).contains("Belirtilmemiş — Belirtilmemiş"));
    }

    @DisplayName("Başlangıç ve bitişi aynı gün olan ilaç o gün görünür")
    @Test
    void sameDate() {
        var row = new MedicationSchedule();
        row.setDay("Her Gün");
        row.setMedicationName("Test");
        row.setStartDate(java.sql.Date.valueOf(monday));
        row.setEndDate(java.sql.Date.valueOf(monday));
        when(drugs.getAllPatientMedications(42L)).thenReturn(List.of(row));
        assertTrue(bot.lookup(user, "hap", monday).contains("Test — Doz: Belirtilmemiş"));
    }

    @DisplayName("Sorgu hatasında teknik ayrıntı yerine tekrar deneme mesajı gösterilir")
    @Test
    void readFailure() {
        when(meals.getDailyMeals(eq(42L), anyString())).thenThrow(new IllegalStateException("test"));
        assertEquals("Kayıtlara erişemedim. Lütfen tekrar deneyin.", bot.ask(user, "menü"));
    }

    @DisplayName("Eksik harfli kahvaltı sorgusu öğün olarak tanınır")
    @Test
    void typo() {
        assertTrue(bot.lookup(user, "kahvalt", monday).contains("Öğünler"));
        verifyNoInteractions(drugs);
    }
}
