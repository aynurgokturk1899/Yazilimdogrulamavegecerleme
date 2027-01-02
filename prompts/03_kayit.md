# 03 – Kullanıcı kaydı

**Amaç:** Tekrar kaydı önle ve hasta seçimlerini doğru uzmana bağla.

**Bağlam:** P-2 ve AuthController.

## Promptlar

### P-3.1 – Tekrar kayıt

```text
getNewUser ile demo, test-id ve test-phone değerlerini hazırla.
userExists true döndüğünde register sonucunu, request içindeki notice metnini ve repository çağrılarını doğrula.
```

### P-3.2 – Kayıt hataları

```text
Sorguda thenThrow, create çağrısında doThrow ile ayrı hata senaryoları kur.
assertThrows ile yakalanan hatayı assertSame ile karşılaştır.
İki durumda da createConnection çağrılarını denetle.
```

### P-3.3 – Hasta ve doktor ayrımı

```text
init sonrası PATIENT rolünü doğrula.
create sırasında doAnswer ile hasta ID’sini 8 yap.
2 ve 3 seçimlerini, ardından null, 0 ve -1 değerlerini ve DOCTOR rolünü bağımsız dene.
```

## Kabul Kriterleri

- **AC-3.1** Sonuç null olur. “Kullanıcı adı, TC No veya telefon zaten kayıtlı.” mesajı yazılır ve sorgu dışında çağrı olmaz.
- **AC-3.2** Sorgu hatasında create çalışmaz. Her iki hata aynen iletilir ve bağlantı kurulmaz.
- **AC-3.3** Hasta için (8,2) ve (8,3) çağrılır. Geçersiz seçimlerde ve doktorda bağlantı kurulmaz. Başarılı kayıt login döndürür.

## Kapsam Dışı

Otomatik oturum açma.

## Çıktılar

- [RegistrationService.java](../src/main/java/service/RegistrationService.java)
- [AuthController.java](../src/main/java/controller/AuthController.java)
- [register.html](../src/main/resources/templates/auth/register.html)

İlgili testler • [RegistrationServiceTest.java](../src/test/java/service/RegistrationServiceTest.java), [RegistrationSelectionsTest.java](../src/test/java/service/RegistrationSelectionsTest.java), [BrowserE2E.java](../src/test/java/application/BrowserE2E.java)
