package at.muaz.mrp.controller;

import at.muaz.mrp.domain.Rating;
import at.muaz.mrp.http.HttpUtil;
import at.muaz.mrp.http.Route;
import at.muaz.mrp.service.MediaService;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

public class RatingController {
    private final MediaService mediaService;

    public RatingController(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    public void rate(HttpExchange ex, Route.PathParams p) throws IOException {
        var mediaId = UUID.fromString(p.map().get("mediaId"));
        String username = p.map().get("authUser");
        Rating rating = HttpUtil.readJson(ex, Rating.class);
        var result = mediaService.rateMedia(mediaId, rating, username);
        HttpUtil.send(ex, (int) result.get("status"), result.get("body"));
    }

    public void updateRating(HttpExchange ex, Route.PathParams p) throws IOException {
        var ratingId = UUID.fromString(p.map().get("ratingId"));
        String username = p.map().get("authUser");
        Rating patch = HttpUtil.readJson(ex, Rating.class);
        var result = mediaService.updateRating(ratingId, patch, username);
        HttpUtil.send(ex, (int) result.get("status"), result.get("body"));
    }

    public void deleteRating(HttpExchange ex, Route.PathParams p) throws IOException {
        var ratingId = UUID.fromString(p.map().get("ratingId"));
        String username = p.map().get("authUser");
        var result = mediaService.deleteRating(ratingId, username);
        HttpUtil.send(ex, (int) result.get("status"), result.get("body"));
    }

    public void getUserRatings(HttpExchange ex, Route.PathParams p) throws IOException {
        String username = p.map().get("authUser");
        var result = mediaService.getUserRatings(username);
        HttpUtil.send(ex, (int) result.get("status"), result.get("body"));
    }
}