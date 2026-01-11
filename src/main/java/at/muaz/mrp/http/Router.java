package at.muaz.mrp.http;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;


import java.io.IOException;
import java.util.*;


public class Router {
    private static final ObjectMapper MAPPER = new ObjectMapper();


    private static class Entry {
        final String method;
        final String[] parts;
        final Route handler;

        Entry(String method, String pattern, Route handler) {
            this.method = method;
            this.parts = pattern.split("/");
            this.handler = handler;
        }
    }


    private final java.util.List<Entry> routes = new java.util.ArrayList<>();


    public void get(String path, Route h) {
        add("GET", path, h);
    }

    public void post(String path, Route h) {
        add("POST", path, h);
    }

    public void put(String path, Route h) {
        add("PUT", path, h);
    }

    public void delete(String path, Route h) {
        add("DELETE", path, h);
    }


    private void add(String method, String pattern, Route h) {
        routes.add(new Entry(method, pattern, h));
    }


    public void handle(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        String path = ex.getRequestURI().getPath();
        for (Entry e : routes) {
            if (!e.method.equals(method)) continue;
            java.util.Map<String, String> params = match(e.parts, path);
            if (params != null) {
                e.handler.accept(ex, new Route.PathParams(params));
                return;
            }
        }
        HttpUtil.send(ex, 404, java.util.Map.of("error", "Not Found"));
    }


    private java.util.Map<String, String> match(String[] patternParts, String path) {
        String[] p = path.split("/");
        if (patternParts.length != p.length) return null;
        java.util.Map<String, String> params = new java.util.HashMap<>();
        for (int i = 0; i < p.length; i++) {
            String pat = patternParts[i];
            if (pat.startsWith(":")) params.put(pat.substring(1), p[i]);
            else if (!java.util.Objects.equals(pat, p[i])) return null;
        }
        return params;
    }
}