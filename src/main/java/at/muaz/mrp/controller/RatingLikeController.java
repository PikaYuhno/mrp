package at.muaz.mrp.controller;

import at.muaz.mrp.http.HttpUtil;
import at.muaz.mrp.http.Route;
import at.muaz.mrp.service.RatingLikeService;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

public class RatingLikeController {
    private final RatingLikeService ratingLikeService;

    public RatingLikeController(RatingLikeService ratingLikeService) {
        this.ratingLikeService = ratingLikeService;
    }

    public void likeRating(HttpExchange ex, Route.PathParams params) throws IOException {
        String ratingIdStr = params.map().get("ratingId");
        String username = params.map().get("authUser");

        UUID ratingId;
        try {
            ratingId = UUID.fromString(ratingIdStr);
        } catch (IllegalArgumentException e) {
            HttpUtil.send(ex, 400, Map.of("error", "invalid rating ID format"));
            return;
        }

        var result = ratingLikeService.likeRating(ratingId, username);
        HttpUtil.send(ex, (int) result.get("status"), result.get("body"));
    }

    public void unlikeRating(HttpExchange ex, Route.PathParams params) throws IOException {
        String ratingIdStr = params.map().get("ratingId");
        String username = params.map().get("authUser");

        UUID ratingId;
        try {
            ratingId = UUID.fromString(ratingIdStr);
        } catch (IllegalArgumentException e) {
            HttpUtil.send(ex, 400, Map.of("error", "invalid rating ID format"));
            return;
        }

        var result = ratingLikeService.unlikeRating(ratingId, username);
        HttpUtil.send(ex, (int) result.get("status"), result.get("body"));
    }

    public void getRatingLikes(HttpExchange ex, Route.PathParams params) throws IOException {
        String ratingIdStr = params.map().get("ratingId");

        UUID ratingId;
        try {
            ratingId = UUID.fromString(ratingIdStr);
        } catch (IllegalArgumentException e) {
            HttpUtil.send(ex, 400, Map.of("error", "invalid rating ID format"));
            return;
        }

        var result = ratingLikeService.getRatingLikes(ratingId);
        HttpUtil.send(ex, (int) result.get("status"), result.get("body"));
    }

    public void getUserRatingLikeStatus(HttpExchange ex, Route.PathParams params) throws IOException {
        String ratingIdStr = params.map().get("ratingId");
        String username = params.map().get("authUser");

        UUID ratingId;
        try {
            ratingId = UUID.fromString(ratingIdStr);
        } catch (IllegalArgumentException e) {
            HttpUtil.send(ex, 400, Map.of("error", "invalid rating ID format"));
            return;
        }

        var result = ratingLikeService.getUserRatingLikeStatus(ratingId, username);
        HttpUtil.send(ex, (int) result.get("status"), result.get("body"));
    }
}