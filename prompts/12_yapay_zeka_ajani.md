# 12 – Yapay zekâ destekli test

**Amaç:** Modelin seçtiği soruları açık yanıt kurallarıyla değerlendir.

**Bağlam:** P-9, P-11 ve derlenmiş demo6.jar.

## Promptlar

### P-12.1 – Girdi seçimi

```text
ci/agent.py ve ci/model.py içindeki adayları incele.
Beş gereksinim için üçer adaydan seçilen soruları, ifade parçalarından kurulan üç sorudan ayrı raporla.
Yalnız geçici test hesabı kullan.
```

### P-12.2 – Sonuç değerlendirme

```text
Python 3.12 ortamında ci/requirements.txt bağımlılıklarıyla ci/agent.py target/demo6.jar çalıştır.
Her soru için HTTP durumunu ve beklenen metni karşılaştır.
Model yüklenemezse nedeni kaydet.
```

## Kabul Kriterleri

- **AC-12.1** Rapor beş seçim ve üç oluşturulmuş soruyu birbirinden ayırır.
- **AC-12.2** Yanıtın başarısı HTTP ve metin kurallarına dayanır. Model hatası başarılı koşu olarak raporlanmaz.

## Kapsam Dışı

Gerçek hasta verisi ve model eğitimi.

## Çıktılar

- [agent.py](../ci/agent.py)
- [model.py](../ci/model.py)
- [requirements.txt](../ci/requirements.txt)

İlgili testler • [PlanAssistantTest.java](../src/test/java/service/PlanAssistantTest.java)
