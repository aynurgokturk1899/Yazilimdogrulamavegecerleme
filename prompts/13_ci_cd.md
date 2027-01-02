# 13 – CI/CD ve geçici dağıtım

**Amaç:** Testlerden geçen JAR’ın geçici ortamda çalıştığını doğrula.

**Bağlam:** P-11 ve P-12.

## Promptlar

### P-13.1 – Aşama sırası

```text
Jenkinsfile ile GitHub Actions iş akışını karşılaştır.
Derleme, birim, entegrasyon, Selenium ve ajan sırasını izle.
Başarısız test halinde dağıtımın atlandığını ve hata raporlarına erişilebildiğini kontrol et.
```

### P-13.2 – Geçici dağıtım

```text
ci/deploy.py içindeki üç HTTP kontrolünü listele.
Başarılı derlemenin aynı JAR dosyasını geçici dizinde başlat.
İsteklerin beklenen ve gerçek sonuçlarını, işlem sonunda sunucunun kapandığını kaydet.
```

## Kabul Kriterleri

- **AC-13.1** Başarısız testten sonra dağıtım başlamaz. Hatanın hangi aşamada oluştuğu rapordan anlaşılır.
- **AC-13.2** Üç kontrol de geçerse dağıtım başarılı sayılır. Geçici süreç hata durumunda da kapanır.

## Kapsam Dışı

Kalıcı yayın ve üretim bağlantıları.

## Çıktılar

- [Jenkinsfile](../Jenkinsfile)
- [unit-tests.yml](../.github/workflows/unit-tests.yml)
- [deploy.py](../ci/deploy.py)

İlgili testler • [ApplicationTest.java](../src/test/java/application/ApplicationTest.java), [BrowserE2E.java](../src/test/java/application/BrowserE2E.java)
