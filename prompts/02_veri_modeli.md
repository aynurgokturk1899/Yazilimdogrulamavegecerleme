# 02 – Veri modeli ve kalıcılık

**Amaç:** Hasta ve uzman ilişkilerini şemayla tutarlı tut.

**Bağlam:** P-1 ve yerel SQL şeması.

## Promptlar

### P-2.1 – Rol eşlemesi

```text
User alanlarını, RoleEnum değerlerini ve local.sql içindeki users sütunlarını karşılaştır.
Test verisiyle üç rolün yazılıp yeniden okunmasını denetle.
Farkları alan bazında raporla.
```

### P-2.2 – Kullanıcı sorgusu

```text
JpaUserRepository.userExists için H2 üzerinde tek kayıt hazırla.
Her denemede yalnızca kullanıcı adı, TC veya telefon eşleşsin.
Son denemede üçünü de değiştir.
Eksik entegrasyon vakalarını ekle.
```

## Kabul Kriterleri

- **AC-2.1** Her rol yeniden okunduğunda ilk değerini korur.
- **AC-2.2** Üç tekil eşleşme true, tamamen farklı bilgiler false verir.

## Kapsam Dışı

Üretim şeması değişikliği.

## Çıktılar

- [User.java](../src/main/java/entity/User.java)
- [RoleEnum.java](../src/main/java/enums/RoleEnum.java)
- [JpaUserRepository.java](../src/main/java/repository/JpaUserRepository.java)
- [local.sql](../src/main/resources/db/local.sql)

İlgili testler • [ApplicationTest.java](../src/test/java/application/ApplicationTest.java)
