# Sağlık takip uygulaması • Prompt Driven Development

Bu dizin mevcut Jakarta projesinden çıkarılan geliştirme ve doğrulama görevlerini içerir. Kabul kriterleri hedef davranışı tanımlar. Test sütunu ilgili başlangıç noktalarını gösterir, her kriterin geçtiğine dair rapor değildir.

## Kullanım

1. Konuyu seç ve bağlamda belirtilen önceki görevleri incele.
2. Genel kurallarla birlikte ilgili P kodlu metni asistana ver. Örneğin P-3.2 için önce sorgu hatasını, sonra kayıt hatasını ayrı ayrı denetle.
3. Aynı numaralı AC maddesini test et. Sonucu AC kodu, test metodu, komut ve gözlenen çıktı ile kaydet. Çalıştırılamayan kontrollerin nedenini belirt.
4. Davranış değişirse promptu, kabul kriterini ve aşağıdaki eşleştirmeyi birlikte güncelle.

## Genel kurallar

```text
Java 21, Spring Boot MVC, Thymeleaf ve JPA kullanan sağlık takip projesinde çalış.
Önce ilgili kaynak ve testleri oku. Karşılanan gereksinimleri yeniden yazma.
Eksik davranışı en küçük değişiklikle tamamla. Kullanıcının mevcut düzenlemelerini koru.
Türkçe arayüz ve İngilizce kod adlarını sürdür. İş kurallarını serviste tut.
Birim testinde gerçek servisi, sahte bağımlılıkları ve JUnit 5 kullan.
Veritabanı doğrulamalarında izole H2 ve sentetik veri kullan. Gizli bilgi kaydetme.
Sonuçta değişen dosyaları, çalıştırılan testleri ve açık kalan kriterleri bildir.
```

## Özellik sırası ve izlenebilirlik

Her dosyada amaç, bağlam, kopyalanabilir görevler, kabul kriterleri, kapsam dışı işler ve çıktı yolları bulunur.

| # | Prompt kümesi | İlgili dosya | Test veya doğrulama |
|---|---|---|---|
| 01 | [Mimari ve kurulum](01_mimari_ve_kurulum.md) | [pom.xml](../pom.xml) | [ApplicationTest.java](../src/test/java/application/ApplicationTest.java) |
| 02 | [Veri modeli ve kalıcılık](02_veri_modeli.md) | [User.java](../src/main/java/entity/User.java) | [ApplicationTest.java](../src/test/java/application/ApplicationTest.java) |
| 03 | [Kullanıcı kaydı](03_kayit.md) | [RegistrationService.java](../src/main/java/service/RegistrationService.java) | [RegistrationServiceTest.java](../src/test/java/service/RegistrationServiceTest.java), [RegistrationSelectionsTest.java](../src/test/java/service/RegistrationSelectionsTest.java), [BrowserE2E.java](../src/test/java/application/BrowserE2E.java) |
| 04 | [Giriş ve oturum](04_giris_ve_oturum.md) | [LoginService.java](../src/main/java/service/LoginService.java) | [LoginServiceTest.java](../src/test/java/service/LoginServiceTest.java), [ApplicationTest.java](../src/test/java/application/ApplicationTest.java), [BrowserE2E.java](../src/test/java/application/BrowserE2E.java), [SessionFilterTest.java](../src/test/java/service/SessionFilterTest.java) |
| 05 | [Hasta ve uzman panelleri](05_paneller_ve_onay.md) | [DoctorService.java](../src/main/java/service/DoctorService.java) | [SpecialistApprovalTest.java](../src/test/java/service/SpecialistApprovalTest.java), [ApplicationTest.java](../src/test/java/application/ApplicationTest.java), [BrowserE2E.java](../src/test/java/application/BrowserE2E.java) |
| 06 | [Öğün planı](06_ogun_plani.md) | [MealService.java](../src/main/java/service/MealService.java) | [MealServiceTest.java](../src/test/java/service/MealServiceTest.java), [WeeklyScheduleTest.java](../src/test/java/service/WeeklyScheduleTest.java) |
| 07 | [İlaç takvimi](07_ilac_plani.md) | [MedicationPlanService.java](../src/main/java/service/MedicationPlanService.java) | [MedicationPlanServiceTest.java](../src/test/java/service/MedicationPlanServiceTest.java), [PlanAssistantTest.java](../src/test/java/service/PlanAssistantTest.java), [MedicationServiceTest.java](../src/test/java/service/MedicationServiceTest.java), [WeeklyScheduleTest.java](../src/test/java/service/WeeklyScheduleTest.java) |
| 08 | [Profil ve mesajlaşma](08_profil_ve_mesaj.md) | [ProfileService.java](../src/main/java/service/ProfileService.java) | [ProfileServiceTest.java](../src/test/java/service/ProfileServiceTest.java), [MessageServiceTest.java](../src/test/java/service/MessageServiceTest.java) |
| 09 | [Plan asistanı](09_plan_asistani.md) | [PlanAssistant.java](../src/main/java/service/PlanAssistant.java) | [PlanAssistantTest.java](../src/test/java/service/PlanAssistantTest.java), [AssistantQueryTest.java](../src/test/java/service/AssistantQueryTest.java) |
| 10 | [Çevrim içi oyun odası](10_oyun.md) | [GameService.java](../src/main/java/service/GameService.java) | [GameFlowTest.java](../src/test/java/service/GameFlowTest.java), [ApplicationTest.java](../src/test/java/application/ApplicationTest.java), [RoomStateTest.java](../src/test/java/service/RoomStateTest.java) |
| 11 | [Test ve kalite](11_test_ve_kalite.md) | [pom.xml](../pom.xml) | [ApplicationTest.java](../src/test/java/application/ApplicationTest.java), [BrowserE2E.java](../src/test/java/application/BrowserE2E.java) |
| 12 | [Yapay zekâ destekli test](12_yapay_zeka_ajani.md) | [agent.py](../ci/agent.py) | [PlanAssistantTest.java](../src/test/java/service/PlanAssistantTest.java) |
| 13 | [CI/CD ve geçici dağıtım](13_ci_cd.md) | [Jenkinsfile](../Jenkinsfile) | [ApplicationTest.java](../src/test/java/application/ApplicationTest.java), [BrowserE2E.java](../src/test/java/application/BrowserE2E.java) |
