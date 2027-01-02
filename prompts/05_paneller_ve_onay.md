# 05 – Hasta ve uzman panelleri

**Amaç:** Uzman onaylarını ve günlük hasta özetini tutarlı göster.

**Bağlam:** P-3 ve P-4.

## Promptlar

### P-5.1 – Bekleyen hastalar

```text
Doktor ve diyetisyen için bir onaylı ve bir bekleyen hasta hazırla.
approve sonrasında refreshData veya load ile liste ve sayacı yenile.
İkinci uzmanın listesini de kontrol et.
```

### P-5.2 – Hasta özeti

```text
PatientService.init içinde oturumdaki hastaya ait günlük öğün, ilaç ve atanmış uzmanları yükle.
Boş plan ve atanmamış uzman durumlarını dashboard üzerinde dene.
```

## Kabul Kriterleri

- **AC-5.1** Onaylanan hasta bekleyenlerden çıkar, sayaç bir azalır ve diğer uzmanın listesi değişmez.
- **AC-5.2** Boş planda panel açılır. Hasta doktor paneline gitmeye çalışırsa hasta paneline döner.

## Kapsam Dışı

Yeni rol ekleme.

## Çıktılar

- [DoctorService.java](../src/main/java/service/DoctorService.java)
- [DietitianService.java](../src/main/java/service/DietitianService.java)
- [PatientService.java](../src/main/java/service/PatientService.java)
- [PanelController.java](../src/main/java/controller/PanelController.java)

İlgili testler • [SpecialistApprovalTest.java](../src/test/java/service/SpecialistApprovalTest.java), [ApplicationTest.java](../src/test/java/application/ApplicationTest.java), [BrowserE2E.java](../src/test/java/application/BrowserE2E.java)
