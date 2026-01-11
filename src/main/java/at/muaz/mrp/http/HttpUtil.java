package at.muaz.mrp.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;


public final class HttpUtil {
    private static final ObjectMapper M = new ObjectMapper();


    public static <T> T readJson(HttpExchange ex, Class<T> type) throws IOException {
        try (var in = ex.getRequestBody()) {
            return M.readValue(in, type);
        }
    }

    public static void send(HttpExchange ex, int status, Object body) throws IOException {
        byte[] bytes = M.writeValueAsBytes(body);
        ex.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.close();
    }


    public static String bearer(HttpExchange ex) {
        String h = ex.getRequestHeaders().getFirst("Authorization");
        if (h == null || !h.startsWith("Bearer ")) return null;
        return h.substring(7);
    }
}