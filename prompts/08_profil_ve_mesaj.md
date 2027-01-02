# 08 – Profil ve mesajlaşma

**Amaç:** Profil güncellemesini ve mesaj gönderimini oturumdaki kullanıcıya bağla.

**Bağlam:** P-4 ve P-5.

## Promptlar

### P-8.1 – Profil formu

```text
ProfileService.load ile telefon ve e-postayı forma taşı.
Yeni parola alanının boş açıldığını doğrula.
Yalnız telefonu değiştirip update çağır ve boş parola alanının etkisini denetle.
```

### P-8.2 – Mesaj doğrulama

```text
MockHttpServletRequest ile göndereni oturuma yerleştir.
Boşluklardan oluşan içerik ve eksik alıcıyı ayrı dene.
Ardından geçerli alıcıyla mesaj gönder ve oluşturulan Message alanlarını yakala.
```

## Kabul Kriterleri

- **AC-8.1** Telefon güncellenir, mevcut parola korunur. Oturum yoksa update null döner.
- **AC-8.2** Eksik girişte “Lütfen tüm alanları doldurun!” görünür ve kayıt yapılmaz. Başarıda gönderen, alıcı ve zaman doludur, form temizlenir.

## Kapsam Dışı

Dosya eki.

## Çıktılar

- [ProfileService.java](../src/main/java/service/ProfileService.java)
- [MessageService.java](../src/main/java/service/MessageService.java)
- [MessageController.java](../src/main/java/controller/MessageController.java)
- [send_message.html](../src/main/resources/templates/app/send_message.html)

İlgili testler • [ProfileServiceTest.java](../src/test/java/service/ProfileServiceTest.java), [MessageServiceTest.java](../src/test/java/service/MessageServiceTest.java)
