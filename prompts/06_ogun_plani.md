# 06 – Öğün planı

**Amaç:** Diyetisyenin hazırladığı öğünleri doğru hastaya kaydet.

**Bağlam:** P-5 ve MealRepository.

## Promptlar

### P-6.1 – Kayıt ve form

```text
Oturumdaki diyetisyenle seçilen hastayı farklı ID’lerle hazırla.
save işleminde repository’ye giden öğünün iki kullanıcı bağlantısını ve işlem sonrası formu kontrol et.
Kullanıcı veya hasta yokken tekrar dene.
```

### P-6.2 – Plan seçimi

```text
Seçili hasta varken ve yokken hangi kişinin planının sorgulandığını karşılaştır.
Hasta hesabı ile diyetisyen hesabının bugünkü öğünlerini ayrı ele al.
```

### P-6.3 – Güncelleme ve silme

```text
Güncelleme için başarı ve hata yanıtlarını taklit et.
notice içeriğini karşılaştır.
Silme sonrası seçili hastanın listesinin yeniden sorgulandığını doğrula.
```

## Kabul Kriterleri

- **AC-6.1** Başarıda form sıfırlanır. Oturum veya hasta eksikse kayıt çağrısı yapılmaz.
- **AC-6.2** Seçilen hasta önceliklidir. Seçim yoksa hasta kendi öğünlerini görür. Diyetisyene kişisel hasta öğünü gelmez.
- **AC-6.3** Başarı mesajı ve hata nedeni ayırt edilir. Silinen öğün yenilenen listede kalmaz.

## Kapsam Dışı

Kalori hesabı.

## Çıktılar

- [MealService.java](../src/main/java/service/MealService.java)
- [MealSchedule.java](../src/main/java/entity/MealSchedule.java)
- [MealRepository.java](../src/main/java/repository/MealRepository.java)
- [patient_meals.html](../src/main/resources/templates/app/patient_meals.html)

İlgili testler • [MealServiceTest.java](../src/test/java/service/MealServiceTest.java), [WeeklyScheduleTest.java](../src/test/java/service/WeeklyScheduleTest.java)
