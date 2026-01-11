package at.muaz.mrp.http;

import com.sun.net.httpserver.HttpExchange;

public interface Route {
    void accept(HttpExchange exchange, PathParams params) throws java.io.IOException;
    record PathParams(java.util.Map<String,String> map){}
}