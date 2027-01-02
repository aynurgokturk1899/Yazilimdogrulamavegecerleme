# 01 – Mimari ve kurulum

**Amaç:** Uygulamayı izole bir yerel ortamda çalıştır.

**Bağlam:** Proje kökündeki README ve Maven Wrapper.

## Promptlar

### P-1.1 – Paketleme

```text
Java 21 ile pom.xml ve Application giriş noktasını incele.
Maven Wrapper ile package çalıştır.
Üretilen JAR adını başlangıç komutuyla karşılaştır ve uyuşmazlığı gider.
```

### P-1.2 – Profil ayrımı

```text
JAR'ı local profiliyle başlat.
Bellekteki H2 şemasının yüklenmesini ve iki formun açılmasını kontrol et.
PostgreSQL ayarlarını ayrı tut.
```

## Kabul Kriterleri

- **AC-1.1** target/demo6.jar üretilir.
- **AC-1.2** 8081 portunda /auth/login ve /auth/register form döndürür.

## Kapsam Dışı

Kalıcı veritabanı kurulumu.

## Çıktılar

- [pom.xml](../pom.xml)
- [Application.java](../src/main/java/application/Application.java)
- [application-local.properties](../src/main/resources/application-local.properties)

İlgili testler • [ApplicationTest.java](../src/test/java/application/ApplicationTest.java)
