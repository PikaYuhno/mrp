package at.muaz.mrp.controller;

import at.muaz.mrp.http.HttpUtil;
import at.muaz.mrp.http.Route;
import at.muaz.mrp.service.RecommendationService;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Map;

public class RecommendationController {
    private final RecommendationService recommendationService;

    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    public void getRecommendations(HttpExchange ex, Route.PathParams p) throws IOException {
        String username = p.map().get("authUser");
        var recommendations = recommendationService.getRecommendations(username);
        HttpUtil.send(ex, 200, recommendations);
    }
}