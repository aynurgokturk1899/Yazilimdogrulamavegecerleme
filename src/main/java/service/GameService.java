package service;

import entity.GameHistory;
import entity.GameRoom;
import repository.GameRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class GameService {

    private final GameRepository games;

    public GameService(GameRepository games) {
        this.games = games;
    }

    public List<GameRoom> getAvailableRooms() { return games.availableRooms(); }
    public List<GameHistory> getGameHistory() { return games.latestHistory(); }
}
