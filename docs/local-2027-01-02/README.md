# 2 Ocak 2027 • Yerel doğrulama

Java 21, H2 ve başsız Chrome ile yapılan yerel çalıştırmaların sonuçlarıdır. [Jenkins #4 arşivi](../README.md) önceki sürüme aittir.

| Kontrol | Sonuç | Kanıt |
|---|---:|---|
| Birim | 45/45 | [Test listesi](suites.csv) |
| Entegrasyon | 6/6 | [Test listesi](suites.csv) |
| Selenium | 7/7 | [Allure özeti](summary.json) |
| Ajan hata analizi | 2/2 | [Python testleri](../../ci/test_agent.py) |
| Yerel model ve HTTP | 8/8 | [Ajan raporu](agent-report.json) |
| Geçici dağıtım | 3/3 | [JAR kontrolü](deploy-report.txt) |

[JaCoCo kapsamı](jacoco.csv) Maven çalıştırmalarından toplandı. Allure yalnızca 58 Java testini içerir. Selenium testleri uzman onayından sonra plan ekleme ve hastanın kendi hesabından okumasını kapsayacak şekilde genişletilip tekrar çalıştırıldı.

## Kontrollü hata örneği

[Ayrı denemede](simulated-failure.json) öğün sorgusunun ayrıştırılmış yanıtını bellekte boşalttık. HTTP 200 olmasına rağmen beklenen “Öğünler” metni bulunmadı. Ajan AssertionError üretti. Model önce soru normalleştirmesini kontrol etmeyi önerdi. Yapay hata yanıt tarafında olduğu için bu öneri gerçek nedeni bulamadı. Başarı kararını HTTP ve metin kontrolleri verir.

Bu deney ajan aşamasının hata ürettiğini gösterir. Uzak CI üzerinde başarısız dağıtım denemesi yapılmadı.
