package at.muaz.mrp.controller;

import at.muaz.mrp.domain.User;
import at.muaz.mrp.http.HttpUtil;
import at.muaz.mrp.http.Route;
import at.muaz.mrp.service.LeaderboardService;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.List;

public class LeaderboardController {
    private final LeaderboardService leaderboardService;

    public LeaderboardController(LeaderboardService leaderboardService) {
        this.leaderboardService = leaderboardService;
    }

    public void getLeaderboard(HttpExchange ex, Route.PathParams p) throws IOException {
        List<User> leaderboard = leaderboardService.getLeaderboard();
        HttpUtil.send(ex, 200, leaderboard);
    }
}