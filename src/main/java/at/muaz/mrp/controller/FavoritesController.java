package at.muaz.mrp.controller;

import at.muaz.mrp.http.HttpUtil;
import at.muaz.mrp.http.Route;
import at.muaz.mrp.service.MediaService;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

public class FavoritesController {
    private final MediaService mediaService;

    public FavoritesController(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    public void addFavorite(HttpExchange ex, Route.PathParams p) throws IOException {
        var mediaId = UUID.fromString(p.map().get("mediaId"));
        String username = p.map().get("authUser");
        var result = mediaService.addFavorite(mediaId, username);
        HttpUtil.send(ex, (int) result.get("status"), result.get("body"));
    }

    public void removeFavorite(HttpExchange ex, Route.PathParams p) throws IOException {
        var mediaId = UUID.fromString(p.map().get("mediaId"));
        String username = p.map().get("authUser");
        var result = mediaService.removeFavorite(mediaId, username);
        HttpUtil.send(ex, (int) result.get("status"), result.get("body"));
    }

    public void getUserFavorites(HttpExchange ex, Route.PathParams p) throws IOException {
        String username = p.map().get("authUser");
        var result = mediaService.getUserFavorites(username);
        HttpUtil.send(ex, (int) result.get("status"), result.get("body"));
    }
}