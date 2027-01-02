# 07 – İlaç takvimi

**Amaç:** Günlük ve haftalık ilaçları doğru hasta için filtrele.

**Bağlam:** P-5 ve MedicationRepository.

## Promptlar

### P-7.1 – Hasta ve gün

```text
Seçilen hasta ile oturumdaki hastanın programlarını ayır.
Pazartesi, pazartesi ve Salı kayıtlarını aynı veri kümesine koy.
Pazartesi listesini ve boş programı sınayan testleri tamamla.
```

### P-7.2 – Tarih sınırı

```text
PlanAssistant üzerinden sabit bir pazartesi kullan.
O gün biten Her Gün kaydı ve ertesi gün başlayan Salı kaydı hazırla.
Bugün ve yarın yanıtlarını karşılaştır.
```

## Kabul Kriterleri

- **AC-7.1** Pazartesi sorgusu iki yazımı da kapsar, Salı kaydı gelmez. Program yoksa boş liste döner.
- **AC-7.2** Pazartesi yalnız günlük kayıt, salı yalnız yeni başlayan kayıt görünür.

## Kapsam Dışı

Doz önerisi.

## Çıktılar

- [MedicationPlanService.java](../src/main/java/service/MedicationPlanService.java)
- [MedicationService.java](../src/main/java/service/MedicationService.java)
- [MedicationSchedule.java](../src/main/java/entity/MedicationSchedule.java)
- [patient_medications.html](../src/main/resources/templates/app/patient_medications.html)

İlgili testler • [MedicationPlanServiceTest.java](../src/test/java/service/MedicationPlanServiceTest.java), [PlanAssistantTest.java](../src/test/java/service/PlanAssistantTest.java), [MedicationServiceTest.java](../src/test/java/service/MedicationServiceTest.java), [WeeklyScheduleTest.java](../src/test/java/service/WeeklyScheduleTest.java)
