# 09 – Plan asistanı

**Amaç:** Hastanın kayıtlı planını Türkçe sorularla sorgula.

**Bağlam:** P-6 ve P-7.

## Promptlar

### P-9.1 – Erişim ve sorgu

```text
lookup için hasta ID’sini 42, tarihi 14 Aralık 2026 olarak sabitle.
“Bugün ne yiyeceğim?” ve “Bugünkü öğünlerim” sorularını karşılaştır.
Doktor ve oturumsuz kullanıcıyı ayrı dene.
```

### P-9.2 – Metin sınırı

```text
Aynı bilinmeyen karakteri 200 ve 201 kez tekrarla.
İlk girdinin örnek sorulara, ikincisinin uzunluk uyarısına ulaştığını doğrula.
```

## Kabul Kriterleri

- **AC-9.1** İki soru da 42 ve Pazartesi ile öğün sorgular. Diğer iki kullanıcıya giriş uyarısı döner.
- **AC-9.2** 200 karakterde “Örneğin”, 201 karakterde “1–200” bulunur.

## Kapsam Dışı

Tıbbi tavsiye üretimi.

## Çıktılar

- [PlanAssistant.java](../src/main/java/service/PlanAssistant.java)
- [ai_assistant.html](../src/main/resources/templates/app/ai_assistant.html)

İlgili testler • [PlanAssistantTest.java](../src/test/java/service/PlanAssistantTest.java), [AssistantQueryTest.java](../src/test/java/service/AssistantQueryTest.java)
