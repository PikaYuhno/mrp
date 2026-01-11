package at.muaz.mrp.http;

import com.sun.net.httpserver.HttpExchange;
import at.muaz.mrp.util.TokenService;

public class AuthMiddleware {
    private final TokenService tokens;
    public AuthMiddleware(TokenService tokens){ this.tokens = tokens; }


    public Route requireAuth(Route next){
        return (HttpExchange ex, Route.PathParams params) -> {
            String token = HttpUtil.bearer(ex);
            var user = tokens.userFor(token);
            if (user == null) { HttpUtil.send(ex, 401, java.util.Map.of("error","Unauthorized")); return; }
            params.map().putIfAbsent("authUser", user);
            next.accept(ex, params);
        };
    }
}