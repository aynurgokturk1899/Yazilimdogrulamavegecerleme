# 11 – Test ve kalite

**Amaç:** Servis, HTTP ve tarayıcı kontrollerini ayrı doğrula.

**Bağlam:** P-1 ile P-10 arasındaki kabul kriterleri.

## Promptlar

### P-11.1 – Birim testleri

```text
PowerShell’de .\mvnw.cmd -B -ntp '-Dtest=service.*Test' test çalıştır.
Her başarısızlığı sınıf, metot, beklenen ve gerçekleşen sonuçla kaydet.
Mevcut doğrulamaları zayıflatmadan eksik sınırları ekle.
```

### P-11.2 – HTTP ve tarayıcı

```text
Aynı Maven komutunda test filtresini önce ApplicationTest sonra BrowserE2E yap.
H2 üzerinde form ve rol kontrollerini, Chrome ile kayıt, giriş, plan ve çıkış akışını izle.
Her aşamanın raporunu ayrı kaydet.
```

## Kabul Kriterleri

- **AC-11.1** Surefire çıktısında çalıştırılan test sayısı sıfırdan büyük, hata ve başarısızlık sıfırdır.
- **AC-11.2** İki sınıf da gerçekten çalışır. Çıkış sonrası aynı istemci panel içeriğine erişemez.

## Kapsam Dışı

Canlı ortamda test.

## Çıktılar

- [pom.xml](../pom.xml)
- [ApplicationTest.java](../src/test/java/application/ApplicationTest.java)
- [BrowserE2E.java](../src/test/java/application/BrowserE2E.java)

İlgili testler • [ApplicationTest.java](../src/test/java/application/ApplicationTest.java), [BrowserE2E.java](../src/test/java/application/BrowserE2E.java)
