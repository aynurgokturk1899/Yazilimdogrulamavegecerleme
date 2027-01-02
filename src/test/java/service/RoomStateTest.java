package service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import endpoint.RoomState;
import jakarta.websocket.Session;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Oyun sırası, ipuçları ve puanlar")
class RoomStateTest {
    private final RoomState room = new RoomState();
    private final Session a = mock(Session.class);
    private final Session b = mock(Session.class);

    @DisplayName("Boş odada sıra ilerletilirse çizer oluşmaz")
    @Test
    void empty() {
        room.nextDrawer();
        assertNull(room.getDrawerSession());
    }

    @DisplayName("Son çizerden sonra sıra ilk oyuncuya döner")
    @Test
    void cycle() {
        room.addSession(a);
        room.addSession(b);
        room.nextDrawer();
        room.nextDrawer();
        assertSame(b, room.getDrawerSession());
        room.nextDrawer();
        assertSame(a, room.getDrawerSession());
    }

    @DisplayName("Ayrılan oyuncu sonraki çizim sırasına girmez")
    @Test
    void leave() {
        room.addSession(a);
        room.addSession(b);
        room.nextDrawer();
        room.removePlayer(b);
        room.nextDrawer();
        assertSame(a, room.getDrawerSession());
        assertEquals(1, room.getPlayerCount());
    }

    @DisplayName("Tek oyunculu odada tur kendiliğinden tamamlanmaz")
    @Test
    void solo() {
        room.addSession(a);
        assertFalse(room.allGuessedCorrectly());
    }

    @DisplayName("Yeni turda doğru tahminler temizlenir ve puanlar korunur")
    @Test
    void nextRound() {
        room.addSession(a);
        room.markCorrectGuess(a);
        room.addScore("Ada", 7);
        room.setRoundActive(true);
        assertFalse(room.isCorrectGuess(a));
        assertEquals(7, room.getScore("Ada"));
    }

    @DisplayName("Çok kelimeli ipucunda boşluk korunur")
    @Test
    void mask() {
        room.setActiveWord("gün ışığı");
        assertEquals("___ _____", room.getHintMask());
    }

    @DisplayName("Her ipucu yalnızca bir kapalı harfi açar")
    @Test
    void reveal() {
        room.setActiveWord("elma");
        assertEquals(3, room.revealLetter().chars().filter(c -> c == '_').count());
        assertEquals(2, room.revealLetter().chars().filter(c -> c == '_').count());
    }

    @DisplayName("Tüm harfler açıldıktan sonra ipucu değişmez")
    @Test
    void complete() {
        room.setActiveWord("ç");
        assertEquals("ç", room.revealLetter());
        assertEquals("ç", room.revealLetter());
    }

    @DisplayName("Puanlar birikir ve sıralama en yüksek puanla başlar")
    @Test
    void ranking() {
        room.addScore("Ece", 5);
        room.addScore("Ada", 3);
        room.addScore("Ada", 4);
        assertEquals(7, room.getScore("Ada"));
        String ranking = room.getRankingJson();
        assertTrue(ranking.contains("Ada") && ranking.indexOf("Ada") < ranking.indexOf("Ece"));
    }

    @DisplayName("Adı belirlenmemiş bağlantı oyuncu listesinde görünmez")
    @Test
    void anonymous() {
        room.addSession(a);
        assertEquals("[]", room.getPlayerListJson());
        room.addPlayer(a, "Ece");
        assertEquals("Ece", room.getPlayerNames());
    }

    @DisplayName("Geri sayım tur için belirlenen toplam süreyi değiştirmez")
    @Test
    void duration() {
        room.setRemainingTime(20);
        assertEquals(19, room.decreaseTime());
        assertEquals(20, room.getDuration());
    }
}
