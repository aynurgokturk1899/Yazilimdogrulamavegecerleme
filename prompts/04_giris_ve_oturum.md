# 04 – Giriş ve oturum

**Amaç:** Rol yönlendirmesini ve oturum yaşam döngüsünü doğrula.

**Bağlam:** P-2 ve giriş formu.

## Promptlar

### P-4.1 – Rol ve hata

```text
Her rol için repository yanıtını ayrı hazırla.
login sonucunu ilgili panelle ve oturumdaki user nesnesini beklenen kullanıcıyla karşılaştır.
Yanlış parola ve bilinmeyen kullanıcıyı ayrı çalıştır.
```

### P-4.2 – Oturum yenileme

```text
Giriş öncesi oturum ID’sini sakla.
Başarılı giriş sonrası tekrar oku.
Çıkıştan sonra aynı istemciyle korumalı paneli iste ve yönlendirmeyi incele.
```

## Kabul Kriterleri

- **AC-4.1** Üç rol kendi paneline gider. Başarısız girişte user oturuma eklenmez.
- **AC-4.2** Girişte ID değişir. Çıkışta eski oturum geçersiz olur ve panel yeniden giriş ister.

## Kapsam Dışı

Parola sıfırlama.

## Çıktılar

- [LoginService.java](../src/main/java/service/LoginService.java)
- [SessionFilter.java](../src/main/java/filter/SessionFilter.java)
- [login.html](../src/main/resources/templates/auth/login.html)

İlgili testler • [LoginServiceTest.java](../src/test/java/service/LoginServiceTest.java), [ApplicationTest.java](../src/test/java/application/ApplicationTest.java), [BrowserE2E.java](../src/test/java/application/BrowserE2E.java), [SessionFilterTest.java](../src/test/java/service/SessionFilterTest.java)
