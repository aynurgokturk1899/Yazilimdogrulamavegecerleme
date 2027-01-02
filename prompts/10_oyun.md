# 10 – Çevrim içi oyun odası

**Amaç:** Oda üyeliği ve tur ilerlemesini tutarlı yönet.

**Bağlam:** P-4 ve WebSocket bağlantısı.

## Promptlar

### P-10.1 – Odaya katılım

```text
Oturumsuz istemciyle lobi ve kodla katılma yollarını dene.
Ardından iki oyuncuyu aynı oda koduyla bağla.
Oda oluşturma sayısını ve ilk çizeri denetle.
```

### P-10.2 – Tekrarlanan doğru tahmin

```text
Bir çizer ve iki tahminciyle tur başlat.
İlk tahmincinin doğru cevabını iki kez gönder.
İkinci tahminci yanıtlamadan önce tur durumunu karşılaştır.
```

## Kabul Kriterleri

- **AC-10.1** Misafir katılamaz, ikinci oda oluşmaz ve ilk oyuncu çizer.
- **AC-10.2** Aynı oyuncunun ikinci doğru cevabı turu erken bitirmez.

## Kapsam Dışı

Yeni puanlama sistemi.

## Çıktılar

- [GameService.java](../src/main/java/service/GameService.java)
- [GameEndpoint.java](../src/main/java/endpoint/GameEndpoint.java)
- [RoomState.java](../src/main/java/endpoint/RoomState.java)
- [game_room.html](../src/main/resources/templates/app/game_room.html)

İlgili testler • [GameFlowTest.java](../src/test/java/service/GameFlowTest.java), [ApplicationTest.java](../src/test/java/application/ApplicationTest.java), [RoomStateTest.java](../src/test/java/service/RoomStateTest.java)
