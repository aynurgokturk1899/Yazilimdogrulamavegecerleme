# 2 Ocak 2027 • Yerel doğrulama

Java 21, H2 ve başsız Chrome ile yapılan yerel çalıştırmaların sonuçlarıdır. [Jenkins #4 arşivi](../README.md) önceki sürüme aittir.

| Kontrol | Sonuç | Kanıt |
|---|---:|---|
| Birim | 127/127 | [Test listesi](suites.csv) |
| Entegrasyon | 6/6 | [Test listesi](suites.csv) |
| Selenium | 7/7 | [Allure özeti](summary.json) |
| Ajan hata analizi | 2/2 | [Python testleri](../../ci/test_agent.py) |
| Yerel model ve HTTP | 8/8 | [Ajan raporu](agent-report.json) |
| Geçici dağıtım | 3/3 | [JAR kontrolü](deploy-report.txt) |

Toplam 150 kontrol geçti. Allure 140 Java testini içerir. İki Python testi ve sekiz ajan senaryosu ayrıca çalıştırıldı. Geçici dağıtım kontrolleri bu toplama dahil edilmedi.

[JaCoCo raporunda](jacoco.csv) 1.124 satırdan 853’ü (%75,9) ve 370 daldan 248’i (%67,0) çalıştırıldı. Yeni testler haftalık takvimleri, asistanın tarih ve dil kurallarını, ilaç işlemlerini, kayıt seçimlerini, oturum yönlendirmelerini ve oyun odasını kapsıyor.

## Kontrollü hata örneği

[Ayrı denemede](simulated-failure.json) öğün sorgusunun ayrıştırılmış yanıtını bellekte boşalttık. HTTP 200 olmasına rağmen beklenen “Öğünler” metni bulunmadı. Ajan AssertionError üretti. Model önce soru normalleştirmesini kontrol etmeyi önerdi. Yapay hata yanıt tarafında olduğu için bu öneri gerçek nedeni bulamadı. Başarı kararını HTTP ve metin kontrolleri verir.

Bu deney ajan aşamasının hata ürettiğini gösterir. Uzak CI üzerinde başarısız dağıtım denemesi yapılmadı.
