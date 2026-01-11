package at.muaz.mrp.controller;

import at.muaz.mrp.domain.Media;
import at.muaz.mrp.http.HttpUtil;
import at.muaz.mrp.http.Route;
import at.muaz.mrp.service.MediaService;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class MediaController {
    private final MediaService mediaService;

    public MediaController(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    public void create(HttpExchange ex, Route.PathParams p) throws IOException {
        String creator = p.map().get("authUser");
        Media m = HttpUtil.readJson(ex, Media.class);
        var result = mediaService.createMedia(m, creator);
        HttpUtil.send(ex, (int) result.get("status"), result.get("body"));
    }

    public void get(HttpExchange ex, Route.PathParams p) throws IOException {
        var id = UUID.fromString(p.map().get("id"));
        var result = mediaService.getMediaById(id);
        HttpUtil.send(ex, (int) result.get("status"), result.get("body"));
    }

    public void update(HttpExchange ex, Route.PathParams p) throws IOException {
        var id = UUID.fromString(p.map().get("id"));
        String auth = p.map().get("authUser");
        Media patch = HttpUtil.readJson(ex, Media.class);
        var result = mediaService.updateMedia(id, patch, auth);
        HttpUtil.send(ex, (int) result.get("status"), result.get("body"));
    }

    public void delete(HttpExchange ex, Route.PathParams p) throws IOException {
        var id = UUID.fromString(p.map().get("id"));
        String auth = p.map().get("authUser");
        var result = mediaService.deleteMedia(id, auth);
        HttpUtil.send(ex, (int) result.get("status"), result.get("body"));
    }

    public void search(HttpExchange ex, Route.PathParams p) throws IOException {
        var q = ex.getRequestURI().getQuery();
        Map<String,String> filters = Arrays.stream(q == null ? new String[0] : q.split("&"))
                .map(s -> s.split("=", 2))
                .filter(a -> a.length == 2)
                .collect(Collectors.toMap(a -> a[0], a -> java.net.URLDecoder.decode(a[1], java.nio.charset.StandardCharsets.UTF_8)));
        var result = mediaService.searchMedia(filters);
        HttpUtil.send(ex, (int) result.get("status"), result.get("body"));
    }

    public void getUserRatingForMedia(HttpExchange ex, Route.PathParams p) throws IOException {
        var id = UUID.fromString(p.map().get("id"));
        String authUser = p.map().get("authUser");
        var result = mediaService.getUserRatingForMedia(id, authUser);
        HttpUtil.send(ex, (int) result.get("status"), result.get("body"));
    }

    public void isMediaFavorited(HttpExchange ex, Route.PathParams p) throws IOException {
        var id = UUID.fromString(p.map().get("id"));
        String authUser = p.map().get("authUser");
        var result = mediaService.isMediaFavoritedByUser(id, authUser);
        HttpUtil.send(ex, (int) result.get("status"), result.get("body"));
    }
}