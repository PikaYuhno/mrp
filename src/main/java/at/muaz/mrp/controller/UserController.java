package at.muaz.mrp.controller;

import at.muaz.mrp.domain.User;
import at.muaz.mrp.http.HttpUtil;
import at.muaz.mrp.http.Route;
import at.muaz.mrp.service.UserService;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Map;

public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    public void register(HttpExchange ex, Route.PathParams params) throws IOException {
        var dto = HttpUtil.readJson(ex, User.class);
        var result = userService.register(dto);
        HttpUtil.send(ex, (int) result.get("status"), result.get("body"));
    }

    public void login(HttpExchange ex, Route.PathParams params) throws IOException {
        var dto = HttpUtil.readJson(ex, User.class);
        var result = userService.login(dto);
        HttpUtil.send(ex, (int) result.get("status"), result.get("body"));
    }

    public void profile(HttpExchange ex, Route.PathParams params) throws IOException {
        String pathUser = params.map().get("username");
        String authUser = params.map().get("authUser");
        var result = userService.getProfile(pathUser, authUser);
        HttpUtil.send(ex, (int) result.get("status"), result.get("body"));
    }

    public void updateProfile(HttpExchange ex, Route.PathParams params) throws IOException {
        String pathUser = params.map().get("username");
        String authUser = params.map().get("authUser");

        // Check if the authenticated user is trying to update their own profile
        if (!pathUser.equals(authUser)) {
            HttpUtil.send(ex, 403, Map.of("error", "forbidden"));
            return;
        }

        var updatedUser = HttpUtil.readJson(ex, User.class);
        var result = userService.updateProfile(pathUser, updatedUser);
        HttpUtil.send(ex, (int) result.get("status"), result.get("body"));
    }
}