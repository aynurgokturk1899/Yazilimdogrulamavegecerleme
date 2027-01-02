# Sağlık takip uygulaması

[Geliştirme promptları, kabul kriterleri ve test eşleştirmeleri](prompts/README.md)

[2 Ocak yerel test sonuçları ve kontrollü hata örneği](docs/local-2027-01-02/README.md)

Spring Boot MVC, Thymeleaf ve JPA ile çalışan uygulama için Java 21 ve Maven Wrapper kullanılır.
## PostgreSQL ile normal kullanım

PowerShell'de proje dizininden `.\start-postgres.ps1` komutunu çalıştırın. Betik mevcut JAR'ı kullanır, yoksa derler. Kaynak kod değiştiğinde önce `.\mvnw.cmd -B -ntp -DskipTests package` ile yeniden derleyin. `DB_PASSWORD` tanımlı değilse parolayı gizli olarak sorar. Parolayı dosyaya yazmaz.

[Giriş](http://127.0.0.1:8082/auth/login) · [Kayıt](http://127.0.0.1:8082/auth/register)

Varsayılan bağlantı `localhost:5432/saglik_db3`, kullanıcı `postgres`. `DB_URL` ve `DB_USERNAME` ortam değişkenleri bu değerleri değiştirebilir. Şema önceden oluşturulmuş olmalıdır. pgAdmin'de kayıtlar **saglik_db3 → Schemas → public → Tables → users** altında görünür.

## Geçici H2 test ortamı

Yerel deneme için PowerShell'de aşağıdaki komutları çalıştırın.

```powershell
.\mvnw.cmd -B -ntp package
java -jar target/demo6.jar --spring.profiles.active=local
```

[Uygulamayı açın](http://localhost:8081). Yerel profil bellekte H2 kullanır ve kapanınca veriler silinir.
PostgreSQL için yerel profili kaldırın, mevcut şemayı hazırlayın ve DB_URL, DB_USERNAME, DB_PASSWORD ortam değişkenlerini tanımlayın.
Parolayı Git deposuna eklemeyin.

## GitHub Actions

Her push, pull request ve elle başlatmada aynı iş içinde sırayla aşağıdaki adımlar çalışır.
Bir adım başarısız olursa sonraki test ve dağıtım adımları atlanır. Rapor yükleme adımı hata durumunda da çalışır.

| Aşama | Doğrulama |
| --- | --- |
| Derleme | Maven çalıştırılabilir JAR üretir. |
| Birim | JUnit ve Mockito ile servisler, oturum filtresi ve oyun mantığı sınanır. |
| Entegrasyon | Gömülü Tomcat ve H2 üzerinde rol, HTTP, veritabanı ve WebSocket akışları sınanır. |
| Selenium | Chrome yanlış parola, yinelenen kullanıcı adı, oturumsuz erişim, hasta kaydı, giriş, öğün sorgusu, çıkış ve korumalı sayfaya yeniden erişimi dener. |
| AI ajanı | SmolLM2 mevcut asistan testi adlarını okuyup beş gereksinim için üçer aday arasından birer girdi seçer. Ayrıca üç soruyu ifade seçeneklerinden adım adım oluşturur. |
| Test ortamına dağıtım | main dalında başarılı push veya elle çalıştırma sonrasında JAR ayrı dizine kopyalanır, başlatılır ve üç HTTP kontrolünden sonra kapatılır. |

GitHub Actions çalışmasının Artifacts bölümündeki **test-reports** arşivi Surefire XML ve metin raporlarını, ajan sonuçlarını ve varsa dağıtım günlüklerini içerir.
Başarılı dağıtımın **verified-demo6** arşivi aynı JAR dosyasını 14 gün saklar. Geçici ortam kalıcı bir web adresi sağlamaz.

## Tüm aşamaları yerelde tekrarlama

Java 21, Chrome, Python 3.12 ve ilk indirmeler için internet gerekir. Çalışan JAR kilitliyse ayrı bir çalışma kopyası kullanın.
PowerShell'de komutları sırayla çalıştırın ve hata olursa sonraki aşamaya geçmeyin.

```powershell
.\mvnw.cmd -B -ntp -DskipTests clean package
.\mvnw.cmd -B -ntp '-Dtest=service.*Test' test
.\mvnw.cmd -B -ntp '-Dtest=ApplicationTest' test
.\mvnw.cmd -B -ntp '-Dtest=BrowserE2E' test
python -m venv target/agent-env
.\target\agent-env\Scripts\python.exe -m pip install -r ci/requirements.txt
.\target\agent-env\Scripts\python.exe ci/test_agent.py
.\target\agent-env\Scripts\python.exe ci/agent.py target/demo6.jar
.\target\agent-env\Scripts\python.exe ci/deploy.py target/demo6.jar
```

[SmolLM2-135M-Instruct](https://huggingface.co/HuggingFaceTB/SmolLM2-135M-Instruct) sabit bir sürümden indirilir ve ONNX Runtime ile CPU üzerinde çalışır.
Model, A/B/C etiketlerinin puanlarına göre seçim yapar. Ajan girdileri geçici hasta hesabıyla uygulamaya gönderir.
Başarı kararı HTTP kodu ve yanıt metni için önceden tanımlanmış kurallara dayanır.
Model çalışmazsa aşama başarısız olur. Gerçek hasta verileri veya harici LLM API anahtarı gerekmez.

Bir HTTP yanıtı beklentiyle uyuşmazsa ajan, o istek sırasında günlüğe eklenen bölümden istisna sınıflarını çıkarır. Model HTTP durumu, eksik metinler ve bu sınıflar üzerinden ilk incelenecek noktayı önerir. JSON raporundaki `diagnosis` alanı bir öneridir. Test kararı değişmez ve başarısız koşu dağıtımı engeller.
`target/agent-report.json` her seçim için puanları, girdiyi, beklenen ifadeyi ve gerçek yanıtı içerir.

## JaCoCo ve Allure

GitHub Actions test başarısız olsa da rapor üretmeyi dener. `test-reports` arşivinde JaCoCo için `site/jacoco`, Allure için `site/allure-maven-plugin` ve `allure-results` klasörleri bulunur. AI sonuçları ayrı olarak `agent-report.json` dosyasındadır.

Yerelde boş bir çalışma kopyasında Java testlerini ve raporları tek komutla çalıştırabilirsiniz. Chrome gerekir. Maven clean işlemi target altındaki yerel Python ortamını ve model önbelleğini de siler. Mevcut ortamı korumak için ayrı bir kopya kullanın. Clean olmadan çalıştırıldığında önceki kapsam verileri ve Allure sonuçları birikebilir.

```powershell
.\mvnw.cmd -B -ntp clean verify allure:report
```

JaCoCo için `target/site/jacoco/index.html` dosyasını açın. Kapsam yalnızca Maven test sürecini içerir. Zorunlu alt sınır tanımlanmadı.

Allure raporunu yerel sunucuyla görüntülemek için aşağıdaki komutu çalıştırıp http://127.0.0.1:8090 adresini açın.

```powershell
python -m http.server 8090 --bind 127.0.0.1 --directory target/site/allure-maven-plugin
```

Bir test başarısız olursa Java testlerini yeniden başlatmadan `.\mvnw.cmd jacoco:report allure:report` komutuyla mevcut sonuçlardan rapor oluşturabilirsiniz. Selenium, test sırasındaki hatalarda tarayıcı ekran görüntüsünü Allure raporuna eklemeyi dener.
