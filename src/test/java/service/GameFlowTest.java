package service;

import endpoint.GameEndpoint;
import endpoint.RoomState;
import entity.GameRoom;
import filter.SessionFilter;
import jakarta.websocket.Session;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import repository.GameRepository;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GameFlowTest {
    @Test
    void guestCannotOpenLobbyOrJoinByCode() throws Exception {
        for (String code : new String[]{"", "ABC"}) {
            var request = new MockHttpServletRequest("GET", "/app/game_room");
            request.setServletPath("/app/game_room");
            if (!code.isEmpty()) request.setParameter("oda", code);
            var response = new MockHttpServletResponse();
            var chain = new MockFilterChain();

            new SessionFilter().doFilter(request, response, chain);

            assertEquals("/auth/login", response.getRedirectedUrl());
            assertNull(chain.getRequest());
        }
    }

    @Test
    void firstPlayerDrawsFirst() {
        RoomState room = new RoomState();
        Session creator = mock(Session.class);
        room.addSession(creator);
        room.addSession(mock(Session.class));

        room.nextDrawer();

        assertSame(creator, room.getDrawerSession());
    }

    @Test
    void joiningExistingRoomDoesNotCreateDuplicate() {
        GameRepository games = mock(GameRepository.class);
        GameRoom room = new GameRoom();
        room.setRoomCode("ABC");
        when(games.findRoomByCode("ABC")).thenReturn(room);
        GameEndpoint endpoint = new GameEndpoint(games);
        Session player = mock(Session.class);
        when(player.getPathParameters()).thenReturn(Map.of("roomId", "ABC"));

        try {
            endpoint.onOpen(player, null);
            verify(games).findRoomByCode("ABC");
            verifyNoMoreInteractions(games);
        } finally {
            endpoint.onClose(player, null);
        }
    }

    @Test
    void duplicateCorrectGuessDoesNotEndRoundEarly() {
        RoomState room = new RoomState();
        Session first = mock(Session.class);
        Session second = mock(Session.class);
        room.addSession(mock(Session.class));
        room.addSession(first);
        room.addSession(second);
        room.nextDrawer();

        room.markCorrectGuess(first);
        room.markCorrectGuess(first);
        assertFalse(room.allGuessedCorrectly());
        room.markCorrectGuess(second);
        assertTrue(room.allGuessedCorrectly());
    }
}
